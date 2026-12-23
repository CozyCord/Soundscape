package net.cozystudios.soundscape.jukebox;

import net.cozystudios.soundscape.config.JukeboxConfig;
import net.cozystudios.soundscape.config.ModConfig;
import net.cozystudios.soundscape.network.SoundscapeClientNetworking;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;

@Environment(EnvType.CLIENT)
public class JukeboxModelClient {

    private static volatile boolean pendingSync = false;

    public static void register() {
        JukeboxModel.setCustom(JukeboxConfig.get().customModel);
        ModConfig.onSave(JukeboxModelClient::onConfigSaved);
    }

    private static void onConfigSaved() {
        boolean custom = JukeboxConfig.get().customModel;
        if (custom == JukeboxModel.isCustom()) return;

        JukeboxModel.setCustom(custom);
        pendingSync = true;
        Minecraft.getInstance().reloadResourcePacks();
    }

    public static void onJoin(Minecraft client) {
        JukeboxModel.setLocalWorld(client.hasSingleplayerServer());
        pendingSync = true;
    }

    public static void onDisconnect() {
        pendingSync = false;
        JukeboxModel.clear();
    }

    public static void tick(Minecraft client) {
        if (!pendingSync || client.player == null) return;

        boolean custom = JukeboxModel.isCustom();
        if (SoundscapeClientNetworking.sendJukeboxModel(custom)) {
            JukeboxModel.setPlayerCustom(client.player.getUUID(), custom);
            pendingSync = false;
        }
    }
}
