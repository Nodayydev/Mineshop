package hu.mineshop;

import java.io.File;
import java.io.IOException;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.NumberFormat;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.stream.IntStream;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.milkbowl.vault.economy.Economy;
import net.milkbowl.vault.economy.EconomyResponse;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.OfflinePlayer;
import org.bukkit.block.Container;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryCreativeEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.BlockStateMeta;
import org.bukkit.inventory.meta.BundleMeta;
import org.bukkit.inventory.meta.EnchantmentStorageMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;

public final class MineShopPlugin extends JavaPlugin implements Listener {
   private Economy economy;
   private final Map<String, MineShopPlugin.Category> categories = new LinkedHashMap<>();
   private final Map<Material, Double> basePrices = new EnumMap<>(Material.class);
   private final Map<Material, String> shopOf = new EnumMap<>(Material.class);
   private final Map<String, MineShopPlugin.SaleData> saleData = new HashMap<>();
   private final Set<String> shopKeys = new HashSet<>();
   private final Map<UUID, Integer> categoryPages = new HashMap<>();
   private final Set<UUID> trading = new HashSet<>();
   private final List<Integer> itemSlots = new ArrayList<>();
   private final Object salesSaveLock = new Object();
   private int menuSize = 54;
   private long salesRevision;
   private boolean salesSaveQueued;
   private boolean resetPressureOnLoad;
   private SellChests sellChests;
   private SpawnerPurge spawnerPurge;
   private ResetHologram resetHologram;
   private static final String PRICE_MARKER = ChatColor.DARK_GRAY + "[MineShop]";
   private static final int OFFHAND_SLOT = 40;
   private NamespacedKey categoryKey;
   private NamespacedKey materialKey;
   private NamespacedKey actionKey;
   private File pricesFile;
   private File salesFile;
   private File resetFile;
   private volatile long lastEconomyReset;
   private long quarterSoldTotal;
   private EconomyStorage economyStorage;
   private YamlConfiguration prices;
   private Map<UUID, Double> wealthCache = Map.of();
   private long wealthCachedAt;
   private static final List<String> WOODS = List.of(
      "OAK", "SPRUCE", "BIRCH", "JUNGLE", "ACACIA", "DARK_OAK", "MANGROVE", "CHERRY", "PALE_OAK", "POPLAR", "CRIMSON", "WARPED"
   );
   private static final List<Integer> BUILDING_WOOD_SLOTS = IntStream.range(0, 36).boxed().toList();
   private static final List<String> BUILDING_STONE = List.of(
      "DIRT",
      "GRAVEL",
      "SAND",
      "GRANITE",
      "DIORITE",
      "ANDESITE",
      "TUFF",
      "CLAY",
      "MUD",
      "COBBLESTONE",
      "MOSSY_COBBLESTONE",
      "COBBLED_DEEPSLATE",
      "NETHERRACK",
      "BASALT",
      "QUARTZ_BLOCK",
      "PACKED_MUD",
      "CINNABAR",
      "SULFUR",
      "BONE_BLOCK",
      "CALCITE",
      "SMOOTH_BASALT",
      "END_STONE",
      "AMETHYST_BLOCK",
      "PRISMARINE",
      "BLACKSTONE",
      "OBSIDIAN",
      "CRYING_OBSIDIAN",
      "COPPER_BLOCK",
      "RED_SAND",
      "SOUL_SAND",
      "NETHER_WART_BLOCK",
      "WARPED_WART_BLOCK",
      "BAMBOO_BLOCK",
      "SNOW_BLOCK",
      "MOSS_BLOCK",
      "PALE_MOSS_BLOCK"
   );
   private static final Set<String> HIDDEN_STONE = Set.of(
      "STONE_STAIRS",
      "STONE_SLAB",
      "SMOOTH_STONE",
      "SMOOTH_STONE_SLAB",
      "STONE_BRICKS",
      "STONE_BRICK_STAIRS",
      "STONE_BRICK_SLAB",
      "STONE_BRICK_WALL",
      "CHISELED_STONE_BRICKS",
      "CRACKED_STONE_BRICKS",
      "MOSSY_STONE_BRICKS",
      "MOSSY_STONE_BRICK_SLAB",
      "MOSSY_STONE_BRICK_STAIRS",
      "MOSSY_STONE_BRICK_WALL",
      "MOSSY_COBBLESTONE_SLAB",
      "MOSSY_COBBLESTONE_STAIRS",
      "MOSSY_COBBLESTONE_WALL",
      "COBBLESTONE_STAIRS",
      "COBBLESTONE_SLAB",
      "COBBLESTONE_WALL",
      "POLISHED_DEEPSLATE",
      "POLISHED_DEEPSLATE_SLAB",
      "POLISHED_DEEPSLATE_STAIRS",
      "POLISHED_DEEPSLATE_WALL",
      "DEEPSLATE_BRICKS",
      "DEEPSLATE_BRICK_SLAB",
      "DEEPSLATE_BRICK_STAIRS",
      "DEEPSLATE_BRICK_WALL",
      "DEEPSLATE_TILES",
      "DEEPSLATE_TILE_SLAB",
      "DEEPSLATE_TILE_STAIRS",
      "DEEPSLATE_TILE_WALL",
      "CHISELED_DEEPSLATE",
      "CRACKED_DEEPSLATE_BRICKS",
      "CRACKED_DEEPSLATE_TILES",
      "COBBLED_DEEPSLATE_SLAB",
      "COBBLED_DEEPSLATE_STAIRS",
      "COBBLED_DEEPSLATE_WALL",
      "TUFF_BRICKS",
      "TUFF_BRICK_SLAB",
      "TUFF_BRICK_STAIRS",
      "TUFF_BRICK_WALL",
      "TUFF_SLAB",
      "TUFF_STAIRS",
      "TUFF_WALL",
      "CHISELED_TUFF",
      "CHISELED_TUFF_BRICKS",
      "POLISHED_TUFF_SLAB",
      "POLISHED_TUFF_STAIRS",
      "POLISHED_TUFF_WALL",
      "DRIPSTONE_BLOCK",
      "POINTED_DRIPSTONE",
      "SANDSTONE",
      "SANDSTONE_SLAB",
      "SANDSTONE_STAIRS",
      "SANDSTONE_WALL",
      "CUT_SANDSTONE",
      "CUT_SANDSTONE_SLAB",
      "SMOOTH_SANDSTONE",
      "SMOOTH_SANDSTONE_SLAB",
      "SMOOTH_SANDSTONE_STAIRS",
      "CHISELED_SANDSTONE",
      "RED_SANDSTONE",
      "RED_SANDSTONE_SLAB",
      "RED_SANDSTONE_STAIRS",
      "RED_SANDSTONE_WALL",
      "CUT_RED_SANDSTONE",
      "CUT_RED_SANDSTONE_SLAB",
      "SMOOTH_RED_SANDSTONE",
      "SMOOTH_RED_SANDSTONE_SLAB",
      "SMOOTH_RED_SANDSTONE_STAIRS",
      "CHISELED_RED_SANDSTONE",
      "BLACKSTONE_SLAB",
      "BLACKSTONE_STAIRS",
      "BLACKSTONE_WALL",
      "POLISHED_BLACKSTONE_SLAB",
      "POLISHED_BLACKSTONE_STAIRS",
      "POLISHED_BLACKSTONE_WALL",
      "POLISHED_BLACKSTONE_BRICKS",
      "POLISHED_BLACKSTONE_BRICK_SLAB",
      "POLISHED_BLACKSTONE_BRICK_STAIRS",
      "POLISHED_BLACKSTONE_BRICK_WALL",
      "CRACKED_POLISHED_BLACKSTONE_BRICKS",
      "CHISELED_POLISHED_BLACKSTONE",
      "POLISHED_BLACKSTONE_BUTTON",
      "POLISHED_BLACKSTONE_PRESSURE_PLATE",
      "GILDED_BLACKSTONE",
      "POLISHED_BASALT",
      "GRANITE_SLAB",
      "GRANITE_STAIRS",
      "GRANITE_WALL",
      "POLISHED_GRANITE_SLAB",
      "POLISHED_GRANITE_STAIRS",
      "DIORITE_SLAB",
      "DIORITE_STAIRS",
      "DIORITE_WALL",
      "POLISHED_DIORITE_SLAB",
      "POLISHED_DIORITE_STAIRS",
      "ANDESITE_SLAB",
      "ANDESITE_STAIRS",
      "ANDESITE_WALL",
      "POLISHED_ANDESITE_SLAB",
      "POLISHED_ANDESITE_STAIRS",
      "END_STONE_BRICK_SLAB",
      "END_STONE_BRICK_STAIRS",
      "END_STONE_BRICK_WALL",
      "PURPUR_SLAB",
      "PURPUR_STAIRS"
   );

   public void onEnable() {
      this.saveDefaultConfig();
      this.addStorageDefaults();
      this.loadLayout();
      this.categoryKey = new NamespacedKey(this, "category");
      this.materialKey = new NamespacedKey(this, "material");
      this.actionKey = new NamespacedKey(this, "action");
      if (!this.setupEconomy()) {
         this.getLogger().severe("Vault vagy Vault-kompatibilis economy plugin nem található. A plugin leáll.");
         Bukkit.getPluginManager().disablePlugin(this);
      } else {
         ShopFiles.ensure(this);
         this.loadShops();
         this.loadPrices();

         try {
            this.economyStorage = EconomyStorage.open(this, this.getConfig());
            this.loadSales();
         } catch (Exception var3) {
            this.getLogger().severe("Nem sikerült megnyitni az economy adattárolót: " + var3.getMessage());
            Bukkit.getPluginManager().disablePlugin(this);
            return;
         }

         if (this.resetPressureOnLoad) {
            for (MineShopPlugin.SaleData data : this.saleData.values()) {
               data.pressure = 0.0;
            }

            this.saveSales();
            this.prices.set("revision", 6);
            this.saveYaml(this.prices, this.pricesFile);
            this.resetPressureOnLoad = false;
            this.getLogger()
               .info(
                  "Az eladási nyomás egyszer nullázva lett. A 64 darabos 1%-os áresés a régi, meredek görbével nem fér össze. Az eladott darabszám megmaradt."
               );
         }

         this.sellChests = new SellChests(this);
         this.sellChests.load();
         this.spawnerPurge = new SpawnerPurge(this);
         this.spawnerPurge.load();
         this.setupEconomyReset();
         this.resetHologram = new ResetHologram(this);
         this.resetHologram.start();
         Objects.requireNonNull(this.getCommand("shop")).setExecutor((sender, command, label, args) -> {
            if (sender instanceof Player player) {
               this.openCategories(player);
               return true;
            } else {
               sender.sendMessage("Ezt a parancsot játékos használhatja.");
               return true;
            }
         });
         Objects.requireNonNull(this.getCommand("economyreset"))
            .setExecutor(
               (sender, command, label, args) -> {
                  if (!sender.hasPermission("mineshop.economyreset")) {
                     sender.sendMessage(this.color("&cNincs jogosultságod ehhez a parancshoz."));
                     return true;
                  } else if (args.length > 0) {
                     if (args.length == 2 && "hologram".equalsIgnoreCase(args[0])) {
                        if ("set".equalsIgnoreCase(args[1])) {
                           if (sender instanceof Player player) {
                              this.resetHologram.set(player);
                           } else {
                              sender.sendMessage("Ezt a parancsot játékos használhatja.");
                           }
                        } else if ("remove".equalsIgnoreCase(args[1])) {
                           this.resetHologram.remove(sender);
                        } else {
                           sender.sendMessage(this.color("&eHasználat: /economyreset hologram <set|remove>"));
                        }
                        return true;
                     }
                     sender.sendMessage(this.color("&eHasználat: /economyreset [hologram <set|remove>]"));
                     return true;
                  } else {
                     sender.sendMessage(
                        this.color(
                           this.performEconomyReset() ? "&aAz economy reset lefutott." : "&cAz economy reset nem sikerült; nézd meg a szerver konzolját."
                        )
                     );
                     return true;
                  }
               }
            );
         Objects.requireNonNull(this.getCommand("economyreset"))
            .setTabCompleter(
               (sender, command, alias, args) -> {
                  if (args.length == 1) {
                     return List.of("hologram").stream()
                        .filter(option -> option.startsWith(args[0].toLowerCase(Locale.ROOT)))
                        .toList();
                  }
                  if (args.length == 2 && "hologram".equalsIgnoreCase(args[0])) {
                     return List.of("set", "remove").stream()
                        .filter(option -> option.startsWith(args[1].toLowerCase(Locale.ROOT)))
                        .toList();
                  }
                  return List.of();
               }
            );
         Bukkit.getPluginManager().registerEvents(this, this);
         Bukkit.getPluginManager().registerEvents(this.sellChests, this);
         this.sellChests.start();
         if (Bukkit.getPluginManager().getPlugin("PlaceholderAPI") != null) {
            new MineShopExpansion(this).register();
         }
         this.getLogger().info("MineShop elindult: " + this.categories.size() + " kategória, " + this.shopKeys.size() + " termék.");
      }
   }

   private void addStorageDefaults() {
      this.getConfig().addDefault("economy-reset.enabled", true);
      this.getConfig().addDefault("economy-reset.interval-months", 3);
      this.getConfig().addDefault("economy-reset.reset-balances", true);
      this.getConfig().addDefault("storage.type", "sqlite");
      this.getConfig().addDefault("storage.sqlite.file", "data/economy.db");
      this.getConfig().addDefault("storage.mysql.host", "127.0.0.1");
      this.getConfig().addDefault("storage.mysql.port", 3306);
      this.getConfig().addDefault("storage.mysql.database", "mineshop");
      this.getConfig().addDefault("storage.mysql.username", "root");
      this.getConfig().addDefault("storage.mysql.password", "");
      this.getConfig().addDefault("storage.mysql.use-ssl", false);
      this.getConfig().addDefault("storage.mysql.table-prefix", "mineshop_");
      this.getConfig().addDefault("menus.categories-name", "Szerver shop");
      this.getConfig().addDefault("menus.categories-color", "E0E0E0");
      this.getConfig().addDefault("menus.fill-item.material", "GRAY_STAINED_GLASS_PANE");
      this.getConfig().addDefault("menus.fill-item.displayname", " ");
      this.getConfig().addDefault("economy.sale-drop-per-stack", 0.01);
      this.getConfig().addDefault("economy.linked-drop-ratio", 0.01);
      this.getConfig().addDefault("economy.sale-drop-per-item-percent", 0.01);
      this.getConfig().addDefault("economy.buy-rise-per-item-percent", 0.1);
      this.getConfig().addDefault("sell-chest.tiers.1.name", "Egyszeres eladó láda");
      this.getConfig().addDefault("sell-chest.tiers.1.base-price", 100000);
      this.getConfig().addDefault("sell-chest.tiers.1.payout", 0.7);
      this.getConfig().addDefault("sell-chest.tiers.1.interval-ticks", 12);
      this.getConfig().addDefault("sell-chest.tiers.1.icon", HeadTextures.defaultIcon("1"));
      this.getConfig().addDefault("sell-chest.tiers.1.command", HeadTextures.defaultCommand("1"));
      this.getConfig().addDefault("sell-chest.tiers.2.name", "Kétszeres eladó láda");
      this.getConfig().addDefault("sell-chest.tiers.2.base-price", 500000);
      this.getConfig().addDefault("sell-chest.tiers.2.payout", 0.8);
      this.getConfig().addDefault("sell-chest.tiers.2.interval-ticks", 8);
      this.getConfig().addDefault("sell-chest.tiers.2.icon", HeadTextures.defaultIcon("2"));
      this.getConfig().addDefault("sell-chest.tiers.2.command", HeadTextures.defaultCommand("2"));
      this.getConfig().addDefault("sell-chest.tiers.3.name", "Háromszoros eladó láda");
      this.getConfig().addDefault("sell-chest.tiers.3.base-price", 1000000);
      this.getConfig().addDefault("sell-chest.tiers.3.payout", 0.9);
      this.getConfig().addDefault("sell-chest.tiers.3.interval-ticks", 4);
      this.getConfig().addDefault("sell-chest.tiers.3.icon", HeadTextures.defaultIcon("3"));
      this.getConfig().addDefault("sell-chest.tiers.3.command", HeadTextures.defaultCommand("3"));

      for (String id : HeadTextures.CATEGORY_IDS) {
         this.getConfig().addDefault("menus.category-heads." + id, HeadTextures.defaultCategory(id));
      }

      this.getConfig().addDefault("menus.item-layout", layoutRows());
      if ("Kategóriák".equals(this.getConfig().getString("menus.categories-name"))) {
         this.getConfig().set("menus.categories-name", "Szerver shop");
      }

      List<String> layout = this.getConfig().getStringList("menus.item-layout");
      if (layout.size() < 6 && !isRaisedLayout(layout)) {
         if (layout.size() == 4) {
            layout.add(layout.size() - 1, layout.get(layout.size() - 2));
            this.getConfig().set("menus.item-layout", layout);
         }
      } else {
         if (isRaisedLayout(layout)) {
            this.lowerSectionSlots();
         }

         this.getConfig().set("menus.item-layout", layoutRows());
      }

      this.getConfig().options().copyDefaults(true);
      if (this.getConfig().getInt("menus.category-head-pack", 0) < 1) {
         for (String id : HeadTextures.CATEGORY_IDS) {
            String current = this.getConfig().getString("menus.category-heads." + id, "");
            String texture = HeadTextures.defaultCategory(id);
            if ((current == null || current.isBlank()) && texture != null && !texture.isBlank()) {
               this.getConfig().set("menus.category-heads." + id, texture);
            }
         }

         this.getConfig().set("menus.category-head-pack", 1);
      }

      this.saveConfig();
   }

   private static List<String> layoutRows() {
      return List.of("0 0 0 0 0 0 0 0 0", "0 1 1 1 1 1 1 1 0", "0 1 1 1 1 1 1 1 0", "0 1 1 1 1 1 1 1 0", "0 0 0 0 0 0 0 0 0");
   }

   private static boolean isRaisedLayout(List<String> rows) {
      return rows.size() == 4 && !rows.isEmpty() && rows.get(0).trim().startsWith("0 1");
   }

   private void lowerSectionSlots() {
      File dir = new File(this.getDataFolder(), "sections");
      File[] files = dir.listFiles((folder, name) -> name.toLowerCase(Locale.ROOT).endsWith(".yml"));
      if (files != null) {
         boolean raised = false;
         List<YamlConfiguration> loaded = new ArrayList<>();
         List<File> targets = new ArrayList<>();

         for (File file : files) {
            YamlConfiguration yaml = YamlConfiguration.loadConfiguration(file);
            int slot = yaml.getInt("slot", -1);
            if (slot >= 1 && slot <= 7) {
               raised = true;
            }

            loaded.add(yaml);
            targets.add(file);
         }

         if (raised) {
            for (int i = 0; i < loaded.size(); i++) {
               YamlConfiguration yaml = loaded.get(i);
               int slot = yaml.getInt("slot", -1);
               if (slot >= 1 && slot <= 7 || slot >= 10 && slot <= 16) {
                  yaml.set("slot", slot + 9);

                  try {
                     yaml.save(targets.get(i));
                  } catch (IOException var12) {
                     this.getLogger().warning("A kategória helye nem írható: " + targets.get(i).getName());
                  }
               }
            }
         }
      }
   }

   private void loadLayout() {
      this.itemSlots.clear();
      List<String> rows = this.getConfig().getStringList("menus.item-layout");
      if (rows.isEmpty()) {
         rows = layoutRows();
      }

      int rowIndex = 0;

      for (String row : rows) {
         if (row != null && rowIndex < 6) {
            String[] cells = row.trim().split("\\s+");

            for (int col = 0; col < cells.length && col < 9; col++) {
               if ("1".equals(cells[col])) {
                  this.itemSlots.add(rowIndex * 9 + col);
               }
            }

            rowIndex++;
         }
      }

      this.menuSize = rowIndex == 0 ? 36 : Math.max(9, Math.min(54, rowIndex * 9));
      if (this.itemSlots.isEmpty()) {
         this.menuSize = 45;
         this.itemSlots.addAll(List.of(10, 11, 12, 13, 14, 15, 16, 19, 20, 21, 22, 23, 24, 25));
      }
   }

   public void onDisable() {
      if (this.resetHologram != null) {
         this.resetHologram.stop();
      }

      if (this.sellChests != null) {
         this.sellChests.save();
      }

      if (this.spawnerPurge != null) {
         this.spawnerPurge.save();
      }

      this.saveSales();
      if (this.economyStorage != null) {
         try {
            this.economyStorage.close();
         } catch (Exception var2) {
            this.getLogger().severe("Adatbázis bezárási hiba: " + var2.getMessage());
         }
      }
   }

   private void setupEconomyReset() {
      this.resetFile = new File(this.getDataFolder(), "data/economy-reset.yml");
      if (!this.getConfig().getBoolean("economy-reset.enabled", true)) {
         this.getLogger().info("Az economy reset ki van kapcsolva.");
      } else {
         try {
            if (this.economyStorage != null && this.economyStorage.isSql()) {
               this.lastEconomyReset = this.economyStorage.getLastReset();
            } else {
               this.lastEconomyReset = YamlConfiguration.loadConfiguration(this.resetFile).getLong("last-reset", 0L);
            }

            if (this.lastEconomyReset <= 0L) {
               this.lastEconomyReset = System.currentTimeMillis();
               this.saveEconomyResetTimestamp();
               this.getLogger().info("Economy reset ütemezve: " + this.resetIntervalMonths() + " hónap múlva.");
            } else {
               this.runEconomyResetIfDue();
            }

            Bukkit.getScheduler().runTaskTimer(this, this::runEconomyResetIfDue, 72000L, 72000L);
         } catch (Exception var2) {
            this.getLogger().severe("Nem sikerült beállítani az economy resetet: " + var2.getMessage());
         }
      }
   }

   private int resetIntervalMonths() {
      return Math.max(1, this.getConfig().getInt("economy-reset.interval-months", 3));
   }

   public boolean isEconomyResetEnabled() {
      return this.getConfig().getBoolean("economy-reset.enabled", true);
   }

   public long getNextEconomyResetMillis() {
      long lastReset = this.lastEconomyReset;
      return lastReset <= 0L
         ? 0L
         : Instant.ofEpochMilli(lastReset).atZone(ZoneOffset.UTC).plusMonths(this.resetIntervalMonths()).toInstant().toEpochMilli();
   }

   private void runEconomyResetIfDue() {
      if (this.sellChests != null) {
         try {
            this.sellChests.retryPurge();
         } catch (RuntimeException var6) {
            this.getLogger().warning("Eladó láda utólagos törlése sikertelen: " + var6.getMessage());
         }
      }

      if (this.spawnerPurge != null) {
         try {
            this.spawnerPurge.retryPurge();
         } catch (RuntimeException var5) {
            this.getLogger().warning("Spawner utólagos törlése sikertelen: " + var5.getMessage());
         }
      }

      if (this.isEconomyResetEnabled() && this.lastEconomyReset > 0L) {
         long now = System.currentTimeMillis();
         long nextReset = this.getNextEconomyResetMillis();
         if (now >= nextReset) {
            this.performEconomyReset();
         }
      }
   }

   private boolean performEconomyReset() {
      try {
         long now = System.currentTimeMillis();
         synchronized (this.salesSaveLock) {
            if (this.economyStorage != null && this.economyStorage.isSql()) {
               this.economyStorage.resetEconomy(now);
            }

            for (MineShopPlugin.SaleData data : this.saleData.values()) {
               data.pressure = 0.0;
               data.lastSale = now;
            }

            this.quarterSoldTotal = 0L;
            this.lastEconomyReset = now;
         }

         if (this.economyStorage == null || !this.economyStorage.isSql()) {
            this.saveSales();
         }

         this.saveEconomyResetTimestamp();
         int cleared = this.resetBalances();
         int[] spawnersPurged = this.spawnerPurge == null ? new int[]{0, 0, 0, 0} : this.spawnerPurge.purgeForReset();
         int[] purged = this.sellChests == null ? new int[]{0, 0, 0} : this.sellChests.purgeForReset();
         this.refreshOpenShops();

         for (Player online : Bukkit.getOnlinePlayers()) {
            online.sendMessage(this.color("&e" + this.tr(online, "msg.reset")));
         }

         String waiting = purged[2] > 0 ? " " + purged[2] + " láda a világ betöltése után törlődik." : "";
         String spawnerWaiting = spawnersPurged[3] > 0 ? " " + spawnersPurged[3] + " spawner-chunk a világ betöltése után törlődik." : "";
         this.getLogger()
            .info(
               "Economy reset kész: az eladási százalékok nullázódtak, "
                  + cleared
                  + " egyenleg lett 0, "
                  + purged[0]
                  + " lerakott eladó láda törlődött, "
                  + purged[1]
                  + " láda item került ki az online játékosoktól."
                  + waiting
                  + " "
                  + spawnersPurged[0]
                  + " lerakott spawner törlődött, "
                  + spawnersPurged[1]
                  + " spawner item került ki (ládákból és inventorykból)."
                  + spawnerWaiting
                  + " Az összesített eladási darabszám megmaradt. Következő reset "
                  + this.resetIntervalMonths()
                  + " hónap múlva."
            );
         return true;
      } catch (Exception var9) {
         this.getLogger().severe("Economy reset hiba: " + var9.getMessage());
         return false;
      }
   }

   private int resetBalances() {
      if (this.economy != null && this.getConfig().getBoolean("economy-reset.reset-balances", true)) {
         Set<UUID> seen = new HashSet<>();
         int cleared = 0;
         List<OfflinePlayer> players = new ArrayList<>();
         Collections.addAll(players, Bukkit.getOfflinePlayers());
         players.addAll(Bukkit.getOnlinePlayers());

         for (OfflinePlayer offline : players) {
            if (offline != null && seen.add(offline.getUniqueId())) {
               try {
                  if (this.economy.hasAccount(offline)) {
                     double balance = this.economy.getBalance(offline);
                     if (Double.isFinite(balance) && !(Math.abs(balance) < 1.0E-4)) {
                        if (balance > 0.0) {
                           this.economy.withdrawPlayer(offline, balance);
                        } else {
                           this.economy.depositPlayer(offline, -balance);
                        }

                        double left = this.economy.getBalance(offline);
                        if (Double.isFinite(left) && left > 1.0E-4) {
                           this.economy.withdrawPlayer(offline, left);
                        } else if (Double.isFinite(left) && left < -1.0E-4) {
                           this.economy.depositPlayer(offline, -left);
                        }

                        left = this.economy.getBalance(offline);
                        if (Double.isFinite(left) && Math.abs(left) < 1.0E-4) {
                           cleared++;
                        } else {
                           this.getLogger().warning("Az egyenleg nem lett 0: " + offline.getUniqueId());
                        }
                     }
                  }
               } catch (RuntimeException var10) {
                  this.getLogger().warning("Egyenleg nullázása sikertelen (" + offline.getUniqueId() + "): " + var10.getMessage());
               }
            }
         }

         this.wealthCache = Map.of();
         this.wealthCachedAt = 0L;
         return cleared;
      } else {
         return 0;
      }
   }

   private void refreshOpenShops() {
      for (Player player : Bukkit.getOnlinePlayers()) {
         if (player.getOpenInventory().getTopInventory().getHolder() instanceof MineShopPlugin.ShopHolder holder) {
            if ("root".equals(holder.menu)) {
               this.openCategories(player, holder.page);
            } else {
               MineShopPlugin.Category category = this.categories.get(holder.menu);
               if (category != null) {
                  this.openCategory(player, category, holder.page);
               }
            }
         }
      }
   }

   private void saveEconomyResetTimestamp() throws Exception {
      if (this.economyStorage != null && this.economyStorage.isSql()) {
         this.economyStorage.initializeLastReset(this.lastEconomyReset);
      } else {
         YamlConfiguration yaml = new YamlConfiguration();
         yaml.set("last-reset", this.lastEconomyReset);
         this.saveYaml(yaml, this.resetFile);
      }
   }

   private boolean setupEconomy() {
      if (Bukkit.getPluginManager().getPlugin("Vault") == null) {
         return false;
      } else {
         RegisteredServiceProvider<Economy> provider = Bukkit.getServicesManager().getRegistration(Economy.class);
         if (provider == null) {
            return false;
         } else {
            this.economy = (Economy)provider.getProvider();
            return this.economy != null;
         }
      }
   }

   private void loadShops() {
      this.categories.clear();
      this.shopKeys.clear();
      this.shopOf.clear();

      for (ShopFiles.Section section : ShopFiles.load(this)) {
         List<MineShopPlugin.ShopEntry> entries = new ArrayList<>();
         boolean building = "building".equals(section.id());

         for (ShopFiles.Entry entry : section.entries()) {
            if ((!building || entry.material() == null || !HIDDEN_STONE.contains(entry.material().name()))
               && (entry.material() == null || ShopFiles.sells(section.id(), entry.material().name()))) {
               entries.add(new MineShopPlugin.ShopEntry(entry.priceKey(), entry.material(), entry.page(), entry.slot(), entry.name()));
               this.shopKeys.add(entry.priceKey());
               if (!SellChests.isKey(entry.priceKey())) {
                  this.shopOf.putIfAbsent(entry.material(), section.id());
               }
            }
         }

         this.categories
            .put(
               section.id(),
               new MineShopPlugin.Category(section.id(), section.title(), section.color(), section.icon(), section.slot(), entries, section.pageTitles())
            );
      }
   }

   private void loadPrices() {
      this.pricesFile = new File(this.getDataFolder(), "prices.yml");
      this.prices = YamlConfiguration.loadConfiguration(this.pricesFile);
      int revision = this.prices.getInt("revision", 1);
      Set<Material> shopMaterials = new HashSet<>();

      for (MineShopPlugin.Category category : this.categories.values()) {
         for (MineShopPlugin.ShopEntry entry : category.entries()) {
            if (!SellChests.isKey(entry.priceKey())) {
               shopMaterials.add(entry.material());
            }
         }
      }

      if (revision < 3) {
         ConfigurationSection old = this.prices.getConfigurationSection("items");
         if (old != null) {
            for (String key : new ArrayList(old.getKeys(false))) {
               this.prices.set("items." + key, null);
            }
         }

         for (Material material : shopMaterials) {
            double base = this.catalogBase(material);
            this.basePrices.put(material, base);
            this.prices.set("items." + material.name(), base);
         }

         this.resetPressureOnLoad = true;
      } else {
         ConfigurationSection section = this.prices.getConfigurationSection("items");
         if (section != null) {
            for (String key : section.getKeys(false)) {
               Material material = Material.matchMaterial(key);
               if (material != null && shopMaterials.contains(material)) {
                  double value = this.prices.getDouble("items." + key);
                  if (Double.isFinite(value) && !(value <= 0.0)) {
                     if (material.name().endsWith("_SPAWN_EGG")) {
                        value = Math.max(1000000.0, value);
                     }

                     this.basePrices.put(material, value);
                  }
               }
            }
         }

         boolean changed = false;

         for (Material material : shopMaterials) {
            if (!this.basePrices.containsKey(material)) {
               double base = this.catalogBase(material);
               this.basePrices.put(material, base);
               this.prices.set("items." + material.name(), base);
               changed = true;
            }
         }

         if (revision < 4) {
            for (String keyx : List.of("ELYTRA", "TOTEM_OF_UNDYING")) {
               Material materialx = Material.matchMaterial(keyx);
               if (materialx != null && shopMaterials.contains(materialx)) {
                  this.basePrices.put(materialx, 1000000.0);
                  this.prices.set("items." + keyx, 1000000.0);
                  changed = true;
               }
            }

            this.prices.set("revision", 4);
            changed = true;
         }

         if (revision < 5) {
            for (Material materialx : shopMaterials) {
               double base = this.catalogBase(materialx);
               this.basePrices.put(materialx, base);
               this.prices.set("items." + materialx.name(), base);
            }

            this.prices.set("revision", 5);
            changed = true;
         }

         if (revision < 6) {
            this.resetPressureOnLoad = true;
            this.prices.set("revision", 6);
            changed = true;
         }

         if (shopMaterials.contains(Material.SPAWNER) && this.basePrices.getOrDefault(Material.SPAWNER, 0.0) != 250000.0) {
            this.basePrices.put(Material.SPAWNER, 250000.0);
            this.prices.set("items.SPAWNER", 250000.0);
            changed = true;
         }

         if (changed) {
            this.saveYaml(this.prices, this.pricesFile);
         }
      }
   }

   private double catalogBase(Material material) {
      if (material == Material.SPAWNER) {
         return 250000.0;
      } else if (material.name().endsWith("_SPAWN_EGG")) {
         return 1000000.0;
      } else {
         double catalog = PriceCatalog.price(material);
         return catalog > 0.0 ? catalog : this.defaultBasePrice(material, this.shopOf.getOrDefault(material, ""));
      }
   }

   private double defaultBasePrice(Material material, String categoryId) {
      if (material == Material.SPAWNER) {
         return 250000.0;
      } else if (material.name().endsWith("_SPAWN_EGG")) {
         return 1000000.0;
      } else {
         return switch (categoryId) {
            case "combat", "armory" -> 10.0;
            case "farming" -> 2.0;
            case "redstone" -> 3.0;
            case "magic" -> 8.0;
            default -> material.isBlock() ? 1.0 : 2.0;
         };
      }
   }

   private void loadSales() {
      this.salesFile = new File(this.getDataFolder(), "data/sales.yml");
      if (this.economyStorage != null && this.economyStorage.isSql()) {
         try {
            Map<String, EconomyStorage.SaleRecord> saved = this.economyStorage.load();

            for (Entry<String, EconomyStorage.SaleRecord> entry : saved.entrySet()) {
               EconomyStorage.SaleRecord row = entry.getValue();
               this.saleData.put(entry.getKey(), new MineShopPlugin.SaleData(row.pressure(), row.lastSale(), row.totalSold()));
            }

            this.quarterSoldTotal = this.economyStorage.getQuarterSoldTotal();
            if (!saved.isEmpty()) {
               return;
            }
         } catch (Exception var5) {
            throw new IllegalStateException("Nem sikerült betölteni az economy adatokat az adatbázisból.", var5);
         }
      }

      YamlConfiguration oldSales = YamlConfiguration.loadConfiguration(this.salesFile);
      this.quarterSoldTotal = oldSales.getLong("quarter-sold-total", this.quarterSoldTotal);
      ConfigurationSection section = oldSales.getConfigurationSection("items");
      if (section != null) {
         for (String key : section.getKeys(false)) {
            this.saleData
               .put(
                  this.saleKeyFromYaml(key),
                  new MineShopPlugin.SaleData(
                     oldSales.getDouble("items." + key + ".pressure"),
                     oldSales.getLong("items." + key + ".last-sale", System.currentTimeMillis()),
                     oldSales.getLong("items." + key + ".total-sold", 0L)
                  )
               );
         }
      }

      if (this.economyStorage != null && this.economyStorage.isSql() && !this.saleData.isEmpty()) {
         this.saveSales();
      }
   }

   private Map<String, EconomyStorage.SaleRecord> salesSnapshot() {
      Map<String, EconomyStorage.SaleRecord> snapshot = new LinkedHashMap<>();

      for (Entry<String, MineShopPlugin.SaleData> entry : this.saleData.entrySet()) {
         MineShopPlugin.SaleData data = entry.getValue();
         snapshot.put(entry.getKey(), new EconomyStorage.SaleRecord(data.pressure, data.lastSale, data.totalSold));
      }

      return snapshot;
   }

   void saveSalesAsync() {
      if (this.economyStorage != null && this.economyStorage.isSql()) {
         boolean start;
         synchronized (this.salesSaveLock) {
            this.salesRevision++;
            start = !this.salesSaveQueued;
            this.salesSaveQueued = true;
         }

         if (start) {
            Bukkit.getScheduler().runTaskAsynchronously(this, () -> {
               synchronized (this.salesSaveLock) {
                  try {
                     this.economyStorage.save(this.salesSnapshot());
                     this.economyStorage.saveQuarterSoldTotal(this.quarterSoldTotal);
                  } catch (Exception var4) {
                     this.getLogger().severe("Nem sikerült menteni az economy adatbázisba: " + var4.getMessage());
                  }

                  this.salesSaveQueued = false;
               }
            });
         }
      } else {
         this.saveSales();
      }
   }

   private void saveSales() {
      synchronized (this.salesSaveLock) {
         this.salesRevision++;
         if (this.economyStorage != null && this.economyStorage.isSql()) {
            try {
               this.economyStorage.save(this.salesSnapshot());
               this.economyStorage.saveQuarterSoldTotal(this.quarterSoldTotal);
            } catch (Exception var7) {
               this.getLogger().severe("Nem sikerült menteni az economy adatbázisba: " + var7.getMessage());
            }
         } else if (this.salesFile != null) {
            YamlConfiguration yaml = new YamlConfiguration();
            yaml.set("quarter-sold-total", this.quarterSoldTotal);

            for (Entry<String, MineShopPlugin.SaleData> entry : this.saleData.entrySet()) {
               String path = "items." + this.yamlSaleKey(entry.getKey());
               yaml.set(path + ".pressure", entry.getValue().pressure);
               yaml.set(path + ".last-sale", entry.getValue().lastSale);
               yaml.set(path + ".total-sold", entry.getValue().totalSold);
            }

            this.saveYaml(yaml, this.salesFile);
         }
      }
   }

   private String yamlSaleKey(String key) {
      return key.replace(':', '~');
   }

   private String saleKeyFromYaml(String key) {
      return !key.startsWith("sellchest~") && !key.startsWith("enchantbook~") ? key : key.replace('~', ':');
   }

   private void openCategories(Player player) {
      this.openCategories(player, 0);
   }

   private void openCategories(Player player, int requestedPage) {
      List<MineShopPlugin.ButtonPlace> layout = this.categoryLayout();
      int pages = 1;

      for (MineShopPlugin.ButtonPlace place : layout) {
         pages = Math.max(pages, place.page() + 1);
      }

      int page = Math.max(0, Math.min(requestedPage, pages - 1));
      this.categoryPages.put(player.getUniqueId(), page);
      MineShopPlugin.ShopHolder holder = new MineShopPlugin.ShopHolder("root", page);
      String menuName = this.menuTitle(player);
      String rootTitle = pages > 1 ? menuName + " #" + (page + 1) : menuName;
      Inventory inv = Bukkit.createInventory(holder, this.menuSize, this.framedTitle(rootTitle, this.categoriesColor()));
      holder.inventory = inv;
      this.fillBackground(inv);

      for (MineShopPlugin.ButtonPlace place : layout) {
         if (place.page() == page) {
            ItemStack item = this.categoryButton(player, place.category());
            this.metaData(item, this.categoryKey, place.category().id());
            inv.setItem(place.slot(), item);
         }
      }

      inv.setItem(this.navSlot(0), this.profileButton(player));
      inv.setItem(this.navSlot(4), this.sellAllButton(player));
      if (page > 0) {
         inv.setItem(this.navSlot(3), this.actionButton(Material.ARROW, "&e" + this.tr(player, "btn.prev"), "page-prev"));
      }

      if (page + 1 < pages) {
         inv.setItem(this.navSlot(5), this.actionButton(Material.ARROW, "&e" + this.tr(player, "btn.next"), "page-next"));
      }

      inv.setItem(this.navSlot(8), this.exitButton(player));
      player.openInventory(inv);
   }

   private List<MineShopPlugin.ButtonPlace> categoryLayout() {
      List<MineShopPlugin.ButtonPlace> places = new ArrayList<>();
      boolean[] used = new boolean[this.menuSize];
      List<MineShopPlugin.Category> overflow = new ArrayList<>();
      Map<String, Integer> fixedSlots = Map.ofEntries(
         Map.entry("building", 10),
         Map.entry("decoration", 11),
         Map.entry("storage", 12),
         Map.entry("resources", 13),
         Map.entry("redstone", 14),
         Map.entry("magic", 15),
         Map.entry("misc", 16),
         Map.entry("eladolada", 19),
         Map.entry("farming", 21),
         Map.entry("mobs", 23),
         Map.entry("spawner", 25)
      );

      for (MineShopPlugin.Category category : this.categories.values()) {
         Integer fixed = fixedSlots.get(category.id());
         int slot = fixed == null ? -1 : fixed;
         if (slot >= 0 && slot < this.menuSize && !used[slot]) {
            used[slot] = true;
            places.add(new MineShopPlugin.ButtonPlace(category, 0, slot));
         } else {
            overflow.add(category);
         }
      }

      int page = 0;
      int index = 0;

      for (MineShopPlugin.Category categoryx : overflow) {
         while (true) {
            if (index >= this.itemSlots.size()) {
               page++;
               index = 0;
            }

            int slot = this.itemSlots.get(index);
            if (page != 0 || !used[slot]) {
               if (page == 0) {
                  used[slot] = true;
               }

               places.add(new MineShopPlugin.ButtonPlace(categoryx, page, slot));
               index++;
               break;
            }

            index++;
         }
      }

      return places;
   }

   private void openCategory(Player player, MineShopPlugin.Category category) {
      this.openCategory(player, category, 0);
   }

   private void openCategory(Player player, MineShopPlugin.Category category, int requestedPage) {
      MineShopPlugin.ItemLayout layout = this.itemLayout(category);
      int pages = 1;

      for (MineShopPlugin.ItemPlace place : layout.places()) {
         pages = Math.max(pages, place.page() + 1);
      }

      int page = Math.max(0, Math.min(requestedPage, pages - 1));
      this.categoryPages.put(player.getUniqueId(), page);
      int size = 45;
      MineShopPlugin.ShopHolder holder = new MineShopPlugin.ShopHolder(category.id(), page);
      Inventory inv = Bukkit.createInventory(
         holder, size, this.framedTitle(this.pageHeading(player, this.categoryTitle(player, category), page, pages, layout.titles()), category.color())
      );
      holder.inventory = inv;
      this.fillBackground(inv);

      for (MineShopPlugin.ItemPlace place : layout.places()) {
         if (place.page() == page) {
            inv.setItem(place.slot(), this.shopItem(player, place.entry()));
         }
      }

      inv.setItem(this.navSlot(size, 0), this.profileButton(player));
      if (page > 0) {
         inv.setItem(this.navSlot(size, 3), this.actionButton(Material.ARROW, "&e" + this.tr(player, "btn.prev"), "page-prev"));
      }

      inv.setItem(this.navSlot(size, 4), this.exitButton(player));
      if (page + 1 < pages) {
         inv.setItem(this.navSlot(size, 5), this.actionButton(Material.ARROW, "&e" + this.tr(player, "btn.next"), "page-next"));
      }

      inv.setItem(this.navSlot(size, 8), this.actionButton(Material.ARROW, "&e" + this.tr(player, "btn.back"), "back"));
      player.openInventory(inv);
   }

   private MineShopPlugin.ItemLayout itemLayout(MineShopPlugin.Category category) {
      if ("eladolada".equals(category.id())) {
         return this.sellChestLayout(category.entries(), this.itemSlots);
      } else {
         List<Integer> slots = this.itemSlots;
         if ("resources".equals(category.id())) {
            return this.resourceLayout(category.entries(), slots);
         } else if ("decoration".equals(category.id())) {
            return this.decorationLayout(category, slots);
         } else if ("magic".equals(category.id())) {
            return this.magicLayout(category, slots);
         } else if ("spawner".equals(category.id())) {
            return this.spawnerLayout(category, slots);
         } else if ("mobs".equals(category.id())) {
            return this.mobLayout(category);
         } else if (!"building".equals(category.id())) {
            return this.packEntries(category.entries(), category, 0, slots);
         } else {
            List<MineShopPlugin.ShopEntry> logs = new ArrayList<>();
            List<MineShopPlugin.ShopEntry> planks = new ArrayList<>();
            List<MineShopPlugin.ShopEntry> rest = new ArrayList<>();
            Map<String, MineShopPlugin.ShopEntry> byName = new HashMap<>();

            for (MineShopPlugin.ShopEntry entry : category.entries()) {
               if (entry.material() != null) {
                  byName.putIfAbsent(entry.material().name(), entry);
               }

               if (!this.isStrippedWoodLog(entry.material())) {
                  if (this.isWoodLog(entry.material())) {
                     logs.add(entry);
                  } else if (this.isWoodPlanks(entry.material())) {
                     planks.add(entry);
                  } else if (!this.isWoodBlock(entry.material())) {
                     rest.add(entry);
                  }
               }
            }

            List<MineShopPlugin.ItemPlace> places = new ArrayList<>();
            Map<Integer, String> titles = new HashMap<>();
            int page = this.placeWoodGroups(places, titles, logs, planks, BUILDING_WOOD_SLOTS);
            Set<String> placed = new HashSet<>();
            int stoneSlot = 0;

            for (String name : BUILDING_STONE) {
               MineShopPlugin.ShopEntry entry = byName.get(name);
               if (entry != null && stoneSlot < BUILDING_WOOD_SLOTS.size()) {
                  places.add(new MineShopPlugin.ItemPlace(entry, page, BUILDING_WOOD_SLOTS.get(stoneSlot++)));
                  placed.add(name);
               }
            }

            if (stoneSlot > 0) {
               titles.put(page, "Világ kőanyag");
            }

            page++;
            rest.removeIf(entry -> entry.material() != null && (placed.contains(entry.material().name()) || HIDDEN_STONE.contains(entry.material().name())));
            MineShopPlugin.ItemLayout tail = this.packEntries(rest, category, page, slots);
            places.addAll(tail.places());

            for (Entry<Integer, String> title : tail.titles().entrySet()) {
               titles.put(title.getKey(), "Építés".equals(title.getValue()) ? "Építői elemek" : title.getValue());
            }

            return new MineShopPlugin.ItemLayout(places, titles);
         }
      }
   }

   private int placeWoodGroups(
      List<MineShopPlugin.ItemPlace> places,
      Map<Integer, String> titles,
      List<MineShopPlugin.ShopEntry> logs,
      List<MineShopPlugin.ShopEntry> planks,
      List<Integer> slots
   ) {
      Map<Integer, MineShopPlugin.ShopEntry> logsByWood = new HashMap<>();
      Map<Integer, MineShopPlugin.ShopEntry> planksByWood = new HashMap<>();

      for (MineShopPlugin.ShopEntry log : logs) {
         logsByWood.putIfAbsent(this.woodIndex(log.material()), log);
      }

      for (MineShopPlugin.ShopEntry plank : planks) {
         planksByWood.putIfAbsent(this.woodIndex(plank.material()), plank);
      }

      boolean any = false;

      for (int wood = 0; wood < WOODS.size(); wood++) {
         MineShopPlugin.ShopEntry log = logsByWood.get(wood);
         MineShopPlugin.ShopEntry plank = planksByWood.get(wood);
         int logSlot;
         int plankSlot;
         if (wood < 4) {
            logSlot = 9 + wood * 2;
            plankSlot = logSlot + 1;
         } else if (wood < 8) {
            logSlot = 18 + (wood - 4) * 2;
            plankSlot = logSlot + 1;
         } else {
            logSlot = 27 + (wood - 8) * 2;
            plankSlot = logSlot + 1;
         }

         if (log != null && logSlot < slots.size()) {
            places.add(new MineShopPlugin.ItemPlace(log, 0, slots.get(logSlot)));
            any = true;
         }

         if (plank != null && plankSlot < slots.size()) {
            places.add(new MineShopPlugin.ItemPlace(plank, 0, slots.get(plankSlot)));
            any = true;
         }
      }

      if (any) {
         titles.put(0, "Fa anyagok");
      }

      return any ? 1 : 0;
   }

   private MineShopPlugin.ItemLayout decorationLayout(MineShopPlugin.Category category, List<Integer> slots) {
      List<MineShopPlugin.ShopEntry> templates = new ArrayList<>();
      Map<Integer, List<MineShopPlugin.ShopEntry>> pages = new TreeMap<>();

      for (MineShopPlugin.ShopEntry entry : category.entries()) {
         if (this.isTemplate(entry)) {
            templates.add(entry);
         } else {
            pages.computeIfAbsent(Math.max(0, entry.page()), ignored -> new ArrayList<>()).add(entry);
         }
      }

      Integer glassPage = null;
      Integer decorPage = null;

      for (Entry<Integer, List<MineShopPlugin.ShopEntry>> pageEntries : pages.entrySet()) {
         String title = category.pageTitles() == null ? null : category.pageTitles().get(pageEntries.getKey());
         if ("Üveg".equalsIgnoreCase(title)) {
            glassPage = pageEntries.getKey();
         }

         if ("Dekor".equalsIgnoreCase(title)) {
            decorPage = pageEntries.getKey();
         }
      }

      if (glassPage != null && decorPage != null) {
         List<MineShopPlugin.ShopEntry> glassEntries = pages.get(glassPage);
         MineShopPlugin.ShopEntry plainGlass = glassEntries.stream().filter(entryx -> entryx.material() == Material.GLASS).findFirst().orElse(null);
         if (plainGlass != null) {
            glassEntries.remove(plainGlass);
            List<MineShopPlugin.ShopEntry> decorEntries = pages.get(decorPage);
            if (decorEntries.stream().noneMatch(entryx -> entryx.material() == Material.GLASS)) {
               decorEntries.add(plainGlass);
            }
         }
      }

      List<MineShopPlugin.ItemPlace> places = new ArrayList<>();
      Map<Integer, String> titles = new HashMap<>();
      int guiPage = 0;

      for (Entry<Integer, List<MineShopPlugin.ShopEntry>> pageEntries : pages.entrySet()) {
         List<MineShopPlugin.ShopEntry> entries = pageEntries.getValue();
         String titlex = category.pageTitles() == null ? null : category.pageTitles().get(pageEntries.getKey());
         if (this.isColorBlockGroup(entries) && slots.size() >= 21 && entries.size() <= 17) {
            int[] centeredSlots = entries.size() == 17
               ? new int[]{0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 16, 17, 18}
               : new int[]{0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 16, 18};

            for (int i = 0; i < entries.size(); i++) {
               places.add(new MineShopPlugin.ItemPlace(entries.get(i), guiPage, slots.get(centeredSlots[i])));
            }

            if (titlex != null && !titlex.isBlank()) {
               titles.put(guiPage, titlex);
            }
         } else {
            this.placeChunk(places, titles, entries, guiPage, titlex, slots);
         }

         guiPage++;
      }

      MineShopPlugin.ItemLayout trim = this.packEntries(templates, category, guiPage, slots);
      places.addAll(trim.places());
      titles.putAll(trim.titles());
      return new MineShopPlugin.ItemLayout(places, titles);
   }

   private boolean isColorBlockGroup(List<MineShopPlugin.ShopEntry> entries) {
      if (entries.isEmpty()) {
         return false;
      } else {
         for (MineShopPlugin.ShopEntry entry : entries) {
            if (entry.material() == null) {
               return false;
            }

            String name = entry.material().name();
            if (!name.endsWith("_WOOL")
               && !name.endsWith("_TERRACOTTA")
               && !name.endsWith("_CONCRETE")
               && !name.endsWith("_STAINED_GLASS")
               && !name.equals("GLASS")) {
               return false;
            }
         }

         return true;
      }
   }

   private MineShopPlugin.ItemLayout magicLayout(MineShopPlugin.Category category, List<Integer> slots) {
      List<MineShopPlugin.ShopEntry> firstPage = new ArrayList<>();
      List<MineShopPlugin.ShopEntry> books = new ArrayList<>();

      for (MineShopPlugin.ShopEntry entry : category.entries()) {
         if (ShopFiles.isEnchantmentBookKey(entry.priceKey())) {
            books.add(entry);
         } else {
            firstPage.add(entry);
         }
      }

      List<MineShopPlugin.ItemPlace> places = new ArrayList<>();
      Map<Integer, String> titles = new HashMap<>();
      int rowWidth = Math.max(1, slots.size() / 3);
      int rowCount = firstPage.isEmpty() ? 0 : Math.min(3, (firstPage.size() + rowWidth - 1) / rowWidth);
      int perRow = rowCount == 0 ? 1 : (firstPage.size() + rowCount - 1) / rowCount;

      for (int i = 0; i < firstPage.size() && rowWidth * 3 > 0; i++) {
         int row = i / Math.max(1, perRow);
         int rowItems = Math.min(perRow, firstPage.size() - row * perRow);
         int startColumn = Math.max(0, (rowWidth - rowItems) / 2);
         int column = startColumn + i % Math.max(1, perRow);
         int index = row * rowWidth + column;
         if (row >= 3 || index >= slots.size()) {
            break;
         }

         places.add(new MineShopPlugin.ItemPlace(firstPage.get(i), 0, slots.get(index)));
      }

      if (!firstPage.isEmpty() && category.pageTitles() != null) {
         String title = category.pageTitles().get(0);
         if (title != null && !title.isBlank()) {
            titles.put(0, title);
         }
      }

      MineShopPlugin.ItemLayout bookPages = this.packEntries(books, category, 1, slots);
      places.addAll(bookPages.places());
      titles.putAll(bookPages.titles());
      return new MineShopPlugin.ItemLayout(places, titles);
   }

   private MineShopPlugin.ItemLayout spawnerLayout(MineShopPlugin.Category category, List<Integer> slots) {
      Map<String, MineShopPlugin.ShopEntry> byName = new HashMap<>();

      for (MineShopPlugin.ShopEntry entry : category.entries()) {
         byName.putIfAbsent(entry.material().name(), entry);
      }

      List<MineShopPlugin.ItemPlace> places = new ArrayList<>();

      for (int i = 0; i < ShopFiles.spawnerEggs().size() && i < 14 && i < slots.size(); i++) {
         MineShopPlugin.ShopEntry egg = byName.get(ShopFiles.spawnerEggs().get(i));
         if (egg != null) {
            places.add(new MineShopPlugin.ItemPlace(egg, 0, slots.get(i)));
         }
      }

      MineShopPlugin.ShopEntry cage = byName.get("SPAWNER");
      if (cage != null && slots.size() > 17) {
         places.add(new MineShopPlugin.ItemPlace(cage, 0, slots.get(17)));
      }

      return new MineShopPlugin.ItemLayout(places, Map.of());
   }

   private MineShopPlugin.ItemLayout mobLayout(MineShopPlugin.Category category) {
      int[] mobSlots = new int[]{9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21, 22, 23, 24, 25, 26, 27, 28, 29, 30, 31, 32, 33, 34, 35};
      List<MineShopPlugin.ItemPlace> places = new ArrayList<>();
      List<MineShopPlugin.ShopEntry> entries = category.entries();

      for (int i = 0; i < entries.size() && i < mobSlots.length; i++) {
         places.add(new MineShopPlugin.ItemPlace(entries.get(i), 0, mobSlots[i]));
      }

      String title = category.pageTitles() == null ? null : category.pageTitles().get(0);
      return new MineShopPlugin.ItemLayout(places, title != null && !title.isBlank() ? Map.of(0, title) : Map.of());
   }

   private boolean isTemplate(MineShopPlugin.ShopEntry entry) {
      return entry.material() != null && entry.material().name().endsWith("SMITHING_TEMPLATE");
   }

   private MineShopPlugin.ItemLayout resourceLayout(List<MineShopPlugin.ShopEntry> entries, List<Integer> slots) {
      Map<String, MineShopPlugin.ShopEntry> byName = new HashMap<>();

      for (MineShopPlugin.ShopEntry entry : entries) {
         if (entry.material() != null) {
            byName.putIfAbsent(entry.material().name(), entry);
         }
      }

      List<MineShopPlugin.ItemPlace> places = new ArrayList<>();
      int cols = Math.min(7, Math.max(1, slots.size()));
      this.placeNamed(places, byName, ShopFiles.resourceGems(), slots, 0, 0, cols);
      int ingotPage = slots.size() > cols ? 0 : 1;
      int ingotStart = slots.size() > cols ? cols : 0;
      this.placeNamed(places, byName, ShopFiles.resourceIngots(), slots, ingotPage, ingotStart, cols);
      return new MineShopPlugin.ItemLayout(places, Map.of());
   }

   private void placeNamed(
      List<MineShopPlugin.ItemPlace> places,
      Map<String, MineShopPlugin.ShopEntry> byName,
      List<String> names,
      List<Integer> slots,
      int page,
      int start,
      int cols
   ) {
      if (!slots.isEmpty()) {
         int index = start;
         int current = page;

         for (String name : names) {
            MineShopPlugin.ShopEntry entry = byName.get(name);
            if (entry != null) {
               if (index >= slots.size() || index >= start + cols) {
                  current++;
                  index = start;
               }

               if (index >= slots.size()) {
                  break;
               }

               places.add(new MineShopPlugin.ItemPlace(entry, current, slots.get(index++)));
            }
         }
      }
   }

   private MineShopPlugin.ItemLayout sellChestLayout(List<MineShopPlugin.ShopEntry> entries, List<Integer> slots) {
      List<MineShopPlugin.ShopEntry> ordered = new ArrayList<>(entries);
      ordered.sort(Comparator.comparingInt(entry -> this.chestOrder(entry.priceKey())));
      int[] columns = new int[]{8, 10, 12};
      List<MineShopPlugin.ItemPlace> places = new ArrayList<>();

      for (int i = 0; i < ordered.size() && !slots.isEmpty(); i++) {
         int index = i < columns.length && columns[i] < slots.size() ? columns[i] : Math.min(i, slots.size() - 1);
         places.add(new MineShopPlugin.ItemPlace(ordered.get(i), 0, slots.get(index)));
      }

      return new MineShopPlugin.ItemLayout(places, Map.of());
   }

   private int chestOrder(String key) {
      if ("sellchest:1".equals(key)) {
         return 0;
      } else if ("sellchest:2".equals(key)) {
         return 1;
      } else {
         return "sellchest:3".equals(key) ? 2 : 9;
      }
   }

   private int placeVertical(
      List<MineShopPlugin.ItemPlace> places, Map<Integer, String> titles, List<MineShopPlugin.ShopEntry> items, int guiPage, List<Integer> slots, String title
   ) {
      if (!items.isEmpty() && !slots.isEmpty()) {
         int cols = 7;
         int rows = Math.max(1, slots.size() / cols);
         int perPage = rows * cols;
         int offset = 0;

         while (offset < items.size()) {
            int count = Math.min(perPage, items.size() - offset);

            for (int i = 0; i < count; i++) {
               int column = i / rows;
               int row = i % rows;
               int slotIndex = row * cols + column;
               if (slotIndex >= slots.size()) {
                  break;
               }

               places.add(new MineShopPlugin.ItemPlace(items.get(offset + i), guiPage, slots.get(slotIndex)));
            }

            if (title != null && !title.isBlank()) {
               titles.put(guiPage, title);
            }

            guiPage++;
            offset += count;
         }

         return guiPage;
      } else {
         return guiPage;
      }
   }

   private int placeStoneColumns(
      List<MineShopPlugin.ItemPlace> places,
      Map<Integer, String> titles,
      Map<String, MineShopPlugin.ShopEntry> byName,
      Set<String> placed,
      int guiPage,
      List<Integer> slots,
      String title,
      List<List<String>> families
   ) {
      List<List<MineShopPlugin.ShopEntry>> columns = new ArrayList<>();

      for (List<String> family : families) {
         List<MineShopPlugin.ShopEntry> column = new ArrayList<>();

         for (String name : family) {
            MineShopPlugin.ShopEntry entry = byName.get(name);
            if (entry != null) {
               column.add(entry);
               placed.add(name);
            }
         }

         if (!column.isEmpty()) {
            columns.add(column);
         }
      }

      return this.placeColumns(places, titles, columns, guiPage, slots, title);
   }

   private int placeColumns(
      List<MineShopPlugin.ItemPlace> places,
      Map<Integer, String> titles,
      List<List<MineShopPlugin.ShopEntry>> columns,
      int guiPage,
      List<Integer> slots,
      String title
   ) {
      if (!columns.isEmpty() && !slots.isEmpty()) {
         int cols = 7;
         int rows = Math.max(1, slots.size() / cols);
         int offset = 0;

         while (offset < columns.size()) {
            int count = Math.min(cols, columns.size() - offset);

            for (int column = 0; column < count; column++) {
               List<MineShopPlugin.ShopEntry> family = columns.get(offset + column);
               int height = Math.min(rows, family.size());

               for (int row = 0; row < height; row++) {
                  int slotIndex = row * cols + column;
                  if (slotIndex >= slots.size()) {
                     break;
                  }

                  places.add(new MineShopPlugin.ItemPlace(family.get(row), guiPage, slots.get(slotIndex)));
               }
            }

            if (title != null && !title.isBlank()) {
               titles.put(guiPage, title);
            }

            guiPage++;
            offset += count;
         }

         return guiPage;
      } else {
         return guiPage;
      }
   }

   private boolean isWoodLog(Material material) {
      if (material == null) {
         return false;
      } else {
         String name = material.name();
         return !name.startsWith("STRIPPED_") && (name.endsWith("_LOG") || name.endsWith("_STEM")) && this.woodIndex(material) < WOODS.size();
      }
   }

   private boolean isStrippedWoodLog(Material material) {
      if (material != null && material.name().startsWith("STRIPPED_")) {
         String name = material.name().substring("STRIPPED_".length());
         return (name.endsWith("_LOG") || name.endsWith("_STEM")) && this.woodIndex(material) < WOODS.size();
      } else {
         return false;
      }
   }

   private boolean isWoodBlock(Material material) {
      if (material == null) {
         return false;
      } else {
         String name = material.name();
         return (name.endsWith("_WOOD") || name.endsWith("_HYPHAE")) && this.woodIndex(material) < WOODS.size();
      }
   }

   private boolean isWoodPlanks(Material material) {
      return material != null && material.name().endsWith("_PLANKS") && this.woodIndex(material) < WOODS.size();
   }

   private int woodIndex(Material material) {
      String name = material.name();
      if (name.startsWith("STRIPPED_")) {
         name = name.substring("STRIPPED_".length());
      }

      for (int i = 0; i < WOODS.size(); i++) {
         String prefix = WOODS.get(i);
         if (name.equals(prefix + "_LOG")
            || name.equals(prefix + "_WOOD")
            || name.equals(prefix + "_STEM")
            || name.equals(prefix + "_HYPHAE")
            || name.equals(prefix + "_PLANKS")) {
            return i;
         }
      }

      return WOODS.size();
   }

   private MineShopPlugin.ItemLayout packEntries(List<MineShopPlugin.ShopEntry> entries, MineShopPlugin.Category category, int guiPage, List<Integer> slots) {
      List<MineShopPlugin.ItemPlace> places = new ArrayList<>();
      Map<Integer, String> titles = new HashMap<>();
      List<MineShopPlugin.ShopEntry> chunk = new ArrayList<>();
      Integer previous = null;
      String chunkTitle = null;

      for (MineShopPlugin.ShopEntry entry : entries) {
         int yamlPage = Math.max(0, entry.page());
         boolean newGroup = previous != null && yamlPage != previous;
         if ((newGroup || chunk.size() >= slots.size()) && !chunk.isEmpty()) {
            this.placeChunk(places, titles, chunk, guiPage, chunkTitle, slots);
            guiPage++;
            chunk = new ArrayList<>();
            chunkTitle = null;
         }

         previous = yamlPage;
         if (slots.isEmpty()) {
            break;
         }

         chunk.add(entry);
         String title = category.pageTitles() == null ? null : category.pageTitles().get(yamlPage);
         if (title != null && !title.isBlank()) {
            chunkTitle = title;
         }
      }

      if (!chunk.isEmpty()) {
         this.placeChunk(places, titles, chunk, guiPage, chunkTitle, slots);
      }

      return new MineShopPlugin.ItemLayout(places, titles);
   }

   private void placeChunk(
      List<MineShopPlugin.ItemPlace> places, Map<Integer, String> titles, List<MineShopPlugin.ShopEntry> chunk, int guiPage, String title, List<Integer> slots
   ) {
      int perRow = slots.size() % 7 == 0 ? 7 : Math.max(1, slots.size());
      int rows = Math.max(1, (slots.size() + perRow - 1) / perRow);
      int usedRows = Math.min(rows, Math.max(1, (chunk.size() + perRow - 1) / perRow));
      int firstRow = Math.max(0, (rows - usedRows) / 2);
      int basePerUsedRow = chunk.size() / usedRows;
      int extraItems = chunk.size() % usedRows;
      int itemIndex = 0;

      for (int row = 0; row < usedRows; row++) {
         int count = basePerUsedRow + (row < extraItems ? 1 : 0);
         int firstColumn = Math.max(0, (perRow - count) / 2);

         for (int column = 0; column < count; column++) {
            int slotIndex = (firstRow + row) * perRow + firstColumn + column;
            if (slotIndex >= slots.size() || itemIndex >= chunk.size()) {
               break;
            }

            places.add(new MineShopPlugin.ItemPlace(chunk.get(itemIndex++), guiPage, slots.get(slotIndex)));
         }
      }

      if (title != null && !title.isBlank()) {
         titles.put(guiPage, title);
      }
   }

   private ItemStack shopItem(Player player, MineShopPlugin.ShopEntry entry) {
      boolean chest = SellChests.isKey(entry.priceKey());
      boolean enchantBook = ShopFiles.isEnchantmentBookKey(entry.priceKey());
      ItemStack item = chest
         ? this.sellChests.icon(entry.priceKey(), player)
         : (enchantBook ? this.itemTemplate(player, entry.priceKey(), 1) : new ItemStack(entry.material()));
      ItemMeta meta = item.getItemMeta();
      if (!chest) {
         if (entry.name() != null && !entry.name().isBlank()) {
            meta.setDisplayName(this.color(entry.name()));
         } else if (enchantBook) {
            meta.displayName(this.enchantmentName(entry.priceKey()));
         } else {
            meta.customName(Component.translatable(entry.material().translationKey()).decoration(TextDecoration.ITALIC, false));
         }
      }

      meta.setLore(this.itemLore(player, entry.priceKey()).stream().map(this::color).toList());
      item.setItemMeta(meta);
      this.metaData(item, this.materialKey, entry.priceKey());
      return item;
   }

   private ItemStack actionButton(Material icon, String name, String action) {
      ItemStack button = this.named(icon, name, List.of());
      this.metaData(button, this.actionKey, action);
      return button;
   }

   private void fillBackground(Inventory inv) {
      ItemStack pane = this.fillItem();
      String fillName = this.getConfig().getString("menus.fill-item.displayname", " ");
      ItemStack bar = this.named(Material.LIGHT_BLUE_STAINED_GLASS_PANE, fillName != null && !fillName.isEmpty() ? fillName : " ", List.of());
      int barStart = Math.max(0, inv.getSize() - 9);

      for (int slot = 0; slot < inv.getSize(); slot++) {
         inv.setItem(slot, (slot >= barStart ? bar : pane).clone());
      }
   }

   private ItemStack fillItem() {
      Material material = Material.matchMaterial(this.getConfig().getString("menus.fill-item.material", "GRAY_STAINED_GLASS_PANE"));
      if (material == null || !material.isItem()) {
         material = Material.GRAY_STAINED_GLASS_PANE;
      }

      String name = this.getConfig().getString("menus.fill-item.displayname", " ");
      return this.named(material, name != null && !name.isEmpty() ? name : " ", List.of());
   }

   private int navSlot(int column) {
      return this.navSlot(this.menuSize, column);
   }

   private int navSlot(int size, int column) {
      return size - 9 + Math.max(0, Math.min(8, column));
   }

   private ItemStack categoryButton(Player player, MineShopPlugin.Category category) {
      ItemStack item = HeadTextures.skull(this.getConfig().getString("menus.category-heads." + category.id(), ""));
      if (item == null) {
         item = new ItemStack(category.icon());
      }

      ItemMeta meta = item.getItemMeta();
      meta.customName(this.framedName(this.categoryTitle(player, category), category.color()));
      meta.setLore(
         List.of("&7" + this.tr(player, "cat.click"), "&8" + this.tr(player, "cat.count", "n", category.entries().size())).stream().map(this::color).toList()
      );
      item.setItemMeta(meta);
      return item;
   }

   private String categoryTitle(Player player, MineShopPlugin.Category category) {
      String translated = Lang.text(player, "cat." + category.id());
      return translated.startsWith("cat.") ? category.name() : translated;
   }

   private String menuTitle(Player player) {
      String name = this.categoriesName();
      return name != null && !name.isBlank() && !"Szerver shop".equals(name) && !"Kategóriák".equals(name)
         ? Lang.localizeTitle(player, name)
         : Lang.text(player, "cat.menu");
   }

   private String pageHeading(Player player, String name, int page, int pages, Map<Integer, String> titles) {
      String group = titles == null ? null : titles.get(page);
      if (group != null && !group.isBlank()) {
         int index = 1;

         for (int earlier = 0; earlier < page; earlier++) {
            if (group.equals(titles.get(earlier))) {
               index++;
            }
         }

         return Lang.localizeTitle(player, group) + " #" + index;
      } else {
         return pages > 1 ? name + " #" + (page + 1) : name;
      }
   }

   private Component framedName(String name, String hex) {
      return this.starText(name, hex);
   }

   private Component framedTitle(String name, String hex) {
      return this.starText(name, hex);
   }

   private Component starText(String name, String hex) {
      String clean = name == null ? "" : name;
      if (clean.startsWith("✦")) {
         clean = clean.substring(1).trim();
      }

      if (clean.startsWith("★")) {
         clean = clean.substring(1).trim();
      }

      return ((TextComponent)((TextComponent)Component.text("✦ ").color(NamedTextColor.DARK_GRAY)).decoration(TextDecoration.ITALIC, false))
         .append(
            ((TextComponent)((TextComponent)Component.text(clean).color(this.hexColor(hex))).decorate(TextDecoration.BOLD))
               .decoration(TextDecoration.ITALIC, false)
         );
   }

   private ItemStack profileButton(Player player) {
      ItemStack head = new ItemStack(Material.PLAYER_HEAD);
      SkullMeta meta = (SkullMeta)head.getItemMeta();
      meta.setOwningPlayer(player);
      meta.customName(
         ((TextComponent)((TextComponent)Component.text(player.getName()).color(NamedTextColor.GREEN)).decorate(TextDecoration.BOLD))
            .decoration(TextDecoration.ITALIC, false)
      );
      double balance = this.economy == null ? 0.0 : this.economy.getBalance(player);
      List<String> lore = new ArrayList<>();
      lore.add(this.color("&a" + this.tr(player, "profile.balance", "money", this.money(balance))));
      int others = 0;
      int poorer = 0;

      for (Entry<UUID, Double> entry : this.wealthBalances().entrySet()) {
         if (!entry.getKey().equals(player.getUniqueId())) {
            others++;
            if (entry.getValue() < balance) {
               poorer++;
            }
         }
      }

      if (others == 0) {
         lore.add(this.color("&7" + this.tr(player, "profile.none")));
      } else {
         lore.add(this.color("&7" + this.tr(player, "profile.rank", "pct", Math.round(poorer * 100.0 / others))));
      }

      meta.setLore(lore);
      meta.getPersistentDataContainer().set(this.actionKey, PersistentDataType.STRING, "profile");
      head.setItemMeta(meta);
      return head;
   }

   private Map<UUID, Double> wealthBalances() {
      long now = System.currentTimeMillis();
      if (this.economy == null) {
         return Map.of();
      } else if (now - this.wealthCachedAt < 20000L && !this.wealthCache.isEmpty()) {
         return this.wealthCache;
      } else {
         Map<UUID, Double> next = new HashMap<>();

         for (OfflinePlayer offline : Bukkit.getOfflinePlayers()) {
            try {
               next.put(offline.getUniqueId(), this.economy.getBalance(offline));
            } catch (RuntimeException var9) {
            }
         }

         for (Player online : Bukkit.getOnlinePlayers()) {
            next.put(online.getUniqueId(), this.economy.getBalance(online));
         }

         this.wealthCache = next;
         this.wealthCachedAt = now;
         return next;
      }
   }

   private TextColor hexColor(String hex) {
      TextColor parsed = TextColor.fromHexString("#" + this.sanitizeHex(hex));
      return (TextColor)(parsed == null ? NamedTextColor.WHITE : parsed);
   }

   private String categoriesName() {
      return this.getConfig().getString("menus.categories-name", "Szerver shop");
   }

   private String categoriesColor() {
      return this.sanitizeHex(this.getConfig().getString("menus.categories-color", "E0E0E0"));
   }

   private String sanitizeHex(String hex) {
      if (hex == null) {
         return "E0E0E0";
      } else {
         String clean = hex.startsWith("#") ? hex.substring(1) : hex;
         return clean.matches("(?i)[0-9a-f]{6}") ? clean : "E0E0E0";
      }
   }

   private ItemStack exitButton(Player player) {
      return this.actionButton(Material.RED_STAINED_GLASS_PANE, "&c✖ " + this.tr(player, "btn.exit"), "close");
   }

   private ItemStack sellAllButton(Player player) {
      String count = NumberFormat.getIntegerInstance(player.locale()).format(this.quarterSoldTotal);
      ItemStack button = this.named(
         Material.HOPPER,
         "&b" + this.tr(player, "btn.sellall"),
         List.of(
            "&7" + this.tr(player, "btn.sellall.1"),
            "&7" + this.tr(player, "btn.sellall.2"),
            "",
            "&e" + this.tr(player, "btn.sellall.estimate", "money", this.money(this.estimateSellAll(player))),
            "&a" + this.tr(player, "btn.sellall.click"),
            "",
            "&e" + this.tr(player, "stats.quarter.title"),
            "&7" + this.tr(player, "stats.quarter.items", "n", count)
         )
      );
      this.metaData(button, this.actionKey, "sell-all");
      return button;
   }

   private double estimateSellAll(Player player) {
      double total = 0.0;

      for (int slot : this.tradeSlots(player)) {
         ItemStack item = player.getInventory().getItem(slot);
         if (this.canSellStack(item)) {
            total += this.sellPrice(this.priceKey(item)) * item.getAmount();
         }
      }

      return total;
   }

   private List<String> itemLore(Player player, String key) {
      double base = this.baseOf(key);
      double current = this.currentPrice(key);
      List<String> lines = new ArrayList<>();
      if (SellChests.isKey(key) && this.sellChests != null) {
         lines.add(
            "&7"
               + this.tr(player, "chest.rate")
               + " &f"
               + Math.round(this.sellChests.payout(key) * 100.0)
               + "%&7, "
               + this.tr(player, "chest.cut")
               + " &f"
               + Math.round((1.0 - this.sellChests.payout(key)) * 100.0)
               + "%"
         );
      }

      lines.add("&2&l" + this.tr(player, "lore.buytitle"));
      lines.add("&a  • " + this.tr(player, "lore.amount") + " " + this.money(current));
      lines.add("");
      lines.add("&c&l" + this.tr(player, "lore.selltitle"));
      lines.add("&c  • " + this.tr(player, "lore.amount") + " " + this.money(this.sellPrice(key)));
      lines.add("&7  " + this.tr(player, "lore.rate") + " " + this.percent(current, base));
      return lines;
   }

   private void metaData(ItemStack item, NamespacedKey key, String value) {
      ItemMeta meta = item.getItemMeta();
      meta.getPersistentDataContainer().set(key, PersistentDataType.STRING, value);
      item.setItemMeta(meta);
   }

   private ItemStack named(Material material, String name, List<String> lore) {
      ItemStack item = new ItemStack(material);
      ItemMeta meta = item.getItemMeta();
      meta.setDisplayName(this.color(name));
      meta.setLore(lore.stream().map(this::color).toList());
      item.setItemMeta(meta);
      return item;
   }

   @EventHandler(
      priority = EventPriority.HIGHEST
   )
   public void onClick(InventoryClickEvent event) {
      if (event.getWhoClicked() instanceof Player player) {
         if (event.getView().getTopInventory().getHolder() instanceof MineShopPlugin.ShopHolder holder) {
            event.setCancelled(true);
            if (event.getClickedInventory() != null && event.getClickedInventory() == event.getView().getTopInventory()) {
               ItemStack clicked = event.getCurrentItem();
               if (clicked != null && !clicked.getType().isAir() && clicked.hasItemMeta()) {
                  ItemMeta meta = clicked.getItemMeta();
                  String action = (String)meta.getPersistentDataContainer().get(this.actionKey, PersistentDataType.STRING);
                  if ("close".equals(action)) {
                     player.closeInventory();
                  } else if (!"profile".equals(action)) {
                     if ("back".equals(action)) {
                        this.openCategories(player);
                     } else if (!"page-prev".equals(action) && !"page-next".equals(action)) {
                        ClickType click = event.getClick();
                        if (!(event instanceof InventoryCreativeEvent)
                           && click != ClickType.CREATIVE
                           && click != ClickType.MIDDLE
                           && click != ClickType.DOUBLE_CLICK) {
                           if (!"sell-all".equals(action)) {
                              String cat = (String)meta.getPersistentDataContainer().get(this.categoryKey, PersistentDataType.STRING);
                              if (cat == null) {
                                 boolean buyClick = click == ClickType.LEFT || click == ClickType.SHIFT_LEFT;
                                 boolean sellClick = click == ClickType.RIGHT || click == ClickType.SHIFT_RIGHT;
                                 if (buyClick || sellClick) {
                                    String key = (String)meta.getPersistentDataContainer().get(this.materialKey, PersistentDataType.STRING);
                                    if (key != null && this.categorySells(holder.menu, key)) {
                                       Material material = this.materialOf(key);
                                       if (material != null) {
                                          if (SellChests.isKey(key)) {
                                             if (clicked.getType() != Material.PLAYER_HEAD && clicked.getType() != material) {
                                                return;
                                             }

                                             String tier = this.sellChests.tierId(clicked);
                                             if (tier == null || !SellChests.key(tier).equals(key)) {
                                                return;
                                             }
                                          } else {
                                             if (clicked.getType() != material) {
                                                return;
                                             }

                                             if (this.sellChests.tierId(clicked) != null) {
                                                return;
                                             }
                                          }

                                          String menu = holder.menu;
                                          boolean shift = click == ClickType.SHIFT_LEFT || click == ClickType.SHIFT_RIGHT;
                                          this.queueTrade(player, () -> {
                                             if (buyClick) {
                                                this.buy(player, key, shift);
                                             } else {
                                                this.sell(player, key, shift);
                                             }

                                             this.finishTradeView(player, menu, holder.page);
                                          });
                                       }
                                    }
                                 }
                              } else if (click == ClickType.LEFT || click == ClickType.RIGHT) {
                                 MineShopPlugin.Category category = this.categories.get(cat);
                                 if (category != null) {
                                    this.openCategory(player, category);
                                 }
                              }
                           } else if (click == ClickType.LEFT || click == ClickType.RIGHT || click == ClickType.SHIFT_LEFT || click == ClickType.SHIFT_RIGHT) {
                              String menu = holder.menu;
                              this.queueTrade(player, () -> {
                                 this.sellAll(player);
                                 this.finishTradeView(player, menu, holder.page);
                              });
                           }
                        }
                     } else {
                        int page = holder.page + ("page-next".equals(action) ? 1 : -1);
                        if ("root".equals(holder.menu)) {
                           this.openCategories(player, page);
                        } else {
                           MineShopPlugin.Category current = this.categories.get(holder.menu);
                           if (current != null) {
                              this.openCategory(player, current, page);
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   @EventHandler(
      priority = EventPriority.HIGHEST
   )
   public void onCreative(InventoryCreativeEvent event) {
      if (event.getView().getTopInventory().getHolder() instanceof MineShopPlugin.ShopHolder) {
         event.setCancelled(true);
      }
   }

   @EventHandler(
      priority = EventPriority.HIGHEST
   )
   public void onDrag(InventoryDragEvent event) {
      if (event.getView().getTopInventory().getHolder() instanceof MineShopPlugin.ShopHolder) {
         event.setCancelled(true);
      }
   }

   @EventHandler
   public void onPlayerInventoryOpen(InventoryOpenEvent event) {
      if (event.getPlayer() instanceof Player player) {
         Bukkit.getScheduler().runTask(this, () -> this.applyInventoryPriceLore(player));
      }
   }

   @EventHandler
   public void onInventoryClose(InventoryCloseEvent event) {
      if (event.getPlayer() instanceof Player player) {
         Bukkit.getScheduler().runTask(this, () -> this.applyInventoryPriceLore(player));
      }
   }

   @EventHandler
   public void onPlayerJoin(PlayerJoinEvent event) {
      if (this.sellChests != null) {
         this.sellChests.stripIfPending(event.getPlayer());
      }

      if (this.spawnerPurge != null) {
         this.spawnerPurge.stripIfPending(event.getPlayer());
      }

      Bukkit.getScheduler().runTask(this, () -> this.applyInventoryPriceLore(event.getPlayer()));
   }

   @EventHandler
   public void onPickup(EntityPickupItemEvent event) {
      if (event.getEntity() instanceof Player player) {
         Bukkit.getScheduler().runTask(this, () -> this.applyInventoryPriceLore(player));
      }
   }

   private void queueTrade(Player player, Runnable action) {
      if (this.trading.add(player.getUniqueId())) {
         Bukkit.getScheduler().runTask(this, () -> {
            try {
               if (player.isOnline()) {
                  action.run();
               }
            } finally {
               this.trading.remove(player.getUniqueId());
            }
         });
      }
   }

   private void finishTradeView(Player player, String menu, int fallbackPage) {
      this.applyInventoryPriceLore(player);
      if (player.getOpenInventory().getTopInventory().getHolder() instanceof MineShopPlugin.ShopHolder open) {
         if ("root".equals(menu) && "root".equals(open.menu)) {
            this.openCategories(player, open.page);
         } else if (menu.equals(open.menu)) {
            MineShopPlugin.Category category = this.categories.get(menu);
            if (category != null) {
               this.openCategory(player, category, open.page >= 0 ? open.page : fallbackPage);
            }
         }
      }
   }

   private boolean categorySells(String menu, String key) {
      MineShopPlugin.Category category = this.categories.get(menu);
      if (category != null && key != null) {
         for (MineShopPlugin.ShopEntry entry : category.entries()) {
            if (key.equals(entry.priceKey())) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private boolean canTrade(Player player) {
      if (player.isOnline() && !player.isDead()) {
         GameMode mode = player.getGameMode();
         if (mode != GameMode.CREATIVE && mode != GameMode.SPECTATOR) {
            return true;
         } else {
            player.sendMessage(this.color("&c" + this.tr(player, "msg.survival")));
            return false;
         }
      } else {
         return false;
      }
   }

   private void applyInventoryPriceLore(Player player) {
      if (player.isOnline()) {
         PlayerInventory inventory = player.getInventory();

         for (int slot = 0; slot < inventory.getSize(); slot++) {
            this.updatePriceLore(player, inventory, slot);
         }

         ItemStack cursor = player.getItemOnCursor();
         if (cursor != null && !cursor.getType().isAir() && this.shopKeys.contains(this.priceKey(cursor))) {
            int amount = cursor.getAmount();
            String key = this.priceKey(cursor);
            ItemStack updated = this.withPriceLore(player, cursor);
            ItemStack now = player.getItemOnCursor();
            if (updated != null && now != null && key.equals(this.priceKey(now)) && now.getAmount() == amount) {
               player.setItemOnCursor(updated);
            }
         }
      }
   }

   private void updatePriceLore(Player player, PlayerInventory inventory, int slot) {
      ItemStack item = inventory.getItem(slot);
      if (item != null && !item.getType().isAir()) {
         String key = this.priceKey(item);
         if (this.shopKeys.contains(key)) {
            int amount = item.getAmount();
            if (amount > 0) {
               ItemStack updated = this.withPriceLore(player, item);
               if (updated != null) {
                  ItemStack now = inventory.getItem(slot);
                  if (now != null && now.getAmount() == amount && key.equals(this.priceKey(now))) {
                     inventory.setItem(slot, updated);
                  }
               }
            }
         }
      }
   }

   private ItemStack withPriceLore(Player player, ItemStack item) {
      String key = this.priceKey(item);
      if (!this.shopKeys.contains(key)) {
         return null;
      } else {
         ItemStack copy = item.clone();
         ItemMeta meta = copy.getItemMeta();
         if (meta == null) {
            return null;
         } else {
            double base = this.baseOf(key);
            double current = this.currentPrice(key);
            if (Double.isFinite(current) && !(current <= 0.0) && !(base <= 0.0)) {
               List<String> priceLore = new ArrayList<>(
                  List.of(
                     PRICE_MARKER,
                     this.color("&2&l" + this.tr(player, "lore.buytitle")),
                     this.color("&a  • " + this.tr(player, "lore.amount") + " " + this.money(current)),
                     "",
                     this.color("&c&l" + this.tr(player, "lore.selltitle")),
                     this.color("&c  • " + this.tr(player, "lore.amount") + " " + this.money(this.sellPrice(key))),
                     this.color("&7  " + this.tr(player, "lore.rate") + " " + this.percent(current, base))
                  )
               );
               List<String> lore = meta.hasLore() ? new ArrayList<>(meta.getLore()) : new ArrayList<>();
               if (lore.size() >= priceLore.size() && lore.subList(lore.size() - priceLore.size(), lore.size()).equals(priceLore)) {
                  return null;
               } else {
                  int i = 0;

                  while (i < lore.size()) {
                     if (lore.get(i).startsWith(PRICE_MARKER)) {
                        int end = Math.min(lore.size(), i + priceLore.size());
                        lore.subList(i, end).clear();
                     } else {
                        i++;
                     }
                  }

                  lore.addAll(priceLore);
                  meta.setLore(lore);
                  copy.setItemMeta(meta);
                  return copy;
               }
            } else {
               return null;
            }
         }
      }
   }

   private void buy(Player player, String key, boolean shift) {
      if (this.canTrade(player) && this.shopKeys.contains(key)) {
         Material material = this.materialOf(key);
         if (material != null) {
            double unit = this.currentPrice(key);
            if (Double.isFinite(unit) && !(unit <= 0.0)) {
               int requested = shift ? material.getMaxStackSize() : 1;
               int affordable = (int)Math.floor(this.economy.getBalance(player) / unit);
               int count = Math.min(requested, Math.max(0, affordable));
               count = Math.min(count, this.spaceFor(player, key));
               if (count <= 0) {
                  player.sendMessage(this.color("&c" + this.tr(player, "msg.nospace")));
               } else {
                  double total = unit * count;
                  if (Double.isFinite(total) && this.economy.withdrawPlayer(player, total).transactionSuccess()) {
                     this.giveItems(player, key, count);
                     this.addPurchases(key, count);
                     this.saveSalesAsync();
                     this.sendTrade(player, "msg.buy.1", count, "x ", key, "msg.buy.2", total, "msg.buy.3");
                  } else {
                     player.sendMessage(this.color("&c" + this.tr(player, "msg.payfail")));
                  }
               }
            } else {
               player.sendMessage(this.color("&c" + this.tr(player, "msg.nobuy")));
            }
         }
      }
   }

   private void sell(Player player, String key, boolean shift) {
      if (this.canTrade(player)) {
         int limit = shift ? Integer.MAX_VALUE : 1;
         List<MineShopPlugin.Removal> plan = this.planSale(player, key, limit);
         if (plan.isEmpty()) {
            if (this.blockedByContents(player, key)) {
               player.sendMessage(this.color("&c" + this.tr(player, "msg.empty")));
            } else {
               player.sendMessage(
                  this.plain(this.tr(player, "msg.none.item"), NamedTextColor.RED)
                     .append(this.itemLabel(player, key).color(NamedTextColor.RED))
                     .append(this.plain(this.tr(player, "msg.none.post"), NamedTextColor.RED))
               );
            }
         } else {
            this.completeSale(player, plan);
         }
      }
   }

   private void sellAll(Player player) {
      if (this.canTrade(player)) {
         List<MineShopPlugin.Removal> plan = this.planSale(player, null, Integer.MAX_VALUE);
         if (plan.isEmpty()) {
            if (this.blockedByContents(player, null)) {
               player.sendMessage(this.color("&c" + this.tr(player, "msg.empty")));
            } else {
               player.sendMessage(this.color("&c" + this.tr(player, "msg.none")));
            }
         } else {
            this.completeSale(player, plan);
         }
      }
   }

   private void completeSale(Player player, List<MineShopPlugin.Removal> plan) {
      if (!this.recheckSale(player, plan)) {
         player.sendMessage(this.color("&c" + this.tr(player, "msg.abort")));
      } else {
         Map<String, Integer> counts = new LinkedHashMap<>();
         double total = 0.0;

         for (MineShopPlugin.Removal removal : plan) {
            double unit = this.sellPrice(removal.priceKey());
            if (!Double.isFinite(unit) || unit <= 0.0) {
               player.sendMessage(this.color("&c" + this.tr(player, "msg.nosell")));
               return;
            }

            total += unit * removal.amount();
            counts.merge(removal.priceKey(), removal.amount(), Integer::sum);
         }

         if (Double.isFinite(total) && !(total < 0.0)) {
            this.removeSale(player, plan);
            EconomyResponse transaction = this.economy.depositPlayer(player, total);
            if (transaction != null && transaction.transactionSuccess()) {
               counts.forEach(this::addSales);
               if (counts.size() == 1) {
                  Entry<String, Integer> sold = counts.entrySet().iterator().next();
                  this.sendTrade(player, "msg.sell.1", sold.getValue(), "x ", sold.getKey(), "msg.sell.2", total, "msg.sell.3");
               } else {
                  int soldCount = counts.values().stream().mapToInt(Integer::intValue).sum();
                  this.sendAmount(player, "msg.sellmany.1", String.valueOf(soldCount), "msg.sellmany.2", total, "msg.sellmany.3");
               }

               this.saveSalesAsync();
            } else {
               this.restoreSale(player, plan);
               player.sendMessage(this.color("&c" + this.tr(player, "msg.payfail")));
            }
         } else {
            player.sendMessage(this.color("&c" + this.tr(player, "msg.abort")));
         }
      }
   }

   private List<MineShopPlugin.Removal> planSale(Player player, String onlyKey, int limit) {
      List<MineShopPlugin.Removal> plan = new ArrayList<>();
      int left = limit;

      for (int slot : this.tradeSlots(player)) {
         if (left <= 0) {
            break;
         }

         ItemStack item = player.getInventory().getItem(slot);
         if (item != null && this.canSellStack(item)) {
            String key = this.priceKey(item);
            if (onlyKey == null || onlyKey.equals(key)) {
               int take = Math.min(left, item.getAmount());
               plan.add(new MineShopPlugin.Removal(slot, key, take));
               left -= take;
            }
         }
      }

      return plan;
   }

   private boolean recheckSale(Player player, List<MineShopPlugin.Removal> plan) {
      for (MineShopPlugin.Removal removal : plan) {
         ItemStack item = player.getInventory().getItem(removal.slot());
         if (item == null || !removal.priceKey().equals(this.priceKey(item)) || !this.canSellStack(item) || item.getAmount() < removal.amount()) {
            return false;
         }
      }

      return true;
   }

   private void removeSale(Player player, List<MineShopPlugin.Removal> plan) {
      for (MineShopPlugin.Removal removal : plan) {
         ItemStack item = player.getInventory().getItem(removal.slot());
         if (item != null) {
            int left = item.getAmount() - removal.amount();
            if (left <= 0) {
               player.getInventory().setItem(removal.slot(), null);
            } else {
               item.setAmount(left);
            }
         }
      }
   }

   private void restoreSale(Player player, List<MineShopPlugin.Removal> plan) {
      for (int i = plan.size() - 1; i >= 0; i--) {
         MineShopPlugin.Removal removal = plan.get(i);
         ItemStack item = player.getInventory().getItem(removal.slot());
         if (item != null && !item.getType().isAir()) {
            if (removal.priceKey().equals(this.priceKey(item)) && item.getAmount() + removal.amount() <= item.getMaxStackSize()) {
               item.setAmount(item.getAmount() + removal.amount());
            } else {
               this.giveItems(player, removal.priceKey(), removal.amount());
            }
         } else {
            player.getInventory().setItem(removal.slot(), this.itemTemplate(player, removal.priceKey(), removal.amount()));
         }
      }
   }

   private boolean blockedByContents(Player player, String key) {
      for (int slot : this.tradeSlots(player)) {
         ItemStack item = player.getInventory().getItem(slot);
         if (item != null && (key == null || key.equals(this.priceKey(item))) && this.keepsOtherItems(item)) {
            return true;
         }
      }

      return false;
   }

   boolean canSellStack(ItemStack item) {
      if (item != null && !item.getType().isAir()) {
         Material material = item.getType();
         int amount = item.getAmount();
         if (amount <= 0 || amount > material.getMaxStackSize()) {
            return false;
         } else if (this.keepsOtherItems(item)) {
            return false;
         } else {
            String key = this.priceKey(item);
            if (!this.shopKeys.contains(key)) {
               return false;
            } else {
               double price = this.currentPrice(key);
               return Double.isFinite(price) && price > 0.0;
            }
         }
      } else {
         return false;
      }
   }

   private boolean keepsOtherItems(ItemStack item) {
      String name = item.getType().name();
      if (!name.contains("SHULKER_BOX") && !name.contains("BUNDLE")) {
         return false;
      } else {
         try {
            ItemMeta meta = item.getItemMeta();
            if (meta instanceof BlockStateMeta state && state.hasBlockState() && state.getBlockState() instanceof Container container) {
               for (ItemStack stored : container.getInventory().getContents()) {
                  if (stored != null && !stored.getType().isAir() && stored.getAmount() > 0) {
                     return true;
                  }
               }
            }

            if (meta instanceof BundleMeta bundle) {
               for (ItemStack storedx : bundle.getItems()) {
                  if (storedx != null && !storedx.getType().isAir() && storedx.getAmount() > 0) {
                     return true;
                  }
               }
            }

            return false;
         } catch (RuntimeException var10) {
            return true;
         }
      }
   }

   private int[] tradeSlots(Player player) {
      int storage = player.getInventory().getStorageContents().length;
      int[] slots = new int[storage + 1];
      int i = 0;

      while (i < storage) {
         slots[i] = i++;
      }

      slots[storage] = 40;
      return slots;
   }

   private int spaceFor(Player player, String key) {
      Material material = this.materialOf(key);
      if (material == null) {
         return 0;
      } else {
         int max = material.getMaxStackSize();
         int free = 0;

         for (int slot : this.tradeSlots(player)) {
            ItemStack item = player.getInventory().getItem(slot);
            if (item == null || item.getType().isAir()) {
               free += max;
            } else if (key.equals(this.priceKey(item)) && item.getAmount() > 0 && item.getAmount() < max) {
               free += max - item.getAmount();
            }
         }

         return Math.max(0, free);
      }
   }

   private void giveItems(Player player, String key, int count) {
      Material material = this.materialOf(key);
      if (material != null && count > 0) {
         int max = material.getMaxStackSize();
         int left = count;

         for (int slot : this.tradeSlots(player)) {
            if (left <= 0) {
               break;
            }

            ItemStack item = player.getInventory().getItem(slot);
            if (item == null || item.getType().isAir()) {
               int put = Math.min(left, max);
               player.getInventory().setItem(slot, this.itemTemplate(player, key, put));
               left -= put;
            } else if (key.equals(this.priceKey(item)) && item.getAmount() < max) {
               int put = Math.min(left, max - item.getAmount());
               item.setAmount(item.getAmount() + put);
               left -= put;
            }
         }

         while (left > 0) {
            int put = Math.min(left, max);
            player.getWorld().dropItemNaturally(player.getLocation(), this.itemTemplate(player, key, put));
            left -= put;
         }
      }
   }

   void addSales(String key, int count) {
      if (key != null && count > 0) {
         this.adjustPressure(key, count, false);
         synchronized (this.salesSaveLock) {
            MineShopPlugin.SaleData direct = this.getSale(key);
            direct.totalSold += count;
            this.quarterSoldTotal = Math.min(Long.MAX_VALUE, this.quarterSoldTotal + count);
         }

         this.updateQuarterlySalesIndicators();
      }
   }

   private void updateQuarterlySalesIndicators() {
      for (Player online : Bukkit.getOnlinePlayers()) {
         if (online.getOpenInventory().getTopInventory().getHolder() instanceof MineShopPlugin.ShopHolder holder && "root".equals(holder.menu)) {
            online.getOpenInventory().getTopInventory().setItem(this.navSlot(4), this.sellAllButton(online));
         }
      }
   }

   private void addPurchases(String key, int count) {
      if (key != null && count > 0) {
         this.adjustPressure(key, count, true);
      }
   }

   private void adjustPressure(String key, int count, boolean purchase) {
      synchronized (this.salesSaveLock) {
         long now = System.currentTimeMillis();
         MineShopPlugin.SaleData direct = this.getSale(key);
         double percent = this.getConfig()
            .getDouble(purchase ? "economy.buy-rise-per-item-percent" : "economy.sale-drop-per-item-percent", purchase ? 0.1 : 0.01);
         if (!Double.isFinite(percent) || percent < 0.0) {
            percent = purchase ? 0.1 : 0.01;
         }

         double direction = purchase ? -1.0 : 1.0;
         direct.pressure += direction * count * percent / 100.0;
         direct.lastSale = now;
         double ratio = this.getConfig().getDouble("economy.linked-drop-ratio", 0.01);
         if (!Double.isFinite(ratio) || ratio < 0.0) {
            ratio = 0.01;
         }

         for (String sibling : SellChests.isKey(key) && this.sellChests != null ? this.sellChests.keys() : PriceCatalog.siblings(key)) {
            if (!sibling.equals(key)) {
               MineShopPlugin.SaleData linked = this.getSale(sibling);
               linked.pressure += direction * count * percent / 100.0 * ratio;
               linked.lastSale = now;
            }
         }
      }
   }

   private MineShopPlugin.SaleData getSale(String key) {
      synchronized (this.salesSaveLock) {
         return this.saleData.computeIfAbsent(key, ignored -> new MineShopPlugin.SaleData(0.0, System.currentTimeMillis(), 0L));
      }
   }

   private long totalSold(String key) {
      synchronized (this.salesSaveLock) {
         MineShopPlugin.SaleData data = this.saleData.get(key);
         return data == null ? 0L : data.totalSold;
      }
   }

   private double effectivePressure(String key) {
      synchronized (this.salesSaveLock) {
         MineShopPlugin.SaleData data = this.saleData.get(key);
         if (data == null) {
            return 0.0;
         } else {
            double halfLife = Math.max(1.0, this.getConfig().getDouble("economy.recovery-half-life-hours", 168.0));
            double elapsed = (System.currentTimeMillis() - data.lastSale) / 3600000.0;
            return data.pressure * Math.pow(0.5, elapsed / halfLife);
         }
      }
   }

   private double priceFactor(String key) {
      double factor = 1.0 - this.effectivePressure(key);
      double minimum = this.getConfig().getDouble("economy.minimum-multiplier", 0.2);
      if (!Double.isFinite(minimum) || minimum < 0.0) {
         minimum = 0.2;
      }

      if (minimum > 1.0) {
         minimum = 1.0;
      }

      return !Double.isFinite(factor) ? minimum : Math.max(minimum, factor);
   }

   double currentPrice(String key) {
      double base = this.baseOf(key);
      if (Double.isFinite(base) && !(base <= 0.0)) {
         double price = base * this.priceFactor(key);
         if (Double.isFinite(price) && !(price <= 0.0)) {
            if (key.endsWith("_SPAWN_EGG")) {
               price = Math.max(1000000.0, price);
            }

            return price;
         } else {
            return 0.0;
         }
      } else {
         return 0.0;
      }
   }

   private double sellPrice(String key) {
      if ("TOTEM_OF_UNDYING".equals(key)) {
         return 10000.0;
      } else {
         return "ELYTRA".equals(key) ? 500.0 : this.currentPrice(key) * 0.4;
      }
   }

   private String percent(double current, double base) {
      return Double.isFinite(current) && Double.isFinite(base) && !(base <= 0.0) ? String.format(Locale.ROOT, "%.2f%%", current / base * 100.0) : "0%";
   }

   private double baseOf(String key) {
      if (key == null) {
         return 0.0;
      } else if (ShopFiles.isEnchantmentBookKey(key)) {
         return ShopFiles.enchantmentBookBasePrice(key);
      } else if (SellChests.isKey(key)) {
         return this.sellChests == null ? 0.0 : this.sellChests.basePrice(key);
      } else if (!this.shopKeys.contains(key)) {
         return 0.0;
      } else {
         Material material = Material.matchMaterial(key);
         return material == null ? 0.0 : this.basePrices.getOrDefault(material, 0.0);
      }
   }

   String priceKey(ItemStack item) {
      if (item != null && !item.getType().isAir()) {
         if (item.hasItemMeta() && this.materialKey != null) {
            String marked = (String)item.getItemMeta().getPersistentDataContainer().get(this.materialKey, PersistentDataType.STRING);
            if (marked != null && this.shopKeys.contains(marked)) {
               return marked;
            }
         }

         if (this.sellChests != null && item.getType() == Material.TRAPPED_CHEST) {
            String tier = this.sellChests.tierId(item);
            if (tier != null) {
               return SellChests.key(tier);
            }
         }

         if (item.getType() == Material.ENCHANTED_BOOK && item.getItemMeta() instanceof EnchantmentStorageMeta stored) {
            Map<Enchantment, Integer> enchants = stored.getStoredEnchants();
            if (enchants.size() == 1) {
               Entry<Enchantment, Integer> enchant = enchants.entrySet().iterator().next();
               String key = ShopFiles.enchantBookKey(enchant.getKey().getKey(), enchant.getValue());
               if (this.shopKeys.contains(key)) {
                  return key;
               }
            }
         }

         return item.getType().name();
      } else {
         return "";
      }
   }

   private Material materialOf(String key) {
      if (SellChests.isKey(key)) {
         return Material.TRAPPED_CHEST;
      } else if (ShopFiles.isEnchantmentBookKey(key)) {
         return Material.ENCHANTED_BOOK;
      } else {
         return key == null ? null : Material.matchMaterial(key);
      }
   }

   private ItemStack itemTemplate(Player player, String key, int amount) {
      int count = Math.max(1, amount);
      if (SellChests.isKey(key)) {
         return this.sellChests.create(key, count, player);
      } else if (ShopFiles.isEnchantmentBookKey(key)) {
         ItemStack book = new ItemStack(Material.ENCHANTED_BOOK, count);
         ItemMeta meta = book.getItemMeta();
         Enchantment enchantment = ShopFiles.enchantmentFromBookKey(key);
         if (meta instanceof EnchantmentStorageMeta stored && enchantment != null) {
            stored.addStoredEnchant(enchantment, ShopFiles.enchantmentBookLevel(key), true);
            stored.displayName(this.enchantmentName(key));
            book.setItemMeta(stored);
         }

         this.metaData(book, this.materialKey, key);
         return book;
      } else {
         Material material = Material.matchMaterial(key);
         return material == null ? new ItemStack(Material.STONE, count) : new ItemStack(material, count);
      }
   }

   private String change(double current, double base) {
      double pct = base <= 0.0 ? 0.0 : (current / base - 1.0) * 100.0;
      return this.color((pct >= 0.0 ? "&a+" : "&c") + String.format(Locale.US, "%.1f%%", pct));
   }

   String money(double value) {
      if (!Double.isFinite(value)) {
         value = 0.0;
      }

      DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.ROOT);
      symbols.setGroupingSeparator('.');
      symbols.setDecimalSeparator(',');
      DecimalFormat format = new DecimalFormat("#,##0.###", symbols);
      format.setGroupingUsed(true);
      format.setRoundingMode(RoundingMode.HALF_UP);
      String symbol = this.getConfig().getString("economy.currency-symbol", "$");
      return format.format(value) + (symbol == null ? "" : symbol);
   }

   String tr(Player player, String key, Object... pairs) {
      return Lang.text(player, key, pairs);
   }

   private Component plain(String text, NamedTextColor color) {
      return ((TextComponent)Component.text(text == null ? "" : text).color(color)).decoration(TextDecoration.ITALIC, false);
   }

   private Component itemLabel(Player player, String key) {
      if (SellChests.isKey(key) && this.sellChests != null) {
         return this.plain(this.sellChests.nameFor(player, key), NamedTextColor.WHITE);
      } else if (ShopFiles.isEnchantmentBookKey(key)) {
         return this.enchantmentName(key);
      } else {
         Material material = key == null ? null : Material.matchMaterial(key);
         if (material == null) {
            return this.plain(key == null ? "" : key, NamedTextColor.WHITE);
         } else {
            try {
               return Component.translatable(material.translationKey()).decoration(TextDecoration.ITALIC, false);
            } catch (RuntimeException var5) {
               return this.plain(this.pretty(key), NamedTextColor.WHITE);
            }
         }
      }
   }

   private Component enchantmentName(String key) {
      Enchantment enchantment = ShopFiles.enchantmentFromBookKey(key);
      if (enchantment == null) {
         return this.plain(key, NamedTextColor.WHITE);
      } else {
         NamespacedKey enchantmentKey = enchantment.getKey();
         return Component.translatable("enchantment." + enchantmentKey.getNamespace() + "." + enchantmentKey.getKey()).decoration(TextDecoration.ITALIC, false);
      }
   }

   private void sendTrade(Player player, String preKey, int count, String suffix, String key, String midKey, double total, String postKey) {
      player.sendMessage(
         this.plain(this.tr(player, preKey), NamedTextColor.GREEN)
            .append(this.plain(count + suffix, NamedTextColor.WHITE))
            .append(this.itemLabel(player, key).color(NamedTextColor.WHITE))
            .append(this.plain(this.tr(player, midKey), NamedTextColor.GREEN))
            .append(this.plain(this.money(total), NamedTextColor.GREEN))
            .append(this.plain(this.tr(player, postKey), NamedTextColor.GREEN))
      );
   }

   private void sendAmount(Player player, String preKey, String amount, String midKey, double total, String postKey) {
      player.sendMessage(
         this.plain(this.tr(player, preKey), NamedTextColor.GREEN)
            .append(this.plain(amount, NamedTextColor.WHITE))
            .append(this.plain(this.tr(player, midKey), NamedTextColor.GREEN))
            .append(this.plain(this.money(total), NamedTextColor.GREEN))
            .append(this.plain(this.tr(player, postKey), NamedTextColor.GREEN))
      );
   }

   private String pretty(String key) {
      if (SellChests.isKey(key) && this.sellChests != null) {
         return this.sellChests.displayName(key);
      } else {
         Material material = key == null ? null : Material.matchMaterial(key);
         if (material == null) {
            return key == null ? "" : key;
         } else {
            return material.name().toLowerCase(Locale.ROOT).replace('_', ' ');
         }
      }
   }

   String color(String text) {
      return ChatColor.translateAlternateColorCodes('&', text);
   }

   Economy economy() {
      return this.economy;
   }

   private void saveYaml(YamlConfiguration yaml, File file) {
      try {
         File parent = file.getParentFile();
         if (parent != null && !parent.exists()) {
            parent.mkdirs();
         }

         yaml.save(file);
      } catch (IOException var4) {
         this.getLogger().warning("Nem sikerült elmenteni: " + file.getPath());
      }
   }

   private record ButtonPlace(MineShopPlugin.Category category, int page, int slot) {
   }

   private record Category(
      String id, String name, String color, Material icon, int slot, List<MineShopPlugin.ShopEntry> entries, Map<Integer, String> pageTitles
   ) {
   }

   private record ItemLayout(List<MineShopPlugin.ItemPlace> places, Map<Integer, String> titles) {
   }

   private record ItemPlace(MineShopPlugin.ShopEntry entry, int page, int slot) {
   }

   private record Removal(int slot, String priceKey, int amount) {
   }

   private static final class SaleData {
      double pressure;
      long lastSale;
      long totalSold;

      SaleData(double pressure, long lastSale, long totalSold) {
         this.pressure = pressure;
         this.lastSale = lastSale;
         this.totalSold = totalSold;
      }
   }

   private record ShopEntry(String priceKey, Material material, int page, int slot, String name) {
   }

   private static final class ShopHolder implements InventoryHolder {
      private final String menu;
      private final int page;
      private Inventory inventory;

      private ShopHolder(String menu, int page) {
         this.menu = menu;
         this.page = page;
      }

      public Inventory getInventory() {
         return this.inventory;
      }
   }
}
