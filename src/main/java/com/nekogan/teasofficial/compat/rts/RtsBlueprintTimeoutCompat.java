package com.nekogan.teasofficial.compat.rts;

import com.nekogan.teasofficial.Main;
import com.mojang.logging.LogUtils;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.server.ServerLifecycleHooks;
import org.slf4j.Logger;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Optional;

/**
 * Prevents RTS Building 1.1.8-beta2 from deleting blueprints that are still
 * preparing their placement plans.
 *
 * <p>RTS creates a visible workflow asynchronously after accepting a durable
 * blueprint task. During the three planning passes, the workflow timestamp is
 * not refreshed, and the timeout service cannot associate the durable task
 * because its initial workflow id is -1. A large blueprint therefore gets
 * removed by the 30 second idle cleanup before block placement starts.</p>
 *
 * <p>This class intentionally uses reflection so the server does not require a
 * compile-time or hard runtime dependency on RTS Building.</p>
 */
@Mod.EventBusSubscriber(modid = Main.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class RtsBlueprintTimeoutCompat {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String RTS_MOD_ID = "rtsbuilding";
    private static final int HEARTBEAT_INTERVAL_TICKS = 10;

    private static RtsBridge bridge;
    private static boolean unavailable;
    private static long lastHeartbeatTick = Long.MIN_VALUE;

    private RtsBlueprintTimeoutCompat() {
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || unavailable
                || !ModList.get().isLoaded(RTS_MOD_ID)) {
            return;
        }

        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) {
            return;
        }

        long gameTime = server.overworld().getGameTime();
        if (lastHeartbeatTick != Long.MIN_VALUE
                && gameTime - lastHeartbeatTick < HEARTBEAT_INTERVAL_TICKS) {
            return;
        }
        lastHeartbeatTick = gameTime;

        try {
            if (bridge == null) {
                bridge = new RtsBridge();
                LOGGER.info("[RTS-COMPAT] Enabled blueprint preparation heartbeat");
            }
            bridge.keepPreparingBlueprintsAlive(server);
        } catch (ReflectiveOperationException | LinkageError | RuntimeException failure) {
            unavailable = true;
            bridge = null;
            LOGGER.error("[RTS-COMPAT] RTS blueprint timeout compatibility was disabled", failure);
        }
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        bridge = null;
        lastHeartbeatTick = Long.MIN_VALUE;
    }

    private static final class RtsBridge {
        private final Object workflowEngine;
        private final Object taskEngine;
        private final Method getAllProgress;
        private final Method from;
        private final Method findBlueprintContext;
        private final Method type;
        private final Method totalBlocks;
        private final Method completedBlocks;
        private final Method failedBlocks;
        private final Method suspended;
        private final Method paused;
        private final Method isComplete;
        private final Method entryId;
        private final Method keepAlive;

        private RtsBridge() throws ReflectiveOperationException {
            Class<?> engineClass = Class.forName(
                    "com.rtsbuilding.rtsbuilding.server.workflow.core.RtsWorkflowEngine");
            Class<?> tokenClass = Class.forName(
                    "com.rtsbuilding.rtsbuilding.server.workflow.core.RtsWorkflowToken");
            Class<?> statusClass = Class.forName(
                    "com.rtsbuilding.rtsbuilding.server.workflow.model.RtsWorkflowStatus");
            Class<?> taskEngineClass = Class.forName(
                    "com.rtsbuilding.rtsbuilding.server.task.RtsTaskEngine");

            workflowEngine = engineClass.getMethod("getInstance").invoke(null);
            taskEngine = taskEngineClass.getField("INSTANCE").get(null);
            getAllProgress = engineClass.getMethod("getAllProgress", ServerPlayer.class);
            from = engineClass.getMethod("from", ServerPlayer.class, int.class);
            findBlueprintContext = taskEngineClass.getMethod(
                    "findBlueprintContext", ServerPlayer.class, int.class);
            type = statusClass.getMethod("type");
            totalBlocks = statusClass.getMethod("totalBlocks");
            completedBlocks = statusClass.getMethod("completedBlocks");
            failedBlocks = statusClass.getMethod("failedBlocks");
            suspended = statusClass.getMethod("suspended");
            paused = statusClass.getMethod("paused");
            isComplete = statusClass.getMethod("isComplete");
            entryId = statusClass.getMethod("entryId");
            keepAlive = tokenClass.getMethod("keepAlive");
        }

        private void keepPreparingBlueprintsAlive(MinecraftServer server)
                throws IllegalAccessException, InvocationTargetException {
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                Object progressList = getAllProgress.invoke(workflowEngine, player);
                if (!(progressList instanceof Iterable<?> progressEntries)) {
                    continue;
                }

                for (Object progress : progressEntries) {
                    if (!isPreparingBlueprint(progress)) {
                        continue;
                    }
                    int workflowEntryId = (int) entryId.invoke(progress);
                    if (findBlueprintContext.invoke(taskEngine, player, workflowEntryId) == null) {
                        continue;
                    }
                    Object workflowToken = from.invoke(workflowEngine, player, workflowEntryId);
                    if (workflowToken instanceof Optional<?> optional && optional.isPresent()) {
                        keepAlive.invoke(optional.get());
                    }
                }
            }
        }

        private boolean isPreparingBlueprint(Object progress)
                throws IllegalAccessException, InvocationTargetException {
            if (!"BLUEPRINT_BUILD".equals(String.valueOf(type.invoke(progress)))
                    || (boolean) suspended.invoke(progress)
                    || (boolean) paused.invoke(progress)
                    || (boolean) isComplete.invoke(progress)
                    || (int) totalBlocks.invoke(progress) <= 0) {
                return false;
            }

            // Planning has not produced a placed or rejected block yet. Once
            // placement starts, normal progress updates keep the workflow alive.
            return (int) completedBlocks.invoke(progress) == 0
                    && (int) failedBlocks.invoke(progress) == 0;
        }
    }
}
