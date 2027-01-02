package hu.mineshop;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.JoinConfiguration;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Display;
import org.bukkit.entity.Entity;
import org.bukkit.entity.TextDisplay;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.world.ChunkLoadEvent;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.scheduler.BukkitTask;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

final class ResetHologram implements Listener {
    private static final MiniMessage MINI_MESSAGE = MiniMessage.miniMessage();
    private static final List<String> DEFAULT_LINES = List.of(
            "<gold><bold>MineShop Economy Reset</bold></gold>",
            "<yellow>%mineshop_economyreset%</yellow>",
            "<gray>%mineshop_economyreset_date%</gray>"
    );

    private final MineShopPlugin plugin;
    private final NamespacedKey markerKey;
    private final File file;
    private YamlConfiguration settings;
    private BukkitTask updateTask;
    private TextDisplay display;

    ResetHologram(MineShopPlugin plugin) {
        this.plugin = plugin;
        this.markerKey = new NamespacedKey(plugin, "economy_reset_hologram");
        this.file = new File(plugin.getDataFolder(), "data/economy-hologram.yml");
    }

    void start() {
        this.settings = YamlConfiguration.loadConfiguration(this.file);
        Bukkit.getPluginManager().registerEvents(this, this.plugin);
        this.removeTaggedDisplays();
        this.ensureDisplay();
        this.updateTask = Bukkit.getScheduler().runTaskTimer(this.plugin, this::tick, 20L, 20L);
    }

    void stop() {
        if (this.updateTask != null) {
            this.updateTask.cancel();
            this.updateTask = null;
        }
        this.display = null;
    }

    void set(org.bukkit.entity.Player player) {
        Location location = player.getLocation().clone().add(0, 1.5, 0);
        this.settings.set("world", location.getWorld().getName());
        this.settings.set("x", location.getX());
        this.settings.set("y", location.getY());
        this.settings.set("z", location.getZ());
        if (this.settings.getStringList("lines").isEmpty()) {
            this.settings.set("lines", DEFAULT_LINES);
        }
        if (!this.save()) {
            player.sendMessage("A hologram pozícióját nem sikerült elmenteni.");
            return;
        }
        this.removeTaggedDisplays();
        this.ensureDisplay();
        this.update();
        player.sendMessage("Az economy reset hologram elhelyezve.");
    }

    void remove(CommandSender sender) {
        this.settings.set("world", null);
        this.settings.set("x", null);
        this.settings.set("y", null);
        this.settings.set("z", null);
        if (!this.save()) {
            sender.sendMessage("A hologram beállításait nem sikerült elmenteni.");
            return;
        }
        this.removeTaggedDisplays();
        sender.sendMessage("Az economy reset hologram törölve.");
    }

    @EventHandler
    public void onChunkLoad(ChunkLoadEvent event) {
        if (!this.hasPosition()) {
            this.removeTaggedDisplays(event.getChunk());
            return;
        }
        Location saved = this.savedLocation();
        Chunk chunk = event.getChunk();
        if (saved == null || !saved.getWorld().equals(chunk.getWorld())
                || saved.getBlockX() >> 4 != chunk.getX() || saved.getBlockZ() >> 4 != chunk.getZ()) {
            this.removeTaggedDisplays(chunk);
            return;
        }
        Bukkit.getScheduler().runTask(this.plugin, this::ensureDisplay);
    }

    private void update() {
        if (this.display == null || !this.display.isValid()) {
            return;
        }

        List<String> lines = this.settings.getStringList("lines");
        if (lines.isEmpty()) {
            lines = DEFAULT_LINES;
        }
        ArrayList<Component> rendered = new ArrayList<>(lines.size());
        for (String line : lines) {
            String text = line
                    .replace("%mineshop_economyreset_short%", MineShopExpansion.remaining(this.plugin, true))
                    .replace("%mineshop_economyreset_date%", MineShopExpansion.resetDate(this.plugin))
                    .replace("%mineshop_economyreset%", MineShopExpansion.remaining(this.plugin, false));
            rendered.add(MINI_MESSAGE.deserialize(text));
        }
        this.display.text(Component.join(JoinConfiguration.newlines(), rendered));
    }

    private void tick() {
        this.ensureDisplay();
        this.update();
    }

    private void ensureDisplay() {
        if (!this.hasPosition()) {
            return;
        }
        Location location = this.savedLocation();
        if (location == null) {
            return;
        }
        World world = location.getWorld();
        if (world == null || !world.isChunkLoaded(location.getBlockX() >> 4, location.getBlockZ() >> 4)) {
            return;
        }

        TextDisplay existing = null;
        for (Entity entity : world.getChunkAt(location).getEntities()) {
            if (!this.isMarked(entity)) {
                continue;
            }
            if (existing == null && entity instanceof TextDisplay textDisplay) {
                existing = textDisplay;
            } else {
                entity.remove();
            }
        }
        if (existing != null) {
            this.display = existing;
            this.update();
            return;
        }
        this.display = world.spawn(location, TextDisplay.class, textDisplay -> {
            textDisplay.getPersistentDataContainer().set(this.markerKey, PersistentDataType.BYTE, (byte) 1);
            textDisplay.setBillboard(Display.Billboard.CENTER);
            textDisplay.setAlignment(TextDisplay.TextAlignment.CENTER);
            textDisplay.setSeeThrough(false);
            textDisplay.setShadowed(false);
            textDisplay.setDefaultBackground(false);
            textDisplay.setPersistent(true);
            textDisplay.setGravity(false);
        });
        this.update();
    }

    private boolean hasPosition() {
        return this.settings != null && this.settings.getString("world") != null
                && this.settings.contains("x") && this.settings.contains("y") && this.settings.contains("z");
    }

    private Location savedLocation() {
        if (!this.hasPosition()) {
            return null;
        }
        World world = Bukkit.getWorld(this.settings.getString("world"));
        return world == null ? null : new Location(world, this.settings.getDouble("x"),
                this.settings.getDouble("y"), this.settings.getDouble("z"));
    }

    private boolean isMarked(Entity entity) {
        return entity.getPersistentDataContainer().has(this.markerKey, PersistentDataType.BYTE);
    }

    private void removeTaggedDisplays() {
        for (World world : Bukkit.getWorlds()) {
            for (Entity entity : world.getEntities()) {
                if (this.isMarked(entity)) {
                    entity.remove();
                }
            }
        }
        this.display = null;
    }

    private void removeTaggedDisplays(Chunk chunk) {
        for (Entity entity : chunk.getEntities()) {
            if (this.isMarked(entity)) {
                entity.remove();
            }
        }
    }

    private boolean save() {
        File parent = this.file.getParentFile();
        if (parent != null && !parent.exists() && !parent.mkdirs()) {
            this.plugin.getLogger().severe("Nem sikerült létrehozni a hologram adatkönyvtárát.");
            return false;
        }
        try {
            this.settings.save(this.file);
            return true;
        } catch (IOException e) {
            this.plugin.getLogger().severe("Nem sikerült elmenteni a hologram beállításait: " + e.getMessage());
            return false;
        }
    }
}
