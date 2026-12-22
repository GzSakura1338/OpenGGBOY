package me.ggboy.utils.misc;

import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
public class RegistryUtils {
   public static Block getBlock(String s) {
      Block block;
      try {
         block = (Block)resolveEntry(Registries.BLOCK, s);
      } catch (Exception e) {
         return null;
      }

      Block block2 = block;
      return block2 != null ? block2 : null;
   }

   public static Item getItem(String s) {
      Item item;
      try {
         item = (Item)resolveEntry(Registries.ITEM, s);
      } catch (Exception e) {
         return null;
      }

      Item item2 = item;
      return item2 != null ? item2 : null;
   }

   public static Object resolveEntry(Registry registry, String s) {
      s = s.trim();
      Identifier id;
      if (s.contains(":")) {
         id = Identifier.of(s);
      } else {
         id = Identifier.of("minecraft", s);
      }

      return registry.containsId(id) ? registry.get(id) : null;
   }
}
