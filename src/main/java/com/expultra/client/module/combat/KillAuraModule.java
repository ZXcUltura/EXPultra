package com.expultra.client.module.combat;

import com.expultra.mixin.ServerboundMovePlayerPacketAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public final class KillAuraModule {
    public static final KillAuraModule INSTANCE = new KillAuraModule();

    private boolean enabled;
    private AttackMode attackMode = AttackMode.SINGLE;
    private double range = 3.2D;
    private double hitsPerSecond = 8.0D;
    private boolean autoCpsByWeapon = true;
    private RotationMode rotationMode = RotationMode.SMOOTH;
    private HitTiming hitTiming = HitTiming.PRE;
    private HitboxPart hitboxPart = HitboxPart.CHEST;
    private int hitChance = 85;
    private boolean fixedMovement = true;
    private boolean circleStrafe = false;
    private double circleRadius = 2.2D;
    private double circleSpeed = 0.22D;
    private int circleDirection = 1;
    private LivingEntity currentTarget;
    private final RotationManager rotationManager = new RotationManager();
    private long lastHitMs;
    private double predictionTicks = 1.5D;
    private Vec3 hitboxOffset = Vec3.ZERO;

    private int switchIndex;
    private long lastSwitchMs;
    private final List<LivingEntity> queuedPostTargets = new ArrayList<>();

    private KillAuraModule() {}

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
        if (!enabled) {
            currentTarget = null;
            hitboxOffset = Vec3.ZERO;
            queuedPostTargets.clear();
            rotationManager.clear();
        }
    }

    public double getRange() {
        return range;
    }

    public void setRange(double range) {
        this.range = Math.max(2.0D, Math.min(range, 6.0D));
    }

    public AttackMode getAttackMode() {
        return attackMode;
    }

    public void cycleAttackMode() {
        attackMode = attackMode.next();
    }

    public double getHitsPerSecond() {
        return hitsPerSecond;
    }

    public void setHitsPerSecond(double hitsPerSecond) {
        this.hitsPerSecond = Math.max(1.0D, Math.min(hitsPerSecond, 20.0D));
    }

    public double getCps() {
        return hitsPerSecond;
    }

    public void setCps(double cps) {
        setHitsPerSecond(cps);
    }

    public boolean isAutoCpsByWeapon() {
        return autoCpsByWeapon;
    }

    public void setAutoCpsByWeapon(boolean autoCpsByWeapon) {
        this.autoCpsByWeapon = autoCpsByWeapon;
    }

    public RotationMode getRotationMode() {
        return rotationMode;
    }

    public void cycleRotationMode() {
        rotationMode = rotationMode.next();
    }

    public HitTiming getHitTiming() {
        return hitTiming;
    }

    public void cycleHitTiming() {
        hitTiming = hitTiming.next();
    }

    public HitboxPart getHitboxPart() {
        return hitboxPart;
    }

    public void cycleHitboxPart() {
        hitboxPart = hitboxPart.next();
    }

    public int getHitChance() {
        return hitChance;
    }

    public void setHitChance(int hitChance) {
        this.hitChance = Math.max(1, Math.min(hitChance, 100));
    }

    public boolean isFixedMovement() {
        return fixedMovement;
    }

    public void setFixedMovement(boolean fixedMovement) {
        this.fixedMovement = fixedMovement;
    }

    public double getPredictionTicks() {
        return predictionTicks;
    }

    public void setPredictionTicks(double predictionTicks) {
        this.predictionTicks = Math.max(0.0D, Math.min(predictionTicks, 6.0D));
    }

    public boolean isCircleStrafe() {
        return circleStrafe;
    }

    public void setCircleStrafe(boolean circleStrafe) {
        this.circleStrafe = circleStrafe;
    }

    public double getCircleRadius() {
        return circleRadius;
    }

    public void setCircleRadius(double circleRadius) {
        this.circleRadius = Math.max(1.2D, Math.min(circleRadius, 5.0D));
    }

    public double getCircleSpeed() {
        return circleSpeed;
    }

    public void setCircleSpeed(double circleSpeed) {
        this.circleSpeed = Math.max(0.05D, Math.min(circleSpeed, 0.45D));
    }

    public int getCircleDirection() {
        return circleDirection;
    }

    public void toggleCircleDirection() {
        this.circleDirection = -this.circleDirection;
    }

    public LivingEntity getCurrentTarget() {
        return currentTarget;
    }

    public float getTargetYaw() {
        return rotationManager.getTargetYaw();
    }

    public float getTargetPitch() {
        return rotationManager.getTargetPitch();
    }

    public boolean hasSpoofRotation() {
        return rotationManager.hasSpoofRotation(enabled);
    }

    public float getSpoofYaw() {
        return rotationManager.getSpoofYaw();
    }

    public float getSpoofPitch() {
        return rotationManager.getSpoofPitch();
    }

    public void applyToMovePacket(ServerboundMovePlayerPacket packet) {
        if (!hasSpoofRotation()) {
            return;
        }
        rotationManager.applyToMovePacket(packet);

        if (!queuedPostTargets.isEmpty()) {
            Minecraft mc = Minecraft.getInstance();
            for (LivingEntity target : queuedPostTargets) {
                attackTarget(mc, target);
            }
            queuedPostTargets.clear();
        }
    }

    public void onPreMovePacket(ServerboundMovePlayerPacket packet) {
        applyToMovePacket(packet);
    }

    public void onPostMovePacketSent(ServerboundMovePlayerPacket packet) {
        if (!enabled) {
            return;
        }
        rotationManager.reset();
    }

    public void tick() {
        if (!enabled) {
            currentTarget = null;
            return;
        }

        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) {
            currentTarget = null;
            hitboxOffset = Vec3.ZERO;
            queuedPostTargets.clear();
            rotationManager.clear();
            return;
        }

        List<LivingEntity> candidates = collectCandidates(mc);
        List<LivingEntity> targets = selectTargets(candidates);
        currentTarget = targets.isEmpty() ? null : targets.get(0);

        if (currentTarget != null) {
            if (rotationMode == RotationMode.OFF) {
                rotationManager.clear();
                com.expultra.client.util.RotationManager.INSTANCE.reset();
            } else {
                rotationManager.updateForTarget(mc.player, currentTarget, hitboxPart, predictionTicks, hitboxOffset, rotationMode, fixedMovement);
                com.expultra.client.util.RotationManager.INSTANCE.setRotations(rotationManager.getSpoofYaw(), rotationManager.getSpoofPitch());
            }
            applyVisualRotations(mc.player);
            applyCircleStrafe(mc);
            processHitTiming(mc, targets);
        } else {
            hitboxOffset = Vec3.ZERO;
            queuedPostTargets.clear();
            rotationManager.clear();
            com.expultra.client.util.RotationManager.INSTANCE.reset();
        }
    }

    private List<LivingEntity> collectCandidates(Minecraft mc) {
        double r = range;
        AABB scanBox = mc.player.getBoundingBox().inflate(r, r * 0.75D, r);
        List<LivingEntity> entities = mc.level.getEntitiesOfClass(LivingEntity.class, scanBox, living ->
                living != mc.player
                        && living.isAlive()
                        && !living.isRemoved()
                        && !living.isSpectator()
                        && !(living instanceof ArmorStand)
        );
        entities.sort(Comparator.comparingDouble(mc.player::distanceToSqr));
        return entities;
    }

    private List<LivingEntity> selectTargets(List<LivingEntity> candidates) {
        if (candidates.isEmpty()) {
            return List.of();
        }

        return switch (attackMode) {
            case SINGLE -> List.of(candidates.get(0));
            case SWITCH -> List.of(selectSwitchTarget(candidates));
            case MULTI -> candidates.subList(0, Math.min(3, candidates.size()));
        };
    }

    private LivingEntity selectSwitchTarget(List<LivingEntity> candidates) {
        long now = System.currentTimeMillis();
        if (now - lastSwitchMs > 550L) {
            lastSwitchMs = now;
            switchIndex = (switchIndex + 1) % candidates.size();
        } else if (switchIndex >= candidates.size()) {
            switchIndex = 0;
        }
        return candidates.get(switchIndex);
    }

    private void processHitTiming(Minecraft mc, List<LivingEntity> targets) {
        if (targets.isEmpty()) {
            return;
        }

        boolean shouldPost = switch (hitTiming) {
            case PRE -> false;
            case POST -> true;
            case SMART -> currentTarget != null && !hasLineOfSightToTarget(mc.player, currentTarget, rotationManager.getSpoofYaw(), rotationManager.getSpoofPitch(), 3.0D);
        };

        if (shouldPost) {
            queuedPostTargets.clear();
            queuedPostTargets.addAll(targets);
            return;
        }

        for (LivingEntity target : targets) {
            attackTarget(mc, target);
        }
    }

    private void attackTarget(Minecraft mc, LivingEntity target) {
        if (mc.player == null || mc.gameMode == null || target == null || !target.isAlive()) {
            return;
        }

        double maxAttackDistance = 3.0D;
        if (mc.player.distanceTo(target) > maxAttackDistance) {
            return;
        }

        if (!hasSpoofRotation() || !isSpoofRaytraceOnTarget(mc.player, target, rotationManager.getSpoofYaw(), rotationManager.getSpoofPitch(), maxAttackDistance)) {
            return;
        }
        if (!rotationManager.isWithinAngleToTarget(4.0F, 4.0F)) {
            return;
        }
        if (!hasLineOfSightToTarget(mc.player, target, rotationManager.getSpoofYaw(), rotationManager.getSpoofPitch(), maxAttackDistance)) {
            return;
        }
        if (mc.player.getAttackStrengthScale(0.5F) < 0.92F) {
            return;
        }
        if (ThreadLocalRandom.current().nextInt(1, 101) > hitChance) {
            return;
        }

        long now = System.currentTimeMillis();
        double cps = Math.max(1.0D, getEffectiveCps(mc.player.getMainHandItem()));
        long delay = (long) (1000.0D / cps);
        if (now - lastHitMs < delay) {
            return;
        }

        float[] instantRotations = calculateAimRotations(mc.player, target, hitboxPart, predictionTicks, hitboxOffset);
        if (mc.getConnection() != null) {
            mc.getConnection().send(new ServerboundMovePlayerPacket.Rot(
                    instantRotations[0],
                    instantRotations[1],
                    mc.player.onGround(),
                    mc.player.horizontalCollision
            ));
        }
        float[] visualRotations = RotationManager.updateRotations(
                mc.player.yHeadRot,
                mc.player.getXRot(),
                instantRotations[0],
                instantRotations[1],
                45.0F
        );
        com.expultra.client.util.RotationManager.INSTANCE.setRotations(visualRotations[0], visualRotations[1]);

        // Pre-update attack flow: attack first, then local hand swing animation.
        mc.gameMode.attack(mc.player, target);
        mc.player.swing(InteractionHand.MAIN_HAND);
        mc.particleEngine.createTrackingEmitter(target, ParticleTypes.CRIT);
        hitboxOffset = randomHitboxOffset(target.getBoundingBox());
        lastHitMs = now;
    }

    private void applyVisualRotations(LivingEntity player) {
        if (!hasSpoofRotation() || rotationMode == RotationMode.OFF) {
            return;
        }

        player.setYBodyRot(rotationManager.getSpoofYaw());
        player.setYHeadRot(rotationManager.getSpoofYaw());
    }

    private void applyCircleStrafe(Minecraft mc) {
        if (!circleStrafe || currentTarget == null || mc.player == null) {
            return;
        }

        double dx = mc.player.getX() - currentTarget.getX();
        double dz = mc.player.getZ() - currentTarget.getZ();
        double dist = Math.sqrt(dx * dx + dz * dz);
        if (dist < 0.001D) {
            return;
        }

        double tangentialX = -dz / dist;
        double tangentialZ = dx / dist;
        tangentialX *= circleDirection;
        tangentialZ *= circleDirection;

        double radialError = dist - circleRadius;
        double radialX = dx / dist;
        double radialZ = dz / dist;

        double vx = tangentialX * circleSpeed - radialX * radialError * 0.10D;
        double vz = tangentialZ * circleSpeed - radialZ * radialError * 0.10D;

        Vec3 vel = mc.player.getDeltaMovement();
        mc.player.setDeltaMovement(vx, vel.y, vz);
    }

    private double getEffectiveCps(ItemStack mainHand) {
        if (!autoCpsByWeapon || mainHand == null) {
            return hitsPerSecond;
        }

        String id = String.valueOf(mainHand.getItem());
        if (id.contains("sword")) return 1.6D;
        if (id.contains("axe")) return 1.0D;
        if (id.contains("trident")) return 1.1D;
        if (id.contains("mace")) return 0.7D;
        if (id.contains("pickaxe")) return 1.2D;
        if (id.contains("shovel")) return 1.0D;
        return 4.0D;
    }

    private static boolean isSpoofRaytraceOnTarget(LivingEntity player, LivingEntity target, float yaw, float pitch, double reach) {
        Vec3 start = player.getEyePosition();
        Vec3 direction = Vec3.directionFromRotation(pitch, yaw).normalize();
        Vec3 end = start.add(direction.scale(reach));
        AABB targetBox = target.getBoundingBox();
        return targetBox.clip(start, end).isPresent();
    }

    private static boolean hasLineOfSightToTarget(LivingEntity player, LivingEntity target, float yaw, float pitch, double reach) {
        if (player.level() == null) {
            return false;
        }
        Vec3 start = player.getEyePosition();
        Vec3 direction = Vec3.directionFromRotation(pitch, yaw).normalize();
        Vec3 end = start.add(direction.scale(reach));
        ClipContext context = new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player);
        BlockHitResult blockHit = player.level().clip(context);
        if (blockHit.getType() != HitResult.Type.BLOCK) {
            return true;
        }
        AABB targetBox = target.getBoundingBox();
        return targetBox.clip(start, blockHit.getLocation()).isPresent();
    }

    public static float[] calculateAimRotations(LivingEntity player, LivingEntity target, HitboxPart part, double predictTicks, Vec3 dynamicOffset) {
        return RotationManager.calculateAimRotations(player, target, part, predictTicks, dynamicOffset);
    }

    private static Vec3 randomHitboxOffset(AABB box) {
        double widthX = Math.max(0.01D, box.getXsize());
        double widthZ = Math.max(0.01D, box.getZsize());
        double height = Math.max(0.01D, box.getYsize());

        double ox = ThreadLocalRandom.current().nextDouble(-widthX * 0.20D, widthX * 0.20D);
        double oy = ThreadLocalRandom.current().nextDouble(-height * 0.10D, height * 0.10D);
        double oz = ThreadLocalRandom.current().nextDouble(-widthZ * 0.20D, widthZ * 0.20D);
        return new Vec3(ox, oy, oz);
    }

    public enum AttackMode {
        SINGLE("Single"),
        SWITCH("Switch"),
        MULTI("Multi");

        private final String label;

        AttackMode(String label) {
            this.label = label;
        }

        public String label() {
            return label;
        }

        private AttackMode next() {
            AttackMode[] values = values();
            return values[(this.ordinal() + 1) % values.length];
        }
    }

    public enum RotationMode {
        OFF("Off"),
        NORMAL("Normal"),
        SMOOTH("Smooth");

        private final String label;

        RotationMode(String label) {
            this.label = label;
        }

        public String label() {
            return label;
        }

        private RotationMode next() {
            RotationMode[] values = values();
            return values[(this.ordinal() + 1) % values.length];
        }
    }

    public enum HitTiming {
        PRE("Pre"),
        POST("Post"),
        SMART("Smart");

        private final String label;

        HitTiming(String label) {
            this.label = label;
        }

        public String label() {
            return label;
        }

        private HitTiming next() {
            HitTiming[] values = values();
            return values[(this.ordinal() + 1) % values.length];
        }
    }

    public enum HitboxPart {
        HEAD("Head"),
        CHEST("Chest"),
        LEGS("Legs"),
        CENTER("Center");

        private final String label;

        HitboxPart(String label) {
            this.label = label;
        }

        public String label() {
            return label;
        }

        private HitboxPart next() {
            HitboxPart[] values = values();
            return values[(this.ordinal() + 1) % values.length];
        }
    }
}
