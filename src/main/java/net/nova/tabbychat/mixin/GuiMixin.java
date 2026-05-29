package net.nova.tabbychat.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.gui.components.ComponentRenderUtils;
import net.minecraft.client.multiplayer.chat.GuiMessage;
import net.minecraft.client.multiplayer.chat.GuiMessageTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.nova.tabbychat.TabbyChat;
import net.nova.tabbychat.event.ClientTabRegister;
import net.nova.tabbychat.ext.ChatComponentExt;
import net.nova.tabbychat.ext.ChatsExt;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.awt.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

@Mixin(Gui.class)
public abstract class GuiMixin implements ChatsExt {
    @Unique
    private Identifier tabbychat$currentTab = Identifier.withDefaultNamespace("chat");

    @Shadow
    public abstract ChatComponent getChat();

    @Shadow
    @Final
    private Minecraft minecraft;
    @Shadow
    @Final
    private ChatComponent chat;
    @Unique
    private final Identifier VANILLA_CHAT = Identifier.withDefaultNamespace("chat");

    @Unique
    private final Map<Identifier, ChatComponent> tabbychat$otherChats = new HashMap<>();

    @Unique
    private final Map<Identifier, ChatComponent> tabbychat$groupChats = new HashMap<>();

    @Inject(
            method = "<init>",
            at = @At("TAIL")
    )
    private void injectInit(Minecraft minecraft, CallbackInfo ci) {
        ChatComponentExt ext = ((ChatComponentExt) this.getChat());
        ext.tabbyChat$setId(VANILLA_CHAT);
        ext.tabbyChat$setGroupId(VANILLA_CHAT);
        ext.tabbyChat$setName(Component.literal("Vanilla"));
        ext.tabbyChat$setColor(Color.WHITE.getRGB());

        ClientTabRegister.EVENT.invoker().handle(new ClientTabRegister.RegisterCallback() {
            @Override
            public ChatComponent register(Identifier id, Component name, int color) {
                ChatComponent chat = tabbychat$createChat(id);
                ((ChatComponentExt) chat).tabbyChat$setName(name);
                ((ChatComponentExt) chat).tabbyChat$setColor(color);
                return chat;
            }

            @Override
            public ChatComponent register(Identifier id, Component name, int color, Identifier groupId) {
                ChatComponent chat = tabbychat$createChat(id);
                ((ChatComponentExt) chat).tabbyChat$setName(name);
                ((ChatComponentExt) chat).tabbyChat$setColor(color);
                ((ChatComponentExt) chat).tabbyChat$setGroupId(groupId);
                return chat;
            }
        });
    }

    @Inject(
            method = "onDisconnected()V",
            at = @At("HEAD")
    )
    private void injectDisconnect(CallbackInfo ci) {
        TabbyChat.unregisterServerChats();
    }

    @Redirect(
            method = "extractChat(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/DeltaTracker;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/ChatComponent;extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/gui/Font;IIILnet/minecraft/client/gui/components/ChatComponent$DisplayMode;Z)V")
    )
    private void redirectExtractRenderState(ChatComponent instance, GuiGraphicsExtractor graphics, Font font, int ticks, int mouseX, int mouseY, ChatComponent.DisplayMode displayMode, boolean changeCursorOnInsertions) {
        ChatComponent currentComponent = tabbychat$getSelectedChat();
        ChatComponentExt ext = (ChatComponentExt) currentComponent;
        if (ext.tabbyChat$getGroupId() == null) {
            currentComponent.extractRenderState(graphics, font, ticks, mouseX, mouseY, displayMode, changeCursorOnInsertions);
        } else {
            int tabsWithGroup = 0;
            for (ChatComponent c : this.tabbychat$otherChats.values()) {
                ChatComponentExt cExt = (ChatComponentExt) c;
                if (ext.tabbyChat$getGroupId().equals(cExt.tabbyChat$getGroupId())) tabsWithGroup++;
            }
            if (tabsWithGroup > 1) {
                tabbychat$getGroupChat(ext.tabbyChat$getGroupId()).extractRenderState(graphics, font, ticks, mouseX, mouseY, displayMode, changeCursorOnInsertions);
            } else {
                currentComponent.extractRenderState(graphics, font, ticks, mouseX, mouseY, displayMode, changeCursorOnInsertions);
            }
        }
    }

    @Override
    public ChatComponent tabbychat$getChat(Identifier id) {
        if (id.equals(VANILLA_CHAT)) return this.chat;
        return tabbychat$otherChats.get(id);
    }

    @Override
    public Map<Identifier, ChatComponent> tabbychat$getChats() {
        return tabbychat$otherChats;
    }

    @Override
    public ChatComponent tabbychat$createChat(Identifier id) {
        if (id.equals(VANILLA_CHAT)) throw new IllegalArgumentException("Cannot overwrite the vanilla chat.");
        else if (tabbychat$otherChats.containsKey(id)) throw new IllegalArgumentException("Cannot overwrite existing chat tab.");
        ChatComponent chat = new ChatComponent(this.minecraft);
        chat.getRecentChat().clear();
        ((ChatComponentExt) chat).tabbyChat$setId(id);
        tabbychat$otherChats.put(id, chat);
        return chat;
    }

    @Override
    public void tabbychat$destroyChat(Identifier id) {
        if (id.equals(VANILLA_CHAT)) throw new IllegalArgumentException("Cannot destroy the vanilla chat.");
        else if (!tabbychat$otherChats.containsKey(id)) throw new IllegalArgumentException("Cannot destroy tab which does not exist.");
        tabbychat$otherChats.remove(id);
    }

    @Override
    public ChatComponent tabbychat$getSelectedChat() {
        return tabbychat$getChat(tabbychat$getSelectedTab());
    }

    @Override
    public Identifier tabbychat$getSelectedTab() {
        return tabbychat$currentTab;
    }

    @Override
    public void tabbychat$setSelectedTab(Identifier id) {
        this.tabbychat$currentTab = id;
    }

    @Override
    public ChatComponent tabbychat$getGroupChat(Identifier id) {
        if (!this.tabbychat$groupChats.containsKey(id)) {
            ChatComponent chat = new ChatComponent(Minecraft.getInstance());
            this.tabbychat$groupChats.put(id, chat);
            return chat;
        }
        return this.tabbychat$groupChats.get(id);
    }

    @Override
    public boolean tabbychat$isOnDisplay(ChatComponent chat) {
        ChatComponentExt ext = (ChatComponentExt) chat;
        Identifier id = ext.tabbyChat$getId();

        ChatComponentExt selectedExt = (ChatComponentExt) this.tabbychat$getSelectedChat();
        if (this.tabbychat$currentTab.equals(id)) return true;
        else if (!chat.isChatFocused()) {
            if (ext.tabbyChat$getGroupId() == null || selectedExt.tabbyChat$getGroupId() == null) return false;
            else return ext.tabbyChat$getGroupId().equals(selectedExt.tabbyChat$getGroupId());
        } else return false;
    }
}
