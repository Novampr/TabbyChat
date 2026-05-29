package net.nova.tabbychat.ext;

import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.resources.Identifier;

import java.util.Map;

public interface ChatsExt {
    ChatComponent tabbychat$getChat(Identifier id);

    ChatComponent tabbychat$createChat(Identifier id);

    void tabbychat$destroyChat(Identifier id);

    Map<Identifier, ChatComponent> tabbychat$getChats();

    ChatComponent tabbychat$getSelectedChat();

    Identifier tabbychat$getSelectedTab();

    void tabbychat$setSelectedTab(Identifier id);

    ChatComponent tabbychat$getGroupChat(Identifier id);

    boolean tabbychat$isOnDisplay(ChatComponent chat);
}
