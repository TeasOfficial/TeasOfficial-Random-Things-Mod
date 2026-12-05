package com.nekogan.teasofficial;

import com.nekogan.teasofficial.network.VajraNetwork;
import com.nekogan.teasofficial.registry.ModRegistry;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(Main.MODID)
public class Main {
    public static final String MODID = "teasofficial";
    public static String tab() {
        return String.format("itemGroup.%s", MODID);
    }

    @SuppressWarnings("removal")
    public Main() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        VajraNetwork.register();
        ModRegistry.ITEMS.register(modEventBus);
        ModRegistry.CREATIVE_TABS.register(modEventBus);
    }
}
