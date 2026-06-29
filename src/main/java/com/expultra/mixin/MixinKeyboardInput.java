package com.expultra.mixin;

import com.expultra.client.module.movement.LegitStrafeModule;
import com.expultra.client.util.RotationManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.ClientInput;
import net.minecraft.world.phys.Vec2;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ClientInput.class, remap = false)
public abstract class MixinKeyboardInput {
    @Shadow
    protected Vec2 moveVector;

    @Inject(method = "tick()V", at = @At("TAIL"), remap = false)
    private void onTickTail(CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            return;
        }

        Vec2 move = this.moveVector;
        if (LegitStrafeModule.INSTANCE.isEnabled()) {
            move = LegitStrafeModule.INSTANCE.apply(move.y, move.x, mc.player.getYRot());
        }

        if (RotationManager.INSTANCE.isRotating()) {
            float[] corrected = com.expultra.client.module.combat.RotationManager.getMovementCorrected(
                    move.y,
                    move.x,
                    mc.player.getYRot(),
                    RotationManager.INSTANCE.getYaw()
            );
            move = new Vec2(corrected[1], corrected[0]);
        }

        this.moveVector = move;
    }
}
