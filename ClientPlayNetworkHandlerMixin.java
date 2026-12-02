package com.void.antikb.mixin;

import com.void.antikb.AntiKbConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(ClientPlayNetworkHandler.class)
public class ClientPlayNetworkHandlerMixin {
    @ModifyVariable(method = "onEntityVelocityUpdate", at = @At("HEAD"), argsOnly = true)
    private EntityVelocityUpdateS2CPacket antiKb$scale(EntityVelocityUpdateS2CPacket packet) {
        var mc = MinecraftClient.getInstance();
        if (mc.player == null || packet.getEntityId() != mc.player.getId()) return packet;
        double s = AntiKbConfig.effectiveScale();
        if (s >= 0.999) return packet;
        return new EntityVelocityUpdateS2CPacket(
            packet.getEntityId(),
            (int) (packet.getVelocityX() * s),
            packet.getVelocityY(),
            (int) (packet.getVelocityZ() * s)
        );
    }
}
