package net.cebularz.winterwonders.block.custom;

import net.cebularz.winterwonders.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraftforge.common.ForgeHooks;

public class RyelightBlock extends CropBlock {
    public static final BooleanProperty WILD = BooleanProperty.create("wild");

    public RyelightBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(WILD, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(WILD);
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!state.getValue(WILD)) {
            super.randomTick(state, level, pos, random);
            return;
        }
        if (!level.isAreaLoaded(pos, 1) || isMaxAge(state) || level.getRawBrightness(pos, 0) < 9) return;
        if (ForgeHooks.onCropsGrowPre(level, pos, state, random.nextInt(6) == 0)) {
            level.setBlock(pos, state.cycle(AGE), UPDATE_CLIENTS);
            ForgeHooks.onCropsGrowPost(level, pos, state);
        }
    }

    @Override
    public void growCrops(Level level, BlockPos pos, BlockState state) {
        int age = Math.min(getAge(state) + getBonemealAgeIncrease(level), getMaxAge());
        level.setBlock(pos, state.setValue(AGE, age), UPDATE_CLIENTS);
    }

    @Override
    protected boolean mayPlaceOn(BlockState soil, BlockGetter level, BlockPos pos) {
        return soil.is(BlockTags.DIRT) || super.mayPlaceOn(soil, level, pos);
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        if ((state.getValue(WILD) || isMaxAge(state)) && level.getBlockState(pos.below()).is(BlockTags.DIRT)) return true;
        return super.canSurvive(state, level, pos);
    }

    @Override
    protected ItemLike getBaseSeedId() {
        return ModItems.RYELIGHT_SEEDS.get();
    }
}
