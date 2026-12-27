package com.example.aimassist;

import java.util.HashSet;
import java.util.Set;

public class AimConfig {
    public enum Profile {
        LEGIT,
        CLOSE,
        TEAM
    }

    public static Profile activeProfile = Profile.LEGIT;

    public static boolean enabled = false;
    public static boolean onlyPlayers = true;
    public static boolean onlyWhileAttacking = true;
    public static boolean optimalReach = true;
    public static boolean distanceZones = true;
    public static boolean cameraShake = true;
    public static boolean menuEnabled = true;

    public static boolean focusTarget = true;
    public static double focusMaxRange = 20.0;

    public static boolean ignoreFriends = true;
    public static final Set<String> friends = new HashSet<>();

    public static double range = 4.5;
    public static float fovLimit = 60.0f;
    public static float speedYaw = 4.0f;
    public static float speedPitch = 2.0f;

    public static float deadzoneYaw = 1.2f;
    public static float deadzonePitch = 1.0f;
    public static float jitterAmount = 0.35f;

    public static float shakeYaw = 0.65f;
    public static float shakePitch = 0.45f;

    public static int stickyTicks = 6;
    public static float angleWeight = 1.25f;

    public static void applyNextProfile() {
        Profile[] values = Profile.values();
        activeProfile = values[(activeProfile.ordinal() + 1) % values.length];
        applyProfile(activeProfile);
    }

    public static void applyProfile(Profile profile) {
        activeProfile = profile;
        switch (profile) {
            case LEGIT:
                range = 4.2;
                fovLimit = 45.0f;
                speedYaw = 2.5f;
                speedPitch = 1.4f;
                deadzoneYaw = 1.5f;
                deadzonePitch = 1.2f;
                jitterAmount = 0.25f;
                shakeYaw = 0.35f;
                shakePitch = 0.25f;
                optimalReach = true;
                distanceZones = true;
                ignoreFriends = true;
                stickyTicks = 5;
                break;
            case CLOSE:
                range = 3.4;
                fovLimit = 75.0f;
                speedYaw = 5.5f;
                speedPitch = 2.8f;
                deadzoneYaw = 0.8f;
                deadzonePitch = 0.7f;
                jitterAmount = 0.45f;
                shakeYaw = 0.75f;
                shakePitch = 0.50f;
                optimalReach = true;
                distanceZones = true;
                ignoreFriends = true;
                stickyTicks = 7;
                break;
            case TEAM:
                range = 4.8;
                fovLimit = 65.0f;
                speedYaw = 3.6f;
                speedPitch = 1.9f;
                deadzoneYaw = 1.2f;
                deadzonePitch = 1.0f;
                jitterAmount = 0.30f;
                shakeYaw = 0.50f;
                shakePitch = 0.35f;
                optimalReach = true;
                distanceZones = true;
                ignoreFriends = true;
                stickyTicks = 8;
                break;
        }
        ConfigManager.save();
    }

    public static boolean isFriend(String name) {
        return name != null && friends.contains(name.toLowerCase());
    }

    public static void addFriend(String name) {
        if (name != null && !name.trim().isEmpty()) {
            friends.add(name.trim().toLowerCase());
            ConfigManager.save();
        }
    }

    public static void removeFriend(String name) {
        if (name != null) {
            friends.remove(name.trim().toLowerCase());
            ConfigManager.save();
        }
    }
}
