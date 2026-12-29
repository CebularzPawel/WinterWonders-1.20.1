package net.cebularz.winterwonders.effect;

import net.cebularz.winterwonders.effect.custom.BrittleEffect;
import net.cebularz.winterwonders.effect.custom.FrostResistanceEffect;
import net.cebularz.winterwonders.effect.custom.JollyEffect;
import net.cebularz.winterwonders.effect.custom.SunderedEffect;
import net.cebularz.winterwonders.effect.custom.ToastyEffect;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.cebularz.winterwonders.WinterWonders;

public class ModEffects {
    public static final DeferredRegister<MobEffect> EFFECTS =
            DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, WinterWonders.MOD_ID);

    public static final RegistryObject<MobEffect> FROST_RESISTANCE = EFFECTS.register("frost_resistance",
            () -> new FrostResistanceEffect(MobEffectCategory.BENEFICIAL, 59903));

    public static final RegistryObject<MobEffect> TOASTY = EFFECTS.register("toasty",
            () -> new ToastyEffect(MobEffectCategory.BENEFICIAL, 0xFF973D));

    public static final RegistryObject<MobEffect> JOLLY = EFFECTS.register("jolly",
            () -> new JollyEffect(MobEffectCategory.BENEFICIAL, 14747722));

    public static final RegistryObject<MobEffect> BRITTLE = EFFECTS.register("brittle",
            () -> new BrittleEffect(MobEffectCategory.HARMFUL, 14799593));

    public static final RegistryObject<MobEffect> SUNDERED = EFFECTS.register("sundered",
            () -> new SunderedEffect(MobEffectCategory.HARMFUL, 3093074));

    public static void register(IEventBus eventBus) {EFFECTS.register(eventBus);}

}
