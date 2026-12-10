package cc.cassian.raspberry.mixin.create;

import cc.cassian.raspberry.config.ModConfig;
import com.simibubi.create.foundation.ponder.PonderLocalization;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = PonderLocalization.class, remap = false)
public class PonderLocalizationMixin {
    @Unique
    private static final ResourceLocation ITEM_VAULT_STORAGE = new ResourceLocation("create", "item_vault_storage");

    @Inject(method = "getSpecific", at = @At("HEAD"), cancellable = true)
    private static void raspberry$vaultInterfaceText(ResourceLocation sceneId, String key, CallbackInfoReturnable<String> cir) {
        if (ModConfig.get().create_vaultInterface && "text_2".equals(key) && ITEM_VAULT_STORAGE.equals(sceneId)) {
            cir.setReturnValue(I18n.get("raspberry.ponder.item_vault_storage.text_2"));
        }
    }
}
