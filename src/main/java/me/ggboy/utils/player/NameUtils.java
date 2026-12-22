package me.ggboy.utils.player;

import it.unimi.dsi.fastutil.objects.Object2IntArrayMap;
import it.unimi.dsi.fastutil.objects.Object2IntMap.Entry;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntMaps;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.Arrays;
import java.util.stream.Collectors;
import me.ggboy.api.MinecraftAccess;
import me.ggboy.api.ducks.RightClickAccess;
import me.ggboy.managers.BlockEntityIterator;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.math.Vec3d;
import org.apache.commons.lang3.StringUtils;
import org.joml.Vector3d;
import org.lwjgl.glfw.GLFW;
public class NameUtils implements MinecraftAccess {
   public static Iterable getBlockEntities() {
      return BlockEntityIterator::new;
   }

   public static String capitalizeWords(String s) {
      return (String)Arrays.stream(s.split("-")).map(StringUtils::capitalize).collect(Collectors.joining(" "));
   }

   public static String getKeyName(int i) {
      return switch (i) {
         case -1 -> "Unknown";
         case 32 -> "Space";
         case 39 -> "Apostrophe";
         case 96 -> "Grave Accent";
         case 161 -> "World 1";
         case 162 -> "World 2";
         case 256 -> "Esc";
         case 257 -> "Enter";
         case 258 -> "Tab";
         case 259 -> "Backspace";
         case 260 -> "Insert";
         case 261 -> "Delete";
         case 262 -> "Arrow Right";
         case 263 -> "Arrow Left";
         case 264 -> "Arrow Down";
         case 265 -> "Arrow Up";
         case 266 -> "Page Up";
         case 267 -> "Page Down";
         case 268 -> "Home";
         case 269 -> "End";
         case 280 -> "Caps Lock";
         case 282 -> "Num Lock";
         case 283 -> "Print Screen";
         case 284 -> "Pause";
         case 290 -> "F1";
         case 291 -> "F2";
         case 292 -> "F3";
         case 293 -> "F4";
         case 294 -> "F5";
         case 295 -> "F6";
         case 296 -> "F7";
         case 297 -> "F8";
         case 298 -> "F9";
         case 299 -> "F10";
         case 300 -> "F11";
         case 301 -> "F12";
         case 302 -> "F13";
         case 303 -> "F14";
         case 304 -> "F15";
         case 305 -> "F16";
         case 306 -> "F17";
         case 307 -> "F18";
         case 308 -> "F19";
         case 309 -> "F20";
         case 310 -> "F21";
         case 311 -> "F22";
         case 312 -> "F23";
         case 313 -> "F24";
         case 314 -> "F25";
         case 335 -> "Numpad Enter";
         case 340 -> "Left Shift";
         case 341 -> "Left Control";
         case 342 -> "Left Alt";
         case 343 -> "Left Super";
         case 344 -> "Right Shift";
         case 345 -> "Right Control";
         case 346 -> "Right Alt";
         case 347 -> "Right Super";
         case 348 -> "Menu";
         default -> {
            String s = GLFW.glfwGetKeyName(i, 0);
            yield s == null ? "Unknown" : StringUtils.capitalize(s);
         }
      };
   }

   public static int getEnchantmentLevel(ItemStack stack, RegistryKey registryKey) {
      if (stack.isEmpty()) {
         return 0;
      } else {
         Object2IntArrayMap object2IntArrayMap = new Object2IntArrayMap();
         readEnchantments(stack, object2IntArrayMap);
         return getLevel(object2IntArrayMap, registryKey);
      }
   }

   public static Vector3d setVector(Vector3d vector3d, Vec3d vec) {
      vector3d.x = vec.x;
      vector3d.y = vec.y;
      vector3d.z = vec.z;
      return vector3d;
   }

   public static boolean isWorldReady() {
      return mc != null && mc.world != null && mc.player != null;
   }

   public static void triggerRightClick() {
      ((RightClickAccess)mc).meteor_client$rightClick();
   }

   public static String getMouseButtonName(int i) {
      return switch (i) {
         case -1 -> "Unknown";
         case 0 -> "Mouse Left";
         case 1 -> "Mouse Right";
         case 2 -> "Mouse Middle";
         default -> "Mouse " + i;
      };
   }

   public static int getLevel(Object2IntMap object2IntMap, RegistryKey registryKey) {
      ObjectIterator iterator = Object2IntMaps.fastIterable(object2IntMap).iterator();

      while (iterator.hasNext()) {
         Entry entry = (Entry)iterator.next();
         if (((RegistryEntry)entry.getKey()).matchesKey(registryKey)) {
            return entry.getIntValue();
         }
      }

      return 0;
   }

   public static void readEnchantments(ItemStack stack, Object2IntMap object2IntMap) {
      object2IntMap.clear();
      if (!stack.isEmpty()) {
         for (Entry ENCHANTED_BOOK : stack.getItem() == Items.ENCHANTED_BOOK
            ? stack.get(DataComponentTypes.STORED_ENCHANTMENTS).getEnchantmentEntries()
            : stack.getEnchantments().getEnchantmentEntries()) {
            object2IntMap.put((RegistryEntry)ENCHANTED_BOOK.getKey(), ENCHANTED_BOOK.getIntValue());
         }
      }
   }

   public static double squaredDistance(double d, double d2, double d3, double d4, double d5, double d6) {
      double d7 = d4 - d;
      double d8 = d5 - d2;
      double d9 = d6 - d3;
      return d7 * d7 + d8 * d8 + d9 * d9;
   }
}
