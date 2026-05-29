package net.nova.tabbychat.packets;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NonNull;

public record ServerboundTabbedChatPacket(Identifier id, String message) implements CustomPacketPayload {
    public static final Identifier ID = Identifier.fromNamespaceAndPath("tabbychat", "c2s_tabbed_chat");
    public static final Type<ServerboundTabbedChatPacket> TYPE = new Type<>(ID);
    public static final StreamCodec<RegistryFriendlyByteBuf, ServerboundTabbedChatPacket> CODEC = StreamCodec.composite(
            Identifier.STREAM_CODEC, ServerboundTabbedChatPacket::id,
            ByteBufCodecs.STRING_UTF8, ServerboundTabbedChatPacket::message,
            ServerboundTabbedChatPacket::new
    );

    @Override
    public @NonNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
