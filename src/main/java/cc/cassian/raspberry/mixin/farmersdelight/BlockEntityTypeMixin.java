package cc.cassian.raspberry.mixin.farmersdelight;

import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vectorwing.farmersdelight.common.block.BasketBlock;
import vectorwing.farmersdelight.common.block.SkilletBlock;
import vectorwing.farmersdelight.common.block.StoveBlock;

@Mixin(BlockEntityType.class)
public class BlockEntityTypeMixin {
    @Inject(method = "isValid", at = @At(value = "RETURN"), cancellable = true)
    private void forceAllowBlocks(BlockState arg, CallbackInfoReturnable<Boolean> cir) {
        if (arg.getBlock() instanceof StoveBlock || arg.getBlock() instanceof SkilletBlock || arg.getBlock() instanceof BasketBlock)
            cir.setReturnValue(true);
    }
}
