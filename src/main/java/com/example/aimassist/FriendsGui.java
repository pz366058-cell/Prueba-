package com.example.aimassist;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import org.lwjgl.input.Keyboard;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class FriendsGui extends GuiScreen {
    private final GuiScreen parent;
    private GuiTextField nameField;
    private String statusMsg = "";

    public FriendsGui(GuiScreen parent) {
        this.parent = parent;
    }

    @Override
    public void initGui() {
        Keyboard.enableRepeatEvents(true);
        buttonList.clear();

        int centerX = this.width / 2;

        nameField = new GuiTextField(0, fontRendererObj, centerX - 110, 38, 220, 20);
        nameField.setMaxStringLength(16);
        nameField.setFocused(true);

        buttonList.add(new GuiButton(1, centerX - 110, 64, 108, 20, "Add Friend"));
        buttonList.add(new GuiButton(2, centerX + 2, 64, 108, 20, "Remove"));
        buttonList.add(new GuiButton(3, centerX - 110, 88, 220, 20,
                "Ignore Friends: " + (AimConfig.ignoreFriends ? "ON" : "OFF")));

        buttonList.add(new GuiButton(0, centerX - 110, this.height - 32, 220, 20, "Back"));
    }

    @Override
    public void onGuiClosed() {
        Keyboard.enableRepeatEvents(false);
        ConfigManager.save();
    }

    @Override
    protected void actionPerformed(GuiButton button) throws IOException {
        String input = nameField.getText().trim();

        switch (button.id) {
            case 1:
                if (input.isEmpty()) {
                    statusMsg = "Escribe un nick";
                } else {
                    AimConfig.addFriend(input);
                    statusMsg = "Agregado: " + input;
                    nameField.setText("");
                }
                break;
            case 2:
                if (input.isEmpty()) {
                    statusMsg = "Escribe un nick";
                } else {
                    AimConfig.removeFriend(input);
                    statusMsg = "Eliminado: " + input;
                    nameField.setText("");
                }
                break;
            case 3:
                AimConfig.ignoreFriends = !AimConfig.ignoreFriends;
                ConfigManager.save();
                initGui();
                break;
            case 0:
                mc.displayGuiScreen(parent);
                break;
        }
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        if (nameField.textboxKeyTyped(typedChar, keyCode)) {
            return;
        }
        if (keyCode == Keyboard.KEY_ESCAPE) {
            mc.displayGuiScreen(parent);
            return;
        }
        super.keyTyped(typedChar, keyCode);
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        nameField.mouseClicked(mouseX, mouseY, mouseButton);
        super.mouseClicked(mouseX, mouseY, mouseButton);
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        drawCenteredString(fontRendererObj, "Friends / Team List", this.width / 2, 16, 0xFFFFFF);

        nameField.drawTextBox();

        if (!statusMsg.isEmpty()) {
            drawCenteredString(fontRendererObj, statusMsg, this.width / 2, 116, 0x55FF55);
        }

        String keyName = Keyboard.getKeyName(AimAssistMod.friendKey.getKeyCode());
        drawCenteredString(
                fontRendererObj,
                "Tecla rapida (Controles): " + keyName,
                this.width / 2,
                this.height - 52,
                0xAAAAAA
        );

        List<String> sorted = new ArrayList<>(AimConfig.friends);
        Collections.sort(sorted);

        int y = 136;
        drawCenteredString(fontRendererObj, "Amigos (" + sorted.size() + "):", this.width / 2, y, 0xAAAAAA);
        y += 14;

        if (sorted.isEmpty()) {
            drawCenteredString(fontRendererObj, "Sin amigos registrados", this.width / 2, y, 0x777777);
        } else {
            int maxLines = Math.max(1, (this.height - 68 - y) / 12);
            for (int i = 0; i < Math.min(sorted.size(), maxLines); i++) {
                drawCenteredString(fontRendererObj, "- " + sorted.get(i), this.width / 2, y + i * 12, 0xFFFFFF);
            }
        }

        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
