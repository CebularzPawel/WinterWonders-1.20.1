package net.cebularz.winterwonders.inventory;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.WoolCarpetBlock;

public class YakInventory extends SimpleContainer {
    public static final int SADDLE = 0;
    public static final int CARPET = 1;
    public static final int ORNAMENT = 2;
    public static final int CHEST = 3;
    public static final int PACK_START = 4;
    public static final int PACK_SIZE = 15;

    public YakInventory() {
        super(PACK_START + 2 * PACK_SIZE);
    }

    public static int gearSlot(ItemStack stack) {
        if (stack.is(Items.SADDLE)) return SADDLE;
        if (stack.is(Items.CHEST)) return CHEST;
        if (stack.is(Items.GOLD_NUGGET) || stack.is(Items.IRON_NUGGET)) return ORNAMENT;
        if (stack.getItem() instanceof BlockItem block && block.getBlock() instanceof WoolCarpetBlock) return CARPET;
        return -1;
    }

    public int carpetColor() {
        return getItem(CARPET).getItem() instanceof BlockItem item && item.getBlock() instanceof WoolCarpetBlock carpet
                ? carpet.getColor().getId() : -1;
    }

    public boolean hasChest() {
        return getItem(CHEST).is(Items.CHEST);
    }

    public boolean packsEmpty() {
        for (int i = PACK_START; i < getContainerSize(); i++) {
            if (!getItem(i).isEmpty()) return false;
        }
        return true;
    }

    public void equip(Player player, int slot, ItemStack stack) {
        ItemStack previous = getItem(slot);
        if (ItemStack.isSameItemSameTags(previous, stack)) return;
        setItem(slot, stack.copyWithCount(1));
        if (!player.getAbilities().instabuild) stack.shrink(1);
        if (!previous.isEmpty()) player.getInventory().placeItemBackInInventory(previous);
        player.level().playSound(null, player.blockPosition(), switch (slot) {
            case SADDLE -> SoundEvents.HORSE_SADDLE;
            case CHEST -> SoundEvents.DONKEY_CHEST;
            case CARPET -> SoundEvents.LLAMA_SWAG;
            default -> getItem(ORNAMENT).is(Items.GOLD_NUGGET) ? SoundEvents.ARMOR_EQUIP_GOLD : SoundEvents.ARMOR_EQUIP_IRON;
        }, player.getSoundSource(), 0.8F, 1.0F);
    }

    @Override
    public ListTag createTag() {
        ListTag items = new ListTag();
        for (int i = 0; i < getContainerSize(); i++) {
            ItemStack stack = getItem(i);
            if (stack.isEmpty()) continue;
            CompoundTag item = stack.save(new CompoundTag());
            item.putByte("Slot", (byte) i);
            items.add(item);
        }
        return items;
    }

    @Override
    public void fromTag(ListTag items) {
        clearContent();
        for (int i = 0; i < items.size(); i++) {
            CompoundTag item = items.getCompound(i);
            int slot = item.getByte("Slot");
            if (slot < 0 || slot >= getContainerSize()) continue;
            ItemStack stack = ItemStack.of(item);
            if (slot >= PACK_START || gearSlot(stack) == slot) setItem(slot, stack);
        }
    }
}
