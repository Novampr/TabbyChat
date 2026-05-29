package net.nova.tabbychat.event;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.client.multiplayer.chat.GuiMessageSource;
import net.minecraft.client.multiplayer.chat.GuiMessageTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MessageSignature;
import net.minecraft.world.InteractionResult;

public interface VanillaChatMessageAdd {
    Event<VanillaChatMessageAdd> EVENT = EventFactory.createArrayBacked(VanillaChatMessageAdd.class,
            (listeners) -> (contents, signature, source, tag) -> {
                for (VanillaChatMessageAdd listener : listeners) {
                    InteractionResult result = listener.handle(contents, signature, source, tag);

                    if (result != InteractionResult.PASS) {
                        return result;
                    }
                }

                return InteractionResult.PASS;
            });

    InteractionResult handle(Component contents, MessageSignature signature, GuiMessageSource source, GuiMessageTag tag);
}
