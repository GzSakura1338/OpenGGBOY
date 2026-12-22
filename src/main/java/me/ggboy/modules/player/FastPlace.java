package me.ggboy.modules.player;

import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.NumberSetting;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
public class FastPlace extends Module {
   public NumberSetting ticks = new NumberSetting("Ticks", "The amount of ticks that have to be waited for before using items again.", 1, 0, 20);
   public BooleanSetting ignoreBlocks = new BooleanSetting("IgnoreBlocks", "Uses the default Minecraft delay when holding a block item.", true);
   public BooleanSetting ignoreFireworks = new BooleanSetting("IgnoreFireworks", "Uses the default Minecraft delay when holding fireworks.", true);
   public BooleanSetting ignorePearls = new BooleanSetting("IgnorePearls", "Uses the default Minecraft delay when holding pearls.", true);
   public BooleanSetting ignoreEquipment = new BooleanSetting("IgnoreEquipment", "Uses the default Minecraft delay when holding an equipment item.", true);

   public FastPlace() {
      super("FastPlace", "Allows you to customize the tick delay between using items.", ModuleCategory.PLAYER);
      this.setDescription("快速放置");
   }

   @Override
   public String getSuffix() {
      return String.valueOf(this.ticks.getValue().intValue());
   }

   public boolean isAllowedItem(Item item2) {
      if (this.ignoreBlocks.getValue() && item2 instanceof BlockItem) {
         return false;
      } else if (this.ignoreFireworks.getValue() && item2 == Items.FIREWORK_ROCKET) {
         return false;
      } else {
         return this.ignorePearls.getValue() && item2 == Items.ENDER_PEARL
            ? false
            : !this.ignoreEquipment.getValue() || !(item2 instanceof ArmorItem) && item2 != Items.ELYTRA;
      }
   }
}
