package iquldev.fpsoverlay.config;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public class CustomTextAndColorScreen extends Screen {
    private final Screen parent;

    private EditBox mainTextBox;
    private EditBox mainDynamicBox;
    private EditBox mainTextColorBox;
    private EditBox mainBgColorBox;

    private EditBox advancedTextBox;
    private EditBox advancedDynamicBox;
    private EditBox advancedTextColorBox;
    private EditBox advancedBgColorBox;

    public CustomTextAndColorScreen(Screen parent) {
        super(Component.translatable("fpsoverlay.screen.text_editor.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        super.init();
        int leftCol = this.width / 2 - 200;
        int rightCol = this.width / 2 + 10;
        int boxWidth = 190;
        int boxHeight = 20;

        // Left Column: Main Widget
        mainTextBox = new EditBox(this.font, leftCol, 50, boxWidth, boxHeight,
                Component.translatable("fpsoverlay.screen.text_editor.main_text"));
        mainTextBox.setMaxLength(256);
        mainTextBox.setValue(InfoOverlayConfig.overlayText != null ? InfoOverlayConfig.overlayText : "");
        this.addRenderableWidget(mainTextBox);

        mainDynamicBox = new EditBox(this.font, leftCol, 87, boxWidth, boxHeight,
                Component.translatable("fpsoverlay.screen.text_editor.main_dynamic"));
        mainDynamicBox.setMaxLength(256);
        mainDynamicBox.setValue(InfoOverlayConfig.overlayDynamicText != null ? InfoOverlayConfig.overlayDynamicText : "");
        this.addRenderableWidget(mainDynamicBox);

        mainTextColorBox = new EditBox(this.font, leftCol, 124, boxWidth, boxHeight,
                Component.translatable("fpsoverlay.screen.text_editor.main_text_color"));
        mainTextColorBox.setMaxLength(16);
        mainTextColorBox.setValue(InfoOverlayConfig.overlayTextColor != null ? InfoOverlayConfig.overlayTextColor : "#ffffff");
        this.addRenderableWidget(mainTextColorBox);

        mainBgColorBox = new EditBox(this.font, leftCol, 161, boxWidth, boxHeight,
                Component.translatable("fpsoverlay.screen.text_editor.main_bg_color"));
        mainBgColorBox.setMaxLength(16);
        mainBgColorBox.setValue(InfoOverlayConfig.overlayBackgroundColor != null ? InfoOverlayConfig.overlayBackgroundColor : "#000000");
        this.addRenderableWidget(mainBgColorBox);

        // Right Column: Advanced Widget
        advancedTextBox = new EditBox(this.font, rightCol, 50, boxWidth, boxHeight,
                Component.translatable("fpsoverlay.screen.text_editor.advanced_text"));
        advancedTextBox.setMaxLength(256);
        advancedTextBox.setValue(InfoOverlayConfig.advancedText != null ? InfoOverlayConfig.advancedText : "");
        this.addRenderableWidget(advancedTextBox);

        advancedDynamicBox = new EditBox(this.font, rightCol, 87, boxWidth, boxHeight,
                Component.translatable("fpsoverlay.screen.text_editor.advanced_dynamic"));
        advancedDynamicBox.setMaxLength(256);
        advancedDynamicBox.setValue(InfoOverlayConfig.advancedDynamicText != null ? InfoOverlayConfig.advancedDynamicText : "");
        this.addRenderableWidget(advancedDynamicBox);

        advancedTextColorBox = new EditBox(this.font, rightCol, 124, boxWidth, boxHeight,
                Component.translatable("fpsoverlay.screen.text_editor.advanced_text_color"));
        advancedTextColorBox.setMaxLength(16);
        advancedTextColorBox.setValue(InfoOverlayConfig.advancedTextColor != null ? InfoOverlayConfig.advancedTextColor : "#ffffff");
        this.addRenderableWidget(advancedTextColorBox);

        advancedBgColorBox = new EditBox(this.font, rightCol, 161, boxWidth, boxHeight,
                Component.translatable("fpsoverlay.screen.text_editor.advanced_bg_color"));
        advancedBgColorBox.setMaxLength(16);
        advancedBgColorBox.setValue(InfoOverlayConfig.advancedBackgroundColor != null ? InfoOverlayConfig.advancedBackgroundColor : "#000000");
        this.addRenderableWidget(advancedBgColorBox);

        // Buttons
        int buttonY = this.height - 28;
        this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, btn -> saveAndClose())
                .bounds(this.width / 2 - 155, buttonY, 150, 20)
                .build());

        this.addRenderableWidget(Button.builder(CommonComponents.GUI_CANCEL, btn -> {
            if (this.minecraft != null) {
                this.minecraft.gui.setScreen(this.parent);
            }
        }).bounds(this.width / 2 + 5, buttonY, 150, 20).build());
    }

    private void saveAndClose() {
        InfoOverlayConfig.overlayText = mainTextBox.getValue();
        InfoOverlayConfig.overlayDynamicText = mainDynamicBox.getValue();
        InfoOverlayConfig.overlayTextColor = sanitizeColor(mainTextColorBox.getValue(), "#ffffff");
        InfoOverlayConfig.overlayBackgroundColor = sanitizeColor(mainBgColorBox.getValue(), "#000000");

        InfoOverlayConfig.advancedText = advancedTextBox.getValue();
        InfoOverlayConfig.advancedDynamicText = advancedDynamicBox.getValue();
        InfoOverlayConfig.advancedTextColor = sanitizeColor(advancedTextColorBox.getValue(), "#ffffff");
        InfoOverlayConfig.advancedBackgroundColor = sanitizeColor(advancedBgColorBox.getValue(), "#000000");

        InfoOverlayConfig.save();

        if (this.minecraft != null) {
            this.minecraft.gui.setScreen(this.parent);
        }
    }

    private String sanitizeColor(String val, String defaultColor) {
        if (val == null || val.isBlank()) {
            return defaultColor;
        }
        String s = val.trim();
        if (!s.startsWith("#")) {
            s = "#" + s;
        }
        return s;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float delta) {
        this.extractMenuBackground(guiGraphics);
        super.extractRenderState(guiGraphics, mouseX, mouseY, delta);

        // Screen title
        guiGraphics.centeredText(this.font, this.title, this.width / 2, 8, 0xFFFFFF);

        int leftCol = this.width / 2 - 200;
        int rightCol = this.width / 2 + 10;

        // Group headers
        guiGraphics.text(this.font, Component.translatable("fpsoverlay.category.main_widget"), leftCol, 24, 0xFFFF55);
        guiGraphics.text(this.font, Component.translatable("fpsoverlay.category.advanced_widget"), rightCol, 24, 0xFFFF55);

        // Labels above edit boxes
        guiGraphics.text(this.font, Component.translatable("fpsoverlay.screen.text_editor.main_text"), leftCol, 39, 0xAAAAAA);
        guiGraphics.text(this.font, Component.translatable("fpsoverlay.screen.text_editor.main_dynamic"), leftCol, 76, 0xAAAAAA);
        guiGraphics.text(this.font, Component.translatable("fpsoverlay.screen.text_editor.main_text_color"), leftCol, 113, 0xAAAAAA);
        guiGraphics.text(this.font, Component.translatable("fpsoverlay.screen.text_editor.main_bg_color"), leftCol, 150, 0xAAAAAA);

        guiGraphics.text(this.font, Component.translatable("fpsoverlay.screen.text_editor.advanced_text"), rightCol, 39, 0xAAAAAA);
        guiGraphics.text(this.font, Component.translatable("fpsoverlay.screen.text_editor.advanced_dynamic"), rightCol, 76, 0xAAAAAA);
        guiGraphics.text(this.font, Component.translatable("fpsoverlay.screen.text_editor.advanced_text_color"), rightCol, 113, 0xAAAAAA);
        guiGraphics.text(this.font, Component.translatable("fpsoverlay.screen.text_editor.advanced_bg_color"), rightCol, 150, 0xAAAAAA);

        // Placeholders info
        guiGraphics.centeredText(this.font, Component.translatable("fpsoverlay.screen.text_editor.placeholders"),
                this.width / 2, this.height - 46, 0x888888);
    }

    @Override
    public void onClose() {
        if (this.minecraft != null) {
            this.minecraft.gui.setScreen(this.parent);
        }
    }
}
