package net.cozystudios.soundscape.config;

import me.shedaniel.autoconfig.ConfigData;
import me.shedaniel.autoconfig.annotation.Config;
import me.shedaniel.autoconfig.annotation.ConfigEntry;

@Config(name = "jukebox")
public class JukeboxConfig implements ConfigData {

    @ConfigEntry.Gui.Tooltip
    public boolean customModel = true;

    public static JukeboxConfig get() {
        return ModConfig.get().jukeboxConfig;
    }
}
