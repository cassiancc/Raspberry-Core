package cc.cassian.raspberry.mixin.minecraft.bees;

import cc.cassian.raspberry.events.BeehiveShearEvent;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.dispenser.ShearsDispenseItemBehavior;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ShearsDispenseItemBehavior.class)
public class ShearsDispenseItemBehaviourMixin {

	@WrapOperation(
			method = "tryShearBeehive",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/BeehiveBlock;dropHoneycomb(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)V")
	)
	private static void dispenserDropHoneycomb(Level level, BlockPos pos, Operation<Void> original) {
		BeehiveShearEvent.shear(level, pos, Items.SHEARS.getDefaultInstance());
	}
}
