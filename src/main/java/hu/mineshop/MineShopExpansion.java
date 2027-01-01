package hu.mineshop;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.OfflinePlayer;

import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class MineShopExpansion extends PlaceholderExpansion {
    private static final DateTimeFormatter RESET_DATE =
            DateTimeFormatter.ofPattern("yyyy.MM.dd HH:mm", Locale.ROOT).withZone(ZoneId.of("Europe/Budapest"));

    private final MineShopPlugin plugin;

    public MineShopExpansion(MineShopPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public String getIdentifier() {
        return "mineshop";
    }

    @Override
    public String getAuthor() {
        return String.join(", ", plugin.getDescription().getAuthors());
    }

    @Override
    public String getVersion() {
        return plugin.getDescription().getVersion();
    }

    @Override
    public boolean persist() {
        return true;
    }

    @Override
    public String onRequest(OfflinePlayer player, String params) {
        return switch (params.toLowerCase(Locale.ROOT)) {
            case "economyreset" -> remaining(plugin, false);
            case "economyreset_short" -> remaining(plugin, true);
            case "economyreset_date" -> resetDate(plugin);
            default -> null;
        };
    }

    static String remaining(MineShopPlugin plugin, boolean compact) {
        long nextReset = nextReset(plugin);
        if (nextReset < 0L) {
            return "Kikapcsolva";
        }
        if (nextReset == 0L) {
            return "Ismeretlen";
        }
        long remaining = nextReset - System.currentTimeMillis();
        if (remaining <= 0L) {
            return "Hamarosan";
        }

        Duration duration = Duration.ofMillis(remaining);
        long days = duration.toDays();
        long hours = duration.minusDays(days).toHours();
        long minutes = duration.minusDays(days).minusHours(hours).toMinutes();
        return compact
                ? days + "n " + hours + "ó " + minutes + "p"
                : days + " nap " + hours + " óra " + minutes + " perc";
    }

    static String resetDate(MineShopPlugin plugin) {
        long nextReset = nextReset(plugin);
        if (nextReset < 0L) {
            return "Kikapcsolva";
        }
        if (nextReset == 0L) {
            return "Ismeretlen";
        }
        if (nextReset <= System.currentTimeMillis()) {
            return "Hamarosan";
        }
        return RESET_DATE.format(Instant.ofEpochMilli(nextReset));
    }

    private static long nextReset(MineShopPlugin plugin) {
        if (!plugin.isEconomyResetEnabled()) {
            return -1L;
        }
        return plugin.getNextEconomyResetMillis();
    }
}
