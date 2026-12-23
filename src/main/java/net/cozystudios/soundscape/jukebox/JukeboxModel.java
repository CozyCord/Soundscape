package net.cozystudios.soundscape.jukebox;

import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.entity.player.Player;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class JukeboxModel {

    private static final Set<UUID> VANILLA_PLAYERS = ConcurrentHashMap.newKeySet();
    private static volatile boolean custom = true;
    private static volatile boolean localWorld = false;

    public static boolean isCustom() {
        return custom;
    }

    public static void setCustom(boolean value) {
        custom = value;
    }

    public static void setLocalWorld(boolean value) {
        localWorld = value;
    }

    public static void setPlayerCustom(UUID player, boolean value) {
        if (value) {
            VANILLA_PLAYERS.remove(player);
        } else {
            VANILLA_PLAYERS.add(player);
        }
    }

    public static void clearPlayer(UUID player) {
        VANILLA_PLAYERS.remove(player);
    }

    public static void clear() {
        VANILLA_PLAYERS.clear();
        localWorld = false;
    }

    public static boolean usesCustomCollision(CollisionContext context) {
        if (!(context instanceof EntityCollisionContext entityContext) || entityContext.getEntity() == null) return true;
        if (entityContext.getEntity() instanceof Player player) return !VANILLA_PLAYERS.contains(player.getUUID());
        return custom || !localWorld;
    }
}
