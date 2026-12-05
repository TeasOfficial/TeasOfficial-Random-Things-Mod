package com.nekogan.teasofficial.datagen.server;

import com.nekogan.teasofficial.Main;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraftforge.common.data.BlockTagsProvider;
import net.minecraftforge.common.data.ExistingFileHelper;

import java.util.concurrent.CompletableFuture;

public class BlocksTag extends BlockTagsProvider {
    public BlocksTag(PackOutput packOutput, CompletableFuture<HolderLookup.Provider> registries,
                             ExistingFileHelper existingFileHelper) {
        super(packOutput, registries, Main.MODID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider registries) {

    }
}
