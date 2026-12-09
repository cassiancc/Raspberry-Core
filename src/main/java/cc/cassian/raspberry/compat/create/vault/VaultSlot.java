package cc.cassian.raspberry.compat.create.vault;

import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.IItemHandlerModifiable;
import net.minecraftforge.items.SlotItemHandler;

public class VaultSlot extends SlotItemHandler {
    private final VaultMenu menu;
    int viewIndex;

    public VaultSlot(IItemHandler handler, VaultMenu menu, int index, int x, int y) {
        super(handler, index, x, y);
        this.menu = menu;
        this.viewIndex = index;
    }

    @Override
    public void setChanged() {
        if (getItemHandler() instanceof IItemHandlerModifiable modifiable) {
            modifiable.setStackInSlot(getSlotIndex(), getItem());
        }
    }

    @Override
    public boolean isActive() {
        if (this.viewIndex < 0) return false;
        int visibleRow = this.viewIndex / VaultMenu.COLUMNS - this.menu.scrollRow;
        return visibleRow >= 0 && visibleRow < VaultMenu.VISIBLE_ROWS;
    }
}
