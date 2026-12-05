package com.nekogan.teasofficial.mixin;

import net.minecraftforge.fml.loading.LoadingModList;
import org.objectweb.asm.tree.ClassNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Set;

/**
 * Applies optional compatibility patches only to the exact mod versions whose
 * target bytecode was verified.
 */
public final class DreamRelicsMixinPlugin implements IMixinConfigPlugin {
    private static final Logger LOGGER = LoggerFactory.getLogger("teasofficial-mixin");
    private static final String IMMORTALERS_DELIGHT_MOD_ID = "immortalers_delight";
    private static final String IMMORTALERS_DELIGHT_COOLER_VERSION = "1.20.1-forge-1.2.3";
    private static final String IMMORTALERS_DELIGHT_COOLER_MIXIN =
            "com.nekogan.teasofficial.mixin.EnchantalCoolerRecipeMixin";

    private boolean dreamRelicsEnabled;
    private boolean immortalersCoolerEnabled;

    @Override
    public void onLoad(String mixinPackage) {
        try {
            var modFile = LoadingModList.get().getModFileById("dream_relics");
            dreamRelicsEnabled = modFile != null && modFile.getMods().stream().anyMatch(mod ->
                    "dream_relics".equals(mod.getModId())
                            && mod.getVersion().toString().startsWith("1.0.3"));
        } catch (RuntimeException failure) {
            dreamRelicsEnabled = false;
            LOGGER.error("[RTS-COMPAT] Could not determine Dream Relics version", failure);
        }

        try {
            var modFile = LoadingModList.get().getModFileById(IMMORTALERS_DELIGHT_MOD_ID);
            if (modFile == null) {
                immortalersCoolerEnabled = false;
                return;
            }

            var targetMod = modFile.getMods().stream()
                    .filter(mod -> IMMORTALERS_DELIGHT_MOD_ID.equals(mod.getModId()))
                    .findFirst();
            var version = targetMod.map(mod -> mod.getVersion().toString()).orElse("<unknown>");
            immortalersCoolerEnabled = targetMod.isPresent()
                    && IMMORTALERS_DELIGHT_COOLER_VERSION.equals(version);

            if (immortalersCoolerEnabled) {
                LOGGER.info("[IMMORTALERS-COMPAT] EnchantalCoolerRecipe {} container guard enabled",
                        version);
            } else {
                LOGGER.info("[IMMORTALERS-COMPAT] EnchantalCoolerRecipe patch skipped for version {}",
                        version);
            }
        } catch (RuntimeException failure) {
            immortalersCoolerEnabled = false;
            LOGGER.error("[IMMORTALERS-COMPAT] Could not determine Immortalers Delight version",
                    failure);
        }
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if (IMMORTALERS_DELIGHT_COOLER_MIXIN.equals(mixinClassName)) {
            return immortalersCoolerEnabled;
        }
        return dreamRelicsEnabled;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass,
            String mixinClassName, IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass,
            String mixinClassName, IMixinInfo mixinInfo) {
    }
}
