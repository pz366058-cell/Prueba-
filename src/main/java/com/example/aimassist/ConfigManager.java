package com.example.aimassist;

import net.minecraftforge.common.config.Configuration;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class ConfigManager {
    private static Configuration config;

    public static void init(File configFile) {
        config = new Configuration(configFile);
        load();
    }

    public static void load() {
        if (config == null) return;
        config.load();

        AimConfig.enabled = config.getBoolean("enabled", "general", AimConfig.enabled, "Activar Aim Assist");
        AimConfig.onlyPlayers = config.getBoolean("onlyPlayers", "general", AimConfig.onlyPlayers, "Solo jugadores");
        AimConfig.onlyWhileAttacking = config.getBoolean("onlyWhileAttacking", "general", AimConfig.onlyWhileAttacking, "Solo al atacar");
        AimConfig.menuEnabled = config.getBoolean("menuEnabled", "general", AimConfig.menuEnabled, "Permitir abrir el menu");
        AimConfig.ignoreFriends = config.getBoolean("friends", "general", AimConfig.ignoreFriends, "Ignorar amigos y equipo");

        AimConfig.focusTarget = config.getBoolean("focusTarget", "focus", AimConfig.focusTarget, "Mantener focus tras el primer golpe");
        AimConfig.focusMaxRange = config.getFloat("focusMaxRange", "focus", (float) AimConfig.focusMaxRange, 5.0f, 40.0f, "Distancia maxima de focus");

        AimConfig.range = config.getFloat("range", "aim", (float) AimConfig.range, 2.0f, 8.0f, "Rango de busqueda");
        AimConfig.fovLimit = config.getFloat("fovLimit", "aim", AimConfig.fovLimit, 10.0f, 180.0f, "FOV maximo");
        AimConfig.speedYaw = config.getFloat("speedYaw", "aim", AimConfig.speedYaw, 0.5f, 15.0f, "Velocidad yaw");
        AimConfig.speedPitch = config.getFloat("speedPitch", "aim", AimConfig.speedPitch, 0.5f, 15.0f, "Velocidad pitch");
        AimConfig.deadzoneYaw = config.getFloat("deadzoneYaw", "aim", AimConfig.deadzoneYaw, 0.0f, 6.0f, "Deadzone yaw");
        AimConfig.deadzonePitch = config.getFloat("deadzonePitch", "aim", AimConfig.deadzonePitch, 0.0f, 6.0f, "Deadzone pitch");
        AimConfig.jitterAmount = config.getFloat("jitterAmount", "aim", AimConfig.jitterAmount, 0.0f, 2.0f, "Jitter");
        AimConfig.optimalReach = config.getBoolean("optimalReach", "aim", AimConfig.optimalReach, "Apuntar al punto mas cercano");
        AimConfig.distanceZones = config.getBoolean("distanceZones", "aim", AimConfig.distanceZones, "Zonas por distancia");

        AimConfig.cameraShake = config.getBoolean("cameraShake", "shake", AimConfig.cameraShake, "Activar shake");
        AimConfig.shakeYaw = config.getFloat("shakeYaw", "shake", AimConfig.shakeYaw, 0.0f, 3.0f, "Shake yaw");
        AimConfig.shakePitch = config.getFloat("shakePitch", "shake", AimConfig.shakePitch, 0.0f, 3.0f, "Shake pitch");

        AimConfig.stickyTicks = config.getInt("stickyTicks", "targeting", AimConfig.stickyTicks, 0, 20, "Ticks de retencion de objetivo");
        AimConfig.angleWeight = config.getFloat("angleWeight", "targeting", AimConfig.angleWeight, 0.0f, 3.0f, "Peso del angulo en el score");

        String[] loadedFriends = config.getStringList(
                "friendList",
                "friends",
                AimConfig.friends.toArray(new String[0]),
                "Nicks de amigos en minusculas"
        );
        AimConfig.friends.clear();
        for (String name : loadedFriends) {
            AimConfig.addFriend(name);
        }

        if (config.hasChanged()) {
            config.save();
        }
    }

    public static void save() {
        if (config == null) return;

        config.get("general", "enabled", AimConfig.enabled).set(AimConfig.enabled);
        config.get("general", "onlyPlayers", AimConfig.onlyPlayers).set(AimConfig.onlyPlayers);
        config.get("general", "onlyWhileAttacking", AimConfig.onlyWhileAttacking).set(AimConfig.onlyWhileAttacking);
        config.get("general", "menuEnabled", AimConfig.menuEnabled).set(AimConfig.menuEnabled);
        config.get("general", "friends", AimConfig.ignoreFriends).set(AimConfig.ignoreFriends);

        config.get("focus", "focusTarget", AimConfig.focusTarget).set(AimConfig.focusTarget);
        config.get("focus", "focusMaxRange", (float) AimConfig.focusMaxRange).set((float) AimConfig.focusMaxRange);

        config.get("aim", "range", (float) AimConfig.range).set((float) AimConfig.range);
        config.get("aim", "fovLimit", AimConfig.fovLimit).set(AimConfig.fovLimit);
        config.get("aim", "speedYaw", AimConfig.speedYaw).set(AimConfig.speedYaw);
        config.get("aim", "speedPitch", AimConfig.speedPitch).set(AimConfig.speedPitch);
        config.get("aim", "deadzoneYaw", AimConfig.deadzoneYaw).set(AimConfig.deadzoneYaw);
        config.get("aim", "deadzonePitch", AimConfig.deadzonePitch).set(AimConfig.deadzonePitch);
        config.get("aim", "jitterAmount", AimConfig.jitterAmount).set(AimConfig.jitterAmount);
        config.get("aim", "optimalReach", AimConfig.optimalReach).set(AimConfig.optimalReach);
        config.get("aim", "distanceZones", AimConfig.distanceZones).set(AimConfig.distanceZones);

        config.get("shake", "cameraShake", AimConfig.cameraShake).set(AimConfig.cameraShake);
        config.get("shake", "shakeYaw", AimConfig.shakeYaw).set(AimConfig.shakeYaw);
        config.get("shake", "shakePitch", AimConfig.shakePitch).set(AimConfig.shakePitch);

        config.get("targeting", "stickyTicks", AimConfig.stickyTicks).set(AimConfig.stickyTicks);
        config.get("targeting", "angleWeight", AimConfig.angleWeight).set(AimConfig.angleWeight);

        List<String> sorted = new ArrayList<>(AimConfig.friends);
        config.get("friends", "friendList", new String[0]).set(sorted.toArray(new String[0]));

        config.save();
    }
}
