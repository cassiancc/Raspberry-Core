package cc.cassian.raspberry.client.screen;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Predicate;

public final class VaultSearch implements Predicate<ItemStack> {
    private final List<Predicate<ItemStack>> terms = new ArrayList<>();

    public VaultSearch(String query) {
        for (String term : query.toLowerCase(Locale.ROOT).trim().split("\\s+")) {
            if (term.isEmpty()) continue;
            char prefix = term.charAt(0);
            String text = term.substring(1);
            switch (prefix) {
                case '@' -> terms.add(stack -> matchesMod(stack, text));
                case '#' -> terms.add(stack -> matchesTag(stack, text));
                case '$' -> terms.add(stack -> matchesTooltip(stack, text));
                default -> terms.add(stack -> contains(stack.getHoverName().getString(), term));
            }
        }
    }

    private static boolean contains(String haystack, String needle) {
        return haystack.toLowerCase(Locale.ROOT).contains(needle);
    }

    private static boolean matchesMod(ItemStack stack, String text) {
        ResourceLocation id = ForgeRegistries.ITEMS.getKey(stack.getItem());
        if (id == null) return false;
        String namespace = id.getNamespace();
        if (contains(namespace, text)) return true;
        return ModList.get().getModContainerById(namespace)
                .map(container -> contains(container.getModInfo().getDisplayName(), text))
                .orElse(false);
    }

    private static boolean matchesTag(ItemStack stack, String text) {
        return stack.getTags().anyMatch(tag -> contains(tag.location().toString(), text));
    }

    private static boolean matchesTooltip(ItemStack stack, String text) {
        for (Component line : stack.getTooltipLines(Minecraft.getInstance().player, TooltipFlag.Default.NORMAL)) {
            if (contains(line.getString(), text)) return true;
        }
        return false;
    }

    public boolean isEmpty() {
        return terms.isEmpty();
    }

    @Override
    public boolean test(ItemStack stack) {
        for (Predicate<ItemStack> term : terms) {
            if (!term.test(stack)) return false;
        }
        return true;
    }
}
