package net.cebularz.winterwonders.effect.custom;

import net.cebularz.winterwonders.block.ModBlocks;
import net.cebularz.winterwonders.block.custom.HearthBlock;
import net.cebularz.winterwonders.effect.ModEffects;
import net.cebularz.winterwonders.entity.custom.YakEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.Vec3;

public class ToastyEffect extends MobEffect {
    private static final int RADIUS = 5;
    private static final int CHECK_INTERVAL = 10;
    private static final int DURATION = 40;

    public ToastyEffect(MobEffectCategory category, int color) {
        super(category, color);
    }

    @Override
    public boolean isDurationEffectTick(int duration, int amplifier) {
        return true;
    }

    @Override
    public void applyEffectTick(LivingEntity entity, int amplifier) {
        if (!entity.level().isClientSide && entity.getTicksFrozen() > 0) {
            entity.setTicksFrozen(0);
        }
    }

    public static void warmNearbyPlayers(ServerLevel level) {
        if (level.getGameTime() % CHECK_INTERVAL != 0) return;

        for (ServerPlayer player : level.players()) {
            if (!player.isAlive() || player.isSpectator()) continue;
            MobEffectInstance current = player.getEffect(ModEffects.TOASTY.get());
            if (current != null && (current.getAmplifier() > 0 || !current.endsWithin(DURATION - CHECK_INTERVAL))) {
                continue;
            }

            boolean nearYak = !level.getEntitiesOfClass(YakEntity.class, player.getBoundingBox().inflate(RADIUS),
                    yak -> yak.isAlive() && yak.isHearthActive() && yak.distanceToSqr(player) <= RADIUS * RADIUS).isEmpty();
            if (nearYak || nearFire(level, player)) {
                player.addEffect(new MobEffectInstance(ModEffects.TOASTY.get(), DURATION, 0, true, false, true));
            }
        }
    }

    private static boolean nearFire(ServerLevel level, ServerPlayer player) {
        BlockPos min = player.blockPosition().offset(-RADIUS, -RADIUS, -RADIUS);
        BlockPos max = player.blockPosition().offset(RADIUS, RADIUS, RADIUS);
        SectionPos first = SectionPos.of(min);
        SectionPos last = SectionPos.of(max);
        Vec3 center = player.position().add(0, 0.5, 0);
        return SectionPos.betweenClosedStream(first.x(), first.y(), first.z(), last.x(), last.y(), last.z())
                .anyMatch(section -> {
                    if (level.isOutsideBuildHeight(section.minBlockY())) return false;
                    LevelChunk chunk = level.getChunkSource().getChunkNow(section.x(), section.z());
                    if (chunk == null) return false;
                    int index = level.getSectionIndexFromSectionY(section.y());
                    if (!chunk.getSection(index).maybeHas(ToastyEffect::isWarm)) return false;

                    for (BlockPos pos : BlockPos.betweenClosed(
                            Math.max(min.getX(), section.minBlockX()), Math.max(min.getY(), section.minBlockY()),
                            Math.max(min.getZ(), section.minBlockZ()), Math.min(max.getX(), section.maxBlockX()),
                            Math.min(max.getY(), section.maxBlockY()), Math.min(max.getZ(), section.maxBlockZ()))) {
                        if (pos.distToCenterSqr(center) <= RADIUS * RADIUS && isWarm(chunk.getBlockState(pos))) {
                            return true;
                        }
                    }
                    return false;
                });
    }

    private static boolean isWarm(BlockState state) {
        return CampfireBlock.isLitCampfire(state) || (state.is(ModBlocks.HEARTH.get()) && state.getValue(HearthBlock.LIT));
    }
}
