package net.nova.tabbychat.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.nova.tabbychat.ext.ChatComponentExt;
import net.nova.tabbychat.ext.ChatScreenExt;
import net.nova.tabbychat.ext.ChatsExt;
import org.jspecify.annotations.NonNull;

import java.util.function.Consumer;

public class TabButton extends AbstractButton {
    private final Consumer<TabButton> handler;
    public final Identifier id;
    private final int rgb;

    public boolean isSelected = false;
    public TabButtonHolder parent;

    public TabButton(int x, int y, int width, int height, Component message, int rgb, Consumer<TabButton> handler, Identifier id) {
        super(x, y, width, height, message);
        this.rgb = rgb;
        this.handler = handler;
        this.id = id;
    }

    @Override
    public void onPress(@NonNull InputWithModifiers input) {
        this.handler.accept(this);
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        float alpha = Minecraft.getInstance().options.textBackgroundOpacity().get().floatValue();
        graphics.fill(this.getX(), this.getY(), this.getX() + this.getWidth(), this.getY() + this.getHeight(), isSelected ? ARGB.white(alpha) : ARGB.black(alpha));
        graphics.text(Minecraft.getInstance().font, this.message, this.getX() + 6, this.getY() + 6, ARGB.white(255));
        graphics.fill(this.getX(), this.getY() - 3, this.getX() + this.getWidth(), this.getY(), rgb);

        ChatComponentExt ext = (ChatComponentExt) ((ChatsExt) Minecraft.getInstance().gui).tabbychat$getChat(id);

        if (ext.tabbyChat$getUnreadMessages() > 0) {
            graphics.fill(this.getX() + this.getWidth() - 4, this.getY() - 4, this.getX() + this.getWidth() + 4, this.getY() + 4, ARGB.color(255, 0, 0));
        }
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {

    }

    @Override
    public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
        if (parent != null) return parent.mouseScrolled(x, y, scrollX, scrollY);
        return false;
    }

    @Override
    public boolean shouldTakeFocusAfterInteraction() {
        return false;
    }

    @Override
    public void setFocused(boolean focused) {
        super.setFocused(focused);
        if (focused && Minecraft.getInstance().screen instanceof ChatScreenExt ext) {
            ext.tabbychat$resetInputFocus();
        }
    }
}
