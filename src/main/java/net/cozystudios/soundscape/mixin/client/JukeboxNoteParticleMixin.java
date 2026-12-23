package net.cozystudios.soundscape.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.cozystudios.soundscape.jukebox.JukeboxModel;
import net.minecraft.block.JukeboxBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.play.ParticleS2CPacket;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ClientPlayNetworkHandler.class)
public class JukeboxNoteParticleMixin {

    @ModifyExpressionValue(method = "onParticle", at = @At(value = "INVOKE", target = "Lnet/minecraft/network/packet/s2c/play/ParticleS2CPacket;getY()D"))
    private double soundscape$lowerJukeboxNotes(double y, ParticleS2CPacket packet) {
        if (JukeboxModel.isCustom() || packet.getParameters().getType() != ParticleTypes.NOTE) return y;

        MinecraftClient client = MinecraftClient.getInstance();
        BlockPos pos = BlockPos.ofFloored(packet.getX(), y - 2.0, packet.getZ());
        if (client.world == null || !(client.world.getBlockState(pos).getBlock() instanceof JukeboxBlock)) return y;
        return y - 1.0;
    }
}
