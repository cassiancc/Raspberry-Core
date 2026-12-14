package cc.cassian.raspberry.mixin.minecraft;

import cc.cassian.raspberry.registry.RaspberryBlocks;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ScaffoldingBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;

@Mixin(ScaffoldingBlock.class)
public abstract class ScaffoldingBlockMixin {
    @WrapOperation(
            method = "getDistance",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/world/level/block/Block;)Z")
            )
    private static boolean bypassExpensiveCalculationIfNecessary(BlockState instance, Block block, Operation<Boolean> original) {
        return original.call(instance, block) || instance.is(RaspberryBlocks.WOODEN_SCAFFOLDING.getBlock());
    }
}
