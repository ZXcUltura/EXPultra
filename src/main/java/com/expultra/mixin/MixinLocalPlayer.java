package com.expultra.mixin;

import com.expultra.client.module.movement.SpeedModule;
import com.expultra.client.util.RotationManager;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = LocalPlayer.class, remap = false)
public class MixinLocalPlayer {

    @Inject(method = "tick()V", at = @At("HEAD"), remap = false)
    private void onTickHead(CallbackInfo ci) {
        LocalPlayer player = (LocalPlayer) (Object) this;

        SpeedModule.INSTANCE.tick();

        if (RotationManager.INSTANCE.isRotating()) {
            player.yHeadRot = RotationManager.INSTANCE.getYaw();
            player.yHeadRotO = RotationManager.INSTANCE.getPrevYaw();

            player.setXRot(RotationManager.INSTANCE.getPitch());
            player.xRotO = RotationManager.INSTANCE.getPrevPitch();
        }
    }
}
