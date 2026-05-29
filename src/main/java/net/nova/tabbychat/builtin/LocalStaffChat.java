package net.nova.tabbychat.builtin;

import me.shedaniel.autoconfig.AutoConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.StringUtil;
import net.minecraft.world.InteractionResult;
import net.nova.tabbychat.config.TabbyConfig;
import net.nova.tabbychat.event.ClientTabRegister;
import net.nova.tabbychat.event.TabChatMessageComplete;
import net.nova.tabbychat.event.VanillaChatMessageAdd;
import net.nova.tabbychat.ext.ChatComponentExt;
import net.nova.tabbychat.utils.ComponentUtils;
import org.apache.commons.lang3.StringUtils;

public class LocalStaffChat {
    public static void register() {
        ClientTabRegister.EVENT.register(LocalStaffChat::addTab);
    }

    private static void addTab(ClientTabRegister.RegisterCallback callback) {
        TabbyConfig config = AutoConfig.getConfigHolder(TabbyConfig.class).getConfig();

        Identifier tabId = Identifier.fromNamespaceAndPath("tabbychat", "staff_chat");

        ChatComponent chat = callback.register(
                tabId,
                Component.literal("Staff Chat"), ARGB.color(249, 167, 193),
                Identifier.withDefaultNamespace("chat")
        );

        TabChatMessageComplete.EVENT.register((id, message) -> {
            if (!id.equals(tabId)) return InteractionResult.PASS;

            String msg = config.staffModule.staffChatFormat.replaceAll("\\{msg}", message);

            msg = StringUtil.trimChatMessage(StringUtils.normalizeSpace(msg.trim()));
            if (!msg.isEmpty()) {
                Minecraft minecraft = Minecraft.getInstance();
                if (msg.startsWith("/")) {
                    minecraft.player.connection.sendCommand(msg.substring(1));
                } else {
                    minecraft.player.connection.sendChat(msg);
                }
            }

            return InteractionResult.CONSUME;
        });

        VanillaChatMessageAdd.EVENT.register((contents, signature, source, tag) -> {
            String strContents = ComponentUtils.componentToString(contents);
            if (strContents.startsWith(config.staffModule.staffChatPrefix)) {
                contents = ComponentUtils.trim(contents, config.staffModule.staffChatPrefix.length());
            } else {
                return InteractionResult.PASS;
            }

            ((ChatComponentExt) chat).tabbychat$invokeAddMessage(contents, signature, source, tag);
            return InteractionResult.CONSUME;
        });
    }
}
