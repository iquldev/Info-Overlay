package iquldev.fpsoverlay.text;

import iquldev.fpsoverlay.config.InfoOverlayConfig;
import iquldev.fpsoverlay.stats.OverlayStats;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;

import java.time.LocalTime;

public class TextFormatter {
    private static final String ICON_SUN = "🌞";
    private static final String ICON_MOON = "🌙";
    private static final String ICON_RAIN = "🌧️";
    private static final String ICON_THUNDER = "⛈️";
    private static final String ICON_COMPASS = "🧭";
    private static final String ICON_SPEED = "⚡";
    private static final String ICON_CLOCK_MORNING = "🕖";
    private static final String ICON_CLOCK_DAY = "🕓";
    private static final String ICON_CLOCK_EVENING = "🕒";
    private static final String ICON_CLOCK_NIGHT = "🕰️";

    private static long lastNonFpsUpdateTime = 0;
    private static final long NON_FPS_UPDATE_INTERVAL = 50;

    private static String cachedX = "0.0", cachedY = "0.0", cachedZ = "0.0";
    private static String cachedSystemTime = "", cachedWorldTime = "", cachedDayTime = "";
    private static String cachedWeather = "", cachedFacing = "", cachedSpeed = "";

    public static String format(String text, Minecraft client, OverlayStats stats) {
        if (client.player == null || client.level == null)
            return text;

        LocalPlayer player = client.player;
        ClientLevel level = client.level;

        long now = System.currentTimeMillis();
        if (now - lastNonFpsUpdateTime >= NON_FPS_UPDATE_INTERVAL) {
            updateCachedStats(player, level);
            lastNonFpsUpdateTime = now;
        }

        StringBuilder sb = new StringBuilder(text);
        if (sb.indexOf("{fps}") != -1)
            replace(sb, "{fps}", maybeColor(stats.fps().getCurrent()));
        if (sb.indexOf("{minFps}") != -1)
            replace(sb, "{minFps}", maybeColor(stats.fps().getMin()));
        if (sb.indexOf("{maxFps}") != -1)
            replace(sb, "{maxFps}", maybeColor(stats.fps().getMax()));

        if (sb.indexOf("{x}") != -1)
            replace(sb, "{x}", cachedX);
        if (sb.indexOf("{y}") != -1)
            replace(sb, "{y}", cachedY);
        if (sb.indexOf("{z}") != -1)
            replace(sb, "{z}", cachedZ);

        if (sb.indexOf("{systemTime}") != -1)
            replace(sb, "{systemTime}", cachedSystemTime);
        if (sb.indexOf("{worldTime}") != -1)
            replace(sb, "{worldTime}", cachedWorldTime);
        if (sb.indexOf("{dayTime}") != -1)
            replace(sb, "{dayTime}", cachedDayTime);
        if (sb.indexOf("{weather}") != -1)
            replace(sb, "{weather}", cachedWeather);

        if (sb.indexOf("{currentRam}") != -1)
            replace(sb, "{currentRam}", stats.system().getCurrentRamMb());
        if (sb.indexOf("{maxRam}") != -1)
            replace(sb, "{maxRam}", stats.system().getMaxRamMb());
        if (sb.indexOf("{ramPercent}") != -1)
            replace(sb, "{ramPercent}", stats.system().getRamPercent());

        if (sb.indexOf("{sessionTime}") != -1)
            replace(sb, "{sessionTime}", stats.session().getFormattedDuration());
        if (sb.indexOf("{facing}") != -1)
            replace(sb, "{facing}", cachedFacing);
        if (sb.indexOf("{playerSpeed}") != -1)
            replace(sb, "{playerSpeed}", cachedSpeed);

        return sb.toString();
    }

    private static void updateCachedStats(LocalPlayer player, ClientLevel level) {
        cachedX = String.format("%.1f", player.getX());
        cachedY = String.format("%.1f", player.getY());
        cachedZ = String.format("%.1f", player.getZ());

        cachedSystemTime = getSystemTime();
        cachedWorldTime = getWorldTime(level);
        cachedDayTime = getDayTime(level);
        cachedWeather = getWeather(level);
        cachedFacing = getFacing(player);
        cachedSpeed = getSpeed(player);
    }

    private static void replace(StringBuilder sb, String target, String replacement) {
        int index = sb.indexOf(target);
        while (index != -1) {
            sb.replace(index, index + target.length(), replacement);
            index = sb.indexOf(target, index + replacement.length());
        }
    }

    private static String maybeColor(int value) {
        if (!InfoOverlayConfig.colorOnThreshold)
            return String.valueOf(value);
        return value < InfoOverlayConfig.colorThreshold ? "§c" + value + "§r" : String.valueOf(value);
    }

    private static String getSystemTime() {
        long now = System.currentTimeMillis();
        return String.format("%tH:%tM %s", now, now, getClockIcon(now));
    }

    private static String getClockIcon(long time) {
        return getClockIconForHour(LocalTime.now().getHour());
    }

    private static long getDayTimeTicks(ClientLevel level) {
        return level.dimensionType().defaultClock()
                .map(clock -> level.clockManager().getInstance(clock).totalTicks())
                .orElseGet(() -> level.getLevelData().getGameTime());
    }

    private static String getWorldTime(ClientLevel level) {
        long time = (getDayTimeTicks(level) % 24000L + 24000L) % 24000L;
        int hours = (int) ((6 + (time / 1000) % 24) % 24);
        int minutes = (int) ((time % 1000) * 60 / 1000);
        return String.format("%02d:%02d %s", hours, minutes, getClockIconForHour(hours));
    }

    private static String getClockIconForHour(int hour) {
        if (hour >= 6 && hour < 12)
            return ICON_CLOCK_MORNING;
        if (hour >= 12 && hour < 18)
            return ICON_CLOCK_DAY;
        if (hour >= 18 && hour < 22)
            return ICON_CLOCK_EVENING;
        return ICON_CLOCK_NIGHT;
    }

    private static String getDayTime(ClientLevel level) {
        long time = (getDayTimeTicks(level) % 24000L + 24000L) % 24000L;
        return (time < 13000L)
                ? Component.translatable("fpsoverlay.daytime.day").getString() + " " + ICON_SUN
                : Component.translatable("fpsoverlay.daytime.night").getString() + " " + ICON_MOON;
    }

    private static String getWeather(ClientLevel level) {
        if (level.isThundering())
            return Component.translatable("fpsoverlay.weather.thunder").getString() + " " + ICON_THUNDER;
        if (level.isRaining())
            return Component.translatable("fpsoverlay.weather.rain").getString() + " " + ICON_RAIN;
        return Component.translatable("fpsoverlay.weather.clear").getString() + " " + ICON_SUN;
    }

    private static String getFacing(LocalPlayer player) {
        float yaw = (player.getYRot() % 360 + 360) % 360;
        String dirKey = "fpsoverlay.direction.unknown";
        if (yaw >= 315 || yaw < 45)
            dirKey = "fpsoverlay.direction.south";
        else if (yaw >= 45 && yaw < 135)
            dirKey = "fpsoverlay.direction.west";
        else if (yaw >= 135 && yaw < 225)
            dirKey = "fpsoverlay.direction.north";
        else if (yaw >= 225 && yaw < 315)
            dirKey = "fpsoverlay.direction.east";
        return Component.translatable(dirKey).getString() + " " + ICON_COMPASS;
    }

    private static String getSpeed(LocalPlayer player) {
        double speed = player.getDeltaMovement().length();
        return String.format("%.2f %s", speed, ICON_SPEED);
    }
}