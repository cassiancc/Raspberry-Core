package cc.cassian.raspberry.mixin.quark;

import cc.cassian.raspberry.compat.create.vault.VaultMenu;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import vazkii.quark.base.handler.InventoryTransferHandler;

@Mixin(value = InventoryTransferHandler.class, remap = false)
public class InventoryTransferHandlerMixin {
    // quark wants 27+ slots, but a single vault only has 20
    @ModifyReturnValue(method = "accepts", at = @At("RETURN"))
    private static boolean raspberry$acceptVault(boolean original, AbstractContainerMenu menu, Player player) {
        return original || menu instanceof VaultMenu;
    }
}
