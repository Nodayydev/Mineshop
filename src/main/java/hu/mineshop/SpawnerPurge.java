package hu.mineshop;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.block.Container;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BlockStateMeta;
import org.bukkit.inventory.meta.BundleMeta;
import org.bukkit.inventory.meta.ItemMeta;

final class SpawnerPurge {
   private static final Material SPAWNER = Material.SPAWNER;
   private static final int REGION_HEADER_BYTES = 4096;
   private static final int REGION_CHUNKS = 1024;
   private static final int CHUNKS_PER_REGION_SIDE = 32;
   private final MineShopPlugin plugin;
   private final File purgeFile;
   private final Set<UUID> stripOnJoin = new HashSet<>();
   private final Set<String> pendingChunks = new HashSet<>();

   SpawnerPurge(MineShopPlugin plugin) {
      this.plugin = plugin;
      this.purgeFile = new File(plugin.getDataFolder(), "data/spawner-purge.yml");
   }

   void load() {
      this.stripOnJoin.clear();
      this.pendingChunks.clear();
      if (this.purgeFile.exists()) {
         YamlConfiguration yaml = YamlConfiguration.loadConfiguration(this.purgeFile);

         for (String raw : yaml.getStringList("players")) {
            try {
               this.stripOnJoin.add(UUID.fromString(raw));
            } catch (IllegalArgumentException var5) {
            }
         }

         for (String key : yaml.getStringList("chunks")) {
            if (key != null && !key.isBlank()) {
               this.pendingChunks.add(key);
            }
         }
      }
   }

   void save() {
      YamlConfiguration yaml = new YamlConfiguration();
      List<String> players = new ArrayList<>();

      for (UUID id : this.stripOnJoin) {
         players.add(id.toString());
      }

      yaml.set("players", players);
      yaml.set("chunks", new ArrayList<>(this.pendingChunks));

      try {
         File parent = this.purgeFile.getParentFile();
         if (parent != null && !parent.exists()) {
            parent.mkdirs();
         }

         yaml.save(this.purgeFile);
      } catch (Exception var5) {
         this.plugin.getLogger().warning("A spawner reset mentése nem sikerült: " + var5.getMessage());
      }
   }

   int[] purgeForReset() {
      int[] result = new int[]{0, 0, 0, 0};
      Set<String> targets = this.collectGeneratedChunks();
      targets.addAll(this.pendingChunks);
      this.pendingChunks.clear();

      for (String key : new ArrayList<>(targets)) {
         World world = null;
         int cx = 0;
         int cz = 0;
         boolean parseOk = false;
         String[] parts = key.split(":");
         if (parts.length == 3) {
            world = Bukkit.getWorld(parts[0]);

            try {
               cx = Integer.parseInt(parts[1]);
               cz = Integer.parseInt(parts[2]);
               parseOk = true;
            } catch (NumberFormatException var13) {
            }
         }

         if (parseOk) {
            if (world == null) {
               this.pendingChunks.add(key);
               result[2]++;
            } else if (!this.scanChunkAt(world, cx, cz, result)) {
               result[2]++;
               this.pendingChunks.add(key);
            }
         }
      }

      Set<UUID> online = new HashSet<>();

      for (Player player : Bukkit.getOnlinePlayers()) {
         online.add(player.getUniqueId());
         this.stripOnJoin.remove(player.getUniqueId());

         try {
            player.closeInventory();
            result[1] += this.stripPlayer(player);
         } catch (RuntimeException var12) {
            this.plugin.getLogger().warning("Spawner kivétele sikertelen (" + player.getUniqueId() + "): " + var12.getMessage());
         }
      }

      for (OfflinePlayer offline : Bukkit.getOfflinePlayers()) {
         if (offline != null && !online.contains(offline.getUniqueId())) {
            this.stripOnJoin.add(offline.getUniqueId());
         }
      }

      for (World worldx : Bukkit.getWorlds()) {
         try {
            worldx.save();
         } catch (RuntimeException var11) {
         }
      }

      result[3] = this.pendingChunks.size();
      this.save();
      return result;
   }

   void retryPurge() {
      boolean changed = false;
      if (!this.pendingChunks.isEmpty()) {
         int[] ignored = new int[]{0, 0};

         for (String key : new ArrayList<>(this.pendingChunks)) {
            String[] parts = key.split(":");
            if (parts.length != 3) {
               this.pendingChunks.remove(key);
               changed = true;
            } else {
               World world = Bukkit.getWorld(parts[0]);
               if (world != null) {
                  int cx;
                  int cz;
                  try {
                     cx = Integer.parseInt(parts[1]);
                     cz = Integer.parseInt(parts[2]);
                  } catch (NumberFormatException var10) {
                     this.pendingChunks.remove(key);
                     changed = true;
                     continue;
                  }

                  if (this.scanChunkAt(world, cx, cz, ignored)) {
                     this.pendingChunks.remove(key);
                     changed = true;
                     this.plugin.getLogger().info("Spawner utólag törölve: " + key);
                  }
               }
            }
         }
      }

      if (changed) {
         this.save();
      }
   }

   void stripIfPending(Player player) {
      if (player != null && this.stripOnJoin.remove(player.getUniqueId())) {
         try {
            this.stripPlayer(player);
         } catch (RuntimeException var3) {
            this.stripOnJoin.add(player.getUniqueId());
            this.plugin.getLogger().warning("Spawner kivétele sikertelen (" + player.getUniqueId() + "): " + var3.getMessage());
         }

         this.save();
      }
   }

   private Set<String> collectGeneratedChunks() {
      Set<String> keys = new HashSet<>();

      for (World world : Bukkit.getWorlds()) {
         String name = world.getName();

         for (Chunk chunk : world.getLoadedChunks()) {
            keys.add(this.chunkKey(name, chunk.getX(), chunk.getZ()));
         }

         this.collectRegionChunks(new File(world.getWorldFolder(), "region"), name, keys);
      }

      return keys;
   }

   private void collectRegionChunks(File regionDir, String world, Set<String> out) {
      File[] files = regionDir.listFiles((dir, namex) -> namex.startsWith("r.") && namex.endsWith(".mca"));
      if (files != null) {
         for (File file : files) {
            String[] name = file.getName().split("\\.");
            if (name.length == 4) {
               int regionX;
               int regionZ;
               try {
                  regionX = Integer.parseInt(name[1]);
                  regionZ = Integer.parseInt(name[2]);
               } catch (NumberFormatException var19) {
                  continue;
               }

               byte[] header = new byte[4096];

               label78:
               try (InputStream in = Files.newInputStream(file.toPath())) {
                  if (in.readNBytes(header, 0, header.length) >= header.length) {
                     break label78;
                  }
                  continue;
               } catch (IOException var21) {
                  continue;
               }

               for (int i = 0; i < 1024; i++) {
                  int offset = (header[i * 4] & 255) << 16 | (header[i * 4 + 1] & 255) << 8 | header[i * 4 + 2] & 255;
                  int count = header[i * 4 + 3] & 255;
                  if (offset != 0 || count != 0) {
                     int cx = regionX * 32 + i % 32;
                     int cz = regionZ * 32 + i / 32;
                     out.add(this.chunkKey(world, cx, cz));
                  }
               }
            }
         }
      }
   }

   private boolean scanChunkAt(World world, int cx, int cz, int[] result) {
      boolean wasLoaded = world.isChunkLoaded(cx, cz);
      if (!wasLoaded && !world.isChunkGenerated(cx, cz)) {
         return true;
      } else {
         boolean loadedNow = false;

         try {
            if (!wasLoaded) {
               world.loadChunk(cx, cz, false);
               loadedNow = world.isChunkLoaded(cx, cz);
               if (!loadedNow) {
                  return false;
               }
            }

            int[] found = this.scanChunk(world, cx, cz);
            result[0] += found[0];
            result[1] += found[1];
            return true;
         } catch (RuntimeException var19) {
            this.plugin.getLogger().warning("Spawner-ellenőrzés sikertelen (" + world.getName() + ":" + cx + ":" + cz + "): " + var19.getMessage());
            return false;
         } finally {
            if (loadedNow) {
               try {
                  world.unloadChunk(cx, cz, true);
               } catch (RuntimeException var18) {
               }
            }
         }
      }
   }

   private int[] scanChunk(World world, int cx, int cz) {
      if (!world.isChunkLoaded(cx, cz)) {
         return new int[]{0, 0};
      } else {
         Chunk chunk = world.getChunkAt(cx, cz);
         List<Block> spawners = new ArrayList<>();
         List<Inventory> inventories = new ArrayList<>();

         try {
            for (BlockState state : chunk.getTileEntities(false)) {
               Block block = state.getBlock();
               if (state.getType() == SPAWNER) {
                  spawners.add(block);
               } else if (state instanceof Container container) {
                  inventories.add(container.getInventory());
               }
            }
         } catch (RuntimeException var17) {
            this.plugin.getLogger().warning("Chunk konténerek olvasása sikertelen (" + world.getName() + ":" + cx + ":" + cz + "): " + var17.getMessage());
         }

         try {
            for (Entity entity : chunk.getEntities()) {
               if (!(entity instanceof Player) && entity instanceof InventoryHolder holder) {
                  try {
                     inventories.add(holder.getInventory());
                  } catch (RuntimeException var15) {
                  }
               }
            }
         } catch (RuntimeException var16) {
            this.plugin.getLogger().warning("Chunk entitások olvasása sikertelen (" + world.getName() + ":" + cx + ":" + cz + "): " + var16.getMessage());
         }

         int items = 0;

         for (Inventory inventory : inventories) {
            try {
               items += this.stripInventory(inventory);
            } catch (RuntimeException var14) {
               this.plugin.getLogger().warning("Konténer spawner takarítása sikertelen: " + var14.getMessage());
            }
         }

         int blocks = 0;

         for (Block block : spawners) {
            try {
               block.setType(Material.AIR);
               blocks++;
            } catch (RuntimeException var13) {
               this.plugin
                  .getLogger()
                  .warning(
                     "Spawner törlése sikertelen ("
                        + block.getWorld().getName()
                        + ":"
                        + block.getX()
                        + ":"
                        + block.getY()
                        + ":"
                        + block.getZ()
                        + "): "
                        + var13.getMessage()
                  );
            }
         }

         return new int[]{blocks, items};
      }
   }

   private String chunkKey(String world, int x, int z) {
      return world + ":" + x + ":" + z;
   }

   private int stripPlayer(Player player) {
      int removed = this.stripInventory(player.getInventory());
      removed += this.stripInventory(player.getEnderChest());
      ItemStack cursor = player.getItemOnCursor();
      if (cursor != null && !cursor.getType().isAir()) {
         if (cursor.getType() == SPAWNER) {
            removed += cursor.getAmount();
            player.setItemOnCursor(null);
         } else {
            int inside = this.stripInside(cursor);
            if (inside > 0) {
               player.setItemOnCursor(cursor);
               removed += inside;
            }
         }
      }

      return removed;
   }

   private int stripInventory(Inventory inventory) {
      if (inventory == null) {
         return 0;
      } else {
         int removed = 0;

         for (int slot = 0; slot < inventory.getSize(); slot++) {
            ItemStack item = inventory.getItem(slot);
            if (item != null && !item.getType().isAir()) {
               if (item.getType() == SPAWNER) {
                  removed += item.getAmount();
                  inventory.setItem(slot, null);
               } else {
                  int inside = this.stripInside(item);
                  if (inside > 0) {
                     inventory.setItem(slot, item);
                     removed += inside;
                  }
               }
            }
         }

         return removed;
      }
   }

   private int stripInside(ItemStack item) {
      if (item != null && item.hasItemMeta()) {
         ItemMeta meta = item.getItemMeta();
         if (meta == null) {
            return 0;
         } else {
            int removed = 0;

            try {
               if (meta instanceof BlockStateMeta blockMeta && blockMeta.getBlockState() instanceof Container nested) {
                  int inner = this.stripInventory(nested.getInventory());
                  if (inner > 0) {
                     blockMeta.setBlockState(nested);
                     item.setItemMeta(blockMeta);
                     removed += inner;
                  }
               }
            } catch (RuntimeException var9) {
            }

            if (meta instanceof BundleMeta bundle) {
               List<ItemStack> kept = new ArrayList<>();
               int inner = 0;

               for (ItemStack innerItem : new ArrayList(bundle.getItems())) {
                  if (innerItem != null && !innerItem.getType().isAir()) {
                     if (innerItem.getType() == SPAWNER) {
                        inner += innerItem.getAmount();
                     } else {
                        inner += this.stripInside(innerItem);
                        kept.add(innerItem);
                     }
                  }
               }

               if (inner > 0) {
                  bundle.setItems(kept);
                  item.setItemMeta(bundle);
                  removed += inner;
               }
            }

            return removed;
         }
      } else {
         return 0;
      }
   }
}
