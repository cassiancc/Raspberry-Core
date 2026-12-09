package cc.cassian.raspberry.mixin.quark;

import cc.cassian.raspberry.client.screen.VaultScreen;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import vazkii.quark.content.client.module.ChestSearchingModule;

@Mixin(value = ChestSearchingModule.class, remap = false)
public class ChestSearchingModuleMixin {
    @WrapOperation(method = "initGui", at = @At(value = "INVOKE", target = "Lvazkii/quark/base/handler/GeneralConfig;isScreenAllowed(Ljava/lang/Object;)Z"))
    private boolean raspberry$skipVaultScreen(Object screen, Operation<Boolean> original) {
        return !(screen instanceof VaultScreen) && original.call(screen);
    }
}
