package net.nova.tabbychat.packets;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NonNull;

public record RegisterTabPacket(Identifier id, Component name, int color) implements CustomPacketPayload {
    public static final Identifier ID = Identifier.fromNamespaceAndPath("tabbychat", "register_tab");
    public static final Type<RegisterTabPacket> TYPE = new Type<>(ID);
    public static final StreamCodec<RegistryFriendlyByteBuf, RegisterTabPacket> CODEC = StreamCodec.composite(
            Identifier.STREAM_CODEC, RegisterTabPacket::id,
            ComponentSerialization.STREAM_CODEC, RegisterTabPacket::name,
            ByteBufCodecs.RGB_COLOR, RegisterTabPacket::color,
            RegisterTabPacket::new
    );

    @Override
    public @NonNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
