package net.cozystudios.soundscape.jukebox;

import net.minecraft.block.EntityShapeContext;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.player.PlayerEntity;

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

    public static boolean usesCustomCollision(ShapeContext context) {
        if (!(context instanceof EntityShapeContext entityContext) || entityContext.getEntity() == null) return true;
        if (entityContext.getEntity() instanceof PlayerEntity player) return !VANILLA_PLAYERS.contains(player.getUuid());
        return custom || !localWorld;
    }
}
