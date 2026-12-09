package cc.cassian.raspberry.compat.create.vault;

import cc.cassian.raspberry.config.ModConfig;
import com.simibubi.create.content.logistics.vault.ItemVaultBlock;
import com.simibubi.create.content.logistics.vault.ItemVaultBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.registries.ForgeRegistries;

public class VaultInterface {
    private static final double MAX_DISTANCE_SQR = 64.0;
    private static final ResourceLocation CREATE_WRENCH = new ResourceLocation("create", "wrench");
    private static final TagKey<Item> WRENCHES = ItemTags.create(new ResourceLocation("forge", "wrenches"));
    private static final TagKey<Item> TOOLS_WRENCH = ItemTags.create(new ResourceLocation("forge", "tools/wrench"));

    public static void register() {
        MinecraftForge.EVENT_BUS.addListener(VaultInterface::onRightClickBlock);
    }

    private static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (event.getHand() != InteractionHand.MAIN_HAND) return;
        if (!ModConfig.get().create_vaultInterface) return;
        Player player = event.getEntity();
        Level level = event.getLevel();
        BlockPos pos = event.getPos();
        if (!(level.getBlockState(pos).getBlock() instanceof ItemVaultBlock)) return;
        if (player.isSecondaryUseActive() || blocksOpening(player.getMainHandItem())) return;
        if (!(level.getBlockEntity(pos) instanceof ItemVaultBlockEntity vault)) return;
        ItemVaultBlockEntity controller = vault.getControllerBE();
        if (controller == null) return;
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide()));
        if (player instanceof ServerPlayer serverPlayer) {
            open(serverPlayer, level, pos, controller);
        }
    }

    private static boolean blocksOpening(ItemStack stack) {
        return stack.getItem() instanceof BlockItem || stack.is(WRENCHES) || stack.is(TOOLS_WRENCH)
                || CREATE_WRENCH.equals(ForgeRegistries.ITEMS.getKey(stack.getItem()));
    }

    private static void open(ServerPlayer player, Level level, BlockPos pos, ItemVaultBlockEntity controller) {
        IItemHandler handler = controller.getCapability(ForgeCapabilities.ITEM_HANDLER).orElse(null);
        if (handler == null) return;
        BlockPos controllerPos = controller.getBlockPos();
        int width = controller.getWidth();
        int length = controller.getHeight();
        int slots = handler.getSlots();
        NetworkHooks.openScreen(player, new SimpleMenuProvider(
                (id, inventory, p) -> new VaultMenu(id, inventory, handler, viewer -> stillValid(viewer, level, pos, controllerPos, width, length, handler)),
                level.getBlockState(pos).getBlock().getName()), buf -> buf.writeVarInt(slots));
        level.playSound(null, pos, SoundEvents.IRON_TRAPDOOR_OPEN, SoundSource.BLOCKS, 0.5F, 0.8F + level.random.nextFloat() * 0.1F);
    }

    private static boolean stillValid(Player player, Level level, BlockPos pos, BlockPos controllerPos, int width, int length, IItemHandler handler) {
        if (player.distanceToSqr(Vec3.atCenterOf(pos)) > MAX_DISTANCE_SQR) return false;
        if (!(level.getBlockEntity(pos) instanceof ItemVaultBlockEntity vault) || vault.isRemoved()) return false;
        ItemVaultBlockEntity controller = vault.getControllerBE();
        if (controller == null || controller.isRemoved() || !controller.getBlockPos().equals(controllerPos)) return false;
        if (controller.getWidth() != width || controller.getHeight() != length) return false;
        return controller.getCapability(ForgeCapabilities.ITEM_HANDLER).orElse(null) == handler;
    }
}
