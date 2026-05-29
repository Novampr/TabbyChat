package net.nova.tabbychat.packets;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NonNull;

public record UpdateTabNamePacket(Identifier id, Component name) implements CustomPacketPayload {
    public static final Identifier ID = Identifier.fromNamespaceAndPath("tabbychat", "update_tab_name");
    public static final Type<UpdateTabNamePacket> TYPE = new Type<>(ID);
    public static final StreamCodec<RegistryFriendlyByteBuf, UpdateTabNamePacket> CODEC = StreamCodec.composite(
            Identifier.STREAM_CODEC, UpdateTabNamePacket::id,
            ComponentSerialization.STREAM_CODEC, UpdateTabNamePacket::name,
            UpdateTabNamePacket::new
    );

    @Override
    public @NonNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
