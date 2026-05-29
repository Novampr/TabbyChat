package net.nova.tabbychat.event;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public interface ClientTabRegister {
    Event<ClientTabRegister> EVENT = EventFactory.createArrayBacked(ClientTabRegister.class, (listeners) -> (callback) -> {
        for (ClientTabRegister listener : listeners) {
            listener.handle(callback);
        }
    });

    void handle(RegisterCallback callback);

    interface RegisterCallback {
        ChatComponent register(Identifier id, Component name, int color);
        ChatComponent register(Identifier id, Component name, int color, Identifier groupId);
    }
}
