package me.ggboy.utils.player;

import net.minecraft.item.Item;
import net.minecraft.item.Items;
public enum OffhandItem {
   EGap(Items.ENCHANTED_GOLDEN_APPLE, "EGap"),
   Gap(Items.GOLDEN_APPLE, "Gap"),
   Crystal(Items.END_CRYSTAL, "Crystal"),
   Totem(Items.TOTEM_OF_UNDYING, "Totem"),
   Shield(Items.SHIELD, "Shield"),
   Potion(Items.POTION, "POTION"),
   Chorus(Items.CHORUS_FRUIT, "CHORUS_FRUIT");

   public final Item item;
   public final String displayName;

   public static OffhandItem fromDisplayName(String s) {
      for (OffhandItem offhandItem : values()) {
         if (offhandItem.displayName.equals(s)) {
            return offhandItem;
         }
      }

      return null;
   }

   private OffhandItem(Object obj, Object obj2) {
      this.item = (Item)obj;
      this.displayName = (String)obj2;
   }
}
