package com.expultra.mixin;

import net.minecraft.network.protocol.game.ServerboundPlayerInputPacket;
import net.minecraft.world.entity.player.Input;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = ServerboundPlayerInputPacket.class, remap = false)
public interface ServerboundPlayerInputPacketAccessor {
    @Mutable
    @Accessor("input")
    void setInput(Input input);
}
