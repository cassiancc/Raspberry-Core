package cc.cassian.raspberry.mixin.quark;

import cc.cassian.raspberry.client.screen.VaultScreen;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import vazkii.quark.base.handler.GeneralConfig;

@Mixin(value = GeneralConfig.class, remap = false)
public class GeneralConfigMixin {
    @ModifyReturnValue(method = "isScreenAllowed", at = @At("RETURN"))
    private static boolean raspberry$allowVaultScreen(boolean original, Object screen) {
        return original || screen instanceof VaultScreen;
    }
}
