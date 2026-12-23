package net.cozystudios.soundscape.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.cozystudios.soundscape.jukebox.JukeboxModel;
import net.minecraft.world.level.block.JukeboxBlock;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ClientPacketListener.class)
public class JukeboxNoteParticleMixin {

    @ModifyExpressionValue(method = "handleParticleEvent", at = @At(value = "INVOKE", target = "Lnet/minecraft/network/protocol/game/ClientboundLevelParticlesPacket;getY()D"))
    private double soundscape$lowerJukeboxNotes(double y, ClientboundLevelParticlesPacket packet) {
        if (JukeboxModel.isCustom() || packet.getParticle().getType() != ParticleTypes.NOTE) return y;

        Minecraft client = Minecraft.getInstance();
        BlockPos pos = BlockPos.containing(packet.getX(), y - 2.0, packet.getZ());
        if (client.level == null || !(client.level.getBlockState(pos).getBlock() instanceof JukeboxBlock)) return y;
        return y - 1.0;
    }
}
