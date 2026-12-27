package com.example.aimassist;

import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.client.ClientCommandHandler;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import org.lwjgl.input.Keyboard;

@Mod(modid = AimAssistMod.MODID, version = AimAssistMod.VERSION, clientSideOnly = true)
public class AimAssistMod {
    public static final String MODID = "aimassist";
    public static final String VERSION = "1.4.0";

    public static KeyBinding toggleKey;
    public static KeyBinding configKey;
    public static KeyBinding friendKey;
    public static KeyBinding clearFocusKey;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        ConfigManager.init(event.getSuggestedConfigurationFile());
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        toggleKey = new KeyBinding("Toggle Aim Assist", Keyboard.KEY_R, "Aim Assist");
        configKey = new KeyBinding("Open Aim Config", Keyboard.KEY_G, "Aim Assist");
        friendKey = new KeyBinding("Add/Remove Friend", Keyboard.KEY_F, "Aim Assist");
        clearFocusKey = new KeyBinding("Clear Focus Target", Keyboard.KEY_X, "Aim Assist");

        ClientRegistry.registerKeyBinding(toggleKey);
        ClientRegistry.registerKeyBinding(configKey);
        ClientRegistry.registerKeyBinding(friendKey);
        ClientRegistry.registerKeyBinding(clearFocusKey);

        MinecraftForge.EVENT_BUS.register(new AimAssistModule());
        ClientCommandHandler.instance.registerCommand(new OpenConfigCommand());
    }
}
