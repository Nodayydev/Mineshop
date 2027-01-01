package hu.mineshop;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.plugin.java.JavaPlugin;

final class ShopFiles {
   static final int[] SLOTS = new int[]{10, 11, 12, 13, 14, 15, 16, 19, 20, 21, 22, 23, 24, 25, 28, 29, 30, 31, 32, 33, 34};
   private static final int[] MOB_SLOTS = new int[]{9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21, 22, 23, 24, 25, 26, 27, 28, 29, 30, 31, 32, 33, 34, 35};
   private static final String[] COLORS = new String[]{
      "WHITE", "ORANGE", "MAGENTA", "LIGHT_BLUE", "YELLOW", "LIME", "PINK", "GRAY", "LIGHT_GRAY", "CYAN", "PURPLE", "BLUE", "BROWN", "GREEN", "RED", "BLACK"
   };
   private static final List<String> RESOURCE_GEMS = List.of("EMERALD", "QUARTZ", "AMETHYST_SHARD", "DIAMOND", "LAPIS_LAZULI", "COAL");
   private static final List<String> RESOURCE_INGOTS = List.of("IRON_INGOT", "COPPER_INGOT", "GOLD_INGOT", "NETHERITE_INGOT");
   private static final List<String> MOB_COMMON = List.of(
      "GOLD_NUGGET",
      "BONE",
      "STRING",
      "FEATHER",
      "INK_SAC",
      "ARROW",
      "LEATHER",
      "RABBIT_HIDE",
      "GUNPOWDER",
      "GLOWSTONE_DUST",
      "SLIME_BALL",
      "GLOW_INK_SAC",
      "PRISMARINE_SHARD",
      "ARMADILLO_SCUTE",
      "PRISMARINE_CRYSTALS",
      "WIND_CHARGE",
      "ROTTEN_FLESH",
      "SPIDER_EYE",
      "EGG"
   );
   private static final List<String> MOB_RARE = List.of(
      "PHANTOM_MEMBRANE",
      "TURTLE_SCUTE",
      "ENDER_PEARL",
      "RABBIT_FOOT",
      "OCHRE_FROGLIGHT",
      "VERDANT_FROGLIGHT",
      "PEARLESCENT_FROGLIGHT",
      "NAUTILUS_SHELL",
      "GHAST_TEAR",
      "BREEZE_ROD",
      "BLAZE_ROD"
   );
   private static final List<String> MOB_LEGEND = List.of(
      "ZOMBIE_HEAD", "SKELETON_SKULL", "CREEPER_HEAD", "PIGLIN_HEAD", "DRAGON_HEAD", "WITHER_SKELETON_SKULL", "TRIDENT", "SHULKER_SHELL"
   );
   private static final List<String> SPAWNER_EGGS = List.of(
      "ZOMBIE_SPAWN_EGG",
      "SKELETON_SPAWN_EGG",
      "CREEPER_SPAWN_EGG",
      "SPIDER_SPAWN_EGG",
      "ENDERMAN_SPAWN_EGG",
      "WITHER_SKELETON_SPAWN_EGG",
      "SILVERFISH_SPAWN_EGG",
      "GHAST_SPAWN_EGG",
      "BLAZE_SPAWN_EGG",
      "SLIME_SPAWN_EGG",
      "SHULKER_SPAWN_EGG",
      "GLOW_SQUID_SPAWN_EGG",
      "FROG_SPAWN_EGG",
      "IRON_GOLEM_SPAWN_EGG"
   );
   private static final String[] FLOWERS = new String[]{
      "DANDELION",
      "POPPY",
      "BLUE_ORCHID",
      "ALLIUM",
      "AZURE_BLUET",
      "RED_TULIP",
      "ORANGE_TULIP",
      "WHITE_TULIP",
      "PINK_TULIP",
      "OXEYE_DAISY",
      "CORNFLOWER",
      "LILY_OF_THE_VALLEY",
      "TORCHFLOWER",
      "PINK_PETALS",
      "CLOSED_EYEBLOSSOM",
      "ROSE_BUSH",
      "PEONY",
      "PITCHER_PLANT",
      "OPEN_EYEBLOSSOM"
   };
   private static final String[] PLANTS = new String[]{
      "OAK_SAPLING",
      "SPRUCE_SAPLING",
      "BIRCH_SAPLING",
      "JUNGLE_SAPLING",
      "DARK_OAK_SAPLING",
      "ACACIA_SAPLING",
      "MANGROVE_PROPAGULE",
      "POPLAR_SAPLING",
      "CHERRY_SAPLING",
      "PALE_OAK_SAPLING",
      "FLOWERING_AZALEA",
      "AZALEA",
      "BROWN_MUSHROOM",
      "RED_MUSHROOM"
   };
   private static final String[] TRIM_TEMPLATES = new String[]{
      "COAST",
      "DUNE",
      "WILD",
      "SENTRY",
      "VEX",
      "TIDE",
      "SNOUT",
      "RIB",
      "SPIRE",
      "WARD",
      "EYE",
      "WAYFINDER",
      "SHAPER",
      "HOST",
      "RAISER",
      "FLOW",
      "BOLT",
      "SILENCE"
   };
   private static final String[] OLD_WOOD_GRID = new String[]{
      "OAK_STAIRS",
      "OAK_SLAB",
      "OAK_FENCE",
      "OAK_DOOR",
      "OAK_WOOD",
      "STRIPPED_OAK_LOG",
      "SPRUCE_STAIRS",
      "BIRCH_STAIRS",
      "JUNGLE_DOOR",
      "ACACIA_FENCE",
      "DARK_OAK_SLAB",
      "MANGROVE_STAIRS",
      "CHERRY_DOOR",
      "PALE_OAK_FENCE",
      "POPLAR_STAIRS",
      "CRIMSON_HYPHAE",
      "WARPED_HYPHAE",
      "BAMBOO_MOSAIC",
      "BAMBOO_DOOR",
      "BAMBOO_STAIRS"
   };

   private ShopFiles() {
   }

   static void ensure(JavaPlugin plugin) {
      File shops = new File(plugin.getDataFolder(), "shops");
      File sections = new File(plugin.getDataFolder(), "sections");
      if (!shops.exists()) {
         shops.mkdirs();
      }

      if (!sections.exists()) {
         sections.mkdirs();
      }

      Map<String, String> shopYaml = defaults();
      File building = new File(shops, "building.yml");
      if (building.exists() && needsBuildingUpgrade(building)) {
         try {
            Files.writeString(building.toPath(), shopYaml.get("building"), StandardCharsets.UTF_8);
            plugin.getLogger().info("Az építés shop frissült: a faanyagok fafajtánként különülnek el.");
         } catch (IOException var7) {
            plugin.getLogger().warning("Az építés shop nem frissíthető: " + var7.getMessage());
         }
      }

      for (Map.Entry<String, String> entry : shopYaml.entrySet()) {
         writeIfMissing(new File(shops, entry.getKey() + ".yml"), entry.getValue());
      }

      for (Map.Entry<String, String> entry : sectionDefaults().entrySet()) {
         writeIfMissing(new File(sections, entry.getKey() + ".yml"), entry.getValue());
      }

      upgradeShop(plugin, shopYaml, "building", 20, "A Világ kőanyag negyedik sora a kért blokkokra frissült.");
      upgradeShop(plugin, shopYaml, "redstone", 6, "A Redstone shop frissült a megadott három sorra.");
      upgradeShop(plugin, shopYaml, "decoration", 9, "A dekorációs blokkanyagok átkerültek az Egyéb kategóriába.");
      upgradeShop(plugin, shopYaml, "farming", 8, "A Termelés shop első és második oldala frissült a kért sorrendre.");
      upgradeShop(plugin, shopYaml, "magic", 4, "A Brewing Stand átkerült az Egyéb kategóriába.");
      upgradeShop(plugin, shopYaml, "misc", 5, "Az Egyéb második oldalának első sora a kért sorrendre frissült.");
      upgradeShop(plugin, shopYaml, "storage", 1, "A tárolás shop frissült: ládák és shulkerboxok az első, batyuk a második oldalon.");
      upgradeShop(plugin, shopYaml, "resources", 3, "A nyersanyag shop frissült: csak a kiválasztott ércek és rudak maradtak.");
      upgradeShop(plugin, shopYaml, "mobs", 7, "A Mobdropok shop hivatalos listája egy oldalra frissült.");
      upgradeShop(plugin, shopYaml, "spawner", 2, "A Spawner kategória a kiválasztott spawn tojásokkal frissült.");
      renameSection(plugin, "building", "Építés", "Építői elemek");
      renameSection(plugin, "mobs", "Mobok", "Mobdroppok");
      moveSectionSlot(plugin, "decoration", 12, 11);
      moveSectionSlot(plugin, "farming", 13, 12);
      moveSectionSlot(plugin, "magic", 14, 13);
      moveSectionSlot(plugin, "misc", 15, 14);
      moveSectionSlot(plugin, "mobs", 16, 15);
      moveSectionSlot(plugin, "resources", 20, 16);
      moveSectionSlot(plugin, "storage", 21, 19);
      moveSectionSlot(plugin, "redstone", 24, 20);
   }

   private static void renameSection(JavaPlugin plugin, String id, String from, String to) {
      File file = new File(plugin.getDataFolder(), "sections/" + id + ".yml");
      if (file.exists()) {
         try {
            String text = Files.readString(file.toPath(), StandardCharsets.UTF_8);
            String oldTitle = "title: \"" + from + "\"";
            if (!text.contains(oldTitle)) {
               return;
            }

            text = text.replace(oldTitle, "title: \"" + to + "\"");
            text = text.replace("name: \"&f" + from + "\"", "name: \"&f" + to + "\"");
            Files.writeString(file.toPath(), text, StandardCharsets.UTF_8);
            plugin.getLogger().info("A " + id + " kategória neve: " + to + ".");
         } catch (IOException var7) {
            plugin.getLogger().warning("A " + id + " kategória neve nem frissíthető: " + var7.getMessage());
         }
      }
   }

   private static void moveSectionSlot(JavaPlugin plugin, String id, int from, int to) {
      File file = new File(plugin.getDataFolder(), "sections/" + id + ".yml");
      if (file.exists() && from != to) {
         try {
            String text = Files.readString(file.toPath(), StandardCharsets.UTF_8);
            String oldSlot = "slot: " + from;
            if (!text.contains(oldSlot)) {
               return;
            }

            Files.writeString(file.toPath(), text.replaceFirst("slot: " + from + "\\b", "slot: " + to), StandardCharsets.UTF_8);
         } catch (IOException var7) {
            plugin.getLogger().warning("A " + id + " kategória helye nem frissíthető: " + var7.getMessage());
         }
      }
   }

   private static void upgradeShop(JavaPlugin plugin, Map<String, String> shopYaml, String id, int layout, String message) {
      File file = new File(plugin.getDataFolder(), "shops/" + id + ".yml");
      if (file.exists()) {
         try {
            String text = Files.readString(file.toPath(), StandardCharsets.UTF_8);
            if (text.contains("shop-layout: " + layout)) {
               return;
            }

            String yaml = shopYaml.get(id);
            if (yaml == null) {
               return;
            }

            Files.writeString(file.toPath(), yaml, StandardCharsets.UTF_8);
            plugin.getLogger().info(message);
         } catch (IOException var8) {
            plugin.getLogger().warning("A " + id + " shop nem frissíthető: " + var8.getMessage());
         }
      }
   }

   static List<String> resourceGems() {
      return RESOURCE_GEMS;
   }

   static List<String> resourceIngots() {
      return RESOURCE_INGOTS;
   }

   static List<String> spawnerEggs() {
      return SPAWNER_EGGS;
   }

   static boolean sells(String shop, String material) {
      if (material == null) {
         return false;
      } else if (!"decoration".equals(shop) || !material.endsWith("_CARPET") && !material.endsWith("_STAINED_GLASS_PANE")) {
         if ("resources".equals(shop)) {
            return RESOURCE_GEMS.contains(material) || RESOURCE_INGOTS.contains(material);
         } else if (!"mobs".equals(shop)) {
            return true;
         } else if (MOB_COMMON.contains(material)) {
            return true;
         } else {
            Material parsed = Material.matchMaterial(material);
            return parsed != null && parsed.isEdible() ? false : MOB_RARE.contains(material) || MOB_LEGEND.contains(material);
         }
      } else {
         return false;
      }
   }

   private static boolean armorItem(Material material) {
      String name = material.name();
      return "TURTLE_HELMET".equals(name) || name.endsWith("_HELMET") || name.endsWith("_CHESTPLATE") || name.endsWith("_LEGGINGS") || name.endsWith("_BOOTS");
   }

   private static boolean needsBuildingUpgrade(File file) {
      try {
         String text = Files.readString(file.toPath(), StandardCharsets.UTF_8);
         if (text.contains("shop-layout: 9")) {
            return false;
         } else if (!text.contains("shop-layout: 8")
            && !text.contains("shop-layout: 7")
            && !text.contains("shop-layout: 6")
            && !text.contains("shop-layout: 5")
            && !text.contains("shop-layout: 4")
            && !text.contains("shop-layout: 3")) {
            for (String marker : OLD_WOOD_GRID) {
               if (text.contains(marker)) {
                  return true;
               }
            }

            return false;
         } else {
            return true;
         }
      } catch (IOException var6) {
         return false;
      }
   }

   static List<ShopFiles.Section> load(JavaPlugin plugin) {
      File shops = new File(plugin.getDataFolder(), "shops");
      File[] files = shops.listFiles((dir, name) -> name.toLowerCase(Locale.ROOT).endsWith(".yml"));
      if (files == null) {
         return List.of();
      } else {
         List<ShopFiles.Section> loaded = new ArrayList<>();

         for (File file : files) {
            String id = file.getName().substring(0, file.getName().length() - 4);
            if (!removedShop(id)) {
               YamlConfiguration shop = YamlConfiguration.loadConfiguration(file);
               List<ShopFiles.Entry> entries = readItems(plugin, id, shop);
               ShopFiles.Meta meta = readSection(plugin, id);
               if ((meta == null || meta.enabled) && !entries.isEmpty()) {
                  String title = displayTitle(id, meta == null ? id : meta.title);
                  String color = meta == null ? "E0E0E0" : meta.color;
                  Material icon = meta == null ? Material.CHEST : meta.icon;
                  int slot = displaySlot(id, meta == null ? -1 : meta.slot);
                  loaded.add(new ShopFiles.Section(id, title, color, icon, slot, entries, readPageTitles(shop)));
               }
            }
         }

         loaded.sort(Comparator.comparingInt(ShopFiles.Section::slot).thenComparing(ShopFiles.Section::id));
         return loaded;
      }
   }

   private static List<ShopFiles.Entry> readItems(JavaPlugin plugin, String id, YamlConfiguration shop) {
      List<ShopFiles.Entry> entries = new ArrayList<>();
      ConfigurationSection pages = shop.getConfigurationSection("pages");
      if (pages == null) {
         return entries;
      } else {
         for (String pageKey : pages.getKeys(false)) {
            int page = Math.max(0, digits(pageKey) - 1);
            ConfigurationSection items = pages.getConfigurationSection(pageKey + ".items");
            if (items != null) {
               int auto = 0;

               for (String itemKey : items.getKeys(false)) {
                  String path = pageKey + ".items." + itemKey;
                  ConfigurationSection node = pages.getConfigurationSection(path);
                  if (node != null) {
                     String special = node.getString("special");
                     String materialName = node.getString("material");
                     Material material = materialName == null ? null : Material.matchMaterial(materialName);
                     if (material == null || !material.isItem()) {
                        plugin.getLogger().warning("Ismeretlen tárgy a " + id + " shopban: " + materialName);
                     } else if (!"decoration".equals(id) || !armorItem(material)) {
                        String priceKey = special != null && !special.isBlank() ? special : material.name();
                        int slot = node.contains("slot") ? node.getInt("slot") : SLOTS[Math.min(auto, SLOTS.length - 1)];
                        if (!node.contains("slot")) {
                           auto++;
                        }

                        String name = node.getString("name", node.getString("displayname"));
                        entries.add(new ShopFiles.Entry(priceKey, material, page, slot, name));
                     }
                  }
               }
            }
         }

         entries.sort(Comparator.comparingInt(ShopFiles.Entry::page).thenComparingInt(ShopFiles.Entry::slot));
         return entries;
      }
   }

   private static Map<Integer, String> readPageTitles(YamlConfiguration shop) {
      Map<Integer, String> titles = new LinkedHashMap<>();
      ConfigurationSection pages = shop.getConfigurationSection("pages");
      if (pages == null) {
         return titles;
      } else {
         for (String pageKey : pages.getKeys(false)) {
            String title = pages.getString(pageKey + ".title");
            if (title != null && !title.isBlank()) {
               titles.put(Math.max(0, digits(pageKey) - 1), title);
            }
         }

         return titles;
      }
   }

   private static ShopFiles.Meta readSection(JavaPlugin plugin, String id) {
      File file = new File(plugin.getDataFolder(), "sections/" + id + ".yml");
      if (!file.exists()) {
         return builtin(id);
      } else {
         YamlConfiguration yaml = YamlConfiguration.loadConfiguration(file);
         if (!yaml.getBoolean("enable", true)) {
            return new ShopFiles.Meta(id, "E0E0E0", Material.CHEST, -1, false);
         } else {
            Material icon = Material.matchMaterial(yaml.getString("item.material", "CHEST"));
            if (icon == null || !icon.isItem()) {
               icon = Material.CHEST;
            }

            String color = yaml.getString("color", "E0E0E0");
            return new ShopFiles.Meta(yaml.getString("title", id), color == null ? "E0E0E0" : color, icon, yaml.getInt("slot", -1), true);
         }
      }
   }

   private static boolean removedShop(String id) {
      return "combat".equals(id) || "music".equals(id) || "armory".equals(id);
   }

   private static String displayTitle(String id, String title) {
      if ("building".equals(id) && "Építés".equals(title)) {
         return "Építői elemek";
      } else if ("mobs".equals(id) && "Mobok".equals(title)) {
         return "Mobdroppok";
      } else {
         return "farming".equals(id) && "Farm".equals(title) ? "Termés" : title;
      }
   }

   private static int displaySlot(String id, int slot) {
      return switch (id) {
         case "decoration" -> slot == 12 ? 11 : slot;
         case "farming" -> slot == 13 ? 12 : slot;
         case "magic" -> slot == 14 ? 13 : slot;
         case "misc" -> slot == 15 ? 14 : slot;
         case "mobs" -> slot == 16 ? 15 : slot;
         case "resources" -> slot == 20 ? 16 : slot;
         case "storage" -> slot == 21 ? 19 : slot;
         case "redstone" -> slot == 24 ? 20 : slot;
         default -> slot;
      };
   }

   private static ShopFiles.Meta builtin(String id) {
      byte var2 = -1;
      switch (id.hashCode()) {
         case -766840204:
            if (id.equals("redstone")) {
               var2 = 0;
            }
         default:
            return switch (var2) {
               case 0 -> new ShopFiles.Meta("Redstone", "C43C3C", Material.REDSTONE, 20, true);
               default -> null;
            };
      }
   }

   private static int digits(String key) {
      String digits = key.replaceAll("\\D", "");
      if (digits.isEmpty()) {
         return 1;
      } else {
         try {
            return Integer.parseInt(digits);
         } catch (NumberFormatException var3) {
            return 1;
         }
      }
   }

   private static void writeIfMissing(File file, String yaml) {
      if (!file.exists()) {
         try {
            File parent = file.getParentFile();
            if (parent != null && !parent.exists()) {
               parent.mkdirs();
            }

            Files.writeString(file.toPath(), yaml, StandardCharsets.UTF_8);
         } catch (IOException var3) {
            throw new IllegalStateException("Nem írható: " + file, var3);
         }
      }
   }

   private static Map<String, String> sectionDefaults() {
      Map<String, String> files = new LinkedHashMap<>();
      files.put("building", section("Építői elemek", "B85C38", "BRICKS", 10));
      files.put("decoration", section("Dekoráció", "3C8BD4", "PINK_TULIP", 11));
      files.put("farming", section("Termés", "5D8C3C", "WHEAT", 12));
      files.put("magic", section("Mágia", "C45CD4", "ENCHANTING_TABLE", 13));
      files.put("misc", section("Egyéb", "C4A15A", "COMPASS", 14));
      files.put("mobs", section("Mobdroppok", "8B5E3C", "ROTTEN_FLESH", 15));
      files.put("resources", section("Nyersanyagok", "5CE0E0", "DIAMOND", 16));
      files.put("storage", section("Tárolás", "C4A15A", "BARREL", 19));
      files.put("spawner", section("Spawner", "5B5B5B", "SPAWNER", 21));
      files.put("Z_EverythingElse", section("Minden más", "E0E0E0", "CHEST", 22));
      files.put("eladolada", section("Eladó láda", "2E8B57", "TRAPPED_CHEST", 25));
      return files;
   }

   private static String section(String title, String color, String icon, int slot) {
      return "enable: true\nslot: "
         + slot
         + "\ntitle: \""
         + title
         + "\"\ncolor: \""
         + color
         + "\"\nhidden: false\nitem:\n  material: "
         + icon
         + "\n  name: \"&f"
         + title
         + "\"\n  lore:\n    - \"&7Kattints a megnyitáshoz\"\n";
   }

   private static Map<String, String> defaults() {
      Map<String, String> files = new LinkedHashMap<>();
      files.put("building", shop(buildBuilding(), 20));
      files.put("decoration", shop(buildDecoration(), 9));
      files.put("farming", shop(buildFarming(), 6));
      files.put("magic", shop(buildMagic(), 4));
      files.put("misc", shop(buildMisc(), 5));
      files.put("mobs", shop(buildMobs(), 7, MOB_SLOTS));
      files.put("redstone", shop(buildRedstone(), 6));
      files.put("resources", shop(buildResources(), 3));
      files.put("storage", shop(buildStorage(), 1));
      files.put("spawner", shop(buildSpawner(), 2));
      files.put(
         "Z_EverythingElse", "# Ide tehetsz bármit, ami a többi shopba nem fér. Üresen nem jelenik meg.\npages:\n  page1:\n    gui-rows: 5\n    items: {}\n"
      );
      files.put("eladolada", sellChestShop());
      return files;
   }

   private static String sellChestShop() {
      return "# Csak ezek a jelölt csapdaládák adnak el. Ár, levonás és sebesség a config.yml sell-chest részében.\npages:\n  page1:\n    gui-rows: 5\n    items:\n      '1':\n        material: TRAPPED_CHEST\n        special: sellchest:1\n        slot: 12\n        name: \"&6Egyszeres eladó láda\"\n      '2':\n        material: TRAPPED_CHEST\n        special: sellchest:2\n        slot: 13\n        name: \"&eKétszeres eladó láda\"\n      '3':\n        material: TRAPPED_CHEST\n        special: sellchest:3\n        slot: 14\n        name: \"&aHáromszoros eladó láda\"\n";
   }

   private static String shop(List<ShopFiles.Node> nodes) {
      return shop(nodes, 0);
   }

   private static String shop(List<ShopFiles.Node> nodes, int layout) {
      return shop(nodes, layout, SLOTS);
   }

   private static String shop(List<ShopFiles.Node> nodes, int layout, int[] slotLayout) {
      StringBuilder yaml = new StringBuilder();
      yaml.append("# Az ár dinamikus. A buy és sell mezőt a plugin figyelmen kívül hagyja.\n");
      yaml.append("# Tárgy törlése kiveszi a shopból. Új tárgy: új elem az items alá, material és slot.\n");
      if (layout > 0) {
         yaml.append("# title: a csoport neve. A csillagot és a #oldalszámot a plugin írja ki.\n");
         yaml.append("shop-layout: ").append(layout).append('\n');
      }

      yaml.append("pages:\n");
      int page = -1;
      int index = 0;

      for (ShopFiles.Node node : nodes) {
         Material material = Material.matchMaterial(node.material);
         if (material != null && material.isItem()) {
            int itemPage = node.cursor / slotLayout.length;
            int slot = slotLayout[node.cursor % slotLayout.length];
            if (itemPage != page) {
               page = itemPage;
               yaml.append("  page").append(itemPage + 1).append(":\n    gui-rows: 5\n");
               if (node.group != null && !node.group.isBlank()) {
                  yaml.append("    title: \"").append(node.group).append("\"\n");
               }

               yaml.append("    items:\n");
               index = 0;
            }

            yaml.append("      '").append(++index).append("':\n");
            yaml.append("        material: ").append(material.name()).append('\n');
            yaml.append("        slot: ").append(slot).append('\n');
            if (node.special != null) {
               yaml.append("        special: ").append(node.special).append('\n');
            }
         }
      }

      if (page < 0) {
         yaml.append("  page1:\n    gui-rows: 5\n    items: {}\n");
      }

      return yaml.toString();
   }

   private static List<ShopFiles.Node> buildBuilding() {
      List<ShopFiles.Node> items = new ArrayList<>();
      String wood = "Fa anyagok";
      addAll(items, 9, wood, "OAK_LOG", "OAK_PLANKS", "SPRUCE_LOG", "SPRUCE_PLANKS", "BIRCH_LOG", "BIRCH_PLANKS", "JUNGLE_LOG", "JUNGLE_PLANKS");
      addAll(
         items, 18, wood, "ACACIA_LOG", "ACACIA_PLANKS", "DARK_OAK_LOG", "DARK_OAK_PLANKS", "MANGROVE_LOG", "MANGROVE_PLANKS", "CHERRY_LOG", "CHERRY_PLANKS"
      );
      addAll(
         items, 27, wood, "PALE_OAK_LOG", "PALE_OAK_PLANKS", "POPLAR_LOG", "POPLAR_PLANKS", "CRIMSON_STEM", "CRIMSON_PLANKS", "WARPED_STEM", "WARPED_PLANKS"
      );
      int cursor = 36;
      cursor = addAll(
         items,
         cursor,
         "Világ kőanyag",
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
         "CRYING_OBSIDIAN"
      );
      addAll(
         items,
         cursor,
         "Világ kőanyag",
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
      return items;
   }

   private static List<ShopFiles.Node> buildResources() {
      List<ShopFiles.Node> items = new ArrayList<>();
      int cursor = addAll(items, 0, null, RESOURCE_GEMS.toArray(String[]::new));
      addAll(items, cursor, null, RESOURCE_INGOTS.toArray(String[]::new));
      return items;
   }

   private static List<ShopFiles.Node> buildFarming() {
      List<ShopFiles.Node> items = new ArrayList<>();
      int cursor = groupedRow(items, 0, "Termelés", "CARROT", "POTATO", "BEETROOT", "MELON_SLICE", "WHEAT", "BREAD", "COOKIE");
      cursor = groupedRow(items, cursor, "Termelés", "SWEET_BERRIES", "APPLE", "CHORUS_FRUIT", "MELON", "PUMPKIN", "GLOW_BERRIES", "TROPICAL_FISH");
      cursor = groupedRow(items, cursor, "Termelés", "BEEF", "PORKCHOP", "MUTTON", "CHICKEN", "RABBIT", "COD", "SALMON");
      cursor = groupedRow(
         items, cursor, "Termelés", "GOLDEN_DANDELION", "NETHER_WART", "WHEAT_SEEDS", "COCOA_BEANS", "BEETROOT_SEEDS", "PUMPKIN_SEEDS", "MELON_SEEDS"
      );
      cursor = groupedRow(items, cursor, "Termelés", "PITCHER_POD", "SUGAR_CANE", "TORCHFLOWER_SEEDS", "KELP", "CACTUS", "BAMBOO", "SUNFLOWER");
      cursor = addGroup(items, cursor, "Növények", PLANTS);
      cursor = addGroup(items, cursor, "Növények", FLOWERS);
      cursor = nextPage(cursor);
      cursor = groupedRow(items, cursor, "Termelés", "BAKED_POTATO", "SUGAR_CANE", "SUGAR", "CACTUS", "COCOA_BEANS", "NETHER_WART", "PUMPKIN_PIE");
      cursor = groupedRow(
         items,
         cursor,
         "Termelés",
         "GOLDEN_APPLE",
         "ENCHANTED_GOLDEN_APPLE",
         "GOLDEN_CARROT",
         "COOKED_BEEF",
         "COOKED_PORKCHOP",
         "COOKED_CHICKEN",
         "COOKED_MUTTON"
      );
      cursor = groupedRow(items, cursor, "Termelés", "COOKED_RABBIT", "COOKED_COD", "COOKED_SALMON", "PUFFERFISH", "HAY_BLOCK");
      return items;
   }

   private static List<ShopFiles.Node> buildMobs() {
      List<ShopFiles.Node> items = new ArrayList<>();
      addAll(
         items,
         0,
         "Mobdropok",
         "ROTTEN_FLESH",
         "BONE",
         "SPIDER_EYE",
         "GUNPOWDER",
         "ENDER_PEARL",
         "LEATHER",
         "FEATHER",
         "STRING",
         "PRISMARINE_CRYSTALS",
         "RABBIT_HIDE",
         "ARMOR_STAND",
         "FIRE_CHARGE",
         "GLOWSTONE_DUST",
         "SLIME_BALL",
         "MAGMA_CREAM",
         "NAUTILUS_SHELL",
         "TRIDENT",
         "PRISMARINE_SHARD",
         "SHULKER_SHELL",
         "BLAZE_ROD",
         "BREEZE_ROD",
         "WHITE_SHULKER_BOX",
         "YELLOW_SHULKER_BOX",
         "PINK_SHULKER_BOX",
         "SCUTE",
         "PHANTOM_MEMBRANE",
         "NETHER_STAR"
      );
      return items;
   }

   private static List<ShopFiles.Node> buildMagic() {
      List<ShopFiles.Node> items = new ArrayList<>();
      int cursor = row(items, 0, "ENDER_EYE", "BLAZE_POWDER", "MAGMA_CREAM", "ENCHANTING_TABLE", "EXPERIENCE_BOTTLE");
      cursor = row(items, cursor, "NETHER_STAR", "BEACON", "RESPAWN_ANCHOR", "GLASS_BOTTLE");
      cursor = nextPage(cursor);
      List<Enchantment> enchantments = new ArrayList<>();

      for (Enchantment enchantment : Registry.ENCHANTMENT) {
         enchantments.add(enchantment);
      }

      enchantments.sort(Comparator.comparing(enchantmentx -> enchantmentx.getKey().toString()));

      for (Enchantment enchantment : enchantments) {
         int level = Math.max(1, enchantment.getMaxLevel());
         items.add(new ShopFiles.Node("ENCHANTED_BOOK", enchantBookKey(enchantment.getKey(), level), cursor++, "Varázskönyvek"));
      }

      return items;
   }

   static boolean isEnchantmentBookKey(String key) {
      return key != null && key.startsWith("enchantbook:");
   }

   static String enchantBookKey(NamespacedKey enchantment, int level) {
      return "enchantbook:" + enchantment + ":" + Math.max(1, level);
   }

   static Enchantment enchantmentFromBookKey(String key) {
      if (!isEnchantmentBookKey(key)) {
         return null;
      } else {
         int last = key.lastIndexOf(58);
         if (last <= "enchantbook:".length()) {
            return null;
         } else {
            NamespacedKey enchantmentKey = NamespacedKey.fromString(key.substring("enchantbook:".length(), last));
            return enchantmentKey == null ? null : (Enchantment)Registry.ENCHANTMENT.get(enchantmentKey);
         }
      }
   }

   static int enchantmentBookLevel(String key) {
      if (!isEnchantmentBookKey(key)) {
         return 1;
      } else {
         try {
            return Math.max(1, Integer.parseInt(key.substring(key.lastIndexOf(58) + 1)));
         } catch (NumberFormatException var2) {
            return 1;
         }
      }
   }

   static double enchantmentBookBasePrice(String key) {
      Enchantment enchantment = enchantmentFromBookKey(key);
      if (enchantment == null) {
         return 0.0;
      } else {
         String id = enchantment.getKey().getKey();
         if ("mending".equals(id)) {
            return 10000.0;
         } else {
            double price = 1000.0 * enchantmentBookLevel(key);
            if (enchantment.isTreasure()) {
               price *= 2.0;
            }

            if (List.of("silk_touch", "infinity", "looting", "fortune", "swift_sneak", "soul_speed", "frost_walker", "wind_burst").contains(id)) {
               price = Math.max(price, 5000.0);
            }

            if (List.of("efficiency", "unbreaking", "protection", "sharpness", "power", "thorns", "feather_falling").contains(id)) {
               price = Math.max(price, 3000.0);
            }

            return Math.max(1000.0, price);
         }
      }
   }

   private static List<ShopFiles.Node> buildRedstone() {
      List<ShopFiles.Node> items = new ArrayList<>();
      int cursor = 0;
      cursor = row(items, cursor, "REDSTONE", "REDSTONE_TORCH", "REDSTONE_BLOCK", "REPEATER", "COMPARATOR", "TARGET", "DAYLIGHT_DETECTOR");
      cursor = row(items, cursor, "PISTON", "STICKY_PISTON", "DISPENSER", "DROPPER", "CRAFTER", "OBSERVER", "REDSTONE_LAMP");
      row(items, cursor, "OAK_SHELF", "CHISELED_BOOKSHELF", "OAK_BUTTON", "OAK_PRESSURE_PLATE", "LEVER", "JUKEBOX", "WAXED_COPPER_BULB");
      return items;
   }

   private static List<ShopFiles.Node> buildStorage() {
      List<ShopFiles.Node> items = new ArrayList<>();
      int cursor = addAll(items, 0, null, "CHEST", "ENDER_CHEST", "COPPER_CHEST", "SHULKER_BOX");
      String[] boxes = new String[COLORS.length];

      for (int i = 0; i < COLORS.length; i++) {
         boxes[i] = COLORS[i] + "_SHULKER_BOX";
      }

      cursor = addAll(items, cursor, null, boxes);
      cursor = nextPage(cursor);
      cursor = addAll(items, cursor, null, "BUNDLE");
      String[] bundles = new String[COLORS.length];

      for (int i = 0; i < COLORS.length; i++) {
         bundles[i] = COLORS[i] + "_BUNDLE";
      }

      addAll(items, cursor, null, bundles);
      return items;
   }

   private static List<ShopFiles.Node> buildSpawner() {
      List<ShopFiles.Node> items = new ArrayList<>();
      addAll(items, 0, null, SPAWNER_EGGS.toArray(String[]::new));
      addAll(items, 17, null, "SPAWNER");
      return items;
   }

   private static List<ShopFiles.Node> buildDecoration() {
      List<ShopFiles.Node> items = new ArrayList<>();
      String[] trims = new String[TRIM_TEMPLATES.length + 1];

      for (int i = 0; i < TRIM_TEMPLATES.length; i++) {
         trims[i] = TRIM_TEMPLATES[i] + "_ARMOR_TRIM_SMITHING_TEMPLATE";
      }

      trims[TRIM_TEMPLATES.length] = "NETHERITE_UPGRADE_SMITHING_TEMPLATE";
      int cursor = addGroup(items, 0, "Sablonok", trims);
      String[] decorPage = new String[]{
         "TORCH",
         "LANTERN",
         "SOUL_LANTERN",
         "SEA_LANTERN",
         "SHROOMLIGHT",
         "BELL",
         "GLASS",
         "END_ROD",
         "CAMPFIRE",
         "SOUL_CAMPFIRE",
         "CONDUIT",
         "GLOWSTONE",
         "ARMOR_STAND",
         "ITEM_FRAME",
         "CANDLE",
         "FLOWER_POT",
         "CHAIN",
         "PAINTING",
         "BOOKSHELF"
      };
      cursor = addGroup(items, cursor, "Dekor", decorPage);
      cursor = addGroup(items, cursor, "Gyapjú", colored("WOOL"));
      cursor = addGroup(items, cursor, "Terrakotta", colored("TERRACOTTA"));
      cursor = addGroup(items, cursor, "Beton", colored("CONCRETE"));
      String[] glass = new String[COLORS.length];

      for (int i = 0; i < COLORS.length; i++) {
         glass[i] = COLORS[i] + "_STAINED_GLASS";
      }

      cursor = addGroup(items, cursor, "Üveg", glass);
      cursor = nextPage(cursor);
      return items;
   }

   private static List<ShopFiles.Node> buildMisc() {
      List<ShopFiles.Node> items = new ArrayList<>();
      int cursor = row(items, 0, "BUCKET", "WATER_BUCKET", "LAVA_BUCKET", "MILK_BUCKET", "CLOCK", "COMPASS", "RECOVERY_COMPASS");
      cursor = row(items, cursor, "SPYGLASS", "BRUSH", "SHEARS", "FLINT_AND_STEEL", "FISHING_ROD", "LEAD", "NAME_TAG");
      cursor = row(items, cursor, "SADDLE", "ELYTRA", "TOTEM_OF_UNDYING", "LODESTONE", "ECHO_SHARD");
      cursor = nextPage(cursor);
      cursor = row(items, cursor, "CRAFTING_TABLE", "STONECUTTER", "CARTOGRAPHY_TABLE", "FLETCHING_TABLE", "SMITHING_TABLE", "GRINDSTONE", "LOOM");
      row(items, cursor, "BLAST_FURNACE", "SMOKER", "BREWING_STAND", "ANVIL", "BARREL", "CAULDRON", "COMPOSTER");
      return items;
   }

   private static int addGroup(List<ShopFiles.Node> items, int cursor, String group, List<String> materials) {
      return addGroup(items, cursor, group, materials.toArray(String[]::new));
   }

   private static int addGroup(List<ShopFiles.Node> items, int cursor, String group, String[] materials) {
      cursor = nextPage(cursor);
      return addAll(items, cursor, group, materials);
   }

   private static String[] colored(String suffix) {
      String[] names = new String[COLORS.length];

      for (int i = 0; i < COLORS.length; i++) {
         names[i] = COLORS[i] + "_" + suffix;
      }

      return names;
   }

   private static int row(List<ShopFiles.Node> items, int cursor, String... materials) {
      return aligned(items, cursor, null, materials);
   }

   private static int groupedRow(List<ShopFiles.Node> items, int cursor, String group, String... materials) {
      return aligned(items, cursor, group, materials);
   }

   private static int aligned(List<ShopFiles.Node> items, int cursor, String group, String[] materials) {
      int column = cursor % 7;
      if (column != 0) {
         cursor += 7 - column;
      }

      cursor = addAll(items, cursor, group, materials);
      column = cursor % 7;
      if (column != 0) {
         cursor += 7 - column;
      }

      return cursor;
   }

   private static int nextPage(int cursor) {
      int mod = cursor % SLOTS.length;
      return mod == 0 ? cursor : cursor + (SLOTS.length - mod);
   }

   private static int addAll(List<ShopFiles.Node> items, int cursor, String group, String... materials) {
      for (String material : materials) {
         if (Material.matchMaterial(material) != null) {
            items.add(new ShopFiles.Node(material, null, cursor++, group));
         }
      }

      return cursor;
   }

   record Entry(String priceKey, Material material, int page, int slot, String name) {
   }

   private record Meta(String title, String color, Material icon, int slot, boolean enabled) {
   }

   private record Node(String material, String special, int cursor, String group) {
   }

   record Section(String id, String title, String color, Material icon, int slot, List<ShopFiles.Entry> entries, Map<Integer, String> pageTitles) {
   }
}
