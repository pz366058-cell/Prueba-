package com.example.aimassist;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.MathHelper;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.input.Keyboard;

import java.util.Comparator;
import java.util.List;
import java.util.Random;

public class AimAssistModule {
    public static AimAssistModule instance;

    private final Minecraft mc = Minecraft.getMinecraft();
    private final Random random = new Random();

    private float lastShakeYaw = 0.0f;
    private float lastShakePitch = 0.0f;

    private EntityLivingBase focusedTarget = null;
    private EntityLivingBase lockedTarget = null;
    private int lockedTicksRemaining = 0;

    public AimAssistModule() {
        instance = this;
    }

    public String getFocusedTargetName() {
        return (focusedTarget != null && isValidFocusTarget(focusedTarget))
                ? focusedTarget.getName()
                : null;
    }

    public void clearFocus() {
        focusedTarget = null;
        lockedTarget = null;
        lockedTicksRemaining = 0;
        sendStatus("§eFocus limpiado.");
    }

    @SubscribeEvent
    public void onAttackEntity(AttackEntityEvent event) {
        if (event.entityPlayer != mc.thePlayer) return;
        if (!AimConfig.focusTarget) return;

        if (event.target instanceof EntityLivingBase) {
            EntityLivingBase hitEntity = (EntityLivingBase) event.target;
            if (isValidFocusTarget(hitEntity)) {
                focusedTarget = hitEntity;
                lockedTarget = hitEntity;
                lockedTicksRemaining = AimConfig.stickyTicks;
            }
        }
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (mc.thePlayer == null || mc.theWorld == null) return;

        if (lastShakeYaw != 0.0f || lastShakePitch != 0.0f) {
            mc.thePlayer.rotationYaw -= lastShakeYaw;
            mc.thePlayer.rotationPitch = MathHelper.clamp_float(
                    mc.thePlayer.rotationPitch - lastShakePitch,
                    -90.0f,
                    90.0f
            );
            lastShakeYaw = 0.0f;
            lastShakePitch = 0.0f;
        }

        if (!AimConfig.focusTarget) {
            focusedTarget = null;
        }

        if (AimAssistMod.toggleKey.isPressed()) {
            AimConfig.enabled = !AimConfig.enabled;
            ConfigManager.save();
        }

        if (AimAssistMod.configKey.isPressed() && mc.currentScreen == null) {
            if (Keyboard.isKeyDown(Keyboard.KEY_LSHIFT)) {
                AimConfig.menuEnabled = true;
            }
            if (AimConfig.menuEnabled) {
                mc.displayGuiScreen(new AimConfigGui(null));
            }
        }

        if (AimAssistMod.friendKey.isPressed() && mc.currentScreen == null) {
            toggleFriendUnderCrosshair();
        }

        if (AimAssistMod.clearFocusKey.isPressed() && mc.currentScreen == null) {
            clearFocus();
        }

        if (!AimConfig.enabled || mc.currentScreen != null) return;

        if (AimConfig.onlyWhileAttacking && !mc.gameSettings.keyBindAttack.isKeyDown()) {
            return;
        }

        EntityLivingBase target = findBestTarget();
        if (target == null) return;

        boolean isFocused = (AimConfig.focusTarget && target == focusedTarget);

        float[] rotations = getRotationsToEntity(target);
        float yawDiff = MathHelper.wrapAngleTo180_float(rotations[0] - mc.thePlayer.rotationYaw);
        float pitchDiff = MathHelper.wrapAngleTo180_float(rotations[1] - mc.thePlayer.rotationPitch);

        if (!isFocused && Math.abs(yawDiff) > AimConfig.fovLimit) return;

        float yawStep = 0.0f;
        float pitchStep = 0.0f;

        if (Math.abs(yawDiff) > AimConfig.deadzoneYaw) {
            float jitterYaw = (random.nextFloat() * 2.0f - 1.0f) * AimConfig.jitterAmount;
            yawStep = MathHelper.clamp_float(yawDiff, -AimConfig.speedYaw, AimConfig.speedYaw) + jitterYaw;
        }

        if (Math.abs(pitchDiff) > AimConfig.deadzonePitch) {
            float jitterPitch = (random.nextFloat() * 2.0f - 1.0f) * (AimConfig.jitterAmount * 0.6f);
            pitchStep = MathHelper.clamp_float(pitchDiff, -AimConfig.speedPitch, AimConfig.speedPitch) + jitterPitch;
        }

        mc.thePlayer.rotationYaw += yawStep;
        mc.thePlayer.rotationPitch = MathHelper.clamp_float(
                mc.thePlayer.rotationPitch + pitchStep,
                -90.0f,
                90.0f
        );

        if (AimConfig.cameraShake) {
            float shakeY = (random.nextFloat() * 2.0f - 1.0f) * AimConfig.shakeYaw;
            float shakeP = (random.nextFloat() * 2.0f - 1.0f) * AimConfig.shakePitch;

            mc.thePlayer.rotationYaw += shakeY;
            mc.thePlayer.rotationPitch = MathHelper.clamp_float(
                    mc.thePlayer.rotationPitch + shakeP,
                    -90.0f,
                    90.0f
            );

            lastShakeYaw = shakeY;
            lastShakePitch = shakeP;
        }
    }

    private void toggleFriendUnderCrosshair() {
        if (mc.objectMouseOver == null || !(mc.objectMouseOver.entityHit instanceof EntityPlayer)) {
            sendStatus("§eApunta a un jugador para agregar o quitar de amigos.");
            return;
        }

        EntityPlayer target = (EntityPlayer) mc.objectMouseOver.entityHit;
        String name = target.getName();

        if (AimConfig.isFriend(name)) {
            AimConfig.removeFriend(name);
            sendStatus("§cAmigo eliminado: §f" + name);
        } else {
            AimConfig.addFriend(name);
            sendStatus("§aAmigo agregado: §f" + name);
        }
    }

    private void sendStatus(String message) {
        if (mc.thePlayer != null) {
            mc.thePlayer.addChatMessage(new ChatComponentText(message));
        }
    }

    private EntityLivingBase findBestTarget() {
        if (AimConfig.focusTarget && focusedTarget != null) {
            if (isValidFocusTarget(focusedTarget)) {
                return focusedTarget;
            }
            focusedTarget = null;
        }

        if (lockedTarget != null && isValidTarget(lockedTarget)
                && mc.thePlayer.getDistanceToEntity(lockedTarget) <= AimConfig.range + 0.5) {
            float[] rot = getRotationsToEntity(lockedTarget);
            float yawDiff = Math.abs(MathHelper.wrapAngleTo180_float(rot[0] - mc.thePlayer.rotationYaw));
            if (yawDiff <= AimConfig.fovLimit) {
                lockedTicksRemaining = AimConfig.stickyTicks;
                return lockedTarget;
            }
        }

        if (lockedTicksRemaining > 0) {
            lockedTicksRemaining--;
            if (lockedTarget != null && isValidTarget(lockedTarget)) {
                return lockedTarget;
            }
        }

        List<Entity> candidates = mc.theWorld.loadedEntitiesWithinAABBExcludingEntity(
                mc.thePlayer,
                mc.thePlayer.getEntityBoundingBox().expand(AimConfig.range, AimConfig.range, AimConfig.range)
        );

        EntityLivingBase best = candidates.stream()
                .filter(e -> e instanceof EntityLivingBase)
                .map(e -> (EntityLivingBase) e)
                .filter(this::isValidTarget)
                .min(Comparator.comparingDouble(this::getTargetScore))
                .orElse(null);

        if (best != null) {
            lockedTarget = best;
            lockedTicksRemaining = AimConfig.stickyTicks;
        } else {
            lockedTarget = null;
        }
        return best;
    }

    private boolean isValidFocusTarget(EntityLivingBase entity) {
        if (entity == null || entity == mc.thePlayer || entity.isDead || !entity.isEntityAlive()) {
            return false;
        }
        if (entity.worldObj != mc.theWorld) {
            return false;
        }
        if (AimConfig.onlyPlayers && !(entity instanceof EntityPlayer)) {
            return false;
        }
        if (entity instanceof EntityPlayer && AimConfig.ignoreFriends) {
            if (AimConfig.isFriend(entity.getName()) || mc.thePlayer.isOnSameTeam(entity)) {
                return false;
            }
        }
        return mc.thePlayer.getDistanceToEntity(entity) <= AimConfig.focusMaxRange;
    }

    private boolean isValidTarget(EntityLivingBase entity) {
        if (entity == mc.thePlayer || !entity.isEntityAlive() || entity.isInvisible()) {
            return false;
        }
        if (AimConfig.onlyPlayers && !(entity instanceof EntityPlayer)) {
            return false;
        }
        if (entity instanceof EntityPlayer) {
            String playerName = entity.getName();
            if (AimConfig.ignoreFriends && AimConfig.isFriend(playerName)) {
                return false;
            }
            if (AimConfig.ignoreFriends && mc.thePlayer.isOnSameTeam(entity)) {
                return false;
            }
        }
        return mc.thePlayer.canEntityBeSeen(entity);
    }

    private double getTargetScore(EntityLivingBase entity) {
        double dist = getDistanceToHitbox(entity);
        float[] rot = getRotationsToEntity(entity);
        double yawDiff = Math.abs(MathHelper.wrapAngleTo180_float(rot[0] - mc.thePlayer.rotationYaw));
        double pitchDiff = Math.abs(MathHelper.wrapAngleTo180_float(rot[1] - mc.thePlayer.rotationPitch));
        double angle = Math.sqrt(yawDiff * yawDiff + pitchDiff * pitchDiff);
        return dist + (angle * 0.04 * AimConfig.angleWeight);
    }

    private double getDistanceToHitbox(Entity target) {
        double eyeX = mc.thePlayer.posX;
        double eyeY = mc.thePlayer.posY + mc.thePlayer.getEyeHeight();
        double eyeZ = mc.thePlayer.posZ;

        float border = target.getCollisionBorderSize();
        AxisAlignedBB box = target.getEntityBoundingBox().expand(border, border, border);

        double closestX = MathHelper.clamp_double(eyeX, box.minX, box.maxX);
        double closestY = MathHelper.clamp_double(eyeY, box.minY, box.maxY);
        double closestZ = MathHelper.clamp_double(eyeZ, box.minZ, box.maxZ);

        double dx = closestX - eyeX;
        double dy = closestY - eyeY;
        double dz = closestZ - eyeZ;
        return Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    private float[] getRotationsToEntity(Entity target) {
        double eyeX = mc.thePlayer.posX;
        double eyeY = mc.thePlayer.posY + mc.thePlayer.getEyeHeight();
        double eyeZ = mc.thePlayer.posZ;

        float borderSize = target.getCollisionBorderSize();
        AxisAlignedBB box = target.getEntityBoundingBox().expand(borderSize, borderSize, borderSize);

        double distance = getDistanceToHitbox(target);

        double aimX;
        double aimY;
        double aimZ;

        if (!AimConfig.distanceZones) {
            if (AimConfig.optimalReach) {
                aimX = MathHelper.clamp_double(eyeX, box.minX, box.maxX);
                aimY = MathHelper.clamp_double(eyeY, box.minY, box.maxY);
                aimZ = MathHelper.clamp_double(eyeZ, box.minZ, box.maxZ);
            } else {
                aimX = target.posX;
                aimY = target.posY + target.getEyeHeight() * 0.85;
                aimZ = target.posZ;
            }
        } else if (distance <= 1.0) {
            aimX = MathHelper.clamp_double(eyeX, box.minX, box.maxX);
            aimY = box.minY + 0.15;
            aimZ = MathHelper.clamp_double(eyeZ, box.minZ, box.maxZ);
        } else if (distance < 2.7) {
            aimX = target.posX;
            aimY = box.minY + (box.maxY - box.minY) * 0.5;
            aimZ = target.posZ;
        } else {
            aimX = MathHelper.clamp_double(eyeX, box.minX, box.maxX);
            aimY = MathHelper.clamp_double(eyeY, box.minY, box.maxY);
            aimZ = MathHelper.clamp_double(eyeZ, box.minZ, box.maxZ);
        }

        double dx = aimX - eyeX;
        double dy = aimY - eyeY;
        double dz = aimZ - eyeZ;

        double horizontalDist = MathHelper.sqrt_double(dx * dx + dz * dz);

        float yaw = (float) (Math.atan2(dz, dx) * 180.0D / Math.PI) - 90.0F;
        float pitch = (float) -(Math.atan2(dy, horizontalDist) * 180.0D / Math.PI);

        return new float[]{yaw, pitch};
    }
}
