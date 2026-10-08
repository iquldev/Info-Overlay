package iquldev.fpsoverlay;

import iquldev.fpsoverlay.config.InfoOverlayConfig;
import iquldev.fpsoverlay.render.OverlayRenderer;
import iquldev.fpsoverlay.stats.FpsStats;
import iquldev.fpsoverlay.text.DynamicTextManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import com.mojang.blaze3d.platform.InputConstants;

import iquldev.fpsoverlay.stats.SessionStats;
import iquldev.fpsoverlay.stats.SystemStats;
import iquldev.fpsoverlay.stats.OverlayStats;

import iquldev.fpsoverlay.config.YACLConfigScreen;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

public class InfoOverlayClient implements ClientModInitializer {
    private static KeyMapping keyBinding;
    private boolean isHidden = false;
    
    private final FpsStats fpsStats = new FpsStats();
    private final SystemStats systemStats = new SystemStats();
    private final SessionStats sessionStats = new SessionStats();
    private final OverlayStats overlayStats = new OverlayStats(fpsStats, systemStats, sessionStats);
    private final DynamicTextManager dynamicTextManager = new DynamicTextManager();

    @Override
    public void onInitializeClient() {
        InfoOverlayConfig.load();

        HudElementRegistry.attachElementBefore(
            VanillaHudElements.HOTBAR,
            Identifier.fromNamespaceAndPath("fpsoverlay", "info_overlay"),
            this::renderOverlay
        );

        keyBinding = KeyMappingHelper.registerKeyMapping(new KeyMapping(
            "fpsoverlay.keys.show",
            InputConstants.UNKNOWN.getValue(),
            KeyMapping.Category.MISC
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (keyBinding.consumeClick()) {
                isHidden = !isHidden;
            }
        });

        ScreenEvents.AFTER_INIT.register((clientInstance, screen, scaledWidth, scaledHeight) -> {
            if (screen instanceof TitleScreen) {
                initTitleScreenButton(clientInstance, screen);
            }
        });
    }

    private static void initTitleScreenButton(Minecraft client, Screen screen) {
        List<AbstractWidget> iconButtons = new ArrayList<>();
        int rowY = -1;

        for (var widget : Screens.getWidgets(screen)) {
            if (widget instanceof AbstractWidget abstractWidget) {
                if (abstractWidget.getWidth() == 20 && abstractWidget.getHeight() == 20) {
                    if (rowY == -1) {
                        rowY = abstractWidget.getY();
                    }
                    if (abstractWidget.getY() == rowY) {
                        iconButtons.add(abstractWidget);
                    }
                }
            }
        }

        if (rowY == -1) {
            return;
        }

        int totalCount = iconButtons.size() + 1;
        int buttonWidth = 20;
        int gap = 4;
        int totalWidth = totalCount * buttonWidth + (totalCount - 1) * gap;
        int startX = screen.width / 2 - totalWidth / 2;

        for (int i = 0; i < iconButtons.size(); i++) {
            iconButtons.get(i).setX(startX + i * (buttonWidth + gap));
        }

        ConfigButton configButton = new ConfigButton(
            startX + iconButtons.size() * (buttonWidth + gap),
            rowY,
            buttonWidth,
            buttonWidth,
            Component.translatable("fpsoverlay.title"),
            btn -> client.gui.setScreen(YACLConfigScreen.createScreen(screen))
        );
        configButton.setTooltip(Tooltip.create(Component.translatable("fpsoverlay.title")));
        Screens.getWidgets(screen).add(configButton);
    }

    private static class ConfigButton extends Button.Plain {
        @org.jspecify.annotations.NonNull
        private static final Identifier ICON = Identifier.fromNamespaceAndPath("fpsoverlay", "textures/icon.png");

        public ConfigButton(int x, int y, int width, int height, Component message, OnPress onPress) {
            super(x, y, width, height, message, onPress, DEFAULT_NARRATION);
        }

        @Override
        protected void extractContents(@org.jspecify.annotations.NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
            this.extractDefaultSprite(graphics);

            int iconSize = 16;
            int iconX = this.getX() + (this.width - iconSize) / 2;
            int iconY = this.getY() + (this.height - iconSize) / 2;

            graphics.blit(
                RenderPipelines.GUI_TEXTURED,
                ICON,
                iconX,
                iconY,
                0.0f,
                0.0f,
                iconSize,
                iconSize,
                iconSize,
                iconSize
            );
        }
    }

    private void renderOverlay(GuiGraphicsExtractor context, DeltaTracker tickCounter) {
        Minecraft client = Minecraft.getInstance();
        
        systemStats.update();
        dynamicTextManager.updateDynamicText();
        
        OverlayRenderer.render(context, client, overlayStats, dynamicTextManager, isHidden);
    }
}
