package cc.cassian.raspberry.mixin.minecraft.bees;

import cc.cassian.raspberry.config.ModConfig;
import cc.cassian.raspberry.events.BeehiveShearEvent;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.function.Predicate;

@Mixin(targets = "net.minecraft.core.dispenser.DispenseItemBehavior$24")
public class DispenseItemBehaviorMixin {

	@WrapOperation(
			method = "execute",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/tags/TagKey;Ljava/util/function/Predicate;)Z")
	)
	private static boolean dispenserDropHoneycomb(BlockState instance, TagKey tagKey, Predicate predicate, Operation<Boolean> original) {
		if (ModConfig.get().beehivesAreNotBottled) {
			return false;
		}
		return original.call(instance, tagKey, predicate);
	}
}
