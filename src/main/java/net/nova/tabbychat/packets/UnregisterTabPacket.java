package net.nova.tabbychat.packets;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NonNull;

public record UnregisterTabPacket(Identifier id) implements CustomPacketPayload {
    public static final Identifier ID = Identifier.fromNamespaceAndPath("tabbychat", "unregister_tab");
    public static final Type<UnregisterTabPacket> TYPE = new Type<>(ID);
    public static final StreamCodec<RegistryFriendlyByteBuf, UnregisterTabPacket> CODEC = StreamCodec.composite(
            Identifier.STREAM_CODEC, UnregisterTabPacket::id,
            UnregisterTabPacket::new
    );

    @Override
    public @NonNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
