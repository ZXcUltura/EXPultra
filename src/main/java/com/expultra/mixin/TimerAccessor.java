package com.expultra.mixin;

import net.minecraft.client.DeltaTracker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(DeltaTracker.Timer.class)
public interface TimerAccessor {
    @Accessor("msPerTick")
    void setMsPerTick(float msPerTick);

    @Accessor("msPerTick")
    float getMsPerTick();
}
