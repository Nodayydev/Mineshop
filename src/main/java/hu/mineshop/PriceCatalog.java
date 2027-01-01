package hu.mineshop;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.bukkit.Material;

final class PriceCatalog {
   private static final Map<String, Double> PRICES = new HashMap<>();
   private static final Map<String, String> FAMILY = new HashMap<>();
   private static final Map<String, List<String>> MEMBERS = new HashMap<>();
   private static final List<PriceCatalog.Recipe> RECIPES = new ArrayList<>();

   static double price(Material material) {
      if (material == null) {
         return 0.0;
      } else {
         Double value = PRICES.get(material.name());
         return value == null ? 0.0 : value;
      }
   }

   static List<String> siblings(String key) {
      String family = FAMILY.get(key);
      return family == null ? List.of() : MEMBERS.getOrDefault(family, List.of());
   }

   private static void build() {
      oresAndGems();
      stones();
      woods();
      mobDrops();
      foodAndPlants();
      gearAndUtility();
      colors();
      genericDecor();
      copperStages();
      solve();
      requestedDecorPrices();
   }

   private static void oresAndGems() {
      anchor("COAL", 3.0, "coal");
      anchor("CHARCOAL", 3.0, "coal");
      anchor("REDSTONE", 2.0, "redstone");
      anchor("COPPER_INGOT", 4.0, "copper");
      anchor("LAPIS_LAZULI", 6.0, "lapis");
      anchor("IRON_INGOT", 8.0, "iron");
      anchor("GOLD_INGOT", 16.0, "gold");
      anchor("EMERALD", 40.0, "emerald");
      anchor("DIAMOND", 50.0, "diamond");
      anchor("NETHERITE_SCRAP", 200.0, "netherite");
      anchor("ANCIENT_DEBRIS", 200.0, "netherite");
      anchor("QUARTZ", 100.0, "quartz");
      anchor("AMETHYST_SHARD", 10.0, "amethyst");
      anchor("NETHERITE_UPGRADE_SMITHING_TEMPLATE", 400.0, "netherite");
      storage("COAL", "COAL_BLOCK", 9);
      storage("REDSTONE", "REDSTONE_BLOCK", 9);
      storage("LAPIS_LAZULI", "LAPIS_BLOCK", 9);
      storage("COPPER_INGOT", "COPPER_BLOCK", 9);
      storage("IRON_INGOT", "IRON_BLOCK", 9);
      storage("GOLD_INGOT", "GOLD_BLOCK", 9);
      storage("EMERALD", "EMERALD_BLOCK", 9);
      storage("DIAMOND", "DIAMOND_BLOCK", 9);
      storage("RAW_COPPER", "RAW_COPPER_BLOCK", 9);
      storage("RAW_IRON", "RAW_IRON_BLOCK", 9);
      storage("RAW_GOLD", "RAW_GOLD_BLOCK", 9);
      nuggets("COPPER_INGOT", "COPPER_NUGGET");
      nuggets("IRON_INGOT", "IRON_NUGGET");
      nuggets("GOLD_INGOT", "GOLD_NUGGET");
      same("COAL_ORE", "COAL");
      same("DEEPSLATE_COAL_ORE", "COAL");
      same("COPPER_ORE", "COPPER_INGOT");
      same("DEEPSLATE_COPPER_ORE", "COPPER_INGOT");
      same("RAW_COPPER", "COPPER_INGOT");
      same("IRON_ORE", "IRON_INGOT");
      same("DEEPSLATE_IRON_ORE", "IRON_INGOT");
      same("RAW_IRON", "IRON_INGOT");
      same("GOLD_ORE", "GOLD_INGOT");
      same("DEEPSLATE_GOLD_ORE", "GOLD_INGOT");
      same("RAW_GOLD", "GOLD_INGOT");
      recipe("REDSTONE_ORE", 1, "REDSTONE", 4);
      recipe("DEEPSLATE_REDSTONE_ORE", 1, "REDSTONE", 4);
      recipe("LAPIS_ORE", 1, "LAPIS_LAZULI", 4);
      recipe("DEEPSLATE_LAPIS_ORE", 1, "LAPIS_LAZULI", 4);
      same("EMERALD_ORE", "EMERALD");
      same("DEEPSLATE_EMERALD_ORE", "EMERALD");
      same("DIAMOND_ORE", "DIAMOND");
      same("DEEPSLATE_DIAMOND_ORE", "DIAMOND");
      same("NETHER_QUARTZ_ORE", "QUARTZ");
      recipe("QUARTZ_BLOCK", 1, "QUARTZ", 4);
      recipe("QUARTZ_SLAB", 6, "QUARTZ_BLOCK", 3);
      recipe("QUARTZ_STAIRS", 4, "QUARTZ_BLOCK", 6);
      recipe("QUARTZ_PILLAR", 1, "QUARTZ_BLOCK", 1);
      recipe("QUARTZ_BRICKS", 4, "QUARTZ_BLOCK", 4);
      recipe("SMOOTH_QUARTZ", 1, "QUARTZ_BLOCK", 1);
      recipe("CHISELED_QUARTZ_BLOCK", 1, "QUARTZ_SLAB", 2);
      recipe("AMETHYST_BLOCK", 1, "AMETHYST_SHARD", 4);
      recipe("NETHERITE_INGOT", 1, "NETHERITE_SCRAP", 4, "GOLD_INGOT", 4);
      storage("NETHERITE_INGOT", "NETHERITE_BLOCK", 9);
      recipe("NETHER_GOLD_ORE", 1, "GOLD_NUGGET", 2);
   }

   private static void stones() {
      anchor("STONE", 5.0, "stone");
      anchor("COBBLESTONE", 5.0, "stone");
      recipe("STONE", 1, "COBBLESTONE", 1);
      recipe("COBBLESTONE", 1, "STONE", 1);
      anchor("DEEPSLATE", 6.0, "deepslate");
      anchor("COBBLED_DEEPSLATE", 6.0, "deepslate");
      recipe("DEEPSLATE", 1, "COBBLED_DEEPSLATE", 1);
      recipe("COBBLED_DEEPSLATE", 1, "DEEPSLATE", 1);
      anchor("ANDESITE", 5.0, "andesite");
      anchor("DIORITE", 5.0, "diorite");
      anchor("GRANITE", 5.0, "granite");
      anchor("TUFF", 6.0, "tuff");
      anchor("CALCITE", 6.0, "calcite");
      anchor("DRIPSTONE_BLOCK", 6.0, "dripstone");
      anchor("POINTED_DRIPSTONE", 2.0, "dripstone");
      anchor("SAND", 1.0, "sand");
      anchor("RED_SAND", 1.0, "red-sand");
      anchor("GRAVEL", 1.0, "gravel");
      anchor("DIRT", 1.0, "earth");
      anchor("COARSE_DIRT", 1.0, "earth");
      anchor("ROOTED_DIRT", 1.0, "earth");
      anchor("MUD", 1.0, "earth");
      anchor("CLAY_BALL", 1.0, "clay");
      recipe("CLAY", 1, "CLAY_BALL", 4);
      anchor("NETHERRACK", 2.0, "nether");
      anchor("NETHER_BRICK", 2.0, "nether");
      anchor("SOUL_SAND", 2.0, "nether");
      anchor("SOUL_SOIL", 2.0, "nether");
      anchor("BASALT", 4.0, "basalt");
      anchor("BLACKSTONE", 8.0, "blackstone");
      anchor("GILDED_BLACKSTONE", 12.0, "blackstone");
      anchor("END_STONE", 8.0, "endstone");
      anchor("OBSIDIAN", 10.0, "obsidian");
      anchor("CRYING_OBSIDIAN", 12.0, "obsidian");
      anchor("PRISMARINE_SHARD", 8.0, "prismarine");
      anchor("PRISMARINE_CRYSTALS", 12.0, "prismarine");
      anchor("CHORUS_FRUIT", 6.0, "endstone");
      anchor("POPPED_CHORUS_FRUIT", 6.0, "endstone");
      anchor("MAGMA_BLOCK", 4.0, "nether");
      anchor("GLOWSTONE_DUST", 4.0, "nether");
      recipe("SMOOTH_STONE", 1, "STONE", 1);
      recipe("STONE_BRICKS", 4, "STONE", 4);
      recipe("CRACKED_STONE_BRICKS", 1, "STONE_BRICKS", 1);
      recipe("CHISELED_STONE_BRICKS", 1, "STONE_BRICK_SLAB", 2);
      recipe("MOSSY_STONE_BRICKS", 1, "STONE_BRICKS", 1);
      recipe("MOSSY_COBBLESTONE", 1, "COBBLESTONE", 1);
      recipe("POLISHED_ANDESITE", 4, "ANDESITE", 4);
      recipe("POLISHED_DIORITE", 4, "DIORITE", 4);
      recipe("POLISHED_GRANITE", 4, "GRANITE", 4);
      recipe("POLISHED_DEEPSLATE", 4, "DEEPSLATE", 4);
      recipe("DEEPSLATE_BRICKS", 4, "POLISHED_DEEPSLATE", 4);
      recipe("DEEPSLATE_TILES", 4, "POLISHED_DEEPSLATE", 4);
      recipe("CRACKED_DEEPSLATE_BRICKS", 1, "DEEPSLATE_BRICKS", 1);
      recipe("CRACKED_DEEPSLATE_TILES", 1, "DEEPSLATE_TILES", 1);
      recipe("POLISHED_TUFF", 4, "TUFF", 4);
      recipe("TUFF_BRICKS", 4, "POLISHED_TUFF", 4);
      recipe("CHISELED_TUFF", 1, "TUFF_SLAB", 2);
      recipe("CHISELED_TUFF_BRICKS", 1, "TUFF_BRICK_SLAB", 2);
      recipe("SANDSTONE", 1, "SAND", 4);
      recipe("CUT_SANDSTONE", 4, "SANDSTONE", 4);
      recipe("SMOOTH_SANDSTONE", 1, "SANDSTONE", 1);
      recipe("CHISELED_SANDSTONE", 1, "SANDSTONE_SLAB", 2);
      recipe("RED_SANDSTONE", 1, "RED_SAND", 4);
      recipe("CUT_RED_SANDSTONE", 4, "RED_SANDSTONE", 4);
      recipe("SMOOTH_RED_SANDSTONE", 1, "RED_SANDSTONE", 1);
      recipe("CHISELED_RED_SANDSTONE", 1, "RED_SANDSTONE_SLAB", 2);
      recipe("POLISHED_BLACKSTONE", 4, "BLACKSTONE", 4);
      recipe("POLISHED_BLACKSTONE_BRICKS", 4, "POLISHED_BLACKSTONE", 4);
      recipe("CRACKED_POLISHED_BLACKSTONE_BRICKS", 1, "POLISHED_BLACKSTONE_BRICKS", 1);
      recipe("CHISELED_POLISHED_BLACKSTONE", 1, "POLISHED_BLACKSTONE_SLAB", 2);
      recipe("POLISHED_BASALT", 4, "BASALT", 4);
      recipe("SMOOTH_BASALT", 1, "BASALT", 1);
      recipe("NETHER_BRICKS", 1, "NETHER_BRICK", 4);
      recipe("CRACKED_NETHER_BRICKS", 1, "NETHER_BRICKS", 1);
      recipe("CHISELED_NETHER_BRICKS", 1, "NETHER_BRICK_SLAB", 2);
      recipe("RED_NETHER_BRICKS", 1, "NETHER_BRICK", 2, "NETHER_WART", 2);
      recipe("END_STONE_BRICKS", 4, "END_STONE", 4);
      recipe("PURPUR_BLOCK", 1, "POPPED_CHORUS_FRUIT", 4);
      recipe("PURPUR_PILLAR", 1, "PURPUR_BLOCK", 1);
      recipe("PRISMARINE", 1, "PRISMARINE_SHARD", 4);
      recipe("PRISMARINE_BRICKS", 1, "PRISMARINE_SHARD", 9);
      recipe("DARK_PRISMARINE", 1, "PRISMARINE_SHARD", 8, "INK_SAC", 1);
      recipe("SEA_LANTERN", 1, "PRISMARINE_CRYSTALS", 5, "PRISMARINE_SHARD", 4);
      recipe("GLOWSTONE", 1, "GLOWSTONE_DUST", 4);
      recipe("BRICK", 1, "CLAY_BALL", 1);
      recipe("BRICKS", 1, "BRICK", 4);
      recipe("STONE_BUTTON", 1, "STONE", 1);
      recipe("STONE_PRESSURE_PLATE", 1, "STONE", 2);
      recipe("TERRACOTTA", 1, "CLAY", 1);
      recipe("GLASS", 1, "SAND", 1);
      recipe("TINTED_GLASS", 1, "GLASS", 1, "AMETHYST_SHARD", 4);
      recipe("GLASS_PANE", 16, "GLASS", 6);
      recipe("MUD_BRICKS", 4, "PACKED_MUD", 4);
      recipe("PACKED_MUD", 1, "MUD", 1, "WHEAT", 1);
      recipe("CUT_COPPER", 4, "COPPER_BLOCK", 4);
      recipe("CHISELED_COPPER", 1, "CUT_COPPER_SLAB", 2);
   }

   private static void woods() {
      wood("oak", "OAK_LOG", "OAK_WOOD", "OAK_SAPLING", 6.0);
      wood("spruce", "SPRUCE_LOG", "SPRUCE_WOOD", "SPRUCE_SAPLING", 8.0);
      wood("birch", "BIRCH_LOG", "BIRCH_WOOD", "BIRCH_SAPLING", 6.0);
      wood("jungle", "JUNGLE_LOG", "JUNGLE_WOOD", "JUNGLE_SAPLING", 6.0);
      wood("acacia", "ACACIA_LOG", "ACACIA_WOOD", "ACACIA_SAPLING", 12.0);
      wood("darkoak", "DARK_OAK_LOG", "DARK_OAK_WOOD", "DARK_OAK_SAPLING", 8.0);
      wood("mangrove", "MANGROVE_LOG", "MANGROVE_WOOD", "MANGROVE_PROPAGULE", 12.0);
      wood("cherry", "CHERRY_LOG", "CHERRY_WOOD", "CHERRY_SAPLING", 7.0);
      wood("paleoak", "PALE_OAK_LOG", "PALE_OAK_WOOD", "PALE_OAK_SAPLING", 7.0, 10.0);
      wood("poplar", "POPLAR_LOG", "POPLAR_WOOD", "POPLAR_SAPLING", 10.0, 10.0);
      netherWood("crimson", "CRIMSON_STEM", "CRIMSON_HYPHAE", "CRIMSON_FUNGUS", 8.0, 10.0);
      netherWood("warped", "WARPED_STEM", "WARPED_HYPHAE", "WARPED_FUNGUS", 8.0, 10.0);
      anchor("BAMBOO_BLOCK", 5.0, "bamboo");
      anchor("BAMBOO", 0.5555555555555556, "bamboo");
      recipe("BAMBOO_BLOCK", 1, "BAMBOO", 9);
      anchor("STRIPPED_BAMBOO_BLOCK", 5.0, "bamboo");
      recipe("BAMBOO_PLANKS", 2, "BAMBOO_BLOCK", 1);
      recipe("BAMBOO_PLANKS", 2, "STRIPPED_BAMBOO_BLOCK", 1);
      anchor("BAMBOO_PLANKS", 2.375, "bamboo");
      woodCrafts("bamboo", "BAMBOO_PLANKS", "BAMBOO_");
      recipe("BAMBOO_MOSAIC", 1, "BAMBOO_SLAB", 2);
      recipe("BAMBOO_RAFT", 1, "BAMBOO_PLANKS", 5);
      recipe("BAMBOO_CHEST_RAFT", 1, "BAMBOO_RAFT", 1, "CHEST", 1);
      anchor("MANGROVE_ROOTS", 1.0, "mangrove");
      recipe("MUDDY_MANGROVE_ROOTS", 1, "MANGROVE_ROOTS", 1, "MUD", 1);
      family("STICK", "wood-craft");
      family("BOWL", "wood-craft");
      family("LADDER", "wood-craft");
      family("CRAFTING_TABLE", "wood-craft");
      family("CHEST", "wood-craft");
      family("BARREL", "wood-craft");
      family("TRAPPED_CHEST", "wood-craft");

      for (String planks : List.of(
         "OAK_PLANKS",
         "SPRUCE_PLANKS",
         "BIRCH_PLANKS",
         "JUNGLE_PLANKS",
         "ACACIA_PLANKS",
         "DARK_OAK_PLANKS",
         "MANGROVE_PLANKS",
         "CHERRY_PLANKS",
         "PALE_OAK_PLANKS",
         "POPLAR_PLANKS",
         "BAMBOO_PLANKS",
         "CRIMSON_PLANKS",
         "WARPED_PLANKS"
      )) {
         recipe("STICK", 4, planks, 2);
         recipe("CRAFTING_TABLE", 1, planks, 4);
         recipe("CHEST", 1, planks, 8);
         recipe("BOWL", 4, planks, 3);
      }

      recipe("LADDER", 3, "STICK", 7);
      recipe("BARREL", 1, "OAK_PLANKS", 6, "OAK_SLAB", 2);
      recipe("BARREL", 1, "BAMBOO_PLANKS", 6, "BAMBOO_SLAB", 2);
      recipe("TRIPWIRE_HOOK", 2, "IRON_INGOT", 1, "STICK", 1, "OAK_PLANKS", 1);
      recipe("TRAPPED_CHEST", 1, "CHEST", 1, "TRIPWIRE_HOOK", 1);
      recipe("IRON_CHAIN", 1, "IRON_INGOT", 1, "IRON_NUGGET", 2);
      recipe("COPPER_CHAIN", 1, "COPPER_INGOT", 1, "COPPER_NUGGET", 2);
   }

   private static void wood(String family, String log, String bark, String sapling, double logsPerSapling) {
      wood(family, log, bark, sapling, logsPerSapling, 5.0);
   }

   private static void wood(String family, String log, String bark, String sapling, double logsPerSapling, double logPrice) {
      anchor(log, logPrice, family);
      anchor("STRIPPED_" + log, logPrice, family);
      recipe(bark, 3, log, 4);
      recipe("STRIPPED_" + bark, 3, "STRIPPED_" + log, 4);
      String planks = familyPrefix(log) + "PLANKS";
      recipe(planks, 4, log, 1);
      recipe(planks, 4, bark, 1);
      recipe(planks, 4, "STRIPPED_" + log, 1);
      recipe(planks, 4, "STRIPPED_" + bark, 1);
      woodCrafts(family, planks, familyPrefix(log));
      if (sapling != null) {
         anchor(sapling, logsPerSapling * logPrice, family);
      }

      String boat = familyPrefix(log) + "BOAT";
      recipe(boat, 1, planks, 5);
      recipe(familyPrefix(log) + "CHEST_BOAT", 1, boat, 1, "CHEST", 1);
      recipe(familyPrefix(log) + "HANGING_SIGN", 6, "STRIPPED_" + log, 6, "IRON_CHAIN", 2);
      anchor(planks, logPrice * 0.95 / 4.0, family);
   }

   private static void netherWood(String family, String stem, String bark, String fungus, double stems, double logPrice) {
      wood(family, stem, bark, null, 0.0, logPrice);
      anchor(fungus, stems * logPrice, family);
   }

   private static String familyPrefix(String log) {
      return log.endsWith("_LOG") ? log.substring(0, log.length() - 3) : log.substring(0, log.length() - 4);
   }

   private static void woodCrafts(String family, String planks, String prefix) {
      family(prefix + "STAIRS", family);
      family(prefix + "SLAB", family);
      family(prefix + "FENCE", family);
      family(prefix + "FENCE_GATE", family);
      family(prefix + "DOOR", family);
      family(prefix + "TRAPDOOR", family);
      family(prefix + "BUTTON", family);
      family(prefix + "PRESSURE_PLATE", family);
      family(prefix + "SIGN", family);
      family(prefix + "FENCE", family);
      recipe(prefix + "SLAB", 6, planks, 3);
      recipe(prefix + "STAIRS", 4, planks, 6);
      recipe(prefix + "FENCE", 3, planks, 4, "STICK", 2);
      recipe(prefix + "FENCE_GATE", 1, planks, 4, "STICK", 2);
      recipe(prefix + "DOOR", 3, planks, 6);
      recipe(prefix + "TRAPDOOR", 2, planks, 6);
      recipe(prefix + "BUTTON", 1, planks, 1);
      recipe(prefix + "PRESSURE_PLATE", 1, planks, 2);
      recipe(prefix + "SIGN", 3, planks, 6, "STICK", 1);
      if (prefix.equals("BAMBOO_")) {
         recipe("BAMBOO_MOSAIC_SLAB", 6, "BAMBOO_MOSAIC", 3);
         recipe("BAMBOO_MOSAIC_STAIRS", 4, "BAMBOO_MOSAIC", 6);
         family("BAMBOO_MOSAIC", family);
         family("BAMBOO_MOSAIC_SLAB", family);
         family("BAMBOO_MOSAIC_STAIRS", family);
      }
   }

   private static void mobDrops() {
      anchor("ROTTEN_FLESH", 2.0, "mob-common");
      anchor("BONE", 2.0, "mob-common");
      anchor("STRING", 2.0, "mob-common");
      anchor("FEATHER", 2.0, "mob-common");
      anchor("FLINT", 2.0, "mob-common");
      anchor("LEATHER", 3.0, "mob-common");
      anchor("INK_SAC", 2.0, "mob-common");
      anchor("GLOW_INK_SAC", 8.0, "mob-common");
      anchor("SPIDER_EYE", 4.0, "mob-common");
      anchor("GUNPOWDER", 4.0, "mob-common");
      anchor("SLIME_BALL", 6.0, "mob-slime");
      anchor("ENDER_PEARL", 20.0, "mob-end");
      anchor("ENDER_EYE", 100.0, "mob-end");
      anchor("BLAZE_ROD", 200.0, "mob-blaze");
      recipe("BLAZE_POWDER", 2, "BLAZE_ROD", 1);
      recipe("MAGMA_CREAM", 1, "SLIME_BALL", 1, "BLAZE_POWDER", 1);
      anchor("GHAST_TEAR", 40.0, "mob-rare");
      anchor("PHANTOM_MEMBRANE", 15.0, "mob-rare");
      anchor("TURTLE_SCUTE", 16.0, "mob-rare");
      anchor("RABBIT_HIDE", 3.0, "mob-common");
      anchor("RABBIT_FOOT", 24.0, "mob-rare");
      anchor("WIND_CHARGE", 12.0, "mob-rare");
      anchor("BREEZE_ROD", 150.0, "mob-rare");
      anchor("ARMADILLO_SCUTE", 10.0, "mob-common");
      anchor("OCHRE_FROGLIGHT", 24.0, "mob-rare");
      anchor("VERDANT_FROGLIGHT", 24.0, "mob-rare");
      anchor("PEARLESCENT_FROGLIGHT", 24.0, "mob-rare");
      anchor("NAUTILUS_SHELL", 30.0, "mob-rare");
      anchor("HEART_OF_THE_SEA", 200.0, "mob-rare");
      anchor("NETHER_STAR", 1000.0, "mob-rare");
      anchor("TOTEM_OF_UNDYING", 1000000.0, "mob-totem");
      anchor("ELYTRA", 1000000.0, "mob-rare");
      anchor("SADDLE", 20.0, "mob-common");
      anchor("NAME_TAG", 50.0, "mob-rare");

      for (String head : List.of("ZOMBIE_HEAD", "SKELETON_SKULL", "CREEPER_HEAD", "PIGLIN_HEAD", "DRAGON_HEAD", "PLAYER_HEAD")) {
         anchor(head, 10000.0, "mob-head");
      }

      anchor("WITHER_SKELETON_SKULL", 100000.0, "mob-legendary");
      anchor("TRIDENT", 100000.0, "mob-legendary");
      anchor("SHULKER_SHELL", 100000.0, "mob-legendary");
      anchor("AXOLOTL_BUCKET", 10000.0, "mob-axolotl");
      anchor("COD", 2.0, "fish");
      anchor("SALMON", 2.0, "fish");
      anchor("TROPICAL_FISH", 5.0, "fish");
      anchor("PUFFERFISH", 5.0, "fish");
      recipe("BONE_MEAL", 3, "BONE", 1);
      recipe("BONE_BLOCK", 1, "BONE_MEAL", 9);
      recipe("SLIME_BLOCK", 1, "SLIME_BALL", 9);
      recipe("LEAD", 2, "STRING", 4, "SLIME_BALL", 1);
      recipe("ARROW", 4, "FLINT", 1, "STICK", 1, "FEATHER", 1);

      for (String disc : List.of(
         "MUSIC_DISC_13",
         "MUSIC_DISC_CAT",
         "MUSIC_DISC_BLOCKS",
         "MUSIC_DISC_CHIRP",
         "MUSIC_DISC_FAR",
         "MUSIC_DISC_MALL",
         "MUSIC_DISC_MELLOHI",
         "MUSIC_DISC_STAL",
         "MUSIC_DISC_STRAD",
         "MUSIC_DISC_WARD",
         "MUSIC_DISC_11",
         "MUSIC_DISC_WAIT"
      )) {
         anchor(disc, 30.0, "music");
      }

      for (String disc : List.of(
         "MUSIC_DISC_PIGSTEP",
         "MUSIC_DISC_OTHERSIDE",
         "MUSIC_DISC_RELIC",
         "MUSIC_DISC_5",
         "MUSIC_DISC_CREATOR",
         "MUSIC_DISC_CREATOR_MUSIC_BOX",
         "MUSIC_DISC_PRECIPICE",
         "MUSIC_DISC_LAVA_CHICKEN",
         "MUSIC_DISC_TEARS"
      )) {
         anchor(disc, 80.0, "music");
      }
   }

   private static void foodAndPlants() {
      anchor("WHEAT", 1.0, "crop");
      anchor("WHEAT_SEEDS", 0.25, "crop");
      anchor("CARROT", 1.0, "crop");
      anchor("POTATO", 1.0, "crop");
      anchor("BEETROOT", 1.0, "crop");
      anchor("BEETROOT_SEEDS", 0.25, "crop");
      anchor("MELON_SLICE", 1.0, "crop");
      anchor("PUMPKIN", 4.0, "crop");
      anchor("SUGAR_CANE", 1.0, "crop");
      anchor("CACTUS", 1.0, "crop");
      anchor("APPLE", 2.0, "crop");
      anchor("COCOA_BEANS", 2.0, "crop");
      anchor("NETHER_WART", 2.0, "crop");
      anchor("SWEET_BERRIES", 1.0, "crop");
      anchor("GLOW_BERRIES", 2.0, "crop");
      anchor("BEEF", 3.0, "food");
      anchor("PORKCHOP", 3.0, "food");
      anchor("CHICKEN", 3.0, "food");
      anchor("MUTTON", 3.0, "food");
      anchor("RABBIT", 3.0, "food");
      anchor("EGG", 2.0, "food");
      recipe("COOKED_BEEF", 1, "BEEF", 1);
      recipe("COOKED_PORKCHOP", 1, "PORKCHOP", 1);
      recipe("COOKED_CHICKEN", 1, "CHICKEN", 1);
      recipe("COOKED_MUTTON", 1, "MUTTON", 1);
      recipe("COOKED_RABBIT", 1, "RABBIT", 1);
      recipe("COOKED_COD", 1, "COD", 1);
      recipe("COOKED_SALMON", 1, "SALMON", 1);
      recipe("BAKED_POTATO", 1, "POTATO", 1);
      recipe("BREAD", 1, "WHEAT", 3);
      recipe("MELON", 1, "MELON_SLICE", 9);
      recipe("PAPER", 3, "SUGAR_CANE", 3);
      recipe("SUGAR", 1, "SUGAR_CANE", 1);
      recipe("BOOK", 1, "PAPER", 3, "LEATHER", 1);
      recipe("GOLDEN_APPLE", 1, "APPLE", 1, "GOLD_INGOT", 8);
      anchor("ENCHANTED_GOLDEN_APPLE", 500.0, "food");
      recipe("GOLDEN_CARROT", 1, "CARROT", 1, "GOLD_NUGGET", 8);
      recipe("GLISTERING_MELON_SLICE", 1, "MELON_SLICE", 1, "GOLD_NUGGET", 8);
      recipe("COOKIE", 8, "WHEAT", 2, "COCOA_BEANS", 1);
      recipe("PUMPKIN_PIE", 1, "PUMPKIN", 1, "SUGAR", 1, "EGG", 1);
      recipe("HAY_BLOCK", 1, "WHEAT", 9);
      recipe("BUCKET", 1, "IRON_INGOT", 3);
      recipe("WATER_BUCKET", 1, "BUCKET", 1);
      recipe("LAVA_BUCKET", 1, "BUCKET", 1);
      recipe("MILK_BUCKET", 1, "BUCKET", 1);
      recipe("COD_BUCKET", 1, "BUCKET", 1, "COD", 1);
      recipe("SALMON_BUCKET", 1, "BUCKET", 1, "SALMON", 1);
      recipe("TROPICAL_FISH_BUCKET", 1, "BUCKET", 1, "TROPICAL_FISH", 1);
      recipe("PUFFERFISH_BUCKET", 1, "BUCKET", 1, "PUFFERFISH", 1);

      for (String plant : List.of(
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
         "SUNFLOWER",
         "LILAC",
         "ROSE_BUSH",
         "PEONY",
         "TORCHFLOWER",
         "PITCHER_PLANT",
         "PINK_PETALS",
         "WILDFLOWERS",
         "OPEN_EYEBLOSSOM",
         "CLOSED_EYEBLOSSOM",
         "SPORE_BLOSSOM",
         "CACTUS_FLOWER",
         "SHORT_GRASS",
         "TALL_GRASS",
         "FERN",
         "LARGE_FERN",
         "DEAD_BUSH",
         "VINE",
         "LILY_PAD",
         "SEAGRASS",
         "KELP",
         "MOSS_BLOCK",
         "MOSS_CARPET",
         "PALE_MOSS_BLOCK",
         "PALE_MOSS_CARPET",
         "AZALEA",
         "FLOWERING_AZALEA"
      )) {
         anchor(plant, 1.0, "plant");
      }

      for (String leaves : List.of(
         "OAK_LEAVES",
         "SPRUCE_LEAVES",
         "BIRCH_LEAVES",
         "JUNGLE_LEAVES",
         "ACACIA_LEAVES",
         "DARK_OAK_LEAVES",
         "MANGROVE_LEAVES",
         "CHERRY_LEAVES",
         "PALE_OAK_LEAVES",
         "AZALEA_LEAVES",
         "FLOWERING_AZALEA_LEAVES",
         "ORANGE_POPLAR_LEAVES",
         "RED_POPLAR_LEAVES",
         "YELLOW_POPLAR_LEAVES"
      )) {
         String family = leaves.contains("POPLAR") ? "poplar" : leaves.replace("_LEAVES", "").toLowerCase(Locale.ROOT);
         anchor(leaves, 0.5, family);
      }
   }

   private static void gearAndUtility() {
      tools("WOODEN", "OAK_PLANKS");
      tools("STONE", "COBBLESTONE");
      tools("IRON", "IRON_INGOT");
      tools("GOLDEN", "GOLD_INGOT");
      tools("DIAMOND", "DIAMOND");
      tools("COPPER", "COPPER_INGOT");
      armor("LEATHER", "LEATHER");
      armor("IRON", "IRON_INGOT");
      armor("GOLDEN", "GOLD_INGOT");
      armor("DIAMOND", "DIAMOND");
      armor("COPPER", "COPPER_INGOT");
      anchor("CHAINMAIL_HELMET", 24.0, "armor");
      anchor("CHAINMAIL_CHESTPLATE", 40.0, "armor");
      anchor("CHAINMAIL_LEGGINGS", 32.0, "armor");
      anchor("CHAINMAIL_BOOTS", 20.0, "armor");

      for (String trim : List.of(
         "COAST", "DUNE", "WILD", "SENTRY", "VEX", "TIDE", "SNOUT", "RIB", "SPIRE", "WARD", "EYE", "WAYFINDER", "SHAPER", "HOST", "RAISER", "FLOW", "BOLT"
      )) {
         anchor(trim + "_ARMOR_TRIM_SMITHING_TEMPLATE", 80.0, "trim");
      }

      anchor("SILENCE_ARMOR_TRIM_SMITHING_TEMPLATE", 300.0, "trim");
      recipe("TURTLE_HELMET", 1, "TURTLE_SCUTE", 5);

      for (String piece : List.of("HELMET", "CHESTPLATE", "LEGGINGS", "BOOTS", "SWORD", "PICKAXE", "AXE", "SHOVEL", "HOE")) {
         String diamond = "DIAMOND_" + piece;
         String netherite = "NETHERITE_" + piece;
         if (Material.matchMaterial(diamond) != null && Material.matchMaterial(netherite) != null) {
            recipe(netherite, 1, diamond, 1, "NETHERITE_INGOT", 1);
            family(netherite, "netherite");
         }
      }

      family("BOW", "combat");
      family("CROSSBOW", "combat");
      family("SHIELD", "combat");
      family("ARROW", "combat");
      family("TRIDENT", "combat");
      family("TOTEM_OF_UNDYING", "combat");
      recipe("BOW", 1, "STRING", 3, "STICK", 3);
      recipe("CROSSBOW", 1, "STRING", 3, "STICK", 1, "IRON_INGOT", 1, "TRIPWIRE_HOOK", 1);
      recipe("SHIELD", 1, "OAK_PLANKS", 6, "IRON_INGOT", 1);
      recipe("FISHING_ROD", 1, "STICK", 3, "STRING", 2);
      recipe("SHEARS", 1, "IRON_INGOT", 2);
      recipe("FLINT_AND_STEEL", 1, "IRON_INGOT", 1, "FLINT", 1);
      recipe("CLOCK", 1, "GOLD_INGOT", 4, "REDSTONE", 1);
      recipe("COMPASS", 1, "IRON_INGOT", 4, "REDSTONE", 1);
      recipe("RECOVERY_COMPASS", 1, "COMPASS", 1, "ECHO_SHARD", 8);
      anchor("ECHO_SHARD", 40.0, "mob-rare");
      recipe("SPYGLASS", 1, "AMETHYST_SHARD", 1, "COPPER_INGOT", 2);
      recipe("BRUSH", 1, "FEATHER", 1, "COPPER_INGOT", 1, "STICK", 1);
      recipe("LEAD", 2, "STRING", 4, "SLIME_BALL", 1);
      recipe("BOOKSHELF", 1, "OAK_PLANKS", 6, "BOOK", 3);
      recipe("ENCHANTING_TABLE", 1, "OBSIDIAN", 4, "DIAMOND", 2, "BOOK", 1);
      recipe("ANVIL", 1, "IRON_BLOCK", 3, "IRON_INGOT", 4);
      recipe("BREWING_STAND", 1, "BLAZE_ROD", 1, "COBBLESTONE", 3);
      recipe("ENDER_CHEST", 1, "OBSIDIAN", 8, "ENDER_EYE", 1);
      recipe("BEACON", 1, "NETHER_STAR", 1, "OBSIDIAN", 3, "GLASS", 5);
      recipe("RESPAWN_ANCHOR", 1, "CRYING_OBSIDIAN", 6, "GLOWSTONE", 3);
      recipe("CONDUIT", 1, "HEART_OF_THE_SEA", 1, "NAUTILUS_SHELL", 8);
      recipe("SHULKER_BOX", 1, "SHULKER_SHELL", 2, "CHEST", 1);
      recipe("EXPERIENCE_BOTTLE", 1, "GLASS_BOTTLE", 1);
      anchor("GLASS_BOTTLE", 1.0, "magic");
      recipe("GLASS_BOTTLE", 3, "GLASS", 3);
      recipe("COPPER_DOOR", 3, "COPPER_INGOT", 6);
      recipe("COPPER_TRAPDOOR", 1, "COPPER_INGOT", 4);
      recipe("IRON_DOOR", 3, "IRON_INGOT", 6);
      recipe("IRON_TRAPDOOR", 1, "IRON_INGOT", 4);
      recipe("IRON_BARS", 16, "IRON_INGOT", 6);
      recipe("COPPER_BARS", 16, "COPPER_INGOT", 6);
      recipe("COPPER_CHEST", 1, "COPPER_INGOT", 8);
      recipe("HOPPER", 1, "IRON_INGOT", 5, "CHEST", 1);
      recipe("PISTON", 1, "COBBLESTONE", 4, "IRON_INGOT", 1, "REDSTONE", 1, "OAK_PLANKS", 3);
      recipe("STICKY_PISTON", 1, "PISTON", 1, "SLIME_BALL", 1);
      recipe("REPEATER", 1, "REDSTONE_TORCH", 2, "REDSTONE", 1, "STONE", 3);
      recipe("COMPARATOR", 1, "REDSTONE_TORCH", 3, "QUARTZ", 1, "STONE", 3);
      recipe("REDSTONE_TORCH", 1, "REDSTONE", 1, "STICK", 1);
      recipe("LEVER", 1, "COBBLESTONE", 1, "STICK", 1);
      recipe("OBSERVER", 1, "COBBLESTONE", 6, "REDSTONE", 1, "QUARTZ", 2);
      recipe("DISPENSER", 1, "COBBLESTONE", 7, "BOW", 1, "REDSTONE", 1);
      recipe("DROPPER", 1, "COBBLESTONE", 7, "REDSTONE", 1);
      recipe("NOTE_BLOCK", 1, "OAK_PLANKS", 8, "REDSTONE", 1);
      recipe("JUKEBOX", 1, "OAK_PLANKS", 8, "DIAMOND", 1);
      recipe("REDSTONE_LAMP", 1, "REDSTONE", 4, "GLOWSTONE", 1);
      recipe("DAYLIGHT_DETECTOR", 1, "GLASS", 3, "QUARTZ", 3, "OAK_SLAB", 3);
      recipe("TARGET", 1, "REDSTONE", 4, "HAY_BLOCK", 1);
      recipe("TNT", 1, "GUNPOWDER", 5, "SAND", 4);
      recipe("RAIL", 16, "IRON_INGOT", 6, "STICK", 1);
      recipe("POWERED_RAIL", 6, "GOLD_INGOT", 6, "STICK", 1, "REDSTONE", 1);
      recipe("DETECTOR_RAIL", 6, "IRON_INGOT", 6, "STONE_PRESSURE_PLATE", 1, "REDSTONE", 1);
      recipe("ACTIVATOR_RAIL", 6, "IRON_INGOT", 6, "STICK", 2, "REDSTONE_TORCH", 1);
      recipe("MINECART", 1, "IRON_INGOT", 5);
      recipe("CHEST_MINECART", 1, "MINECART", 1, "CHEST", 1);
      recipe("HOPPER_MINECART", 1, "MINECART", 1, "HOPPER", 1);
      recipe("FURNACE_MINECART", 1, "MINECART", 1, "FURNACE", 1);
      recipe("TNT_MINECART", 1, "MINECART", 1, "TNT", 1);
      recipe("FURNACE", 1, "COBBLESTONE", 8);
      recipe("BLAST_FURNACE", 1, "FURNACE", 1, "IRON_INGOT", 5, "SMOOTH_STONE", 3);
      recipe("SMOKER", 1, "FURNACE", 1, "OAK_LOG", 4);
      recipe("CAMPFIRE", 1, "STICK", 3, "OAK_LOG", 3, "COAL", 1);
      recipe("SOUL_CAMPFIRE", 1, "CAMPFIRE", 1, "SOUL_SAND", 1);
      recipe("TORCH", 4, "COAL", 1, "STICK", 1);
      recipe("LANTERN", 1, "IRON_NUGGET", 8, "TORCH", 1);
      recipe("SOUL_LANTERN", 1, "IRON_NUGGET", 8, "SOUL_TORCH", 1);
      recipe("SOUL_TORCH", 4, "COAL", 1, "STICK", 1, "SOUL_SAND", 1);
      recipe("ITEM_FRAME", 1, "LEATHER", 1, "STICK", 8);
      recipe("GLOW_ITEM_FRAME", 1, "ITEM_FRAME", 1, "GLOW_INK_SAC", 1);
      recipe("PAINTING", 1, "STICK", 8, "WHITE_WOOL", 1);
      recipe("ARMOR_STAND", 1, "STICK", 6, "SMOOTH_STONE_SLAB", 1);
      recipe("FLOWER_POT", 1, "BRICK", 3);
      recipe("BELL", 1, "GOLD_INGOT", 4, "STONE", 4, "STICK", 1);
      recipe("LODESTONE", 1, "CHISELED_STONE_BRICKS", 1, "IRON_INGOT", 8);
   }

   private static void tools(String prefix, String unit) {
      recipe(prefix + "_SWORD", 1, unit, 2, "STICK", 1);
      recipe(prefix + "_PICKAXE", 1, unit, 3, "STICK", 2);
      recipe(prefix + "_AXE", 1, unit, 3, "STICK", 2);
      recipe(prefix + "_SHOVEL", 1, unit, 1, "STICK", 2);
      recipe(prefix + "_HOE", 1, unit, 2, "STICK", 2);
      family(prefix + "_SWORD", "combat");
      family(prefix + "_PICKAXE", "tools");
      family(prefix + "_AXE", "tools");
      family(prefix + "_SHOVEL", "tools");
      family(prefix + "_HOE", "tools");
   }

   private static void armor(String prefix, String unit) {
      recipe(prefix + "_HELMET", 1, unit, 5);
      recipe(prefix + "_CHESTPLATE", 1, unit, 8);
      recipe(prefix + "_LEGGINGS", 1, unit, 7);
      recipe(prefix + "_BOOTS", 1, unit, 4);

      for (String piece : List.of("HELMET", "CHESTPLATE", "LEGGINGS", "BOOTS")) {
         family(prefix + "_" + piece, "armor");
      }
   }

   private static void colors() {
      anchor("WHITE_WOOL", 4.0, "wool");
      String[] colors = new String[]{
         "WHITE", "ORANGE", "MAGENTA", "LIGHT_BLUE", "YELLOW", "LIME", "PINK", "GRAY", "LIGHT_GRAY", "CYAN", "PURPLE", "BLUE", "BROWN", "GREEN", "RED", "BLACK"
      };

      for (String color : colors) {
         if (!color.equals("WHITE")) {
            recipe(color + "_WOOL", 1, "WHITE_WOOL", 1);
         }

         recipe(color + "_CARPET", 3, color + "_WOOL", 2);
         recipe(color + "_BED", 1, color + "_WOOL", 3, "OAK_PLANKS", 3);
         recipe(color + "_BANNER", 1, color + "_WOOL", 6, "STICK", 1);
         recipe(color + "_STAINED_GLASS", 8, "GLASS", 8);
         recipe(color + "_STAINED_GLASS_PANE", 16, color + "_STAINED_GLASS", 6);
         recipe(color + "_TERRACOTTA", 8, "TERRACOTTA", 8);
         recipe(color + "_CONCRETE_POWDER", 8, "SAND", 4, "GRAVEL", 4);
         recipe(color + "_CONCRETE", 1, color + "_CONCRETE_POWDER", 1);
         recipe(color + "_CANDLE", 1, "STRING", 1, "HONEYCOMB", 1);
         family(color + "_WOOL", "wool");
         family(color + "_CARPET", "wool");
         family(color + "_BED", "wool");
         family(color + "_BANNER", "wool");
         family(color + "_STAINED_GLASS", "glass");
         family(color + "_STAINED_GLASS_PANE", "glass");
         family(color + "_TERRACOTTA", "clay");
         family(color + "_CONCRETE", "concrete");
         family(color + "_CONCRETE_POWDER", "concrete");
      }

      anchor("HONEYCOMB", 3.0, "mob-common");
      recipe("WHITE_DYE", 1, "BONE_MEAL", 1);

      for (String color : colors) {
         if (Material.matchMaterial(color + "_DYE") != null) {
            anchor(color + "_DYE", 2.0, "dye");
         }

         if (Material.matchMaterial(color + "_SHULKER_BOX") != null) {
            recipe(color + "_SHULKER_BOX", 1, "SHULKER_BOX", 1);
            family(color + "_SHULKER_BOX", "mob-legendary");
         }

         if (Material.matchMaterial(color + "_BUNDLE") != null) {
            recipe(color + "_BUNDLE", 1, "BUNDLE", 1);
            family(color + "_BUNDLE", "storage");
         }
      }

      recipe("BUNDLE", 1, "LEATHER", 1, "STRING", 1);
      family("BUNDLE", "storage");
      family("SHULKER_BOX", "mob-legendary");
      family("GLASS", "glass");
      family("GLASS_PANE", "glass");
   }

   private static void genericDecor() {
      for (Material material : Material.values()) {
         if (material.isBlock() && material.isItem()) {
            String name = material.name();
            if (!name.startsWith("LEGACY_") && !name.startsWith("INFESTED_")) {
               String stem = name;
               if (name.endsWith("BRICKS") || name.endsWith("TILES")) {
                  stem = name.substring(0, name.length() - 1);
               }

               decor(stem + "_SLAB", 6, name, 3);
               decor(stem + "_STAIRS", 4, name, 6);
               decor(stem + "_WALL", 6, name, 6);
            }
         }
      }
   }

   private static void decor(String output, int outCount, String input, int inCount) {
      if (Material.matchMaterial(output) != null && Material.matchMaterial(input) != null) {
         if (!output.equals(input)) {
            recipe(output, outCount, input, inCount);
         }
      }
   }

   private static void copperStages() {
      for (Material material : Material.values()) {
         String name = material.name();
         if (!name.startsWith("LEGACY_")) {
            String base = name.replace("WAXED_", "").replace("OXIDIZED_", "").replace("WEATHERED_", "").replace("EXPOSED_", "");
            if (!base.equals(name) && Material.matchMaterial(base) != null) {
               recipe(name, 1, base, 1);
            }
         }
      }
   }

   private static void requestedDecorPrices() {
      anchor("TORCH", 1.0, "decor");
      anchor("LANTERN", 5.0, "decor");
      anchor("SOUL_LANTERN", 8.0, "decor");
      anchor("SEA_LANTERN", 100.0, "decor");
      anchor("GLOWSTONE_DUST", 2.0, "decor");
      anchor("BELL", 100.0, "decor");
      anchor("CHAIN", 100.0, "decor");
      anchor("CAMPFIRE", 1000.0, "decor");
      anchor("SOUL_CAMPFIRE", 2000.0, "decor");
      anchor("CONDUIT", 10000.0, "decor");
      anchor("GLOWSTONE", 15.0, "decor");
      anchor("ARMOR_STAND", 500.0, "decor");
      anchor("ITEM_FRAME", 20.0, "decor");
      anchor("CANDLE", 1.0, "decor");
      anchor("FLOWER_POT", 5.0, "decor");
      anchor("PAINTING", 100.0, "decor");
   }

   private static void same(String output, String input) {
      family(output, FAMILY.getOrDefault(input, output.toLowerCase(Locale.ROOT)));
      recipe(output, 1, input, 1);
   }

   private static void storage(String unit, String block, int count) {
      family(block, FAMILY.get(unit));
      recipe(block, 1, unit, count);
      recipe(unit, count, block, 1);
   }

   private static void nuggets(String ingot, String nugget) {
      family(nugget, FAMILY.get(ingot));
      recipe(nugget, 9, ingot, 1);
      recipe(ingot, 1, nugget, 9);
   }

   private static void solve() {
      boolean changed = true;

      for (int pass = 0; changed && pass < 40; pass++) {
         changed = false;

         for (PriceCatalog.Recipe recipe : RECIPES) {
            double cost = 0.0;
            boolean ready = true;
            String inherit = null;

            for (PriceCatalog.In in : recipe.inputs) {
               Double part = PRICES.get(in.name);
               if (part == null) {
                  ready = false;
                  break;
               }

               cost += part * in.count;
               if (inherit == null) {
                  inherit = FAMILY.get(in.name);
               }
            }

            if (ready && recipe.count > 0) {
               double unit = cost / recipe.count;
               Double old = PRICES.get(recipe.output);
               if (old == null || unit < old - 1.0E-7) {
                  PRICES.put(recipe.output, unit);
                  changed = true;
               }

               if (inherit != null && !FAMILY.containsKey(recipe.output)) {
                  join(recipe.output, inherit);
               }
            }
         }
      }
   }

   private static void anchor(String name, double price, String family) {
      if (Material.matchMaterial(name) != null) {
         PRICES.put(name, price);
         join(name, family);
      }
   }

   private static void family(String name, String family) {
      if (family != null && Material.matchMaterial(name) != null && !FAMILY.containsKey(name)) {
         join(name, family);
      }
   }

   private static void join(String name, String family) {
      if (family != null && !FAMILY.containsKey(name)) {
         FAMILY.put(name, family);
         MEMBERS.computeIfAbsent(family, key -> new ArrayList<>()).add(name);
      }
   }

   private static void recipe(String output, int count, Object... parts) {
      if (Material.matchMaterial(output) != null && parts.length % 2 == 0) {
         PriceCatalog.In[] inputs = new PriceCatalog.In[parts.length / 2];

         for (int i = 0; i < parts.length; i += 2) {
            String name = String.valueOf(parts[i]);
            int amount = (Integer)parts[i + 1];
            if (Material.matchMaterial(name) == null || amount <= 0) {
               return;
            }

            inputs[i / 2] = new PriceCatalog.In(name, amount);
         }

         RECIPES.add(new PriceCatalog.Recipe(output, count, inputs));
      }
   }

   private PriceCatalog() {
   }

   static {
      build();
   }

   private record In(String name, int count) {
   }

   private record Recipe(String output, int count, PriceCatalog.In[] inputs) {
   }
}
