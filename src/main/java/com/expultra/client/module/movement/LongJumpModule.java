package com.expultra.client.module.movement;

import com.expultra.client.util.MoveUtils;
import com.expultra.client.util.TimerManager;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public final class LongJumpModule {
    public static final LongJumpModule INSTANCE = new LongJumpModule();

    private boolean enabled;
    private boolean autoReset;
    private boolean autoElytraSwap = true;
    private JumpSpeedMode jumpSpeedMode = JumpSpeedMode.DEFAULT;
    private int airTicks;
    private boolean hasJumped;
    private int elytraTicks;
    private int elytraState;
    private int swappedFromSlot = -1;
    private ItemStack swappedChestStack = ItemStack.EMPTY;

    private LongJumpModule() {
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
        if (!enabled) {
            TimerManager.INSTANCE.reset();
            airTicks = 0;
            hasJumped = false;
            elytraTicks = 0;
            elytraState = 0;
            restoreChestArmor(Minecraft.getInstance());
            swappedFromSlot = -1;
            swappedChestStack = ItemStack.EMPTY;
        }
    }

    public boolean isAutoReset() {
        return autoReset;
    }

    public void setAutoReset(boolean autoReset) {
        this.autoReset = autoReset;
    }

    public boolean isAutoElytraSwap() {
        return autoElytraSwap;
    }

    public void setAutoElytraSwap(boolean autoElytraSwap) {
        this.autoElytraSwap = autoElytraSwap;
    }

    public JumpSpeedMode getJumpSpeedMode() {
        return jumpSpeedMode;
    }

    public void cycleJumpSpeedMode() {
        JumpSpeedMode[] values = JumpSpeedMode.values();
        jumpSpeedMode = values[(jumpSpeedMode.ordinal() + 1) % values.length];
    }

    public void tick() {
        if (!enabled) {
            return;
        }

        if (jumpSpeedMode == JumpSpeedMode.ELYTRA) {
            tickElytraMode();
            return;
        }

        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) {
            return;
        }

        if (!MoveUtils.isMoving()) {
            setEnabled(false);
            return;
        }

        double baseSpeed = MoveUtils.getBaseSpeed();

        if (mc.player.onGround()) {
            if (!hasJumped) {
                mc.player.jumpFromGround();
                Vec3 motion = mc.player.getDeltaMovement();
                mc.player.setDeltaMovement(motion.x, 0.45D, motion.z);
                if (autoReset) {
                    applyLookDirectionMotion(mc, baseSpeed * 2.5D);
                } else {
                    MoveUtils.setMotion(baseSpeed * 2.5D);
                }
                TimerManager.INSTANCE.setSpeed(1.15F);
                hasJumped = true;
                airTicks = 0;
            } else {
                if (autoReset) {
                    hasJumped = false;
                    airTicks = 0;
                } else {
                    setEnabled(false);
                }
            }
            return;
        }

        if (!hasJumped) {
            return;
        }

        airTicks++;
        if (airTicks <= 10) {
            if (autoReset) {
                applyLookDirectionMotion(mc, baseSpeed * 2.0D);
            } else {
                MoveUtils.setMotion(baseSpeed * 2.0D);
            }
            TimerManager.INSTANCE.setSpeed(0.70F);
        } else if (airTicks <= 20) {
            if (autoReset) {
                applyLookDirectionMotion(mc, baseSpeed * 1.4D);
            } else {
                MoveUtils.setMotion(baseSpeed * 1.4D);
            }
            TimerManager.INSTANCE.setSpeed(0.85F);
        } else {
            if (autoReset) {
                applyLookDirectionMotion(mc, baseSpeed);
            } else {
                MoveUtils.setMotion(baseSpeed);
            }
            TimerManager.INSTANCE.reset();
        }

        if (mc.player.getDeltaMovement().y < 0.0D && airTicks < 18) {
            Vec3 motion = mc.player.getDeltaMovement();
            mc.player.setDeltaMovement(motion.x, motion.y * 0.85D, motion.z);
        }
    }

    public enum JumpSpeedMode {
        DEFAULT("Default"),
        ELYTRA("Elytra");

        private final String label;

        JumpSpeedMode(String label) {
            this.label = label;
        }

        public String label() {
            return label;
        }
    }

    private static void applyLookDirectionMotion(Minecraft mc, double speed) {
        if (mc.player == null) {
            return;
        }
        float yaw = mc.player.getYRot();
        double rad = Math.toRadians(yaw);
        double motionX = -Math.sin(rad) * speed;
        double motionZ = Math.cos(rad) * speed;
        mc.player.setDeltaMovement(motionX, mc.player.getDeltaMovement().y, motionZ);
    }

    private void tickElytraMode() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) {
            return;
        }

        if (mc.player.getItemBySlot(EquipmentSlot.CHEST).getItem() != Items.ELYTRA) {
            if (autoElytraSwap && !tryEquipElytraFromInventory(mc)) {
                setEnabled(false);
                return;
            }
        }

        if (mc.player.getItemBySlot(EquipmentSlot.CHEST).getItem() != Items.ELYTRA) {
            setEnabled(false);
            return;
        }

        if (!MoveUtils.isMoving()) {
            setEnabled(false);
            return;
        }

        elytraTicks++;
        switch (elytraState) {
            case 0:
                if (mc.player.onGround()) {
                    mc.player.jumpFromGround();
                    elytraState = 1;
                    elytraTicks = 0;
                }
                break;
            case 1:
                if (elytraTicks == 1) {
                    mc.player.connection.send(new ServerboundPlayerCommandPacket(
                            mc.player,
                            ServerboundPlayerCommandPacket.Action.START_FALL_FLYING
                    ));
                    elytraState = 2;
                    elytraTicks = 0;
                }
                break;
            case 2:
                if (elytraTicks == 1) {
                    double baseSpeed = MoveUtils.getBaseSpeed();
                    Vec3 motion = mc.player.getDeltaMovement();
                    mc.player.setDeltaMovement(motion.x, 0.42D, motion.z);
                    applyLookDirectionMotion(mc, baseSpeed * 4.5D);
                    TimerManager.INSTANCE.setSpeed(1.35F);
                    elytraState = 3;
                    elytraTicks = 0;
                }
                break;
            case 3:
                double currentHorizontal = Math.hypot(mc.player.getDeltaMovement().x, mc.player.getDeltaMovement().z);
                if (currentHorizontal > 0.01D) {
                    applyLookDirectionMotion(mc, currentHorizontal);
                }
                if (elytraTicks == 5) {
                    TimerManager.INSTANCE.setSpeed(0.65F);
                }
                if (elytraTicks > 5 && elytraTicks < 20 && mc.player.getDeltaMovement().y < 0.0D) {
                    Vec3 currentMotion = mc.player.getDeltaMovement();
                    mc.player.setDeltaMovement(currentMotion.x, currentMotion.y * 0.91D, currentMotion.z);
                }
                if (mc.player.onGround() || elytraTicks >= 25) {
                    restoreChestArmor(mc);
                    if (autoReset) {
                        elytraTicks = 0;
                        elytraState = 0;
                        TimerManager.INSTANCE.reset();
                    } else {
                        setEnabled(false);
                    }
                }
                break;
            default:
                elytraState = 0;
                elytraTicks = 0;
                break;
        }
    }

    private boolean tryEquipElytraFromInventory(Minecraft mc) {
        if (mc.player == null) {
            return false;
        }
        Inventory inv = mc.player.getInventory();
        int slot = -1;
        for (int i = 0; i < inv.getContainerSize(); i++) {
            if (inv.getItem(i).is(Items.ELYTRA)) {
                slot = i;
                break;
            }
        }
        if (slot < 0) {
            return false;
        }

        ItemStack currentChest = mc.player.getItemBySlot(EquipmentSlot.CHEST).copy();
        ItemStack elytra = inv.getItem(slot).copy();
        inv.setItem(slot, currentChest);
        mc.player.setItemSlot(EquipmentSlot.CHEST, elytra);
        swappedFromSlot = slot;
        swappedChestStack = currentChest;
        return true;
    }

    private void restoreChestArmor(Minecraft mc) {
        if (mc == null || mc.player == null) {
            return;
        }
        if (swappedFromSlot < 0) {
            return;
        }
        Inventory inv = mc.player.getInventory();
        if (swappedFromSlot >= inv.getContainerSize()) {
            swappedFromSlot = -1;
            swappedChestStack = ItemStack.EMPTY;
            return;
        }

        ItemStack chestNow = mc.player.getItemBySlot(EquipmentSlot.CHEST).copy();
        if (chestNow.is(Items.ELYTRA)) {
            mc.player.setItemSlot(EquipmentSlot.CHEST, swappedChestStack.copy());
            inv.setItem(swappedFromSlot, chestNow);
        }
        swappedFromSlot = -1;
        swappedChestStack = ItemStack.EMPTY;
    }
}
