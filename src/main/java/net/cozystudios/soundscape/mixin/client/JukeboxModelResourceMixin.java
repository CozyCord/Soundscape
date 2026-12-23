package net.cozystudios.soundscape.mixin.client;

import net.cozystudios.soundscape.jukebox.JukeboxModelResources;
import net.minecraft.server.packs.resources.MultiPackResourceManager;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.function.Predicate;

@Mixin(MultiPackResourceManager.class)
public abstract class JukeboxModelResourceMixin {

    @Shadow
    public abstract Optional<Resource> getResource(Identifier id);

    @Shadow
    public abstract List<Resource> getResourceStack(Identifier id);

    @Inject(method = "getResourceStack", at = @At("RETURN"), cancellable = true)
    private void soundscape$filterJukeboxStack(Identifier id, CallbackInfoReturnable<List<Resource>> cir) {
        if (JukeboxModelResources.shouldFilter(id)) {
            cir.setReturnValue(JukeboxModelResources.withoutCustomModel(cir.getReturnValue()));
        }
    }

    @Inject(method = "getResource", at = @At("RETURN"), cancellable = true)
    private void soundscape$filterJukebox(Identifier id, CallbackInfoReturnable<Optional<Resource>> cir) {
        if (JukeboxModelResources.shouldFilter(id)) {
            List<Resource> resources = getResourceStack(id);
            cir.setReturnValue(resources.isEmpty() ? Optional.empty() : Optional.of(resources.get(resources.size() - 1)));
        }
    }

    @Inject(method = "listResources", at = @At("RETURN"), cancellable = true)
    private void soundscape$filterFoundJukebox(String startingPath, Predicate<Identifier> allowedPathPredicate, CallbackInfoReturnable<Map<Identifier, Resource>> cir) {
        if (cir.getReturnValue().keySet().stream().noneMatch(JukeboxModelResources::shouldFilter)) return;

        Map<Identifier, Resource> resources = new TreeMap<>(cir.getReturnValue());
        for (Identifier id : cir.getReturnValue().keySet()) {
            if (JukeboxModelResources.shouldFilter(id)) {
                getResource(id).ifPresentOrElse(resource -> resources.put(id, resource), () -> resources.remove(id));
            }
        }
        cir.setReturnValue(resources);
    }

    @Inject(method = "listResourceStacks", at = @At("RETURN"), cancellable = true)
    private void soundscape$filterFoundJukeboxStacks(String startingPath, Predicate<Identifier> allowedPathPredicate, CallbackInfoReturnable<Map<Identifier, List<Resource>>> cir) {
        if (cir.getReturnValue().keySet().stream().noneMatch(JukeboxModelResources::shouldFilter)) return;

        Map<Identifier, List<Resource>> resources = new TreeMap<>(cir.getReturnValue());
        resources.replaceAll((id, stack) -> JukeboxModelResources.shouldFilter(id) ? JukeboxModelResources.withoutCustomModel(stack) : stack);
        cir.setReturnValue(resources);
    }
}
