package io.github.gwsheridan.afterlaw.game;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;

public final class PhotometerBlock extends Block {
    public static final ResourceLocation ID = Afterlaw.id("photometer");
    public static final BooleanProperty INVERTED = BlockStateProperties.INVERTED;
    public static final IntegerProperty POWER = BlockStateProperties.POWER;
    private static final int INTERVAL = 20;
    private static final MapCodec<PhotometerBlock> CODEC = simpleCodec(PhotometerBlock::new);

    private PhotometerBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(INVERTED, false).setValue(POWER, 0));
    }

    public static PhotometerBlock createBlock() {
        return new PhotometerBlock(Properties.of().mapColor(MapColor.METAL).sound(SoundType.COPPER)
            .strength(3.0F, 6.0F).requiresCorrectToolForDrops());
    }

    public static BlockItem createItem() {
        return new BlockItem(BuiltInRegistries.BLOCK.get(ID), new Item.Properties());
    }

    @Override
    protected MapCodec<PhotometerBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(INVERTED, POWER);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos position, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, position, oldState, movedByPiston);
        if (!level.isClientSide && !oldState.is(this)) {
            level.scheduleTick(position, this, 1);
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos position, RandomSource random) {
        BlockState reading = readLight(state, level, position);
        if (reading != state) {
            level.setBlockAndUpdate(position, reading);
        }
        if (level.getBlockState(position).is(this)) {
            // Minecraft saves scheduled block ticks with the chunk.
            level.scheduleTick(position, this, INTERVAL);
        }
    }

    @Override
    protected boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos position, Direction direction) {
        return state.getValue(POWER);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos position, Player player, BlockHitResult hit) {
        if (!player.mayBuild()) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            level.setBlockAndUpdate(position, readLight(state.cycle(INVERTED), level, position));
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private static BlockState readLight(BlockState state, Level level, BlockPos position) {
        int light = level.getBrightness(LightLayer.BLOCK, position.above());
        return state.setValue(POWER, state.getValue(INVERTED) ? 15 - light : light);
    }
}
