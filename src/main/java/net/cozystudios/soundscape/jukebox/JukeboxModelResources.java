package net.cozystudios.soundscape.jukebox;

import net.minecraft.server.packs.resources.Resource;
import net.minecraft.resources.Identifier;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class JukeboxModelResources {

    private static final Set<String> PATHS = Set.of(
            "blockstates/jukebox.json",
            "models/item/jukebox.json",
            "items/jukebox.json"
    );

    public static boolean shouldFilter(Identifier id) {
        return !JukeboxModel.isCustom() && id.getNamespace().equals("minecraft") && PATHS.contains(id.getPath());
    }

    public static List<Resource> withoutCustomModel(List<Resource> resources) {
        return resources.stream().filter(resource -> !isCustomModel(resource)).toList();
    }

    public static boolean isCustomModel(Resource resource) {
        try (BufferedReader reader = resource.openAsReader()) {
            return reader.lines().collect(Collectors.joining()).contains("soundscape:block/jukebox");
        } catch (IOException e) {
            return false;
        }
    }
}
