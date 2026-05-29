package net.nova.tabbychat.mixin;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.multiplayer.chat.GuiMessageSource;
import net.minecraft.client.multiplayer.chat.GuiMessageTag;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MessageSignature;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.nova.tabbychat.event.VanillaChatMessageAdd;
import net.nova.tabbychat.ext.ChatComponentExt;
import net.nova.tabbychat.ext.ChatsExt;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChatComponent.class)
public abstract class ChatComponentMixin implements ChatComponentExt {
    @Shadow
    @Final
    private Minecraft minecraft;

    @Shadow
    protected abstract void addMessage(Component contents, @Nullable MessageSignature signature, GuiMessageSource source, @Nullable GuiMessageTag tag);

    @Unique
    private Identifier id;

    @Unique
    private Identifier groupId;

    @Unique
    private Component name;

    @Unique
    private int color = ChatFormatting.WHITE.getColor();

    @Unique
    private int unreadMessages = 0;

    @Inject(
            method = "addMessage(Lnet/minecraft/network/chat/Component;Lnet/minecraft/network/chat/MessageSignature;Lnet/minecraft/client/multiplayer/chat/GuiMessageSource;Lnet/minecraft/client/multiplayer/chat/GuiMessageTag;)V",
            at = @At("HEAD"), cancellable = true
    )
    private void injectAddMessage(Component contents, MessageSignature signature, GuiMessageSource source, GuiMessageTag tag, CallbackInfo ci) {
        if (this.id == null) return;

        if (this.id.equals(Identifier.withDefaultNamespace("chat"))) {
            InteractionResult result = VanillaChatMessageAdd.EVENT.invoker().handle(contents, signature, source, tag);
            if (result.consumesAction()) {
                ci.cancel();
                return;
            }
        }

        ChatsExt ext = (ChatsExt) this.minecraft.gui;
        if (!ext.tabbychat$isOnDisplay((ChatComponent) (Object) this)) {
            unreadMessages++;
            this.minecraft.getSoundManager().play(new SimpleSoundInstance(
                    SoundEvents.NOTE_BLOCK_BIT.value(), SoundSource.UI, 1.0f,
                    1.0f, this.minecraft.player.getRandom(),
                    this.minecraft.player.blockPosition()
            ));
            this.minecraft.getSoundManager().playDelayed(new SimpleSoundInstance(
                    SoundEvents.NOTE_BLOCK_BIT.value(), SoundSource.UI, 1.0f,
                    1.2f, this.minecraft.player.getRandom(),
                    this.minecraft.player.blockPosition()
            ), 2);
        }

        if (this.groupId != null) {
            ChatComponent chat = ext.tabbychat$getGroupChat(this.groupId);
            ((ChatComponentExt) chat).tabbychat$invokeAddMessage(Component.empty()
                    .append(Component.literal("[").withColor(color))
                    .append(name)
                    .append(Component.literal("] ").withColor(color))
                    .append(contents), signature, source, tag);
        }
    }

    @Override
    public void tabbyChat$setId(Identifier id) {
        this.id = id;
    }

    @Override
    public Identifier tabbyChat$getId() {
        return this.id;
    }

    @Override
    public void tabbyChat$setGroupId(Identifier id) {
        this.groupId = id;
    }

    @Override
    public Identifier tabbyChat$getGroupId() {
        return this.groupId;
    }

    @Override
    public void tabbyChat$setName(Component name) {
        this.name = name;
    }

    @Override
    public Component tabbyChat$getName() {
        return this.name;
    }

    @Override
    public void tabbyChat$setColor(int color) {
        this.color = color;
    }

    @Override
    public int tabbyChat$getColor() {
        return this.color;
    }

    @Override
    public void tabbyChat$clearUnreadMessages() {
        this.unreadMessages = 0;
    }

    @Override
    public int tabbyChat$getUnreadMessages() {
        return this.unreadMessages;
    }

    @Override
    public void tabbychat$invokeAddMessage(Component contents, MessageSignature signature, GuiMessageSource source, GuiMessageTag tag) {
        addMessage(contents, signature, source, tag);
    }
}
