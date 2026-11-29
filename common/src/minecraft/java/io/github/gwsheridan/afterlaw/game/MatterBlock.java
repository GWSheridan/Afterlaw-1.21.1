package io.github.gwsheridan.afterlaw.game;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

public enum MatterBlock {
    COMPRESSED_COBBLESTONE("compressed_cobblestone", 2.4F, 8.0F),
    REINFORCED_STONE_BRICKS("reinforced_stone_bricks", 3.5F, 24.0F);

    private final ResourceLocation id;
    private final float hardness;
    private final float blastResistance;

    MatterBlock(String path, float hardness, float blastResistance) {
        this.id = Afterlaw.id(path);
        this.hardness = hardness;
        this.blastResistance = blastResistance;
    }

    public ResourceLocation id() {
        return id;
    }

    public Block createBlock() {
        return new Block(BlockBehaviour.Properties.of().mapColor(MapColor.STONE)
            .requiresCorrectToolForDrops().strength(hardness, blastResistance));
    }

    public BlockItem createItem() {
        return new BlockItem(BuiltInRegistries.BLOCK.get(id), new Item.Properties());
    }

    public Item item() {
        return BuiltInRegistries.ITEM.get(id);
    }
}
