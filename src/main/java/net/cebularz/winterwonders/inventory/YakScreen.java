package net.cebularz.winterwonders.inventory;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public class YakScreen extends AbstractContainerScreen<YakMenu> {
    private static final ResourceLocation HORSE = new ResourceLocation("textures/gui/container/horse.png");

    public YakScreen(YakMenu menu, Inventory player, Component title) {
        super(menu, player, title);
        imageHeight = 224;
        inventoryLabelY = 130;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int x = leftPos;
        int y = topPos;
        graphics.blit(HORSE, x, y, 0, 0, imageWidth, 17);
        graphics.blit(HORSE, x, y + 17, imageWidth, 112, 0, 14, imageWidth, 1, 256, 256);
        graphics.blit(HORSE, x, y + 129, 0, 71, imageWidth, 95);
        graphics.blit(HORSE, x + 25, y + 37, 54, 72, 25, 17, 54, 54, 256, 256);
        graphics.blit(HORSE, x + 7, y + 37, 18, 220, 18, 18);
        graphics.blit(HORSE, x + 7, y + 55, 36, 220, 18, 18);
        graphics.blit(HORSE, x + 7, y + 73, 0, 166, 18, 36);
        if (menu.getSlot(YakInventory.CHEST).hasItem()) {
            graphics.blit(HORSE, x + 79, y + 17, 0, 166, 90, 54);
            graphics.blit(HORSE, x + 79, y + 75, 0, 166, 90, 54);
        }
        if (menu.yak() != null) {
            InventoryScreen.renderEntityInInventoryFollowsMouse(graphics, x + 51, y + 94, 20,
                    x + 51 - mouseX, (y + 59 - mouseY) * 0.4F, menu.yak());
        }
    }
}
