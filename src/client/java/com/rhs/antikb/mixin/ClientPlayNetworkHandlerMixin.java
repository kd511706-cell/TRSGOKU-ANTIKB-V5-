package com.rhs.antikb.mixin;

import com.rhs.antikb.AntiKbConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(ClientPlayNetworkHandler.class)
public class ClientPlayNetworkHandlerMixin {

    // Using the Yarn name again, but with ordinal = 0 to guarantee the variable is found
    @ModifyVariable(method = "onEntityVelocityUpdate", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private EntityVelocityUpdateS2CPacket antiKb$scale(EntityVelocityUpdateS2CPacket packet) {
        var mc = MinecraftClient.getInstance();

        if (mc.player == null || packet.getEntityId() != mc.player.getId()) {
            return packet;
        }

        double s = AntiKbConfig.effectiveScale();

        if (s >= 0.999) {
            return packet;
        }

        return new EntityVelocityUpdateS2CPacket(
            packet.getEntityId(),
            new Vec3d(
                packet.getVelocityX() * s,
                packet.getVelocityY(),
                packet.getVelocityZ() * s
            )
        );
    }
}
