package net.nova.tabbychat.builtin;

import me.shedaniel.autoconfig.AutoConfig;
import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.JDABuilder;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.Role;
import net.dv8tion.jda.api.entities.User;
import net.dv8tion.jda.api.entities.Webhook;
import net.dv8tion.jda.api.entities.channel.concrete.TextChannel;
import net.dv8tion.jda.api.entities.channel.middleman.GuildChannel;
import net.dv8tion.jda.api.entities.emoji.CustomEmoji;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import net.dv8tion.jda.api.requests.GatewayIntent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.network.chat.*;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.world.InteractionResult;
import net.nova.tabbychat.config.TabbyConfig;
import net.nova.tabbychat.event.ClientTabRegister;
import net.nova.tabbychat.event.TabChatMessageComplete;
import org.jspecify.annotations.NonNull;

import java.awt.*;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.EnumSet;
import java.util.concurrent.atomic.AtomicReference;

public class DiscordLink {
    public static void register() {
        ClientTabRegister.EVENT.register(DiscordLink::handle);
    }

    private static void handle(ClientTabRegister.RegisterCallback callback) {
        TabbyConfig config = AutoConfig.getConfigHolder(TabbyConfig.class).getConfig();

        Identifier tabId = Identifier.fromNamespaceAndPath("tabbychat", "discord");

        ChatComponent chat = callback.register(
                tabId,
                Component.literal("Discord"),
                ARGB.color(88, 101, 242)
        );

        EnumSet<GatewayIntent> intents = GatewayIntent.getIntents(GatewayIntent.DEFAULT);
        intents.add(GatewayIntent.MESSAGE_CONTENT);

        JDA jda = JDABuilder.createDefault(config.discordModule.token, intents)
                .addEventListeners(new ListenerAdapter() {
                    @Override
                    public void onMessageReceived(@NonNull MessageReceivedEvent event) {
                        if (!event.getChannel().getId().equals(config.discordModule.channelId)) return;
                        if (!event.isFromGuild()) return;

                        AtomicReference<String> content = new AtomicReference<>(event.getMessage().getContentRaw());
                        event.getMessage().getMentions().getMentions().forEach(mentionable -> {
                            if (mentionable instanceof GuildChannel channel) {
                                content.set(
                                        content.get().replace(
                                                channel.getAsMention(),
                                                "\u0000link\u0001#%s\u0001%s\u0000".formatted(
                                                        channel.getName(), channel.getJumpUrl()
                                                )
                                        )
                                );
                            } else if (mentionable instanceof Member member) {
                                content.set(
                                        content.get().replace(
                                                member.getAsMention(),
                                                "\u0000c2c\u0001@%s\u0001%s\u0001%s\u0000".formatted(
                                                        member.getEffectiveName(),
                                                        member.getId(),
                                                        member.getColor() == null ? Color.WHITE.getRGB() : member.getColor().getRGB()
                                                )
                                        )
                                );
                            } else if (mentionable instanceof User user) {
                                content.set(
                                        content.get().replace(
                                                user.getAsMention(),
                                                "\u0000c2c\u0001@%s\u0001%s\u0000".formatted(
                                                        user.getEffectiveName(),
                                                        user.getId()
                                                )
                                        )
                                );
                            } else if (mentionable instanceof Role role) {
                                content.set(
                                        content.get().replace(
                                                role.getAsMention(),
                                                "\u0000c2c\u0001@%s\u0001%s\u0001%s\u0000".formatted(
                                                        role.getName(),
                                                        role.getId(),
                                                        role.getColor() == null ? Color.WHITE.getRGB() : role.getColor().getRGB()
                                                )
                                        )
                                );
                            } else if (mentionable instanceof CustomEmoji emoji) {
                                content.set(
                                        content.get().replace(
                                                emoji.getAsMention(),
                                                "\u0000c2c\u0001:%s:\u0001%s\u0000".formatted(
                                                        emoji.getName(),
                                                        emoji.getId()
                                                )
                                        )
                                );
                            }
                        });

                        MutableComponent component = Component.empty();
                        for (String part : content.get().split("\u0000")) {
                            String[] innerParts = part.split("\u0001");
                            if (innerParts.length == 1) component.append(part);

                            switch (innerParts[0]) {
                                case "link" -> {
                                    component.append(
                                            Component.literal(innerParts[1])
                                                    .withStyle(style -> {
                                                        try {
                                                            return style.withClickEvent(
                                                                    new ClickEvent.OpenUrl(new URI(innerParts[2]))
                                                            ).withColor(ARGB.color(173, 194, 252));
                                                        } catch (URISyntaxException e) {
                                                            throw new RuntimeException(e);
                                                        }
                                                    })
                                    );
                                }
                                case "c2c" -> {
                                    component.append(
                                            Component.literal(innerParts[1])
                                                    .withStyle(style -> style.withClickEvent(
                                                            new ClickEvent.CopyToClipboard(innerParts[2])
                                                    ).withColor(innerParts.length == 4 ? Integer.parseInt(innerParts[3]) : Color.WHITE.getRGB()))
                                    );
                                }
                            }
                        }

                        String name = event.isWebhookMessage() ? event.getAuthor().getEffectiveName() : event.getMember().getEffectiveName();
                        Color color = event.isWebhookMessage() ? Color.WHITE : event.getMember().getColor() == null ? Color.WHITE : event.getMember().getColor();

                        String username = event.isWebhookMessage() ? null : event.getMember().getUser().getName();
                        String userId = event.isWebhookMessage() ? null : event.getMember().getId();
                        Minecraft.getInstance().schedule(() -> {
                            chat.addClientSystemMessage(
                                    Component.empty()
                                            .append(Component.literal("<"))
                                            .append(
                                                    Component.literal(name)
                                                            .withStyle(style -> {
                                                                Style s = style.withColor(color.getRGB());

                                                                if (username != null) s = s.withHoverEvent(new HoverEvent.ShowText(Component.literal("@%s".formatted(username))));
                                                                if (userId != null) s = s.withClickEvent(new ClickEvent.CopyToClipboard(userId));
                                                                return s;
                                                            })
                                            )
                                            .append(Component.literal("> "))
                                            .append(component)
                            );
                        });
                    }
                }).build();

        try {
            jda.awaitReady();
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

        TabChatMessageComplete.EVENT.register((id, message) -> {
            if (!id.equals(tabId)) return InteractionResult.PASS;

            TextChannel channel = jda.getGuildById(config.discordModule.guildId).getTextChannelById(config.discordModule.channelId);
            channel.retrieveWebhooks().queue(hooks -> {
                for (Webhook hook : hooks) {
                    if (!hook.getName().equals("MCLINK")) continue;

                    hook.sendMessage(message)
                            .setAvatarUrl("https://mc-heads.net/avatar/%s".formatted(Minecraft.getInstance().getGameProfile().id()))
                            .setUsername(Minecraft.getInstance().getGameProfile().name())
                            .queue();
                    return;
                }

                channel.createWebhook("MCLINK").queue(hook -> {
                    hook.sendMessage(message)
                            .setAvatarUrl("https://mc-heads.net/avatar/%s".formatted(Minecraft.getInstance().getGameProfile().id()))
                            .setUsername(Minecraft.getInstance().getGameProfile().name())
                            .queue();
                });
            });

            return InteractionResult.SUCCESS;
        });
    }
}
