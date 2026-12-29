package net.cebularz.winterwonders;

import com.mojang.logging.LogUtils;
import net.cebularz.winterwonders.block.ModBlocks;
import net.cebularz.winterwonders.block.entity.ModBlockEntities;
import net.cebularz.winterwonders.effect.ModEffects;
import net.cebularz.winterwonders.enchantment.ModEnchantments;
import net.cebularz.winterwonders.entity.ModEntities;
import net.cebularz.winterwonders.inventory.YakMenu;
import net.cebularz.winterwonders.item.ModCreativeModeTabs;
import net.cebularz.winterwonders.item.ModItems;
import net.cebularz.winterwonders.network.ModNetworking;
import net.cebularz.winterwonders.particle.ModParticles;
import net.cebularz.winterwonders.worldgen.ModFeatures;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.cebularz.winterwonders.entity.custom.PinginEntity;
import net.cebularz.winterwonders.entity.custom.SnowWispEntity;
import net.cebularz.winterwonders.init.*;
import net.cebularz.winterwonders.worldgen.biome.TerraInit;
import net.cebularz.winterwonders.worldgen.biome.WWSurfaceRules;
import net.cebularz.winterwonders.worldgen.tree.ModFoliagePlacers;
import net.cebularz.winterwonders.worldgen.tree.ModTrunkPlacers;
import org.slf4j.Logger;
import terrablender.api.SurfaceRuleManager;

@Mod(WinterWonders.MOD_ID)
public class WinterWonders {
    public static final String MOD_ID = "winterwonders";
    public static final Logger LOGGER = LogUtils.getLogger();

    public WinterWonders() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModParticles.register(modEventBus);
        ModFeatures.register(modEventBus);
        ModItems.register(modEventBus);
        ModBlocks.register(modEventBus);
        ModCreativeModeTabs.register(modEventBus);
        ModEffects.register(modEventBus);
        ModEntities.register(modEventBus);
        YakMenu.MENUS.register(modEventBus);
        ModBlockEntities.register(modEventBus);
        // ModPoiTypes.register(modEventBus);
        ModAttributes.REGISTRY.register(modEventBus);
        ModEnchantments.register(modEventBus);
        ModTrunkPlacers.register(modEventBus);
        ModFoliagePlacers.register(modEventBus);
        ModSounds.register(modEventBus);
        TerraInit.register();
    }

    public static void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            SpawnPlacements.register(ModEntities.SNOW_WISP.get(), SpawnPlacements.Type.NO_RESTRICTIONS, Heightmap.Types.WORLD_SURFACE, SnowWispEntity::canSpawn);
            SpawnPlacements.register(ModEntities.REVENANT.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.WORLD_SURFACE, Monster::checkMonsterSpawnRules);
            SpawnPlacements.register(ModEntities.BRISK.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.WORLD_SURFACE, Monster::checkMonsterSpawnRules);
            SpawnPlacements.register(ModEntities.PINGIN.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.WORLD_SURFACE, PinginEntity::canSpawn);
            SurfaceRuleManager.addSurfaceRules(SurfaceRuleManager.RuleCategory.OVERWORLD, MOD_ID, WWSurfaceRules.makeRules());

            ((FlowerPotBlock) Blocks.FLOWER_POT).addPlant(ModBlocks.ARCANILLUM.getId(), ModBlocks.POTTED_ARCANILLUM);
            ((FlowerPotBlock) Blocks.FLOWER_POT).addPlant(ModBlocks.RIMEBLOOM.getId(), ModBlocks.POTTED_RIMEBLOOM);
            ((FlowerPotBlock) Blocks.FLOWER_POT).addPlant(ModBlocks.MUSCARI.getId(), ModBlocks.POTTED_MUSCARI);
        });
        ModNetworking.register();
    }
}
