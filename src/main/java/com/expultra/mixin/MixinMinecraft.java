package com.expultra.mixin;

import com.expultra.client.util.TimerManager;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = Minecraft.class, remap = false)
public class MixinMinecraft {

    @Shadow
    private DeltaTracker.Timer deltaTracker;

    @Inject(method = "runTick(Z)V", at = @At("HEAD"), remap = false)
    private void onRunTickHead(boolean renderTick, CallbackInfo ci) {
        float safeSpeed = TimerManager.INSTANCE.getCurrentSpeed();
        ((TimerAccessor) this.deltaTracker).setMsPerTick(50.0F / safeSpeed);
    }
}
