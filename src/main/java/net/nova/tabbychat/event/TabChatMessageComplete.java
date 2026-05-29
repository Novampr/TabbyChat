package net.nova.tabbychat.event;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionResult;

public interface TabChatMessageComplete {
    Event<TabChatMessageComplete> EVENT = EventFactory.createArrayBacked(TabChatMessageComplete.class,
            (listeners) -> (id, message) -> {
                for (TabChatMessageComplete listener : listeners) {
                    InteractionResult result = listener.handle(id, message);

                    if (result != InteractionResult.PASS) {
                        return result;
                    }
                }

                return InteractionResult.PASS;
            });

    InteractionResult handle(Identifier id, String message);
}
