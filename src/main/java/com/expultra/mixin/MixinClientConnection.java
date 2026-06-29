package com.expultra.mixin;

import com.expultra.client.module.combat.KillAuraModule;
import com.expultra.client.module.movement.NoFallModule;
import com.expultra.client.util.RotationManager;
import net.minecraft.client.Minecraft;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerInputPacket;
import net.minecraft.world.entity.player.Input;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = Connection.class, remap = false)
public class MixinClientConnection {
    private static final ThreadLocal<Boolean> EXPULTRA$INPUT_REDIRECT = ThreadLocal.withInitial(() -> false);

    @Inject(method = "send(Lnet/minecraft/network/protocol/Packet;)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void onSendPacket(Packet<?> packet, CallbackInfo ci) {
        if (!EXPULTRA$INPUT_REDIRECT.get()) {
            if (tryRewriteInputPacket(packet, ci)) {
                return;
            }
        }
        handlePre(packet);
    }

    @Inject(method = "send(Lnet/minecraft/network/protocol/Packet;)V", at = @At("TAIL"), remap = false)
    private void onSendPacketPost(Packet<?> packet, CallbackInfo ci) {
        handlePost(packet);
    }

    private static void handlePre(Packet<?> packet) {
        if (packet instanceof ServerboundMovePlayerPacket movePacket) {
            KillAuraModule.INSTANCE.onPreMovePacket(movePacket);
            if (NoFallModule.INSTANCE.isEnabled()) {
                NoFallModule.INSTANCE.handlePacket(movePacket);
            }
        }
    }

    private static void handlePost(Packet<?> packet) {
        if (packet instanceof ServerboundMovePlayerPacket movePacket) {
            KillAuraModule.INSTANCE.onPostMovePacketSent(movePacket);
        }
    }

    private boolean tryRewriteInputPacket(Packet<?> packet, CallbackInfo ci) {
        if (!(packet instanceof ServerboundPlayerInputPacket inputPacket)) {
            return false;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || !RotationManager.INSTANCE.isRotating()) {
            return false;
        }

        Input raw = inputPacket.input();
        float forward = (raw.forward() ? 1.0F : 0.0F) + (raw.backward() ? -1.0F : 0.0F);
        float left = (raw.left() ? 1.0F : 0.0F) + (raw.right() ? -1.0F : 0.0F);

        boolean[] keys = RotationManager.getCorrectedKeyFlags(
                forward,
                left,
                mc.player.getYRot(),
                RotationManager.INSTANCE.getYaw()
        );

        Input corrected = new Input(
                keys[0], // W
                keys[1], // S
                keys[2], // A
                keys[3], // D
                raw.jump(),
                raw.shift(),
                raw.sprint()
        );

        EXPULTRA$INPUT_REDIRECT.set(true);
        try {
            ((Connection) (Object) this).send(new ServerboundPlayerInputPacket(corrected));
        } finally {
            EXPULTRA$INPUT_REDIRECT.set(false);
        }
        ci.cancel();
        return true;
    }
}
