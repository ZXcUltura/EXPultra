package com.expultra.mixin;

import com.expultra.client.util.RotationManager;
import com.expultra.client.module.visual.ChamsModule;
import com.mojang.blaze3d.opengl.GlStateManager;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = LivingEntityRenderer.class, remap = false)
public abstract class MixinLivingEntityRenderer<T extends LivingEntity> {
    @Unique
    private static final ThreadLocal<Boolean> EXPULTRA$CHAMS_ACTIVE = ThreadLocal.withInitial(() -> false);

    @Inject(
            method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V",
            at = @At("HEAD"),
            remap = false
    )
    private void onExtractRenderStateHead(T entity, LivingEntityRenderState state, float partialTicks, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        if (entity != mc.player || !RotationManager.INSTANCE.isRotating()) {
            return;
        }

        float targetYaw = RotationManager.INSTANCE.getYaw();
        entity.yHeadRot = targetYaw;
        entity.yHeadRotO = targetYaw;

        float bodyYaw = entity.getViewYRot(partialTicks);
        entity.yBodyRot = bodyYaw;
        entity.yBodyRotO = bodyYaw;
    }

    @Inject(
            method = "submit(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/CameraRenderState;)V",
            at = @At("HEAD"),
            remap = false
    )
    private void onRenderHead(
            LivingEntityRenderState state,
            PoseStack matrixStack,
            SubmitNodeCollector collector,
            CameraRenderState cameraRenderState,
            CallbackInfo ci
    ) {
        ChamsModule chams = ChamsModule.INSTANCE;
        if (!chams.shouldApply(state.entityType, state.isInvisible)) {
            EXPULTRA$CHAMS_ACTIVE.set(false);
            return;
        }

        GlStateManager._disableDepthTest();
        EXPULTRA$CHAMS_ACTIVE.set(true);
    }

    @Inject(
            method = "submit(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/CameraRenderState;)V",
            at = @At("TAIL"),
            remap = false
    )
    private void onRenderTail(
            LivingEntityRenderState state,
            PoseStack matrixStack,
            SubmitNodeCollector collector,
            CameraRenderState cameraRenderState,
            CallbackInfo ci
    ) {
        if (!EXPULTRA$CHAMS_ACTIVE.get()) {
            return;
        }
        GlStateManager._enableDepthTest();
        EXPULTRA$CHAMS_ACTIVE.set(false);
    }
}
