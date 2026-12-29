package net.cebularz.winterwonders.entity.custom;

import net.cebularz.winterwonders.entity.ai.yak.YakGrazeGoal;
import net.cebularz.winterwonders.inventory.YakInventory;
import net.cebularz.winterwonders.inventory.YakMenu;
import net.cebularz.winterwonders.item.ModItems;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.HasCustomInventoryScreen;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PlayerRideableJumping;
import net.minecraft.world.entity.Shearable;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.DismountHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.IForgeShearable;
import net.minecraftforge.common.ToolActions;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.network.NetworkHooks;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.UUID;

public class YakEntity extends TamableAnimal implements PlayerRideableJumping, HasCustomInventoryScreen, IForgeShearable, Shearable {
    private static final int TRUST_REQUIRED = 3;
    private static final int REGROWTH_BOOST = 120 * SharedConstants.TICKS_PER_SECOND;
    private static final int MEAL_INTERVAL = 60 * SharedConstants.TICKS_PER_SECOND;
    private static final int HEARTH_DURATION = 300 * SharedConstants.TICKS_PER_SECOND;
    private static final EntityDataAccessor<Boolean> HONEY_COAT =
            SynchedEntityData.defineId(YakEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> SHEARED =
            SynchedEntityData.defineId(YakEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> HEARTH_ACTIVE =
            SynchedEntityData.defineId(YakEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> GRAZING =
            SynchedEntityData.defineId(YakEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> SOLID_HORNS =
            SynchedEntityData.defineId(YakEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> SHOW_TACK =
            SynchedEntityData.defineId(YakEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> SADDLED =
            SynchedEntityData.defineId(YakEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> CHESTED =
            SynchedEntityData.defineId(YakEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> CARPET_COLOR =
            SynchedEntityData.defineId(YakEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<ItemStack> ORNAMENT =
            SynchedEntityData.defineId(YakEntity.class, EntityDataSerializers.ITEM_STACK);

    private final YakInventory inventory = new YakInventory();
    private float jumpPower;
    @Nullable
    private UUID feeder;
    private int trust;
    private int furRegrowth;
    private int mealCooldown;
    private int hearthTicks;
    private float grazeAmount;
    private float lastGrazeAmount;

    public YakEntity(EntityType<? extends YakEntity> type, Level level) {
        super(type, level);
        if (!level.isClientSide) inventory.addListener(container -> {
            entityData.set(SADDLED, inventory.getItem(YakInventory.SADDLE).is(Items.SADDLE));
            entityData.set(CHESTED, inventory.hasChest());
            entityData.set(CARPET_COLOR, inventory.carpetColor());
            var metal = inventory.getItem(YakInventory.ORNAMENT).getItem();
            if (!ornament().is(metal)) entityData.set(ORNAMENT, metal.getDefaultInstance());
        });
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createMobAttributes()
                .add(Attributes.MAX_HEALTH, 24.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.2D);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new PanicGoal(this, 1.4D));
        goalSelector.addGoal(2, new SitWhenOrderedToGoal(this));
        goalSelector.addGoal(3, new TemptGoal(this, 1.1D, Ingredient.of(ModItems.RYELIGHT.get()), false));
        goalSelector.addGoal(4, new FollowOwnerGoal(this, 1.2D, 9.0F, 3.0F, false));
        goalSelector.addGoal(5, new YakGrazeGoal(this));
        goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.8D));
        goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 6.0F));
        goalSelector.addGoal(8, new RandomLookAroundGoal(this));
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(ModItems.RYELIGHT.get());
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        ItemStack offhand = player.getOffhandItem();
        if (stack.canPerformAction(ToolActions.SHEARS_HARVEST)) return InteractionResult.PASS;
        if (hand == InteractionHand.MAIN_HAND && stack.isEmpty()
                && (offhand.canPerformAction(ToolActions.SHEARS_HARVEST) || isFood(offhand))) {
            return InteractionResult.PASS;
        }
        if (player.isSecondaryUseActive() && isOwnedBy(player)) {
            openCustomInventoryScreen(player);
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (isFood(stack)) {
            if (isTame() && !isOwnedBy(player)) return InteractionResult.PASS;
            return level().isClientSide ? InteractionResult.SUCCESS : feedRyelight(player, hand, stack);
        }
        if (!isOwnedBy(player)) return super.mobInteract(player, hand);

        int gear = YakInventory.gearSlot(stack);
        if (gear >= 0) {
            if (!level().isClientSide) inventory.equip(player, gear, stack);
        } else if (canAddPassenger(player)) {
            if (!level().isClientSide && player.startRiding(this)) {
                setOrderedToSit(false);
                setInSittingPose(false);
                getNavigation().stop();
            }
        } else if (stack.isEmpty()) {
            if (!level().isClientSide) {
                setOrderedToSit(!isOrderedToSit());
                getNavigation().stop();
            }
        } else {
            return super.mobInteract(player, hand);
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    public boolean isSheared() {
        return entityData.get(SHEARED);
    }

    @Override
    public boolean readyForShearing() {
        return isAlive() && !isBaby() && !isSheared();
    }

    @Override
    public boolean isShearable(ItemStack tool, Level level, BlockPos pos) {
        return readyForShearing();
    }

    @Override
    public List<ItemStack> onSheared(@Nullable Player player, ItemStack tool, Level level, BlockPos pos, int fortune) {
        if (level.isClientSide || !readyForShearing()) return List.of();
        gameEvent(GameEvent.SHEAR, player);
        return List.of(shearCoat(player == null ? SoundSource.BLOCKS : SoundSource.PLAYERS));
    }

    @Override
    public void shear(SoundSource source) {
        if (!level().isClientSide && readyForShearing()) spawnAtLocation(shearCoat(source), 1.0F);
    }

    private ItemStack shearCoat(SoundSource source) {
        furRegrowth = SharedConstants.TICKS_PER_GAME_DAY;
        mealCooldown = 0;
        hearthTicks = 0;
        entityData.set(HEARTH_ACTIVE, false);
        entityData.set(SHEARED, true);
        level().playSound(null, this, SoundEvents.SHEEP_SHEAR, source, 1.0F, 0.85F);
        return new ItemStack(ModItems.HEARTH_DOWN.get());
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            lastGrazeAmount = grazeAmount;
            grazeAmount = Mth.approach(grazeAmount, entityData.get(GRAZING) ? 1.0F : 0.0F, 0.15F);
            return;
        }
        if (mealCooldown > 0) --mealCooldown;
        if (furRegrowth > 0) {
            if (--furRegrowth == 0) restoreCoat();
        } else if (hearthTicks > 0) {
            if (--hearthTicks == 0) updateHearth();
        } else if (tickCount == 1 || tickCount % SharedConstants.TICKS_PER_SECOND == 0) {
            updateHearth();
        }
    }

    public boolean canBoostRegrowth() {
        return isSheared() && mealCooldown == 0;
    }

    private void restoreCoat() {
        mealCooldown = 0;
        entityData.set(SHEARED, false);
        updateHearth();
    }

    public void setGrazing(boolean grazing) {
        entityData.set(GRAZING, grazing);
    }

    public float getGrazeAmount(float partialTicks) {
        return Mth.lerp(partialTicks, lastGrazeAmount, grazeAmount);
    }

    @Override
    public void ate() {
        super.ate();
        playSound(SoundEvents.HORSE_EAT, 0.8F, 0.85F);
        if (canBoostRegrowth()) {
            furRegrowth = Math.max(0, furRegrowth - REGROWTH_BOOST);
            if (furRegrowth == 0) restoreCoat();
            else mealCooldown = MEAL_INTERVAL;
        }
    }

    public boolean isHearthActive() {
        return entityData.get(HEARTH_ACTIVE);
    }

    private void updateHearth() {
        BlockPos pos = blockPosition();
        entityData.set(HEARTH_ACTIVE, !isSheared() && (hearthTicks > 0 || level().isNight()
                || level().isRaining() && level().canSeeSky(pos)
                && level().getBiome(pos).value().getPrecipitationAt(pos) == Biome.Precipitation.SNOW));
    }

    public YakInventory getInventory() {
        return inventory;
    }

    @Override
    public void openCustomInventoryScreen(Player player) {
        if (player instanceof ServerPlayer serverPlayer && isOwnedBy(player) && isAlive() && distanceTo(player) < 8) {
            NetworkHooks.openScreen(serverPlayer, new SimpleMenuProvider(
                    (id, inv, owner) -> new YakMenu(id, inv, this), getDisplayName()), buf -> buf.writeInt(getId()));
        }
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return passenger instanceof Player player && isOwnedBy(player) && isSaddled() && !isBaby() && !isVehicle();
    }

    @Nullable
    @Override
    public Player getControllingPassenger() {
        return isSaddled() && getFirstPassenger() instanceof Player player && isOwnedBy(player) ? player : null;
    }

    @Override
    protected void positionRider(Entity passenger, Entity.MoveFunction move) {
        float angle = yBodyRot * Mth.DEG_TO_RAD;
        move.accept(passenger, getX() + 0.4D * Mth.sin(angle), getY() + 1.09D + passenger.getMyRidingOffset(),
                getZ() - 0.4D * Mth.cos(angle));
    }

    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity passenger) {
        for (int[] offset : DismountHelper.offsetsForDirection(getDirection())) {
            Vec3 spot = DismountHelper.findSafeDismountLocation(passenger.getType(), level(),
                    blockPosition().offset(offset[0], 0, offset[1]), true);
            if (spot != null) return spot;
        }
        return super.getDismountLocationForPassenger(passenger);
    }

    @Override
    protected Vec3 getRiddenInput(Player player, Vec3 input) {
        return new Vec3(player.xxa * 0.5F, 0, player.zza > 0 ? player.zza : player.zza * 0.3F);
    }

    @Override
    protected float getRiddenSpeed(Player player) {
        return (float) getAttributeValue(Attributes.MOVEMENT_SPEED);
    }

    @Override
    protected void tickRidden(Player player, Vec3 input) {
        setRot(player.getYRot(), player.getXRot() * 0.5F);
        yRotO = yBodyRot = yHeadRot = getYRot();
        if (jumpPower > 0 && onGround() && isControlledByLocalInstance()) {
            jumpFromGround();
            setDeltaMovement(getDeltaMovement().add(0, jumpPower * 0.22D, 0));
        }
        jumpPower = 0;
    }

    @Override
    public boolean canJump() {
        return isSaddled() && isVehicle();
    }

    @Override
    public void onPlayerJump(int power) {
        jumpPower = Mth.clamp(power / 90.0F, 0, 1);
    }

    @Override
    public void handleStartJump(int power) {
        playSound(SoundEvents.HORSE_JUMP, 0.4F, 0.75F);
    }

    @Override
    public void handleStopJump() {
        jumpPower = 0;
    }

    private InteractionResult feedRyelight(Player player, InteractionHand hand, ItemStack stack) {
        if (!isTame()) {
            int nextTrust = player.getUUID().equals(feeder) ? trust + 1 : 1;
            if (nextTrust >= TRUST_REQUIRED) {
                if (ForgeEventFactory.onAnimalTame(this, player)) return InteractionResult.FAIL;
                tame(player);
                feeder = null;
                trust = 0;
                getNavigation().stop();
                level().broadcastEntityEvent(this, (byte) 7);
            } else {
                feeder = player.getUUID();
                trust = nextTrust;
            }
        } else if (isSheared()) {
            if (!canBoostRegrowth()) return InteractionResult.PASS;
        } else {
            if (isHearthActive()) return InteractionResult.PASS;
            hearthTicks = HEARTH_DURATION;
            updateHearth();
        }
        usePlayerItem(player, hand, stack);
        ate();
        return InteractionResult.CONSUME;
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob mate) {
        return null;
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(HONEY_COAT, false);
        entityData.define(SHEARED, false);
        entityData.define(HEARTH_ACTIVE, false);
        entityData.define(GRAZING, false);
        entityData.define(SOLID_HORNS, false);
        entityData.define(SHOW_TACK, false);
        entityData.define(SADDLED, false);
        entityData.define(CHESTED, false);
        entityData.define(CARPET_COLOR, -1);
        entityData.define(ORNAMENT, ItemStack.EMPTY);
    }

    public boolean hasHoneyCoat() {
        return entityData.get(HONEY_COAT);
    }

    public boolean hasSolidHorns() {
        return entityData.get(SOLID_HORNS);
    }

    public boolean showsTack() {
        return entityData.get(SHOW_TACK);
    }

    public boolean isSaddled() {
        return entityData.get(SADDLED);
    }

    public boolean hasChest() {
        return entityData.get(CHESTED);
    }

    public int carpetColor() {
        return entityData.get(CARPET_COLOR);
    }

    public ItemStack ornament() {
        return entityData.get(ORNAMENT);
    }

    @Override
    protected void dropEquipment() {
        super.dropEquipment();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.removeItemNoUpdate(i);
            if (!stack.isEmpty() && !EnchantmentHelper.hasVanishingCurse(stack)) spawnAtLocation(stack);
        }
        inventory.setChanged();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Variant", hasHoneyCoat() ? 1 : 0);
        tag.putInt("FurRegrowth", furRegrowth);
        tag.putInt("MealCooldown", mealCooldown);
        tag.putInt("HearthTicks", hearthTicks);
        tag.putBoolean("SolidHorns", hasSolidHorns());
        tag.putBoolean("ShowTack", showsTack());
        if (!inventory.isEmpty()) tag.put("YakInventory", inventory.createTag());
        if (!isTame() && feeder != null) {
            tag.putUUID("RyelightFeeder", feeder);
            tag.putInt("RyelightTrust", trust);
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        entityData.set(HONEY_COAT, tag.getInt("Variant") == 1);
        furRegrowth = Mth.clamp(tag.getInt("FurRegrowth"), 0, SharedConstants.TICKS_PER_GAME_DAY);
        entityData.set(SHEARED, furRegrowth > 0);
        mealCooldown = isSheared() ? Mth.clamp(tag.getInt("MealCooldown"), 0, MEAL_INTERVAL) : 0;
        hearthTicks = isSheared() ? 0 : Mth.clamp(tag.getInt("HearthTicks"), 0, HEARTH_DURATION);
        entityData.set(HEARTH_ACTIVE, hearthTicks > 0);
        entityData.set(SOLID_HORNS, tag.getBoolean("SolidHorns"));
        entityData.set(SHOW_TACK, tag.getBoolean("ShowTack"));
        inventory.fromTag(tag.getList("YakInventory", Tag.TAG_COMPOUND));
        feeder = !isTame() && tag.hasUUID("RyelightFeeder") ? tag.getUUID("RyelightFeeder") : null;
        trust = feeder == null ? 0 : Math.max(0, Math.min(TRUST_REQUIRED - 1, tag.getInt("RyelightTrust")));
    }
}
