package cc.cassian.raspberry.events;

import cc.cassian.raspberry.RaspberryMod;
import cc.cassian.raspberry.config.ModConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BeehiveBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;

import java.util.function.Consumer;

public class BeehiveShearEvent {
	public static final ResourceLocation HARVEST_BEEHIVE = RaspberryMod.locate("harvest/beehive");

	public static void shear(Level level, BlockPos pos, ItemStack itemstack) {
		shear(level, pos, itemstack, newStack -> Block.popResource(level, pos, newStack));
	}

	public static void shear(Level level, BlockPos pos, ItemStack itemstack, Consumer<ItemStack> consumer) {
		if (ModConfig.get().beehiveLootTable) {
			if (level instanceof ServerLevel serverLevel) {
				BlockEntity blockEntity = level.getBlockEntity(pos);
				var builder = new LootContext.Builder(serverLevel)
						.withParameter(LootContextParams.BLOCK_STATE, level.getBlockState(pos))
						.withParameter(LootContextParams.ORIGIN, Vec3.atBottomCenterOf(pos))
						.withParameter(LootContextParams.TOOL, itemstack)
						.withRandom(level.random);
				if (blockEntity != null) {
					builder = builder.withParameter(LootContextParams.BLOCK_ENTITY, blockEntity);
				}
				LootTable lootTable = level.getServer().getLootTables().get(HARVEST_BEEHIVE);
				var list = lootTable.getRandomItems(builder.create(LootContextParamSets.BLOCK));
				list.forEach(consumer);
			}
		} else {
			BeehiveBlock.dropHoneycomb(level, pos);
		}
	}
}
