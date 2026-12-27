package com.example.aimassist;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;

import java.io.IOException;

public class AimConfigGui extends GuiScreen {
    private final GuiScreen parent;

    public AimConfigGui(GuiScreen parent) {
        this.parent = parent;
    }

    @Override
    public void initGui() {
        buttonList.clear();
        int x = this.width / 2 - 110;
        int y = 16;
        int w = 220;
        int h = 15;
        int step = 16;

        buttonList.add(new GuiButton(1, x, y, w, h, toggleText("Enabled", AimConfig.enabled)));
        buttonList.add(new GuiButton(2, x, y + step, w, h, toggleText("Only Players", AimConfig.onlyPlayers)));
        buttonList.add(new GuiButton(3, x, y + step * 2, w, h, toggleText("Only Attacking", AimConfig.onlyWhileAttacking)));

        buttonList.add(new GuiButton(4, x, y + step * 3, w / 2 - 2, h, "Range -"));
        buttonList.add(new GuiButton(5, x + w / 2 + 2, y + step * 3, w / 2 - 2, h, "Range +"));

        buttonList.add(new GuiButton(6, x, y + step * 4, w / 2 - 2, h, "SpeedYaw -"));
        buttonList.add(new GuiButton(7, x + w / 2 + 2, y + step * 4, w / 2 - 2, h, "SpeedYaw +"));

        buttonList.add(new GuiButton(8, x, y + step * 5, w / 2 - 2, h, "Deadzone -"));
        buttonList.add(new GuiButton(9, x + w / 2 + 2, y + step * 5, w / 2 - 2, h, "Deadzone +"));

        buttonList.add(new GuiButton(10, x, y + step * 6, w / 2 - 2, h, "Jitter -"));
        buttonList.add(new GuiButton(11, x + w / 2 + 2, y + step * 6, w / 2 - 2, h, "Jitter +"));

        buttonList.add(new GuiButton(12, x, y + step * 7, w, h, toggleText("Optimal Reach", AimConfig.optimalReach)));
        buttonList.add(new GuiButton(13, x, y + step * 8, w, h, toggleText("Distance Zones", AimConfig.distanceZones)));
        buttonList.add(new GuiButton(14, x, y + step * 9, w, h, toggleText("Camera Shake", AimConfig.cameraShake)));
        buttonList.add(new GuiButton(15, x, y + step * 10, w, h, toggleText("Menu Enabled", AimConfig.menuEnabled)));
        buttonList.add(new GuiButton(16, x, y + step * 11, w, h, "Friends (" + AimConfig.friends.size() + ")"));
        buttonList.add(new GuiButton(17, x, y + step * 12, w, h, "Profile: " + AimConfig.activeProfile.name()));
        buttonList.add(new GuiButton(18, x, y + step * 13, w, h, toggleText("Focus Target", AimConfig.focusTarget)));
        buttonList.add(new GuiButton(19, x, y + step * 14, w, h, "Clear Focus"));

        buttonList.add(new GuiButton(0, x, this.height - 26, w, 18, "Done"));
    }

    @Override
    protected void actionPerformed(GuiButton button) throws IOException {
        switch (button.id) {
            case 1: AimConfig.enabled = !AimConfig.enabled; break;
            case 2: AimConfig.onlyPlayers = !AimConfig.onlyPlayers; break;
            case 3: AimConfig.onlyWhileAttacking = !AimConfig.onlyWhileAttacking; break;
            case 4: AimConfig.range = Math.max(2.0, AimConfig.range - 0.25); break;
            case 5: AimConfig.range = Math.min(8.0, AimConfig.range + 0.25); break;
            case 6: AimConfig.speedYaw = Math.max(0.5f, AimConfig.speedYaw - 0.5f); break;
            case 7: AimConfig.speedYaw = Math.min(15.0f, AimConfig.speedYaw + 0.5f); break;
            case 8: AimConfig.deadzoneYaw = Math.max(0.0f, AimConfig.deadzoneYaw - 0.2f);
                    AimConfig.deadzonePitch = AimConfig.deadzoneYaw; break;
            case 9: AimConfig.deadzoneYaw = Math.min(6.0f, AimConfig.deadzoneYaw + 0.2f);
                    AimConfig.deadzonePitch = AimConfig.deadzoneYaw; break;
            case 10: AimConfig.jitterAmount = Math.max(0.0f, AimConfig.jitterAmount - 0.1f); break;
            case 11: AimConfig.jitterAmount = Math.min(2.0f, AimConfig.jitterAmount + 0.1f); break;
            case 12: AimConfig.optimalReach = !AimConfig.optimalReach; break;
            case 13: AimConfig.distanceZones = !AimConfig.distanceZones; break;
            case 14: AimConfig.cameraShake = !AimConfig.cameraShake; break;
            case 15: AimConfig.menuEnabled = !AimConfig.menuEnabled; break;
            case 16: ConfigManager.save(); mc.displayGuiScreen(new FriendsGui(this)); return;
            case 17: AimConfig.applyNextProfile(); break;
            case 18: AimConfig.focusTarget = !AimConfig.focusTarget; break;
            case 19:
                if (AimAssistModule.instance != null) {
                    AimAssistModule.instance.clearFocus();
                }
                break;
            case 0: ConfigManager.save(); mc.displayGuiScreen(parent); return;
        }
        ConfigManager.save();
        initGui();
    }

    @Override
    public void onGuiClosed() {
        ConfigManager.save();
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        drawCenteredString(fontRendererObj, "Aim Assist Config", this.width / 2, 5, 0xFFFFFF);

        String focusName = AimAssistModule.instance != null ? AimAssistModule.instance.getFocusedTargetName() : null;
        if (focusName != null) {
            drawCenteredString(fontRendererObj, "Focus: " + focusName, this.width / 2, this.height - 56, 0x55FF55);
        }

        String stats = String.format(
                "Range: %.2f | YawSpeed: %.1f | Deadzone: %.1f | Jitter: %.2f",
                AimConfig.range, AimConfig.speedYaw, AimConfig.deadzoneYaw, AimConfig.jitterAmount
        );
        drawCenteredString(fontRendererObj, stats, this.width / 2, this.height - 42, 0xA0A0A0);

        if (!AimConfig.menuEnabled) {
            drawCenteredString(
                    fontRendererObj,
                    "Aviso: al cerrar, G y /aimcfg quedaran bloqueados (Shift+G reactiva)",
                    this.width / 2,
                    this.height - 70,
                    0xFF5555
            );
        }

        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    private String toggleText(String label, boolean value) {
        return label + ": " + (value ? "ON" : "OFF");
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
