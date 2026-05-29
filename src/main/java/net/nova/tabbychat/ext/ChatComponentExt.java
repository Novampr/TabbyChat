package net.nova.tabbychat.ext;

import net.minecraft.client.multiplayer.chat.GuiMessageSource;
import net.minecraft.client.multiplayer.chat.GuiMessageTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MessageSignature;
import net.minecraft.resources.Identifier;

public interface ChatComponentExt {
    void tabbyChat$setId(Identifier id);
    Identifier tabbyChat$getId();

    void tabbyChat$setGroupId(Identifier id);
    Identifier tabbyChat$getGroupId();

    void tabbyChat$setName(Component name);
    Component tabbyChat$getName();

    void tabbyChat$setColor(int color);
    int tabbyChat$getColor();

    void tabbyChat$clearUnreadMessages();
    int tabbyChat$getUnreadMessages();

    void tabbychat$invokeAddMessage(Component contents, MessageSignature signature, GuiMessageSource source, GuiMessageTag tag);
}
