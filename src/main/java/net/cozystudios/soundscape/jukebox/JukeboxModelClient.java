package net.cozystudios.soundscape.jukebox;

import net.cozystudios.soundscape.config.JukeboxConfig;
import net.cozystudios.soundscape.config.ModConfig;
import net.cozystudios.soundscape.network.SoundscapeClientNetworking;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;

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
        MinecraftClient.getInstance().reloadResources();
    }

    public static void onJoin(MinecraftClient client) {
        JukeboxModel.setLocalWorld(client.isIntegratedServerRunning());
        pendingSync = true;
    }

    public static void onDisconnect() {
        pendingSync = false;
        JukeboxModel.clear();
    }

    public static void tick(MinecraftClient client) {
        if (!pendingSync || client.player == null) return;

        boolean custom = JukeboxModel.isCustom();
        if (SoundscapeClientNetworking.sendJukeboxModel(custom)) {
            JukeboxModel.setPlayerCustom(client.player.getUuid(), custom);
            pendingSync = false;
        }
    }
}
