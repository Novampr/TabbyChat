package net.nova.tabbychat.packets;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NonNull;

public record ClientboundTabbedChatPacket(Identifier id, Component message) implements CustomPacketPayload {
    public static final Identifier ID = Identifier.fromNamespaceAndPath("tabbychat", "s2c_tabbed_chat");
    public static final Type<ClientboundTabbedChatPacket> TYPE = new Type<>(ID);
    public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundTabbedChatPacket> CODEC = StreamCodec.composite(
            Identifier.STREAM_CODEC, ClientboundTabbedChatPacket::id,
            ComponentSerialization.TRUSTED_STREAM_CODEC, ClientboundTabbedChatPacket::message,
            ClientboundTabbedChatPacket::new
    );

    @Override
    public @NonNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
