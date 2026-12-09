package cc.cassian.raspberry.client.screen;

import cc.cassian.raspberry.compat.create.vault.VaultMenu;
import cc.cassian.raspberry.mixin.quark.MiniInventoryButtonAccessor;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.EventPriority;
import vazkii.quark.content.management.client.screen.widgets.MiniInventoryButton;

public class QuarkVaultButtons {
    private static final int FILTER_BUTTON_TYPE = 3;
    private static final int BUTTON_SPACING = 12;

    public static void register() {
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, QuarkVaultButtons::onScreenInit);
    }

    private static void onScreenInit(ScreenEvent.Init.Post event) {
        if (!(event.getScreen() instanceof VaultScreen screen)) return;
        // anything above the player inventory (slightly questionable, suggestions welcome)
        int playerInventoryTop = screen.getGuiTop() + VaultMenu.PLAYER_INVENTORY_Y - 13;
        int x = VaultScreen.QUARK_BUTTON_X;
        for (GuiEventListener listener : event.getListenersList()) {
            if (!(listener instanceof MiniInventoryButton button) || button.y >= playerInventoryTop) continue;
            MiniInventoryButtonAccessor accessor = (MiniInventoryButtonAccessor) button;
            if (accessor.raspberry$getType() == FILTER_BUTTON_TYPE) {
                button.visible = false;
                button.active = false;
            } else {
                accessor.raspberry$setStartX(x);
                button.x = screen.getGuiLeft() + x;
                button.y = screen.getGuiTop() + VaultScreen.QUARK_BUTTON_Y;
                x += BUTTON_SPACING;
            }
        }
    }
}
