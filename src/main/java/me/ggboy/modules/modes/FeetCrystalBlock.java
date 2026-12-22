package me.ggboy.modules.modes;

import net.minecraft.item.Item;
import net.minecraft.item.Items;
public enum FeetCrystalBlock {
   GLASS(Items.GLASS),
   SNOWBLOCK(Items.SNOW_BLOCK);

   private Item item;

   public Item getItem() {
      return this.item;
   }

   private FeetCrystalBlock(Object obj) {
      this.item = (Item)obj;
   }
}
