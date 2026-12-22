package me.ggboy.modules.modes;

import net.minecraft.item.Item;
import net.minecraft.item.Items;
public enum PlowCrop {
   BEETROOT(Items.BEETROOT_SEEDS),
   CARROT(Items.CARROT),
   POTATO(Items.POTATO),
   WHEAT(Items.WHEAT_SEEDS),
   PUMPKIN(Items.PUMPKIN_SEEDS),
   WITHERROSE(Items.WITHER_ROSE),
   SUGARCANE(Items.SUGAR_CANE),
   MELON(Items.MELON_SEEDS),
   NETHERWART(Items.NETHER_WART);

   public Item item;

   public Item getItem() {
      return this.item;
   }

   private PlowCrop(Object obj) {
      this.item = (Item)obj;
   }
}
