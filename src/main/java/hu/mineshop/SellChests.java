package hu.mineshop;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.milkbowl.vault.economy.EconomyResponse;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.OfflinePlayer;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.Chest;
import org.bukkit.block.ShulkerBox;
import org.bukkit.block.TileState;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.inventory.InventoryMoveItemEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BlockStateMeta;
import org.bukkit.inventory.meta.BundleMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.persistence.PersistentDataType;

final class SellChests implements Listener {
   static final String PREFIX = "sellchest:";
   private static final BlockFace[] SIDES = new BlockFace[]{BlockFace.NORTH, BlockFace.SOUTH, BlockFace.EAST, BlockFace.WEST};
   private final MineShopPlugin plugin;
   private final NamespacedKey tierKey;
   private final NamespacedKey ownerKey;
   private final Map<String, SellChests.Tier> tiers = new HashMap<>();
   private final Map<String, SellChests.Placed> placed = new HashMap<>();
   private final Set<UUID> stripOnJoin = new HashSet<>();
   private final Set<String> pendingChests = new HashSet<>();
   private final File file;
   private final File purgeFile;
   private int tick;

   SellChests(MineShopPlugin plugin) {
      this.plugin = plugin;
      this.tierKey = new NamespacedKey(plugin, "sell_chest");
      this.ownerKey = new NamespacedKey(plugin, "sell_chest_owner");
      this.file = new File(plugin.getDataFolder(), "data/sell-chests.yml");
      this.purgeFile = new File(plugin.getDataFolder(), "data/sell-chest-purge.yml");
      this.loadTiers();
   }

   static boolean isKey(String key) {
      return key != null && key.startsWith("sellchest:");
   }

   static String key(String tier) {
      return "sellchest:" + tier;
   }

   List<String> keys() {
      return List.of(key("1"), key("2"), key("3"));
   }

   double basePrice(String key) {
      SellChests.Tier tier = this.tiers.get(this.tierId(key));
      return tier == null ? 0.0 : tier.base;
   }

   double payout(String key) {
      SellChests.Tier tier = this.tiers.get(this.tierId(key));
      return tier == null ? 0.0 : tier.payout;
   }

   String displayName(String key) {
      SellChests.Tier tier = this.tiers.get(this.tierId(key));
      return tier == null ? "Eladó láda" : tier.name;
   }

   String nameFor(Player player, String key) {
      SellChests.Tier tier = this.tiers.get(this.tierId(key));
      if (tier == null) {
         return this.plugin.tr(player, "chest.name");
      } else {
         String var5 = tier.id;

         String fallback = switch (var5) {
            case "1" -> "Egyszeres eladó láda";
            case "2" -> "Kétszeres eladó láda";
            case "3" -> "Háromszoros eladó láda";
            default -> null;
         };
         return fallback != null && fallback.equals(tier.name) ? this.plugin.tr(player, "chest." + tier.id) : tier.name;
      }
   }

   String speedFor(Player player, String key) {
      SellChests.Tier tier = this.tiers.get(this.tierId(key));
      return tier == null ? "" : this.plugin.tr(player, "chest.speed." + tier.id);
   }

   String speedText(String key) {
      SellChests.Tier tier = this.tiers.get(this.tierId(key));
      return tier == null ? "" : tier.speed;
   }

   String tierId(ItemStack item) {
      return item != null && item.hasItemMeta() ? (String)item.getItemMeta().getPersistentDataContainer().get(this.tierKey, PersistentDataType.STRING) : null;
   }

   ItemStack create(String key, int amount) {
      return this.create(key, amount, null);
   }

   ItemStack create(String key, int amount, Player player) {
      SellChests.Tier tier = this.tiers.get(this.tierId(key));
      if (tier == null) {
         return new ItemStack(Material.TRAPPED_CHEST, Math.max(1, amount));
      } else {
         ItemStack item = new ItemStack(Material.TRAPPED_CHEST, Math.max(1, amount));
         ItemMeta meta = item.getItemMeta();
         String name = player == null ? tier.name : this.nameFor(player, key);
         String rate = player == null ? "Eladási arány:" : this.plugin.tr(player, "chest.rate");
         String cut = player == null ? "levonás" : this.plugin.tr(player, "chest.cut");
         meta.customName(
            ((TextComponent)((TextComponent)Component.text(name).color(tier.color)).decoration(TextDecoration.ITALIC, false)).decorate(TextDecoration.BOLD)
         );
         meta.setLore(List.of(this.color("&7" + rate + " &f" + this.percent(tier.payout) + "&7, " + cut + " &f" + this.percent(1.0 - tier.payout))));
         meta.setEnchantmentGlintOverride(tier.glint);
         meta.getPersistentDataContainer().set(this.tierKey, PersistentDataType.STRING, tier.id);
         item.setItemMeta(meta);
         return item;
      }
   }

   ItemStack icon(String key, Player player) {
      ItemStack chest = this.create(key, 1, player);
      ItemStack head = HeadTextures.skull(this.textureSource(key));
      if (head == null) {
         return chest;
      } else {
         ItemMeta from = chest.getItemMeta();
         SkullMeta meta = (SkullMeta)head.getItemMeta();
         if (from != null && meta != null) {
            meta.customName(from.customName());
            if (from.hasLore()) {
               meta.setLore(from.getLore());
            }

            meta.setEnchantmentGlintOverride(from.getEnchantmentGlintOverride());
            String tier = (String)from.getPersistentDataContainer().get(this.tierKey, PersistentDataType.STRING);
            if (tier != null) {
               meta.getPersistentDataContainer().set(this.tierKey, PersistentDataType.STRING, tier);
            }

            head.setItemMeta(meta);
            return head;
         } else {
            return chest;
         }
      }
   }

   private String textureSource(String key) {
      String id = this.tierId(key);
      if (id == null) {
         return null;
      } else {
         String path = "sell-chest.tiers." + id + ".";
         String icon = this.plugin.getConfig().getString(path + "icon", "");
         return HeadTextures.textureValue(icon) != null ? icon : this.plugin.getConfig().getString(path + "command", "");
      }
   }

   void load() {
      this.placed.clear();
      YamlConfiguration yaml = YamlConfiguration.loadConfiguration(this.file);
      ConfigurationSection section = yaml.getConfigurationSection("chests");
      if (section != null) {
         for (String id : section.getKeys(false)) {
            String path = "chests." + id;
            String world = yaml.getString(path + ".world");
            UUID owner = this.parseUuid(yaml.getString(path + ".owner"));
            if (world != null && owner != null) {
               SellChests.Placed chest = new SellChests.Placed(world, yaml.getInt(path + ".x"), yaml.getInt(path + ".y"), yaml.getInt(path + ".z"), owner);
               this.placed.put(chest.id(), chest);
            }
         }

         this.loadPurge();
         this.retryPurge();
      }
   }

   void save() {
      YamlConfiguration yaml = new YamlConfiguration();

      for (SellChests.Placed chest : this.placed.values()) {
         String path = "chests." + chest.id().replace(":", "_");
         yaml.set(path + ".world", chest.world);
         yaml.set(path + ".x", chest.x);
         yaml.set(path + ".y", chest.y);
         yaml.set(path + ".z", chest.z);
         yaml.set(path + ".owner", chest.owner.toString());
      }

      try {
         File parent = this.file.getParentFile();
         if (parent != null && !parent.exists()) {
            parent.mkdirs();
         }

         yaml.save(this.file);
      } catch (Exception var5) {
         this.plugin.getLogger().warning("Az eladó ládák mentése nem sikerült: " + var5.getMessage());
      }
   }

   void start() {
      Bukkit.getScheduler().runTaskTimer(this.plugin, this::tick, 1L, 1L);
   }

   private void tick() {
      this.tick++;
      boolean removed = false;
      boolean purgeChanged = false;

      for (SellChests.Placed chest : new ArrayList<>(this.placed.values())) {
         if (chest.purgePending) {
            World world = Bukkit.getWorld(chest.world);
            if (world != null && world.isChunkLoaded(chest.x >> 4, chest.z >> 4) && this.deletePlaced(chest, false)) {
               this.placed.remove(chest.id());
               if (this.pendingChests.remove(chest.id())) {
                  purgeChanged = true;
               }

               removed = true;
            }
         } else if (this.tick >= chest.nextTick) {
            World world = Bukkit.getWorld(chest.world);
            if (world != null && world.isChunkLoaded(chest.x >> 4, chest.z >> 4)) {
               Block block = world.getBlockAt(chest.x, chest.y, chest.z);
               String tierName = this.tierOf(block);
               SellChests.Tier tier = tierName == null ? null : this.tiers.get(tierName);
               if (tier == null) {
                  this.placed.remove(chest.id());
                  removed = true;
               } else {
                  chest.nextTick = this.tick + tier.interval;
                  this.sellOne(chest, tier, block);
               }
            }
         }
      }

      if (removed) {
         this.save();
      }

      if (purgeChanged) {
         this.savePurge();
      }

      if (this.tick % 100 == 0) {
         this.flush();
      }
   }

   int[] purgeForReset() {
      int blocks = 0;
      int items = 0;

      for (SellChests.Placed chest : new ArrayList<>(this.placed.values())) {
         chest.pendingCount = 0;
         chest.pendingMoney = 0.0;
         if (this.deletePlaced(chest, true)) {
            this.placed.remove(chest.id());
            this.pendingChests.remove(chest.id());
            blocks++;
         } else {
            chest.purgePending = true;
            this.pendingChests.add(chest.id());
            this.plugin.getLogger().warning("Az eladó láda most nem törölhető, újrapróbáljuk: " + chest.id());
         }
      }

      Set<UUID> online = new HashSet<>();

      for (Player player : Bukkit.getOnlinePlayers()) {
         online.add(player.getUniqueId());
         this.stripOnJoin.remove(player.getUniqueId());

         try {
            items += this.stripPlayer(player);
         } catch (RuntimeException var8) {
            this.plugin.getLogger().warning("Eladó láda kivétele sikertelen (" + player.getUniqueId() + "): " + var8.getMessage());
         }
      }

      for (OfflinePlayer offline : Bukkit.getOfflinePlayers()) {
         if (offline != null && !online.contains(offline.getUniqueId())) {
            this.stripOnJoin.add(offline.getUniqueId());
         }
      }

      this.save();
      this.savePurge();
      return new int[]{blocks, items, this.pendingChests.size()};
   }

   void retryPurge() {
      if (!this.pendingChests.isEmpty()) {
         boolean placedChanged = false;
         boolean purgeChanged = false;

         for (String id : new ArrayList<>(this.pendingChests)) {
            SellChests.Placed chest = this.placed.get(id);
            if (chest == null) {
               this.pendingChests.remove(id);
               purgeChanged = true;
            } else {
               chest.purgePending = true;
               chest.pendingCount = 0;
               chest.pendingMoney = 0.0;
               if (this.deletePlaced(chest, true)) {
                  this.placed.remove(id);
                  this.pendingChests.remove(id);
                  placedChanged = true;
                  purgeChanged = true;
                  this.plugin.getLogger().info("Eladó láda utólag törölve: " + id);
               }
            }
         }

         if (placedChanged) {
            this.save();
         }

         if (purgeChanged) {
            this.savePurge();
         }
      }
   }

   void stripIfPending(Player player) {
      if (player != null && this.stripOnJoin.remove(player.getUniqueId())) {
         try {
            this.stripPlayer(player);
         } catch (RuntimeException var3) {
            this.stripOnJoin.add(player.getUniqueId());
            this.plugin.getLogger().warning("Eladó láda kivétele sikertelen (" + player.getUniqueId() + "): " + var3.getMessage());
         }

         this.savePurge();
      }
   }

   private boolean deletePlaced(SellChests.Placed chest, boolean forceLoad) {
      World world = Bukkit.getWorld(chest.world);
      if (world == null) {
         return false;
      } else {
         int chunkX = chest.x >> 4;
         int chunkZ = chest.z >> 4;
         boolean wasLoaded = world.isChunkLoaded(chunkX, chunkZ);
         if (!wasLoaded && !forceLoad) {
            return false;
         } else {
            boolean loadedNow = wasLoaded;

            try {
               if (!wasLoaded) {
                  world.loadChunk(chunkX, chunkZ);
                  loadedNow = world.isChunkLoaded(chunkX, chunkZ);
                  if (!loadedNow) {
                     return false;
                  }
               }

               Block block = world.getBlockAt(chest.x, chest.y, chest.z);
               if (this.tierOf(block) != null) {
                  this.erase(block);
               }

               chest.pendingCount = 0;
               chest.pendingMoney = 0.0;
               return true;
            } catch (RuntimeException var13) {
               this.plugin.getLogger().warning("Eladó láda törlése sikertelen (" + chest.id() + "): " + var13.getMessage());
               return false;
            } finally {
               if (!wasLoaded && loadedNow) {
                  world.unloadChunk(chunkX, chunkZ, true);
               }
            }
         }
      }
   }

   private void erase(Block block) {
      if (block.getState() instanceof Chest state) {
         for (HumanEntity viewer : new ArrayList(state.getInventory().getViewers())) {
            viewer.closeInventory();
         }
      }

      ItemStack[] inside = this.contents(block);
      if (block.getState() instanceof Chest state) {
         state.getInventory().clear();
      }

      block.setType(Material.AIR);
      this.drop(block, this.withoutSellChests(inside));
   }

   private ItemStack[] withoutSellChests(ItemStack[] items) {
      List<ItemStack> kept = new ArrayList<>();

      for (ItemStack item : items) {
         if (item != null && !item.getType().isAir() && !this.isSellChest(item)) {
            this.stripInside(item);
            kept.add(item);
         }
      }

      return kept.toArray(ItemStack[]::new);
   }

   private int stripPlayer(Player player) {
      player.closeInventory();
      int removed = this.stripInventory(player.getInventory());
      removed += this.stripInventory(player.getEnderChest());
      ItemStack cursor = player.getItemOnCursor();
      if (cursor == null || cursor.getType().isAir()) {
         return removed;
      } else if (this.isSellChest(cursor)) {
         removed += cursor.getAmount();
         player.setItemOnCursor(null);
         return removed;
      } else {
         int inside = this.stripInside(cursor);
         if (inside > 0) {
            player.setItemOnCursor(cursor);
         }

         return removed + inside;
      }
   }

   private int stripInventory(Inventory inventory) {
      if (inventory == null) {
         return 0;
      } else {
         int removed = 0;

         for (int slot = 0; slot < inventory.getSize(); slot++) {
            ItemStack item = inventory.getItem(slot);
            if (item != null && !item.getType().isAir()) {
               if (this.isSellChest(item)) {
                  removed += item.getAmount();
                  inventory.setItem(slot, null);
               } else {
                  int inside = this.stripInside(item);
                  if (inside > 0) {
                     inventory.setItem(slot, item);
                  }

                  removed += inside;
               }
            }
         }

         return removed;
      }
   }

   private int stripInside(ItemStack item) {
      if (item != null && item.hasItemMeta()) {
         ItemMeta meta = item.getItemMeta();
         if (meta instanceof BlockStateMeta blockMeta && blockMeta.getBlockState() instanceof ShulkerBox shulker) {
            int removed = this.stripInventory(shulker.getInventory());
            if (removed > 0) {
               blockMeta.setBlockState(shulker);
               item.setItemMeta(blockMeta);
            }

            return removed;
         } else if (meta instanceof BundleMeta bundle) {
            List<ItemStack> kept = new ArrayList<>();
            int removed = 0;

            for (ItemStack inner : new ArrayList(bundle.getItems())) {
               if (inner != null && !inner.getType().isAir()) {
                  if (this.isSellChest(inner)) {
                     removed += inner.getAmount();
                  } else {
                     removed += this.stripInside(inner);
                     kept.add(inner);
                  }
               }
            }

            if (removed > 0) {
               bundle.setItems(kept);
               item.setItemMeta(bundle);
            }

            return removed;
         } else {
            return 0;
         }
      } else {
         return 0;
      }
   }

   private boolean isSellChest(ItemStack item) {
      String tier = this.tierId(item);
      return tier != null && this.tiers.containsKey(tier);
   }

   private void loadPurge() {
      this.stripOnJoin.clear();
      this.pendingChests.clear();
      if (this.purgeFile.exists()) {
         YamlConfiguration yaml = YamlConfiguration.loadConfiguration(this.purgeFile);

         for (String raw : yaml.getStringList("players")) {
            UUID id = this.parseUuid(raw);
            if (id != null) {
               this.stripOnJoin.add(id);
            }
         }

         for (String id : yaml.getStringList("chests")) {
            if (id != null && !id.isBlank()) {
               this.pendingChests.add(id);
            }
         }
      }
   }

   private void savePurge() {
      YamlConfiguration yaml = new YamlConfiguration();
      List<String> players = new ArrayList<>();

      for (UUID id : this.stripOnJoin) {
         players.add(id.toString());
      }

      yaml.set("players", players);
      yaml.set("chests", new ArrayList<>(this.pendingChests));

      try {
         File parent = this.purgeFile.getParentFile();
         if (parent != null && !parent.exists()) {
            parent.mkdirs();
         }

         yaml.save(this.purgeFile);
      } catch (Exception var5) {
         this.plugin.getLogger().warning("Az eladó láda reset mentése nem sikerült: " + var5.getMessage());
      }
   }

   private void sellOne(SellChests.Placed chest, SellChests.Tier tier, Block block) {
      if (block.getWorld().isChunkLoaded(block.getX() >> 4, block.getZ() >> 4)) {
         if (block.getState() instanceof Chest state) {
            Inventory var15 = state.getInventory();
            int slot = -1;
            ItemStack stack = null;

            for (int one = 0; one < var15.getSize(); one++) {
               ItemStack item = var15.getItem(one);
               if (this.plugin.canSellStack(item)) {
                  slot = one;
                  stack = item;
                  break;
               }
            }

            if (stack != null) {
               ItemStack onex = stack.clone();
               onex.setAmount(1);
               String priceKey = this.plugin.priceKey(onex);
               double unit = this.plugin.currentPrice(priceKey) * tier.payout;
               if (Double.isFinite(unit) && !(unit <= 0.0)) {
                  if (stack.getAmount() <= 1) {
                     var15.setItem(slot, null);
                  } else {
                     stack.setAmount(stack.getAmount() - 1);
                  }

                  OfflinePlayer owner = Bukkit.getOfflinePlayer(chest.owner);
                  EconomyResponse transaction = this.plugin.economy().depositPlayer(owner, unit);
                  if (transaction != null && transaction.transactionSuccess()) {
                     this.plugin.addSales(priceKey, 1);
                     this.plugin.saveSalesAsync();
                     chest.pendingMoney += unit;
                     chest.pendingCount++;
                  } else {
                     ItemStack now = var15.getItem(slot);
                     if (now != null && !now.getType().isAir()) {
                        if (this.plugin.priceKey(now).equals(priceKey) && now.getAmount() < now.getMaxStackSize()) {
                           now.setAmount(now.getAmount() + 1);
                        } else {
                           block.getWorld().dropItemNaturally(block.getLocation().add(0.5, 0.5, 0.5), onex);
                        }
                     } else {
                        var15.setItem(slot, onex);
                     }
                  }
               }
            }
         }
      }
   }

   private void flush() {
      Map<UUID, double[]> totals = new HashMap<>();

      for (SellChests.Placed chest : this.placed.values()) {
         if (chest.pendingCount > 0) {
            double[] total = totals.computeIfAbsent(chest.owner, id -> new double[2]);
            total[0] += chest.pendingCount;
            total[1] += chest.pendingMoney;
            chest.pendingCount = 0;
            chest.pendingMoney = 0.0;
         }
      }

      for (Entry<UUID, double[]> entry : totals.entrySet()) {
         Player player = Bukkit.getPlayer(entry.getKey());
         if (player != null) {
            int count = (int)entry.getValue()[0];
            player.sendMessage(
               ((TextComponent)((TextComponent)((TextComponent)((TextComponent)((TextComponent)Component.text(this.plugin.tr(player, "msg.chest.sold.1"))
                                 .color(NamedTextColor.GREEN))
                              .decoration(TextDecoration.ITALIC, false))
                           .append(((TextComponent)Component.text(String.valueOf(count)).color(NamedTextColor.WHITE)).decoration(TextDecoration.ITALIC, false)))
                        .append(
                           ((TextComponent)Component.text(this.plugin.tr(player, "msg.chest.sold.2")).color(NamedTextColor.GREEN))
                              .decoration(TextDecoration.ITALIC, false)
                        ))
                     .append(
                        ((TextComponent)Component.text(this.plugin.money(entry.getValue()[1])).color(NamedTextColor.GREEN))
                           .decoration(TextDecoration.ITALIC, false)
                     ))
                  .append(
                     ((TextComponent)Component.text(this.plugin.tr(player, "msg.chest.sold.3")).color(NamedTextColor.GREEN))
                        .decoration(TextDecoration.ITALIC, false)
                  )
            );
         }
      }
   }

   @EventHandler(
      ignoreCancelled = true,
      priority = EventPriority.HIGH
   )
   public void onPlace(BlockPlaceEvent event) {
      ItemStack item = event.getItemInHand();
      String tier = this.tierId(item);
      Block block = event.getBlockPlaced();
      boolean sell = tier != null && this.tiers.containsKey(tier) && item.getType() == Material.TRAPPED_CHEST;
      if (sell && this.besideTrapped(block)) {
         event.setCancelled(true);
         event.getPlayer().sendMessage(this.color("&c" + this.plugin.tr(event.getPlayer(), "msg.chest.beside")));
      } else if (!sell && block.getType() == Material.TRAPPED_CHEST && this.besideSell(block)) {
         event.setCancelled(true);
         event.getPlayer().sendMessage(this.color("&c" + this.plugin.tr(event.getPlayer(), "msg.chest.trap")));
      } else if (sell) {
         if (event.getPlayer().getGameMode() != GameMode.CREATIVE && event.getPlayer().getGameMode() != GameMode.SPECTATOR) {
            UUID owner = event.getPlayer().getUniqueId();
            Player placer = event.getPlayer();
            Bukkit.getScheduler().runTask(this.plugin, () -> this.stamp(block, tier, owner, placer));
         } else {
            event.setCancelled(true);
            event.getPlayer().sendMessage(this.color("&c" + this.plugin.tr(event.getPlayer(), "msg.chest.mode")));
         }
      }
   }

   @EventHandler(
      ignoreCancelled = true,
      priority = EventPriority.HIGHEST
   )
   public void onBreak(BlockBreakEvent event) {
      Block block = event.getBlock();
      String tier = this.tierOf(block);
      if (tier != null) {
         ItemStack[] contents = this.contents(block);
         if (block.getState() instanceof Chest chest) {
            chest.getInventory().clear();
         }

         event.setDropItems(false);
         this.placed.remove(this.id(block));
         this.save();
         GameMode mode = event.getPlayer().getGameMode();
         if (mode != GameMode.CREATIVE && mode != GameMode.SPECTATOR) {
            this.drop(block, contents);
            this.drop(block, new ItemStack[]{this.create(key(tier), 1, event.getPlayer())});
         }
      }
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onBlockExplode(BlockExplodeEvent event) {
      this.salvage(event.blockList());
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onEntityExplode(EntityExplodeEvent event) {
      this.salvage(event.blockList());
   }

   @EventHandler(
      ignoreCancelled = true,
      priority = EventPriority.HIGH
   )
   public void onMove(InventoryMoveItemEvent event) {
      if (this.isSellInventory(event.getSource())) {
         event.setCancelled(true);
      }
   }

   private void salvage(List<Block> blocks) {
      List<Block> doomed = new ArrayList<>();
      Iterator<Block> iterator = blocks.iterator();

      while (iterator.hasNext()) {
         Block block = iterator.next();
         if (this.tierOf(block) != null) {
            doomed.add(block);
            iterator.remove();
         }
      }

      for (Block block : doomed) {
         String tier = this.tierOf(block);
         ItemStack[] contents = this.contents(block);
         if (block.getState() instanceof Chest chest) {
            chest.getInventory().clear();
         }

         this.placed.remove(this.id(block));
         block.setType(Material.AIR);
         this.drop(block, contents);
         if (tier != null) {
            this.drop(block, new ItemStack[]{this.create(key(tier), 1)});
         }
      }

      if (!doomed.isEmpty()) {
         this.save();
      }
   }

   private void stamp(Block block, String tier, UUID owner, Player player) {
      if (block.getType() == Material.TRAPPED_CHEST && this.tiers.containsKey(tier)) {
         if (block.getState() instanceof Chest chest) {
            chest.getPersistentDataContainer().set(this.tierKey, PersistentDataType.STRING, tier);
            chest.getPersistentDataContainer().set(this.ownerKey, PersistentDataType.STRING, owner.toString());
            SellChests.Tier var9 = this.tiers.get(tier);
            String name = player == null ? var9.name : this.nameFor(player, key(tier));
            chest.customName(
               ((TextComponent)((TextComponent)Component.text(name).color(var9.color)).decorate(TextDecoration.BOLD)).decoration(TextDecoration.ITALIC, false)
            );
            chest.update(true, false);
            SellChests.Placed placedChest = new SellChests.Placed(block.getWorld().getName(), block.getX(), block.getY(), block.getZ(), owner);
            placedChest.nextTick = this.tick + var9.interval;
            this.placed.put(placedChest.id(), placedChest);
            this.save();
         }
      }
   }

   private String tierOf(Block block) {
      if (block != null && block.getType() == Material.TRAPPED_CHEST) {
         if (!(block.getState() instanceof TileState state)) {
            return null;
         } else {
            String tier = (String)state.getPersistentDataContainer().get(this.tierKey, PersistentDataType.STRING);
            return tier != null && this.tiers.containsKey(tier) ? tier : null;
         }
      } else {
         return null;
      }
   }

   private boolean isSellInventory(Inventory inventory) {
      return inventory != null && inventory.getLocation() != null ? this.tierOf(inventory.getLocation().getBlock()) != null : false;
   }

   private boolean besideTrapped(Block block) {
      for (BlockFace face : SIDES) {
         if (block.getRelative(face).getType() == Material.TRAPPED_CHEST) {
            return true;
         }
      }

      return false;
   }

   private boolean besideSell(Block block) {
      for (BlockFace face : SIDES) {
         if (this.tierOf(block.getRelative(face)) != null) {
            return true;
         }
      }

      return false;
   }

   private ItemStack[] contents(Block block) {
      if (block.getState() instanceof Chest chest) {
         ItemStack[] var9 = chest.getInventory().getContents();
         ArrayList drops = new ArrayList();

         for (ItemStack item : var9) {
            if (item != null && !item.getType().isAir()) {
               drops.add(item.clone());
            }
         }

         return drops.toArray(ItemStack[]::new);
      } else {
         return new ItemStack[0];
      }
   }

   private void drop(Block block, ItemStack[] items) {
      for (ItemStack item : items) {
         if (item != null && !item.getType().isAir()) {
            block.getWorld().dropItemNaturally(block.getLocation().add(0.5, 0.5, 0.5), item);
         }
      }
   }

   private void loadTiers() {
      this.tiers.put("1", this.tier("1", "Egyszeres eladó láda", 100000.0, 0.7, 12, "#C4A574", false, "kicsit lassabb, mint egy tölcsér"));
      this.tiers.put("2", this.tier("2", "Kétszeres eladó láda", 500000.0, 0.8, 8, "#E0C36A", true, "tölcsér sebesség"));
      this.tiers.put("3", this.tier("3", "Háromszoros eladó láda", 1000000.0, 0.9, 4, "#7DDE8A", true, "kétszeres tölcsér sebesség"));
   }

   private SellChests.Tier tier(String id, String name, double base, double payout, int interval, String color, boolean glint, String speed) {
      String path = "sell-chest.tiers." + id;
      String configName = this.plugin.getConfig().getString(path + ".name", name);
      double configBase = this.plugin.getConfig().getDouble(path + ".base-price", base);
      double configPayout = this.plugin.getConfig().getDouble(path + ".payout", payout);
      int configInterval = this.plugin.getConfig().getInt(path + ".interval-ticks", interval);
      TextColor parsed = TextColor.fromHexString(color);
      return new SellChests.Tier(
         id,
         configName == null ? name : configName,
         configBase,
         Math.min(1.0, Math.max(0.0, configPayout)),
         Math.max(1, configInterval),
         parsed == null ? TextColor.fromHexString("#E0C36A") : parsed,
         glint,
         speed
      );
   }

   private String tierId(String key) {
      return !isKey(key) ? key : key.substring("sellchest:".length());
   }

   private UUID parseUuid(String raw) {
      try {
         return raw == null ? null : UUID.fromString(raw);
      } catch (IllegalArgumentException var3) {
         return null;
      }
   }

   private String id(Block block) {
      return block.getWorld().getName() + ":" + block.getX() + ":" + block.getY() + ":" + block.getZ();
   }

   private String color(String text) {
      return this.plugin.color(text);
   }

   private String percent(double ratio) {
      return Math.round(ratio * 100.0) + "%";
   }

   private static final class Placed {
      private final String world;
      private final int x;
      private final int y;
      private final int z;
      private final UUID owner;
      private int nextTick;
      private int pendingCount;
      private double pendingMoney;
      private boolean purgePending;

      private Placed(String world, int x, int y, int z, UUID owner) {
         this.world = world;
         this.x = x;
         this.y = y;
         this.z = z;
         this.owner = owner;
      }

      private String id() {
         return this.world + ":" + this.x + ":" + this.y + ":" + this.z;
      }
   }

   private record Tier(String id, String name, double base, double payout, int interval, TextColor color, boolean glint, String speed) {
   }
}
