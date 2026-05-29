package net.nova.tabbychat;

import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.autoconfig.ConfigHolder;
import me.shedaniel.autoconfig.serializer.GsonConfigSerializer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.network.chat.*;
import net.minecraft.resources.Identifier;
import net.nova.tabbychat.builtin.DiscordLink;
import net.nova.tabbychat.builtin.LocalStaffChat;
import net.nova.tabbychat.config.TabbyConfig;
import net.nova.tabbychat.ext.ChatComponentExt;
import net.nova.tabbychat.ext.ChatsExt;
import net.nova.tabbychat.packets.*;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class TabbyChat implements ClientModInitializer {
    private static final List<Identifier> SERVER_CHATS = new ArrayList<>();

    public static void unregisterServerChats() {
        for (Identifier id : SERVER_CHATS) {
            ((ChatsExt) Minecraft.getInstance().gui).tabbychat$destroyChat(id);
        }
    }

    public static boolean isServerChat(Identifier id) {
        return SERVER_CHATS.contains(id);
    }

    @Override
    public void onInitializeClient() {
        ConfigHolder<TabbyConfig> configHolder = AutoConfig.register(TabbyConfig.class, GsonConfigSerializer::new);

        PayloadTypeRegistry.clientboundPlay().register(ClientboundTabbedChatPacket.TYPE, ClientboundTabbedChatPacket.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(RegisterTabPacket.TYPE, RegisterTabPacket.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(UnregisterTabPacket.TYPE, UnregisterTabPacket.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(UpdateTabColorPacket.TYPE, UpdateTabColorPacket.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(UpdateTabNamePacket.TYPE, UpdateTabNamePacket.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(ServerboundTabbedChatPacket.TYPE, ServerboundTabbedChatPacket.CODEC);

        ClientPlayNetworking.registerGlobalReceiver(ClientboundTabbedChatPacket.TYPE, (payload, context) -> {
            if (SERVER_CHATS.contains(payload.id())) {
                ((ChatsExt) context.client().gui).tabbychat$getChat(payload.id()).addClientSystemMessage(payload.message());
            }
        });

        ClientPlayNetworking.registerGlobalReceiver(RegisterTabPacket.TYPE, (payload, context) -> {
            if (SERVER_CHATS.contains(payload.id())) {
                throw new IllegalArgumentException("Cannot register tab while already registered.");
            }

            SERVER_CHATS.add(payload.id());

            ((ChatsExt) Minecraft.getInstance().gui).tabbychat$createChat(payload.id());
        });

        ClientPlayNetworking.registerGlobalReceiver(UnregisterTabPacket.TYPE, (payload, context) -> {
            if (!SERVER_CHATS.contains(payload.id())) {
                throw new IllegalArgumentException("Cannot unregister tab while is not registered.");
            }

            SERVER_CHATS.remove(payload.id());

            ((ChatsExt) Minecraft.getInstance().gui).tabbychat$destroyChat(payload.id());
        });

        ClientPlayNetworking.registerGlobalReceiver(UpdateTabColorPacket.TYPE, ((payload, context) -> {
            if (!SERVER_CHATS.contains(payload.id())) {
                throw new IllegalArgumentException("Cannot update a tab while is not registered.");
            }

            ChatComponent chat = ((ChatsExt) Minecraft.getInstance().gui).tabbychat$getChat(payload.id());
            ((ChatComponentExt) chat).tabbyChat$setColor(payload.color());
        }));

        ClientPlayNetworking.registerGlobalReceiver(UpdateTabNamePacket.TYPE, ((payload, context) -> {
            if (!SERVER_CHATS.contains(payload.id())) {
                throw new IllegalArgumentException("Cannot update a tab while is not registered.");
            }

            ChatComponent chat = ((ChatsExt) Minecraft.getInstance().gui).tabbychat$getChat(payload.id());
            ((ChatComponentExt) chat).tabbyChat$setName(payload.name());
        }));

        if (configHolder.getConfig().discordModule.enabled) DiscordLink.register();
        if (configHolder.getConfig().staffModule.enabled) LocalStaffChat.register();
    }
}
