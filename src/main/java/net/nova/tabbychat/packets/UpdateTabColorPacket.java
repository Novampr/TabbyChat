package net.nova.tabbychat.packets;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NonNull;

public record UpdateTabColorPacket(Identifier id, int color) implements CustomPacketPayload {
    public static final Identifier ID = Identifier.fromNamespaceAndPath("tabbychat", "update_tab_color");
    public static final Type<UpdateTabColorPacket> TYPE = new Type<>(ID);
    public static final StreamCodec<RegistryFriendlyByteBuf, UpdateTabColorPacket> CODEC = StreamCodec.composite(
            Identifier.STREAM_CODEC, UpdateTabColorPacket::id,
            ByteBufCodecs.RGB_COLOR, UpdateTabColorPacket::color,
            UpdateTabColorPacket::new
    );

    @Override
    public @NonNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
