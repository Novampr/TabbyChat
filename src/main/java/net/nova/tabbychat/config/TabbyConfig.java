package net.nova.tabbychat.config;

import me.shedaniel.autoconfig.ConfigData;
import me.shedaniel.autoconfig.annotation.Config;
import me.shedaniel.autoconfig.annotation.ConfigEntry;

@Config(name = "tabbychat")
public class TabbyConfig implements ConfigData {
    @ConfigEntry.Gui.CollapsibleObject
    public DiscordModule discordModule = new DiscordModule();

    public static class DiscordModule {
        @ConfigEntry.Gui.RequiresRestart
        public boolean enabled = false;

        @ConfigEntry.Gui.RequiresRestart
        public String token = "";

        @ConfigEntry.Gui.RequiresRestart
        public String guildId = "";

        @ConfigEntry.Gui.RequiresRestart
        public String channelId = "";
    }

    @ConfigEntry.Gui.CollapsibleObject
    public StaffModule staffModule = new StaffModule();

    public static class StaffModule {
        @ConfigEntry.Gui.RequiresRestart
        public boolean enabled = false;

        public String staffChatPrefix = "[SC] ";

        public String staffChatFormat = "/sc {msg}";
    }

    @Override
    public void validatePostLoad() throws ValidationException {
        if (this.discordModule.enabled) {
            if (this.discordModule.token.isEmpty()) throw new ValidationException("Token cannot be empty.");
            if (this.discordModule.guildId.isEmpty()) throw new ValidationException("Guild ID cannot be empty.");
            if (this.discordModule.channelId.isEmpty()) throw new ValidationException("Channel ID cannot be empty.");
        }

        if (this.staffModule.enabled) {
            if (!this.staffModule.staffChatFormat.contains("{msg}")) throw new ValidationException("Staff chat format must contain `{msg}`.");
            if (this.staffModule.staffChatPrefix.isEmpty()) throw new ValidationException("Staff Chat Prefix cannot be empty.");
        }
    }
}
