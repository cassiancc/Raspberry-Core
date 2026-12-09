package cc.cassian.raspberry.mixin.minecraft.bees;

import cc.cassian.raspberry.config.ModConfig;
import cc.cassian.raspberry.events.BeehiveShearEvent;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BeehiveBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BeehiveBlock.class)
public class BeehiveBlockMixin {
	@WrapOperation(
			method = "use",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/BeehiveBlock;dropHoneycomb(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)V")
	)
	private void dropHoneycomb(Level level, BlockPos pos, Operation<Void> original, @Local ItemStack itemstack) {
		BeehiveShearEvent.shear(level, pos, itemstack);
	}

	@WrapOperation(
			method = "use",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;is(Lnet/minecraft/world/item/Item;)Z")
	)
	private boolean bottle(ItemStack instance, Item item, Operation<Boolean> original) {
		if (ModConfig.get().beehivesAreNotBottled) {
			return false;
		}
		return original.call(instance, item);
	}
}
