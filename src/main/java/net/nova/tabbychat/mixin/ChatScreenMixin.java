package net.nova.tabbychat.mixin;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.nova.tabbychat.TabbyChat;
import net.nova.tabbychat.event.TabChatMessageComplete;
import net.nova.tabbychat.ext.ChatComponentExt;
import net.nova.tabbychat.ext.ChatScreenExt;
import net.nova.tabbychat.ext.ChatsExt;
import net.nova.tabbychat.gui.TabButton;
import net.nova.tabbychat.gui.TabButtonHolder;
import net.nova.tabbychat.packets.ServerboundTabbedChatPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Mixin(ChatScreen.class)
public abstract class ChatScreenMixin extends Screen implements ChatScreenExt {
    @Shadow
    protected EditBox input;
    @Unique
    private final Map<Identifier, TabButton> buttons = new LinkedHashMap<>();

    protected ChatScreenMixin(Component title) {
        super(title);
    }

    @Redirect(
            method = "handleChatInput(Ljava/lang/String;Z)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientPacketListener;sendChat(Ljava/lang/String;)V")
    )
    private void injectChatSending(ClientPacketListener instance, String content) {
        if (tabbychat$getCurrentTab().equals(Identifier.withDefaultNamespace("chat"))) {
            instance.sendChat(content);
        } else if (TabbyChat.isServerChat(tabbychat$getCurrentTab())) {
            ClientPlayNetworking.send(new ServerboundTabbedChatPacket(tabbychat$getCurrentTab(), content));
        } else {
            TabChatMessageComplete.EVENT.invoker().handle(tabbychat$getCurrentTab(), content);
        }
    }

    @Inject(
            method = "init()V",
            at = @At("TAIL")
    )
    private void injectInit(CallbackInfo ci) {
        Map<Identifier, ChatComponent> components = ((ChatsExt) this.minecraft.gui).tabbychat$getChats();

        ChatComponentExt ext = (ChatComponentExt) ((ChatsExt) this.minecraft.gui).tabbychat$getChat(Identifier.withDefaultNamespace("chat"));

        List<TabButton> tabButtons = new ArrayList<>();

        int width = 12 + this.minecraft.font.width(ext.tabbyChat$getName());

        TabButton tabButton = new TabButton(
                5, 5,
                width, 20,
                ext.tabbyChat$getName(),
                ext.tabbyChat$getColor(),
                button -> {
                    ChatsExt e = (ChatsExt) this.minecraft.gui;
                    e.tabbychat$setSelectedTab(Identifier.withDefaultNamespace("chat"));
                    ((ChatComponentExt) e.tabbychat$getSelectedChat()).tabbyChat$clearUnreadMessages();
                    buttons.forEach((id, b) -> b.isSelected = false);
                    button.isSelected = true;
                    e.tabbychat$getSelectedChat().rescaleChat();
                    this.minecraft.schedule(() -> setFocused(this.input));
                },
                Identifier.withDefaultNamespace("chat")
        );
        tabButton.isSelected = tabbychat$getCurrentTab().equals(Identifier.withDefaultNamespace("chat"));

        tabButtons.add(tabButton);

        buttons.put(Identifier.withDefaultNamespace("chat"), tabButton);

        for (Map.Entry<Identifier, ChatComponent> entry : components.entrySet()) {
            ext = (ChatComponentExt) entry.getValue();

            width = 12 + this.minecraft.font.width(ext.tabbyChat$getName());

            tabButton = new TabButton(
                    5, 5,
                    width, 20,
                    ext.tabbyChat$getName(),
                    ext.tabbyChat$getColor(),
                    button -> {
                        ChatsExt e = (ChatsExt) this.minecraft.gui;
                        e.tabbychat$setSelectedTab(entry.getKey());
                        ((ChatComponentExt) e.tabbychat$getSelectedChat()).tabbyChat$clearUnreadMessages();
                        buttons.forEach((id, b) -> b.isSelected = false);
                        button.isSelected = true;
                        e.tabbychat$getSelectedChat().rescaleChat();
                        this.minecraft.schedule(() -> setFocused(this.input));
                    },
                    entry.getKey()
            );
            tabButton.isSelected = tabbychat$getCurrentTab().equals(entry.getKey());

            tabButtons.add(tabButton);

            buttons.put(entry.getKey(), tabButton);
        }

        TabButtonHolder holder = new TabButtonHolder(this.width, tabButtons);

        addRenderableWidget(holder);
    }

    @Redirect(
            method = {
                    "init()V",
                    "removed()V",
                    "keyPressed(Lnet/minecraft/client/input/KeyEvent;)Z",
                    "mouseScrolled(DDDD)Z",
                    "mouseClicked(Lnet/minecraft/client/input/MouseButtonEvent;Z)Z",
                    "moveInHistory(I)V",
                    "extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIF)V",
                    "handleChatInput(Ljava/lang/String;Z)V"
            },
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Gui;getChat()Lnet/minecraft/client/gui/components/ChatComponent;")
    )
    private ChatComponent getInternalChat(Gui instance) {
        return ((ChatsExt) instance).tabbychat$getSelectedChat();
    }

    @Unique
    private Identifier tabbychat$getCurrentTab() {
        return ((ChatsExt) this.minecraft.gui).tabbychat$getSelectedTab();
    }

    @Override
    public void tabbychat$resetInputFocus() {
        this.minecraft.schedule(() -> setFocused(this.input));
    }
}
