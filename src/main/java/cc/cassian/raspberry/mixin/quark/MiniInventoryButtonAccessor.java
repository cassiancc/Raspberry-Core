package cc.cassian.raspberry.mixin.quark;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;
import vazkii.quark.content.management.client.screen.widgets.MiniInventoryButton;

@Mixin(value = MiniInventoryButton.class, remap = false)
public interface MiniInventoryButtonAccessor {
    @Accessor("type")
    int raspberry$getType();

    @Mutable
    @Accessor("startX")
    void raspberry$setStartX(int startX);
}
