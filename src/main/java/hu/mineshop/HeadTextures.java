package hu.mineshop;

import com.destroystokyo.paper.profile.PlayerProfile;
import com.destroystokyo.paper.profile.ProfileProperty;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.profile.PlayerTextures;

final class HeadTextures {
   static final String WHITE = "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNTFlNTFkY2RjNjg3ZDNhYjdkNTk5ZmI3NGZmMzYyZjkwMGRhZmQyOTRkYTExZDIyNDZmNTcxOTQ0YWQ3MzcxMSJ9fX0=";
   static final String CYAN = "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMjJlZTkyOWU2NDEwN2ZmYjVmYjk0NTAwZmM2NDAyZGFmZDE3ZjNiNGIxOGYxZjliMmM4YzAxZWQ5YWRhZGNjYiJ9fX0=";
   static final String BLACK = "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNzQwNmU0NTMxOGU5YTRhNmJmZTEzMmYyMDJmZTNjZWFjMTVkMTFlYWVkYmVmMWViMDZhMzc2ZGI0MzMwOTBhOCJ9fX0=";
   static final String BUILDING = "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNWVhYTlhYzE1NzU4ZDUxNzdhODk2NjA1OTg1ZTk4YmVhYzhmZWUwZTZiMmM2OGE4ZGMxZjNjOTFjMDc5ZmI4OSJ9fX0=";
   static final String DECORATION = "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMTUzODllNGIyMzdkYWVkYWRjNmJjZTM5MWRjNDc4ZWRkZjYxYzQ2YWYyZDlmZTI4MDE1OWIzM2E2MTU3N2FlNSJ9fX0=";
   static final String FARMING = "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMjkxODBjMDVjY2I1YTVlNjQzNWFhNWMxOTg3NDIxNjZhYjk4MTkwNGM1NmJlODY5NDNmOGZhYzE1MzQ2OTBmNiJ9fX0=";
   static final String MAGIC = "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNTdhZTkzZWY1MjA1ZGFiNGVmNTNmZjQ0ZjVlZGU3MzRmZjIyMDlmMmZiYjc5MjE3NmFjNzAyNjFlMTM3M2Y0YiJ9fX0=";
   static final String MISC = "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNDJmMjc1MmNkZjhiYjY2NWEzZWNhYjA3YzEyNjFhOGU1OTRkYTc5MTdiY2FmNTYyNjc0N2EwOTcyMTk2MDk5MyJ9fX0=";
   static final String MOBS = "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZjlkNzA0YWViN2FhMGNmMTVjOTVlNmU2Y2U4ZGRkZWI4MjBmN2IzMjZmMmUyODIwNWQ5NDJhYTQ1ZjkzZDgwZSJ9fX0=";
   static final String RESOURCES = "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvODU0Nzg0ZmI0NzM0Nzg0NzQzYmYzMDI2NDlmYjU3MDAxNzFlYWY2Njc4NjFhYjJiMjVjZTlhZWU3YTEzODE2MCJ9fX0=";
   static final String STORAGE = "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvY2YxMjg1NDA4MzliZDFiNzA5MzAzNTMxMTJhM2I4ZDI5NTcxM2MwZWVjZTYxNWZkNGEwMzQwYTAwZDhkNTVlMiJ9fX0=";
   static final String REDSTONE = "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYjdjZDcyMDMwMDVhNmZhM2EyODIxNTk3MGE2N2U1NjQ1MzdhYzBjMjcxMTgxM2I2MjZkOTUxNmQyNWY2YTU3MyJ9fX0=";
   static final String SELL_CATEGORY = "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNjc0MmQ1NWRlNWFlNTY0OWMwNjlhODAzNzM0ODI4ZmU0ZmI1OGQyMjgyNWM0NDVhNmE3NjA4MjQ5OWZhYTI1OSJ9fX0=";
   static final String[] CATEGORY_IDS = new String[]{
      "building", "decoration", "farming", "magic", "misc", "mobs", "resources", "storage", "redstone", "eladolada", "Z_EverythingElse"
   };
   static final String WHITE_COMMAND = "/minecraft:give @p minecraft:player_head[minecraft:custom_name={text:\"White Chest\",color:\"gold\",underlined:true,bold:true,italic:false},minecraft:lore=[{text:\"Custom Head ID: 95798\",color:\"gray\",italic:false},{text:\"www.minecraft-heads.com\",color:\"blue\",italic:false}],profile={properties:[{name:\"textures\",value:\"eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNTdiODMyNGQxYjI5ZWZkNjY3YmZiZDY5MTM0ZTdkODkxNzExMDc5MWI4MWJhZjgwZmRiNmUyYzIwN2FmZTE4MSJ9fX0=\"}]}] 1\n"
      .strip();
   static final String CYAN_COMMAND = "/minecraft:give @p minecraft:player_head[minecraft:custom_name={text:\"Cyan Chest\",color:\"gold\",underlined:true,bold:true,italic:false},minecraft:lore=[{text:\"Custom Head ID: 95806\",color:\"gray\",italic:false},{text:\"www.minecraft-heads.com\",color:\"blue\",italic:false}],profile={properties:[{name:\"textures\",value:\"eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvOGU0ZWJlZmVmYThjYjNjNTg2MGFjODQxMjY1OWUxMjNiYTE1NGQ0YjcwOTZjM2IxMjNjMGQxZmNhNjNjOTc5OSJ9fX0=\"}]}] 1\n"
      .strip();
   static final String BLACK_COMMAND = "/minecraft:give @p minecraft:player_head[minecraft:custom_name={text:\"Bedrock Loot Chest (bottom left part)\",color:\"gold\",underlined:true,bold:true,italic:false},minecraft:lore=[{text:\"Custom Head ID: 44278\",color:\"gray\",italic:false},{text:\"www.minecraft-heads.com\",color:\"blue\",italic:false}],profile={properties:[{name:\"textures\",value:\"eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYWFlMjM1ZjI5NWRjOWRkYTQzMmNlMjBmNjY5M2Y3OWIxYWQ3MjAxNDU0NWMyZTIwOWJkMzI0NzQwMjE0MzBkOSJ9fX0=\"}]}] 1\n"
      .strip();
   private static final Pattern VALUE = Pattern.compile("value:\\s*\\\\?[\"']([A-Za-z0-9+/=]{32,})\\\\?[\"']");
   private static final Pattern URL = Pattern.compile("https?://textures\\.minecraft\\.net/texture/[A-Za-z0-9_-]+");
   private static final Pattern BASE64 = Pattern.compile("[A-Za-z0-9+/=]{32,}");

   private HeadTextures() {
   }

   static String defaultIcon(String tier) {
      return switch (tier) {
         case "1" -> "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNTFlNTFkY2RjNjg3ZDNhYjdkNTk5ZmI3NGZmMzYyZjkwMGRhZmQyOTRkYTExZDIyNDZmNTcxOTQ0YWQ3MzcxMSJ9fX0=";
         case "2" -> "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMjJlZTkyOWU2NDEwN2ZmYjVmYjk0NTAwZmM2NDAyZGFmZDE3ZjNiNGIxOGYxZjliMmM4YzAxZWQ5YWRhZGNjYiJ9fX0=";
         case "3" -> "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNzQwNmU0NTMxOGU5YTRhNmJmZTEzMmYyMDJmZTNjZWFjMTVkMTFlYWVkYmVmMWViMDZhMzc2ZGI0MzMwOTBhOCJ9fX0=";
         default -> "";
      };
   }

   static String defaultCommand(String tier) {
      return switch (tier) {
         case "1" -> chestCommand(
            "Silver",
            50413,
            "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNTFlNTFkY2RjNjg3ZDNhYjdkNTk5ZmI3NGZmMzYyZjkwMGRhZmQyOTRkYTExZDIyNDZmNTcxOTQ0YWQ3MzcxMSJ9fX0="
         );
         case "2" -> chestCommand(
            "Emerald",
            50412,
            "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMjJlZTkyOWU2NDEwN2ZmYjVmYjk0NTAwZmM2NDAyZGFmZDE3ZjNiNGIxOGYxZjliMmM4YzAxZWQ5YWRhZGNjYiJ9fX0="
         );
         case "3" -> chestCommand(
            "Golden",
            50411,
            "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNzQwNmU0NTMxOGU5YTRhNmJmZTEzMmYyMDJmZTNjZWFjMTVkMTFlYWVkYmVmMWViMDZhMzc2ZGI0MzMwOTBhOCJ9fX0="
         );
         default -> "";
      };
   }

   private static String chestCommand(String color, int id, String texture) {
      return "/minecraft:give @p minecraft:player_head[minecraft:custom_name={text:\""
         + color
         + " Treasure Chest\",color:\"gold\",underlined:true,bold:true,italic:false},minecraft:lore=[{text:\"Custom Head ID: "
         + id
         + "\",color:\"gray\",italic:false},{text:\"www.minecraft-heads.com\",color:\"blue\",italic:false}],profile={properties:[{name:\"textures\",value:\""
         + texture
         + "\"}]}] 1";
   }

   static String defaultCategory(String id) {
      return switch (id) {
         case "building" -> "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNWVhYTlhYzE1NzU4ZDUxNzdhODk2NjA1OTg1ZTk4YmVhYzhmZWUwZTZiMmM2OGE4ZGMxZjNjOTFjMDc5ZmI4OSJ9fX0=";
         case "decoration" -> "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMTUzODllNGIyMzdkYWVkYWRjNmJjZTM5MWRjNDc4ZWRkZjYxYzQ2YWYyZDlmZTI4MDE1OWIzM2E2MTU3N2FlNSJ9fX0=";
         case "farming" -> "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMjkxODBjMDVjY2I1YTVlNjQzNWFhNWMxOTg3NDIxNjZhYjk4MTkwNGM1NmJlODY5NDNmOGZhYzE1MzQ2OTBmNiJ9fX0=";
         case "magic" -> "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNTdhZTkzZWY1MjA1ZGFiNGVmNTNmZjQ0ZjVlZGU3MzRmZjIyMDlmMmZiYjc5MjE3NmFjNzAyNjFlMTM3M2Y0YiJ9fX0=";
         case "misc" -> "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNDJmMjc1MmNkZjhiYjY2NWEzZWNhYjA3YzEyNjFhOGU1OTRkYTc5MTdiY2FmNTYyNjc0N2EwOTcyMTk2MDk5MyJ9fX0=";
         case "mobs" -> "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZjlkNzA0YWViN2FhMGNmMTVjOTVlNmU2Y2U4ZGRkZWI4MjBmN2IzMjZmMmUyODIwNWQ5NDJhYTQ1ZjkzZDgwZSJ9fX0=";
         case "resources" -> "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvODU0Nzg0ZmI0NzM0Nzg0NzQzYmYzMDI2NDlmYjU3MDAxNzFlYWY2Njc4NjFhYjJiMjVjZTlhZWU3YTEzODE2MCJ9fX0=";
         case "storage" -> "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvY2YxMjg1NDA4MzliZDFiNzA5MzAzNTMxMTJhM2I4ZDI5NTcxM2MwZWVjZTYxNWZkNGEwMzQwYTAwZDhkNTVlMiJ9fX0=";
         case "redstone" -> "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYjdjZDcyMDMwMDVhNmZhM2EyODIxNTk3MGE2N2U1NjQ1MzdhYzBjMjcxMTgxM2I2MjZkOTUxNmQyNWY2YTU3MyJ9fX0=";
         case "eladolada" -> "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNjc0MmQ1NWRlNWFlNTY0OWMwNjlhODAzNzM0ODI4ZmU0ZmI1OGQyMjgyNWM0NDVhNmE3NjA4MjQ5OWZhYTI1OSJ9fX0=";
         default -> "";
      };
   }

   static String textureValue(String source) {
      if (source == null) {
         return null;
      } else {
         String text = source.trim();
         if (text.isEmpty()) {
            return null;
         } else {
            Matcher quoted = VALUE.matcher(text);
            if (quoted.find()) {
               return quoted.group(1);
            } else {
               Matcher url = URL.matcher(text);
               if (url.find()) {
                  return encodeUrl(url.group());
               } else {
                  String compact = text.replaceAll("\\s+", "");
                  return BASE64.matcher(compact).matches() ? compact : null;
               }
            }
         }
      }
   }

   static ItemStack skull(String source) {
      String value = textureValue(source);
      if (value == null) {
         return null;
      } else {
         try {
            ItemStack head = new ItemStack(Material.PLAYER_HEAD);
            SkullMeta meta = (SkullMeta)head.getItemMeta();
            if (meta == null) {
               return null;
            } else {
               String skin = skinUrl(value);
               UUID id = UUID.nameUUIDFromBytes(("mineshop:" + (skin == null ? value : skin)).getBytes(StandardCharsets.UTF_8));
               PlayerProfile profile = Bukkit.createProfileExact(id, "MineShop");
               boolean skinned = false;
               if (skin != null) {
                  try {
                     PlayerTextures textures = profile.getTextures();
                     textures.setSkin(URI.create(skin).toURL());
                     profile.setTextures(textures);
                     skinned = true;
                  } catch (Exception var9) {
                     skinned = false;
                  }
               }

               if (!skinned) {
                  profile.setProperty(new ProfileProperty("textures", value));
               }

               meta.setPlayerProfile(profile);
               head.setItemMeta(meta);
               return head;
            }
         } catch (RuntimeException var10) {
            return null;
         }
      }
   }

   private static String encodeUrl(String url) {
      String normalized = url.startsWith("https://") ? "http://" + url.substring("https://".length()) : url;
      String json = "{\"textures\":{\"SKIN\":{\"url\":\"" + normalized + "\"}}}";
      return Base64.getEncoder().encodeToString(json.getBytes(StandardCharsets.UTF_8));
   }

   private static String skinUrl(String value) {
      try {
         String json = new String(decode(value), StandardCharsets.UTF_8);
         Matcher url = URL.matcher(json);
         if (!url.find()) {
            return null;
         } else {
            String found = url.group();
            return found.startsWith("https://") ? "http://" + found.substring("https://".length()) : found;
         }
      } catch (IllegalArgumentException var4) {
         return null;
      }
   }

   private static byte[] decode(String value) {
      String compact = value.replaceAll("\\s+", "");
      int pad = (4 - compact.length() % 4) % 4;
      if (pad != 0 && !compact.endsWith("=")) {
         compact = compact + "=".repeat(pad);
      }

      try {
         return Base64.getDecoder().decode(compact);
      } catch (IllegalArgumentException var4) {
         return Base64.getMimeDecoder().decode(compact);
      }
   }
}
