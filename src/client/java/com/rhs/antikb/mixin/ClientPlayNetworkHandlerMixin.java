package com.rhs.antikb.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.rhs.antikb.AntiKbConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(ClientPlayNetworkHandler.class)
public class ClientPlayNetworkHandlerMixin {

    // WrapOperation targets the method dynamically, no refmap or hardcoded names needed
    @WrapOperation(method = "onEntityVelocityUpdate", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/network/ClientPlayNetworkHandler;onEntityVelocityUpdate(Lnet/minecraft/network/packet/s2c/play/EntityVelocityUpdateS2CPacket;)V"))
    private void antiKb$scale(ClientPlayNetworkHandler instance, EntityVelocityUpdateS2CPacket packet, Operation<Void> original) {
        var mc = MinecraftClient.getInstance();

        if (mc.player == null || packet.getEntityId() != mc.player.getId()) {
            original.call(instance, packet);
            return;
        }

        double s = AntiKbConfig.effectiveScale();

        if (s >= 0.999) {
            original.call(instance, packet);
            return;
        }

        EntityVelocityUpdateS2CPacket newPacket = new EntityVelocityUpdateS2CPacket(
            packet.getEntityId(),
            new Vec3d(
                packet.getVelocityX() * s,
                packet.getVelocityY(),
                packet.getVelocityZ() * s
            )
        );

        original.call(instance, newPacket);
    }
}
