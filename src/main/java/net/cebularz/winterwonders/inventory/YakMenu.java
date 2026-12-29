package net.cebularz.winterwonders.inventory;

import net.cebularz.winterwonders.WinterWonders;
import net.cebularz.winterwonders.entity.custom.YakEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class YakMenu extends AbstractContainerMenu {
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(ForgeRegistries.MENU_TYPES, WinterWonders.MOD_ID);
    public static final RegistryObject<MenuType<YakMenu>> TYPE = MENUS.register("yak", () ->
            IForgeMenuType.create((id, inv, data) -> new YakMenu(id, inv,
                    inv.player.level().getEntity(data.readInt()) instanceof YakEntity yak ? yak : null)));

    private final YakEntity yak;
    private final YakInventory gear;

    public YakMenu(int id, Inventory player, YakEntity yak) {
        super(TYPE.get(), id);
        this.yak = yak;
        gear = yak == null ? new YakInventory() : yak.getInventory();

        for (int i = 0; i < YakInventory.PACK_START; i++) {
            addSlot(new Slot(gear, i, 8, 38 + i * 18) {
                @Override
                public int getMaxStackSize() {
                    return 1;
                }

                @Override
                public boolean mayPlace(ItemStack stack) {
                    return YakInventory.gearSlot(stack) == getSlotIndex();
                }

                @Override
                public boolean mayPickup(Player player) {
                    return switch (getSlotIndex()) {
                        case YakInventory.CHEST -> gear.packsEmpty();
                        case YakInventory.SADDLE -> yak != null && !yak.isVehicle();
                        default -> true;
                    };
                }
            });
        }

        for (int i = 0; i < 2 * YakInventory.PACK_SIZE; i++) {
            int y = 18 + i / 5 * 18 + (i >= YakInventory.PACK_SIZE ? 4 : 0);
            addSlot(new Slot(gear, YakInventory.PACK_START + i, 80 + i % 5 * 18, y) {
                @Override
                public boolean isActive() {
                    return gear.hasChest();
                }

                @Override
                public boolean mayPlace(ItemStack stack) {
                    return isActive();
                }

                @Override
                public boolean mayPickup(Player player) {
                    return isActive();
                }
            });
        }

        for (int i = 0; i < 27; i++) addSlot(new Slot(player, i + 9, 8 + i % 9 * 18, 142 + i / 9 * 18));
        for (int i = 0; i < 9; i++) addSlot(new Slot(player, i, 8 + i * 18, 200));
    }

    public YakEntity yak() {
        return yak;
    }

    @Override
    public boolean stillValid(Player player) {
        return yak != null && yak.isAlive() && yak.isOwnedBy(player) && yak.distanceTo(player) < 8;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot source = slots.get(index);
        if (!source.hasItem() || !source.mayPickup(player)) return ItemStack.EMPTY;
        ItemStack stack = source.getItem();
        ItemStack original = stack.copy();
        int start = gear.getContainerSize();
        if (index < start) {
            if (!moveItemStackTo(stack, start, slots.size(), true)) return ItemStack.EMPTY;
        } else {
            int target = YakInventory.gearSlot(stack);
            if (target >= 0 && !slots.get(target).hasItem()) {
                if (!moveItemStackTo(stack, target, target + 1, false)) return ItemStack.EMPTY;
            } else if (!gear.hasChest() || !moveItemStackTo(stack, YakInventory.PACK_START, start, false)) {
                return ItemStack.EMPTY;
            }
        }
        if (stack.isEmpty()) source.setByPlayer(ItemStack.EMPTY);
        else source.setChanged();
        source.onTake(player, stack);
        return original;
    }
}
