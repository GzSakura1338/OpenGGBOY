package me.ggboy.modules.modes;

import net.minecraft.item.Item;
import net.minecraft.item.Items;
public enum BuyItem {
   GLASS(Items.GLASS),
   XP(Items.EXPERIENCE_BOTTLE),
   GLOWSTONE(Items.GLOWSTONE),
   APPLE(Items.APPLE),
   PEAL(Items.ENDER_PEARL);

   public Item item;

   private BuyItem(Object obj) {
      this.item = (Item)obj;
   }
}
