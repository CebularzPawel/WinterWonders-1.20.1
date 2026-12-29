package net.cebularz.winterwonders.util;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.block.Blocks;
import net.turtleboi.turtlecore.effect.CoreEffects;
import net.turtleboi.turtlecore.init.CoreDamageSources;
import net.turtleboi.turtlecore.network.CoreNetworking;
import net.turtleboi.turtlecore.network.packet.util.SendParticlesS2C;

public class FreezeUtil {
    public static boolean blocksChill(LivingEntity entity, MobEffectInstance effect) {
        return effect != null && effect.getEffect() == CoreEffects.CHILLED.get() && entity.hasEffect(CoreEffects.FROZEN.get());
    }

    public static void onDamage(LivingEntity entity, DamageSource source) {
        if (entity.hasEffect(CoreEffects.FROZEN.get())) {
            DamageSource frozen = CoreDamageSources.frozenDamage(entity.level(), source.getEntity(), null);
            if (!source.typeHolder().equals(frozen.typeHolder())) shatter(entity, frozen);
        }
        if (source.getDirectEntity() instanceof Projectile) {
            entity.hurtDuration = 1;
            entity.hurtTime = 1;
            entity.invulnerableTime = 1;
        }
    }

    private static void shatter(LivingEntity entity, DamageSource frozen) {
        entity.removeEffect(CoreEffects.FROZEN.get());
        entity.hurt(frozen, Math.min(10.0F, entity.getMaxHealth() / 4));
        entity.level().playSound(null, entity.getX(), entity.getY(), entity.getZ(), SoundEvents.GLASS_BREAK,
                SoundSource.AMBIENT, 1.25F, 0.4F / (entity.level().random.nextFloat() * 0.4F + 0.8F));
        ParticleOptions particle = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.ICE.defaultBlockState());
        double entitySize = entity.getBbHeight() * entity.getBbWidth();
        RandomSource random = entity.level().getRandom();
        int count = (int) (entitySize * 60);
        for (int i = 0; i < count; i++) {
            double offX = (random.nextDouble() - 0.5) * 0.5;
            double offY = entity.getBbHeight() / 2;
            double offZ = (random.nextDouble() - 0.5) * 0.5;
            double theta = random.nextDouble() * Math.PI;
            double phi = random.nextDouble() * 2 * Math.PI;
            double speed = 0.5 + random.nextDouble() * 0.5;
            double xSpeed = speed * Math.sin(theta) * Math.cos(phi);
            double ySpeed = speed * Math.cos(theta);
            double zSpeed = speed * Math.sin(theta) * Math.sin(phi);

            CoreNetworking.sendToNear(new SendParticlesS2C(
                    particle,
                    entity.getX() + offX,
                    entity.getY() + offY,
                    entity.getZ() + offZ,
                    xSpeed, ySpeed, zSpeed), entity);
        }
    }
}
