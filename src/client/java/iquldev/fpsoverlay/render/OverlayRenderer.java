package iquldev.fpsoverlay.render;

import iquldev.fpsoverlay.config.InfoOverlayConfig;
import iquldev.fpsoverlay.stats.OverlayStats;
import iquldev.fpsoverlay.text.DynamicTextManager;
import iquldev.fpsoverlay.util.ColorUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import java.util.Objects;

public class OverlayRenderer {
    private static final int MODERN_H_PADDING = 8;
    private static final int MODERN_V_PADDING = 4;
    private static final int CLASSIC_H_PADDING = 5;
    private static final int CLASSIC_V_PADDING = 4;

    private static int lastScreenWidth = -1, lastScreenHeight = -1;
    private static int lastOverlayTextWidth = -1, lastAdvancedTextWidth = -1;
    private static InfoOverlayConfig.OverlayPosition lastPosition = null;
    private static boolean lastIsVertical = false;
    private static boolean lastIsClassic = false;
    private static int lastHPadding = -1, lastVPadding = -1;
    private static boolean lastIsShowed = false;
    private static boolean lastIsAdvancedShowed = false;

    private static String lastOverlayBgStr = null;
    private static int lastOverlayTrans = -1;
    private static int cachedOverlayBgColor = 0;

    private static String lastAdvancedBgStr = null;
    private static int lastAdvancedTrans = -1;
    private static int cachedAdvancedBgColor = 0;

    private static String lastOverlayTextStr = null;
    private static int cachedOverlayTextColor = 0;

    private static String lastAdvancedTextStr = null;
    private static int cachedAdvancedTextColor = 0;

    private static Position cachedOverlayPos = null;
    private static Position cachedAdvancedPos = null;

    private static final int[][] ARC_OFFSETS = new int[21][];
    static {
        for (int r = 1; r <= 20; r++) {
            ARC_OFFSETS[r] = new int[r];
            for (int i = 0; i < r; i++) {
                double yPos = r - (i + 0.5);
                ARC_OFFSETS[r][i] = (int) Math.round(Math.sqrt(r * r - yPos * yPos));
            }
        }
    }

    private static int getHorizontalPadding() {
        return InfoOverlayConfig.isClassicStyle ? CLASSIC_H_PADDING : MODERN_H_PADDING;
    }

    private static int getVerticalPadding() {
        return InfoOverlayConfig.isClassicStyle ? CLASSIC_V_PADDING : MODERN_V_PADDING;
    }

    private static int getBoxGap() {
        if (InfoOverlayConfig.isVertical)
            return 2;
        return InfoOverlayConfig.isClassicStyle ? 10 : 2;
    }

    public static void render(GuiGraphicsExtractor context, Minecraft client,
            OverlayStats stats, DynamicTextManager dynamicTextManager,
            boolean isHidden) {
        if (isHidden || client.gui.hud.isHidden())
            return;

        boolean isShowed = InfoOverlayConfig.isShowed;
        boolean isAdvancedShowed = InfoOverlayConfig.isAdvancedShowed;
        InfoOverlayConfig.OverlayPosition overlayPosition = InfoOverlayConfig.overlayPosition;

        int hPadding = getHorizontalPadding();
        int vPadding = getVerticalPadding();

        if (!Objects.equals(InfoOverlayConfig.overlayBackgroundColor, lastOverlayBgStr)
                || InfoOverlayConfig.overlayTransparency != lastOverlayTrans) {
            cachedOverlayBgColor = ColorUtils.parseColor(
                    InfoOverlayConfig.overlayBackgroundColor,
                    InfoOverlayConfig.overlayTransparency);
            lastOverlayBgStr = InfoOverlayConfig.overlayBackgroundColor;
            lastOverlayTrans = InfoOverlayConfig.overlayTransparency;
        }

        if (!Objects.equals(InfoOverlayConfig.advancedBackgroundColor, lastAdvancedBgStr)
                || InfoOverlayConfig.advancedTransparency != lastAdvancedTrans) {
            cachedAdvancedBgColor = ColorUtils.parseColor(
                    InfoOverlayConfig.advancedBackgroundColor,
                    InfoOverlayConfig.advancedTransparency);
            lastAdvancedBgStr = InfoOverlayConfig.advancedBackgroundColor;
            lastAdvancedTrans = InfoOverlayConfig.advancedTransparency;
        }

        if (!Objects.equals(InfoOverlayConfig.overlayTextColor, lastOverlayTextStr)) {
            cachedOverlayTextColor = ColorUtils.parseColor(
                    InfoOverlayConfig.overlayTextColor, 100);
            lastOverlayTextStr = InfoOverlayConfig.overlayTextColor;
        }

        if (!Objects.equals(InfoOverlayConfig.advancedTextColor, lastAdvancedTextStr)) {
            cachedAdvancedTextColor = ColorUtils.parseColor(
                    InfoOverlayConfig.advancedTextColor, 100);
            lastAdvancedTextStr = InfoOverlayConfig.advancedTextColor;
        }

        int screenWidth = client.getWindow().getGuiScaledWidth();
        int screenHeight = client.getWindow().getGuiScaledHeight();

        stats.fps().update(client.getFps());

        String overlayText = Objects.requireNonNull(dynamicTextManager.getOverlayText(client, stats));
        String advancedText = Objects.requireNonNull(dynamicTextManager.getAdvancedText(client, stats));

        int fontHeight = client.font.lineHeight;
        int overlayContentWidth = client.font.width(overlayText);
        int advancedContentWidth = client.font.width(advancedText);
        int overlayBlockHeight = fontHeight;
        int advancedBlockHeight = fontHeight;
        int overlayTotalHeight = overlayBlockHeight + vPadding * 2;
        int advancedTotalHeight = advancedBlockHeight + vPadding * 2;

        boolean needsRecalc = screenWidth != lastScreenWidth || screenHeight != lastScreenHeight ||
                overlayContentWidth != lastOverlayTextWidth || advancedContentWidth != lastAdvancedTextWidth ||
                overlayPosition != lastPosition || InfoOverlayConfig.isVertical != lastIsVertical ||
                InfoOverlayConfig.isClassicStyle != lastIsClassic || hPadding != lastHPadding
                || vPadding != lastVPadding || isShowed != lastIsShowed || isAdvancedShowed != lastIsAdvancedShowed;

        if (needsRecalc || cachedOverlayPos == null || cachedAdvancedPos == null) {
            cachedOverlayPos = calculateOverlayPosition(overlayPosition, screenWidth, screenHeight, overlayContentWidth,
                    overlayBlockHeight, hPadding, vPadding);
            cachedAdvancedPos = calculateAdvancedPosition(
                    overlayPosition, cachedOverlayPos,
                    advancedContentWidth, overlayContentWidth,
                    overlayTotalHeight, advancedTotalHeight,
                    screenWidth, screenHeight, isShowed, hPadding, vPadding);

            lastScreenWidth = screenWidth;
            lastScreenHeight = screenHeight;
            lastOverlayTextWidth = overlayContentWidth;
            lastAdvancedTextWidth = advancedContentWidth;
            lastPosition = overlayPosition;
            lastIsVertical = InfoOverlayConfig.isVertical;
            lastIsClassic = InfoOverlayConfig.isClassicStyle;
            lastHPadding = hPadding;
            lastVPadding = vPadding;
            lastIsShowed = isShowed;
            lastIsAdvancedShowed = isAdvancedShowed;
        }

        if (isShowed) {
            drawRoundedRect(context, cachedOverlayPos.x() - hPadding, cachedOverlayPos.y() - vPadding,
                    cachedOverlayPos.x() + overlayContentWidth + hPadding, cachedOverlayPos.y() + fontHeight + vPadding,
                    InfoOverlayConfig.overlayRounding, cachedOverlayBgColor);
            context.text(client.font, overlayText, cachedOverlayPos.x(),
                    cachedOverlayPos.y(), cachedOverlayTextColor, false);
        }

        if (isAdvancedShowed) {
            drawRoundedRect(context, cachedAdvancedPos.x() - hPadding, cachedAdvancedPos.y() - vPadding,
                    cachedAdvancedPos.x() + advancedContentWidth + hPadding,
                    cachedAdvancedPos.y() + fontHeight + vPadding,
                    InfoOverlayConfig.advancedRounding, cachedAdvancedBgColor);
            context.text(client.font, advancedText, cachedAdvancedPos.x(),
                    cachedAdvancedPos.y(), cachedAdvancedTextColor, false);
        }
    }

    private static void drawRoundedRect(GuiGraphicsExtractor context, int x1, int y1, int x2, int y2, int radius,
            int color) {
        if (InfoOverlayConfig.isClassicStyle) {
            int extraWidth = 3;
            int crossPadding = 3;
            context.fill(x1, y1, x2, y2, color);
            context.fill(x1 - extraWidth, y1 + crossPadding, x1, y2 - crossPadding, color);
            context.fill(x2, y1 + crossPadding, x2 + extraWidth, y2 - crossPadding, color);
            return;
        }

        int width = x2 - x1;
        int height = y2 - y1;
        radius = Math.min(radius, Math.min(width / 2, height / 2));

        if (radius <= 0) {
            context.fill(x1, y1, x2, y2, color);
            return;
        }

        context.fill(x1 + radius, y1, x2 - radius, y2, color);
        context.fill(x1, y1 + radius, x1 + radius, y2 - radius, color);
        context.fill(x2 - radius, y1 + radius, x2, y2 - radius, color);

        int[] offsets = radius <= 20 ? ARC_OFFSETS[radius] : null;
        for (int i = 0; i < radius; i++) {
            int xLen = offsets != null ? offsets[i] : (int) Math.round(Math.sqrt(radius * radius - Math.pow(radius - (i + 0.5), 2)));

            context.fill(x1 + radius - xLen, y1 + i, x1 + radius, y1 + i + 1, color);
            context.fill(x2 - radius, y1 + i, x2 - radius + xLen, y1 + i + 1, color);
            context.fill(x1 + radius - xLen, y2 - i - 1, x1 + radius, y2 - i, color);
            context.fill(x2 - radius, y2 - i - 1, x2 - radius + xLen, y2 - i, color);
        }
    }

    private static Position calculateOverlayPosition(InfoOverlayConfig.OverlayPosition position,
            int screenWidth, int screenHeight,
            int textWidth, int textHeight, int hPadding, int vPadding) {
        return switch (position) {
            case TOP_RIGHT -> new Position(screenWidth - 15 - textWidth - hPadding, 10);
            case BOTTOM_LEFT -> new Position(15, screenHeight - 10 - textHeight - vPadding);
            case BOTTOM_RIGHT -> new Position(screenWidth - 15 - textWidth - hPadding,
                    screenHeight - 10 - textHeight - vPadding);
            default -> new Position(15, 10);
        };
    }

    private static Position calculateAdvancedPosition(InfoOverlayConfig.OverlayPosition position,
            Position overlayPos, int advancedTextWidth, int overlayTextWidth,
            int overlayBlockHeight, int advancedBlockHeight,
            int screenWidth, int screenHeight,
            boolean isShowed, int hPadding, int vPadding) {
        int boxGap = getBoxGap();

        if (isShowed) {
            if (InfoOverlayConfig.isVertical) {
                int x = switch (position) {
                    case TOP_RIGHT, BOTTOM_RIGHT -> overlayPos.x() + overlayTextWidth - advancedTextWidth;
                    default -> overlayPos.x();
                };

                int y = switch (position) {
                    case BOTTOM_LEFT, BOTTOM_RIGHT -> overlayPos.y() - advancedBlockHeight - boxGap;
                    default -> overlayPos.y() + overlayBlockHeight + boxGap;
                };

                return new Position(x, y);
            } else {
                int x = switch (position) {
                    case TOP_RIGHT, BOTTOM_RIGHT -> overlayPos.x() - advancedTextWidth - hPadding * 2 - boxGap;
                    default -> overlayPos.x() + overlayTextWidth + hPadding * 2 + boxGap;
                };
                int y = switch (position) {
                    case TOP_LEFT, TOP_RIGHT -> overlayPos.y();
                    case BOTTOM_LEFT, BOTTOM_RIGHT -> overlayPos.y() + overlayBlockHeight - advancedBlockHeight;
                    default -> overlayPos.y();
                };
                return new Position(x, y);
            }
        } else {
            return switch (position) {
                case TOP_RIGHT -> new Position(screenWidth - 10 - advancedTextWidth - hPadding * 2, 10);
                case BOTTOM_RIGHT -> new Position(screenWidth - 10 - advancedTextWidth - hPadding * 2,
                        screenHeight - 10 - advancedBlockHeight - vPadding);
                case BOTTOM_LEFT -> new Position(15, screenHeight - 10 - advancedBlockHeight - vPadding);
                default -> new Position(15, 10);
            };
        }
    }

    private static record Position(int x, int y) {
    }
}