package net.nova.tabbychat.gui;

import com.mojang.blaze3d.platform.cursor.CursorTypes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.nova.tabbychat.ext.ChatScreenExt;
import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public class TabButtonHolder extends AbstractWidget {
    private double scrollAmount = 0;
    private boolean scrolling;

    private final List<TabButton> buttons;
    private final int combinedWidth;
    private final int averageWidth;

    public TabButtonHolder(int width, List<TabButton> buttons) {
        super(
                0, 5, width,
                buttons.stream().mapToInt(AbstractWidget::getHeight).max().getAsInt() + 8,
                Component.empty()
        );
        this.buttons = buttons;
        this.combinedWidth = buttons.stream().mapToInt(AbstractWidget::getWidth).sum() + (buttons.size() - 1) * 4;
        this.averageWidth = buttons.stream().mapToInt(AbstractWidget::getWidth).sum() / buttons.size();
        setScrollAmount(0);
    }

    @Override
    protected void extractWidgetRenderState(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        extractScrollbar(graphics, mouseX, mouseY);

        for (TabButton button : buttons) {
            button.extractRenderState(graphics, mouseX, mouseY, a);
        }
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {

    }

    @Override
    public boolean mouseClicked(@NonNull MouseButtonEvent event, boolean doubleClick) {
        for (TabButton button : this.buttons) {
            if (button.isMouseOver(event.x(), event.y())) {
                button.mouseClicked(event, doubleClick);
                return true;
            }
        }

        return updateScrolling(event);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
        if (!this.isMouseOver(x, y)) return false;

        if (!this.visible) {
            return false;
        } else {
            this.setScrollAmount(this.scrollAmount() - scrollY * this.scrollRate());
            return true;
        }
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (this.scrolling) {
            double scale = dx / this.width;

            this.setScrollAmount(this.scrollAmount() + (this.maxScrollAmount() * scale));

            return true;
        } else {
            return super.mouseDragged(event, dx, dy);
        }
    }

    public void onRelease(final MouseButtonEvent event) {
        this.scrolling = false;
    }

    public double scrollAmount() {
        return this.scrollAmount;
    }

    public void setScrollAmount(final double scrollAmount) {
        this.scrollAmount = Mth.clamp(scrollAmount, 0.0F, this.maxScrollAmount());

        int xOffset = 0;
        for (TabButton button : buttons) {
            button.setX((int) (this.getX() + xOffset - this.scrollAmount));
            xOffset += button.getWidth() + 4;
        }
    }

    public boolean updateScrolling(final MouseButtonEvent event) {
        this.scrolling = this.scrollable() && this.isValidClickButton(event.buttonInfo()) && this.isOverScrollbar(event.x(), event.y());
        return this.scrolling;
    }

    protected boolean isOverScrollbar(final double x, final double y) {
        return x >= this.scrollBarX() &&
                x <= (this.scrollBarX() + this.scrollbarWidth()) &&
                y >= this.getHeight() &&
                y < this.getHeight() + this.scrollerHeight();
    }

    public void refreshScrollAmount() {
        this.setScrollAmount(this.scrollAmount);
    }

    public int maxScrollAmount() {
        return Math.max(0, this.combinedWidth - this.width);
    }

    protected boolean scrollable() {
        return this.maxScrollAmount() > 0;
    }

    public int scrollbarWidth() {
        return Mth.clamp((int)((float)(this.width * this.width) / (float)this.combinedWidth), 32, this.width - 8);
    }

    protected int scrollerHeight() {
        return 6;
    }

    protected int scrollBarX() {
        return this.maxScrollAmount() == 0 ? this.getX() : Math.max(this.getX(), (int)this.scrollAmount * (this.width - this.scrollbarWidth()) / this.maxScrollAmount() + this.getX());
    }

    protected void extractScrollbar(final GuiGraphicsExtractor graphics, final int mouseX, final int mouseY) {
        float alpha = Minecraft.getInstance().options.textBackgroundOpacity().get().floatValue();
        if (this.scrollable()) {
            graphics.fill(
                    this.getX(),
                    this.getHeight(),
                    this.getX() + this.getWidth(),
                    this.getHeight() + this.scrollerHeight(),
                    ARGB.black(alpha)
            );
            graphics.fill(
                    scrollBarX(),
                    this.getHeight(),
                    scrollBarX() + this.scrollbarWidth(),
                    this.getHeight() + this.scrollerHeight(),
                    ARGB.white(alpha)
            );
            if (this.isOverScrollbar(mouseX, mouseY)) {
                graphics.requestCursor(this.scrolling ? CursorTypes.RESIZE_EW : CursorTypes.POINTING_HAND);
            }
        }

    }

    protected double scrollRate() {
        return averageWidth / 2d;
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
