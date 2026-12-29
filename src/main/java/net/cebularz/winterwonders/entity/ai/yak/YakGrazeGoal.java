package net.cebularz.winterwonders.entity.ai.yak;

import net.cebularz.winterwonders.block.ModBlocks;
import net.cebularz.winterwonders.block.custom.RyelightBlock;
import net.cebularz.winterwonders.entity.custom.YakEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.ai.goal.MoveToBlockGoal;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.ForgeEventFactory;

import java.util.EnumSet;

public class YakGrazeGoal extends MoveToBlockGoal {
    private static final int CHEW_DURATION = 36;
    private final YakEntity yak;
    private int chewTicks;

    public YakGrazeGoal(YakEntity yak) {
        super(yak, 0.85D, 7);
        this.yak = yak;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
    }

    private boolean canGraze() {
        return yak.canBoostRegrowth() && !yak.isVehicle() && !yak.isPassenger() && !yak.isOrderedToSit();
    }

    @Override
    public boolean canUse() {
        return canGraze() && yak.onGround() && super.canUse() && ForgeEventFactory.getMobGriefingEvent(yak.level(), yak);
    }

    @Override
    public boolean canContinueToUse() {
        return canGraze() && chewTicks < CHEW_DURATION && tryTicks < 200 && super.canContinueToUse();
    }

    @Override
    protected boolean isValidTarget(LevelReader level, BlockPos ground) {
        if (!level.hasChunkAt(ground)) return false;
        var crop = ModBlocks.RYELIGHT.get();
        var state = level.getBlockState(ground.above());
        return state.is(crop) && state.getValue(RyelightBlock.WILD) && crop.isMaxAge(state)
                && level.getBlockState(ground).is(BlockTags.DIRT);
    }

    @Override
    public double acceptedDistance() {
        return yak.blockPosition().getY() == blockPos.getY() + 1 ? 1.55D : 0.5D;
    }

    @Override
    public void tick() {
        super.tick();
        BlockPos pos = getMoveToTarget();
        Vec3 center = Vec3.atCenterOf(pos);
        yak.getLookControl().setLookAt(center);
        if (!isReachedTarget() || !yak.onGround()) {
            if (chewTicks > 0) stopChewing();
            return;
        }
        yak.getNavigation().stop();
        if (chewTicks++ == 0) yak.setGrazing(true);
        if (chewTicks != CHEW_DURATION) return;

        var level = yak.level();
        if (!canGraze() || !isValidTarget(level, blockPos) || !ForgeEventFactory.getMobGriefingEvent(level, yak)) return;
        var sight = new ClipContext(yak.getEyePosition(), center, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, yak);
        if (level.clip(sight).getType() != HitResult.Type.MISS) return;
        var crop = level.getBlockState(pos);
        if (level.setBlockAndUpdate(pos, crop.setValue(RyelightBlock.AGE, 1))) {
            level.levelEvent(LevelEvent.PARTICLES_DESTROY_BLOCK, pos, Block.getId(crop));
            yak.ate();
        }
    }

    private void stopChewing() {
        chewTicks = 0;
        yak.setGrazing(false);
    }

    @Override
    public void stop() {
        yak.getNavigation().stop();
        stopChewing();
    }
}
