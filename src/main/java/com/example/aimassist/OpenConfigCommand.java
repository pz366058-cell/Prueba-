package com.example.aimassist;

import net.minecraft.client.Minecraft;
import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.util.ChatComponentText;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

public class OpenConfigCommand extends CommandBase {
    private boolean openNextTick = false;

    public OpenConfigCommand() {
        MinecraftForge.EVENT_BUS.register(this);
    }

    @Override
    public String getCommandName() {
        return "aimcfg";
    }

    @Override
    public String getCommandUsage(ICommandSender sender) {
        return "/aimcfg";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public void processCommand(ICommandSender sender, String[] args) {
        if (!AimConfig.menuEnabled) {
            sender.addChatMessage(new ChatComponentText("§cEl menu esta desactivado. Usa Shift+G para reactivarlo."));
            return;
        }
        openNextTick = true;
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END && openNextTick) {
            openNextTick = false;
            Minecraft mc = Minecraft.getMinecraft();
            if (mc.currentScreen == null) {
                mc.displayGuiScreen(new AimConfigGui(null));
            }
        }
    }
}
