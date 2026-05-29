package net.nova.tabbychat.utils;

import com.mojang.datafixers.util.Pair;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.contents.PlainTextContents;

public class ComponentUtils {
    public static String componentToString(Component component) {
        StringBuilder builder = new StringBuilder();
        handleComponent(component, builder);
        return builder.toString();
    }

    private static void handleComponent(Component component, StringBuilder builder) {
        if (component.getContents() instanceof PlainTextContents contents) builder.append(contents.text());
        component.getSiblings().forEach(c -> handleComponent(c, builder));
    }

    public static Component trim(Component component, int amount) {
        return handleComponentTrim(component.copy(), amount).getSecond();
    }

    private static Pair<Integer, Component> handleComponentTrim(MutableComponent component, int amount) {
        if (amount == 0) {
            return Pair.of(0, component);
        }

        MutableComponent newComponent;
        if (component.getContents() instanceof PlainTextContents contents) {
            if (contents.text().length() > amount) {
                newComponent = Component.literal(contents.text().substring(amount));
                newComponent.setStyle(component.getStyle());
                amount = 0;
            } else {
                newComponent = Component.empty().setStyle(component.getStyle());
                amount -= contents.text().length();
            }
        } else {
            newComponent = component.copy();
            newComponent.getSiblings().clear();
        }

        for (Component c : component.getSiblings()) {
            Pair<Integer, Component> pair = handleComponentTrim(c.copy(), amount);
            amount = pair.getFirst();
            newComponent.append(pair.getSecond());
        }

        return Pair.of(amount, newComponent);
    }
}
