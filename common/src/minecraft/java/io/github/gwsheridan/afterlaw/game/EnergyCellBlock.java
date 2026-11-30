package io.github.gwsheridan.afterlaw.game;

import com.mojang.serialization.MapCodec;
import io.github.gwsheridan.afterlaw.foundation.EnergyStorage;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;

public final class EnergyCellBlock extends BaseEntityBlock {
    public static final ResourceLocation ID = Afterlaw.id("energy_cell");
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    private static final MapCodec<EnergyCellBlock> CODEC = simpleCodec(EnergyCellBlock::new);

    private EnergyCellBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    public static EnergyCellBlock createBlock() {
        return new EnergyCellBlock(Properties.of().mapColor(MapColor.METAL).sound(SoundType.COPPER)
            .strength(3.0F, 6.0F).requiresCorrectToolForDrops());
    }

    public static BlockItem createItem() {
        return new BlockItem(BuiltInRegistries.BLOCK.get(ID), new Item.Properties());
    }

    public static BlockEntityType<EnergyCellBlockEntity> createType() {
        return BlockEntityType.Builder.of(EnergyCellBlockEntity::new, BuiltInRegistries.BLOCK.get(ID)).build(null);
    }

    @SuppressWarnings("unchecked")
    static BlockEntityType<EnergyCellBlockEntity> entityType() {
        return (BlockEntityType<EnergyCellBlockEntity>) BuiltInRegistries.BLOCK_ENTITY_TYPE.get(ID);
    }

    @Override
    protected MapCodec<EnergyCellBlock> codec() {
        return CODEC;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection());
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return rotate(state, mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    public EnergyCellBlockEntity newBlockEntity(BlockPos position, BlockState state) {
        return new EnergyCellBlockEntity(position, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
        Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(type, entityType(), EnergyCellBlockEntity::tick);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos position) {
        return level.getBlockEntity(position) instanceof EnergyCellBlockEntity cell ? cell.comparatorSignal() : 0;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos position, Player player, BlockHitResult hit) {
        if (!level.isClientSide && level.getBlockEntity(position) instanceof EnergyCellBlockEntity cell) {
            player.displayClientMessage(Component.translatable("message.afterlaw.energy_cell.charge",
                cell.charge(), EnergyStorage.CAPACITY), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
