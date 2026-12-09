package cc.cassian.raspberry.client.screen;

import cc.cassian.raspberry.ModCompat;
import cc.cassian.raspberry.RaspberryMod;
import cc.cassian.raspberry.compat.create.vault.VaultMenu;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.Arrays;

public class VaultScreen extends AbstractContainerScreen<VaultMenu> {
    private static final ResourceLocation TEXTURE = RaspberryMod.locate("textures/gui/container/item_vault.png");
    private static final ResourceLocation CREATIVE_TABS = new ResourceLocation("textures/gui/container/creative_inventory/tabs.png");
    private static final int TRACK_X = 174;
    private static final int TRACK_Y = 18;
    private static final int TRACK_HEIGHT = 108;
    private static final int SCROLLER_HEIGHT = 15;
    // Same spot as the search field in Tom's Simple Storage terminals
    private static final int SEARCH_X = 82;
    private static final int SEARCH_Y = 6;
    private static final int SEARCH_WIDTH = 89;
    private static final int TITLE_WIDTH = SEARCH_X - 12;
    private static final int PLACEHOLDER_COLOR = 0xE0E0E0;

    static final int QUARK_BUTTON_X = 176;
    static final int QUARK_BUTTON_Y = 5;

    private static final int COUNT_RIGHT = ModCompat.hasQuark() ? 128 : 178;

    private EditBox searchBox;
    private boolean scrolling;
    private float scrollOffset;
    private Item[] filteredItems = new Item[0];

    public VaultScreen(VaultMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 194;
        this.imageHeight = 222;
        this.inventoryLabelX = 17;
        this.inventoryLabelY = this.imageHeight - 94;
    }

    @Override
    protected void init() {
        super.init();
        String query = this.searchBox == null ? "" : this.searchBox.getValue();
        this.searchBox = new EditBox(this.font, this.leftPos + SEARCH_X, this.topPos + SEARCH_Y, SEARCH_WIDTH, this.font.lineHeight,
                Component.translatable("container.raspberry.item_vault.search"));
        this.searchBox.setMaxLength(100);
        this.searchBox.setBordered(false);
        this.searchBox.setTextColor(0xFFFFFF);
        this.searchBox.setValue(query);
        this.searchBox.setResponder(text -> onSearchChanged());
        addRenderableWidget(this.searchBox);
        int row = this.menu.scrollRow;
        refilter();
        this.scrollOffset = this.menu.scrollForRow(row);
        this.menu.scrollTo(this.scrollOffset);
    }

    @Override
    public void resize(Minecraft minecraft, int width, int height) {
        boolean focused = this.searchBox.isFocused();
        super.resize(minecraft, width, height);
        this.searchBox.setFocus(focused);
    }

    private void onSearchChanged() {
        refilter();
        this.scrollOffset = 0.0F;
        this.menu.scrollTo(0.0F);
    }

    private void refilter() {
        VaultSearch search = new VaultSearch(this.searchBox.getValue());
        int slots = this.menu.vaultSlots();
        if (search.isEmpty()) {
            this.filteredItems = new Item[0];
            if (this.menu.isFiltered()) {
                int[] all = new int[slots];
                for (int i = 0; i < slots; i++) all[i] = i;
                this.menu.setView(all);
            }
            return;
        }
        this.filteredItems = new Item[slots];
        int[] view = new int[slots];
        int matches = 0;
        for (int i = 0; i < slots; i++) {
            ItemStack stack = this.menu.slots.get(i).getItem();
            this.filteredItems[i] = stack.getItem();
            if (!stack.isEmpty() && search.test(stack)) view[matches++] = i;
        }
        this.menu.setView(Arrays.copyOf(view, matches));
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        this.searchBox.tick();
        if (this.filteredItems.length > 0 && contentsChanged()) {
            refilter();
            this.scrollOffset = this.menu.scrollForRow(this.menu.scrollRow);
            this.menu.scrollTo(this.scrollOffset);
        }
    }

    private boolean contentsChanged() {
        for (int i = 0; i < this.filteredItems.length; i++) {
            if (this.menu.slots.get(i).getItem().getItem() != this.filteredItems[i]) return true;
        }
        return false;
    }

    @Override
    public void render(PoseStack poseStack, int mouseX, int mouseY, float partialTick) {
        renderBackground(poseStack);
        super.render(poseStack, mouseX, mouseY, partialTick);
        renderTooltip(poseStack, mouseX, mouseY);
    }

    @Override
    protected void renderLabels(PoseStack poseStack, int mouseX, int mouseY) {
        this.font.draw(poseStack, this.font.plainSubstrByWidth(this.title.getString(), TITLE_WIDTH), this.titleLabelX, this.titleLabelY, 0x404040);
        this.font.draw(poseStack, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY, 0x404040);
        Component count = Component.translatable("container.raspberry.item_vault.slots", this.menu.usedSlots(), this.menu.vaultSlots());
        this.font.draw(poseStack, count, COUNT_RIGHT - this.font.width(count), this.inventoryLabelY, 0x404040);
        if (this.searchBox.getValue().isEmpty() && !this.searchBox.isFocused()) {
            this.font.drawShadow(poseStack, this.searchBox.getMessage(), SEARCH_X, SEARCH_Y, PLACEHOLDER_COLOR);
        }
    }

    @Override
    protected void renderBg(PoseStack poseStack, float partialTick, int mouseX, int mouseY) {
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.setShaderTexture(0, TEXTURE);
        blit(poseStack, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight);
        for (int i = 0; i < this.menu.vaultSlots(); i++) {
            Slot slot = this.menu.slots.get(i);
            if (slot.isActive()) {
                blit(poseStack, this.leftPos + slot.x - 1, this.topPos + slot.y - 1, 200, 0, 18, 18);
            }
        }
        RenderSystem.setShaderTexture(0, CREATIVE_TABS);
        int scrollerY = this.topPos + TRACK_Y + (int) ((TRACK_HEIGHT - SCROLLER_HEIGHT) * this.scrollOffset);
        blit(poseStack, this.leftPos + TRACK_X, scrollerY, this.menu.canScroll() ? 232 : 244, 0, 12, SCROLLER_HEIGHT);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (this.searchBox.isFocused() && keyCode != InputConstants.KEY_ESCAPE) {
            this.searchBox.keyPressed(keyCode, scanCode, modifiers);
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean charTyped(char codePoint, int modifiers) {
        if (this.searchBox.isFocused()) {
            return this.searchBox.charTyped(codePoint, modifiers);
        }
        return super.charTyped(codePoint, modifiers);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        if (!this.menu.canScroll()) {
            return super.mouseScrolled(mouseX, mouseY, delta);
        }
        this.scrollOffset = this.menu.scrollBy(this.scrollOffset, delta);
        this.menu.scrollTo(this.scrollOffset);
        return true;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && insideScrollbar(mouseX, mouseY)) {
            this.scrolling = this.menu.canScroll();
            if (this.scrolling) dragTo(mouseY);
            return true;
        }
        if (this.searchBox.isMouseOver(mouseX, mouseY)) {
            // Right-click to clear the search
            if (button == InputConstants.MOUSE_BUTTON_RIGHT) this.searchBox.setValue("");
            this.searchBox.setFocus(true);
            setFocused(this.searchBox);
            return true;
        }
        this.searchBox.setFocus(false);
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (this.scrolling) {
            dragTo(mouseY);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0) this.scrolling = false;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    private void dragTo(double mouseY) {
        int top = this.topPos + TRACK_Y;
        this.scrollOffset = Mth.clamp(((float) mouseY - top - SCROLLER_HEIGHT / 2.0F) / (TRACK_HEIGHT - SCROLLER_HEIGHT), 0.0F, 1.0F);
        this.menu.scrollTo(this.scrollOffset);
    }

    private boolean insideScrollbar(double mouseX, double mouseY) {
        int x = this.leftPos + TRACK_X;
        int y = this.topPos + TRACK_Y;
        return mouseX >= x && mouseX < x + 14 && mouseY >= y && mouseY < y + TRACK_HEIGHT;
    }
}
