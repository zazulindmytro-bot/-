package com.example.visuals.gui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;

import java.util.ArrayList;
import java.util.List;

public class ClickGuiScreen extends Screen {
    private static final int PANEL_WIDTH = 108;
    private static final int HEADER_HEIGHT = 18;
    private static final int MODULE_ROW_HEIGHT = 16;
    private static final int GAP = 8;

    private final List<CategoryPanel> panels = new ArrayList<>();
    private CategoryPanel dragging;
    private int dragOffsetX;
    private int dragOffsetY;

    public ClickGuiScreen() {
        super(Text.literal("PulseAura ClickGUI"));
        seedPanels();
    }

    private void seedPanels() {
        panels.clear();
        panels.add(new CategoryPanel("Combat", 38, 50, List.of(
                new ModuleEntry("Aim Assist", false),
                new ModuleEntry("Auto Clicker", false),
                new ModuleEntry("Reach", false),
                new ModuleEntry("Velocity", false)
        )));
        panels.add(new CategoryPanel("Movement", 38 + (PANEL_WIDTH + GAP), 50, List.of(
                new ModuleEntry("Sprint", true),
                new ModuleEntry("Strafe", false),
                new ModuleEntry("Speed", false),
                new ModuleEntry("Step", false)
        )));
        panels.add(new CategoryPanel("Render", 38 + (PANEL_WIDTH + GAP) * 2, 50, List.of(
                new ModuleEntry("ESP", true),
                new ModuleEntry("NameTags", true),
                new ModuleEntry("Glow", true),
                new ModuleEntry("Trails", true),
                new ModuleEntry("HUD", true)
        )));
        panels.add(new CategoryPanel("Player", 38 + (PANEL_WIDTH + GAP) * 3, 50, List.of(
                new ModuleEntry("Inv Move", false),
                new ModuleEntry("Fast Use", false),
                new ModuleEntry("No Fall", false)
        )));
        panels.add(new CategoryPanel("Misc", 38 + (PANEL_WIDTH + GAP) * 4, 50, List.of(
                new ModuleEntry("Streamer Mode", false),
                new ModuleEntry("Chat Effects", true),
                new ModuleEntry("Custom Cape", false)
        )));
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (super.keyPressed(keyCode, scanCode, modifiers)) {
            return true;
        }
        // Keep vanilla ESC handling + additional explicit close on key 256.
        if (keyCode == 256) {
            close();
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0 && button != 1) {
            return super.mouseClicked(mouseX, mouseY, button);
        }

        for (int i = panels.size() - 1; i >= 0; i--) {
            CategoryPanel panel = panels.get(i);

            if (panel.inHeader(mouseX, mouseY)) {
                if (button == 0) {
                    dragging = panel;
                    dragOffsetX = (int) mouseX - panel.x;
                    dragOffsetY = (int) mouseY - panel.y;
                } else {
                    panel.open = !panel.open;
                }
                bringToFront(panel);
                return true;
            }

            if (panel.open && panel.toggleModule(mouseX, mouseY, button)) {
                bringToFront(panel);
                return true;
            }
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0) {
            dragging = null;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (button == 0 && dragging != null) {
            dragging.x = MathHelper.clamp((int) mouseX - dragOffsetX, 4, Math.max(4, this.width - PANEL_WIDTH - 4));
            dragging.y = MathHelper.clamp((int) mouseY - dragOffsetY, 20, Math.max(20, this.height - 20));
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    private void bringToFront(CategoryPanel panel) {
        panels.remove(panel);
        panels.add(panel);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // custom dim background
        context.fill(0, 0, this.width, this.height, 0x9E0A0A12);

        for (CategoryPanel panel : panels) {
            panel.render(context, this.textRenderer, mouseX, mouseY);
        }

        context.drawCenteredTextWithShadow(this.textRenderer, "LMB: toggle module / drag | RMB: collapse", this.width / 2, this.height - 24, 0xD6D6D6);
        context.drawCenteredTextWithShadow(this.textRenderer, "RSHIFT/ESC to close", this.width / 2, this.height - 12, 0xA8A8A8);
    }

    private static final class CategoryPanel {
        private final String name;
        private final List<ModuleEntry> modules;
        private int x;
        private int y;
        private boolean open = true;

        private CategoryPanel(String name, int x, int y, List<ModuleEntry> modules) {
            this.name = name;
            this.x = x;
            this.y = y;
            this.modules = new ArrayList<>(modules);
        }

        private int height() {
            return HEADER_HEIGHT + (open ? modules.size() * MODULE_ROW_HEIGHT + 6 : 0);
        }

        private boolean inHeader(double mouseX, double mouseY) {
            return mouseX >= x && mouseX <= x + PANEL_WIDTH && mouseY >= y && mouseY <= y + HEADER_HEIGHT;
        }

        private boolean toggleModule(double mouseX, double mouseY, int button) {
            if (button != 0) {
                return false;
            }
            int startY = y + HEADER_HEIGHT + 3;
            for (int i = 0; i < modules.size(); i++) {
                int rowY = startY + i * MODULE_ROW_HEIGHT;
                if (mouseX >= x + 4 && mouseX <= x + PANEL_WIDTH - 4 && mouseY >= rowY && mouseY <= rowY + MODULE_ROW_HEIGHT - 2) {
                    modules.get(i).enabled = !modules.get(i).enabled;
                    return true;
                }
            }
            return false;
        }

        private void render(DrawContext context, net.minecraft.client.font.TextRenderer textRenderer, int mouseX, int mouseY) {
            int bottom = y + height();
            context.fill(x, y, x + PANEL_WIDTH, bottom, 0xD61A1824);
            context.fill(x, y, x + PANEL_WIDTH, y + HEADER_HEIGHT, 0xE9685BFF);
            context.fill(x, bottom - 1, x + PANEL_WIDTH, bottom, 0xFF8A7AFF);

            context.drawCenteredTextWithShadow(textRenderer, name + (open ? " ▼" : " ▶"), x + PANEL_WIDTH / 2, y + 5, 0xFFFFFF);

            if (!open) {
                return;
            }

            int rowY = y + HEADER_HEIGHT + 3;
            for (ModuleEntry module : modules) {
                boolean hovered = mouseX >= x + 4 && mouseX <= x + PANEL_WIDTH - 4 && mouseY >= rowY && mouseY <= rowY + MODULE_ROW_HEIGHT - 2;
                int bgColor = module.enabled ? (hovered ? 0xD54B3C74 : 0xA43E3168) : (hovered ? 0x9B3A3448 : 0x78312C3D);

                context.fill(x + 4, rowY, x + PANEL_WIDTH - 4, rowY + MODULE_ROW_HEIGHT - 2, bgColor);
                context.drawTextWithShadow(textRenderer, module.name, x + 8, rowY + 4, 0xEFEFF1);

                int tx = x + PANEL_WIDTH - 20;
                int ty = rowY + 4;
                context.fill(tx, ty, tx + 10, ty + 6, module.enabled ? 0xFF88F98C : 0xFF70697A);

                rowY += MODULE_ROW_HEIGHT;
            }
        }
    }

    private static final class ModuleEntry {
        private final String name;
        private boolean enabled;

        private ModuleEntry(String name, boolean enabled) {
            this.name = name;
            this.enabled = enabled;
        }
    }
}
