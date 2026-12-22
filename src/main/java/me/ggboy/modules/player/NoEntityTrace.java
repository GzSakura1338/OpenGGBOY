package me.ggboy.modules.player;

import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.RegistryKind;
import me.ggboy.settings.RegistryListSetting;
import net.minecraft.item.Item;
import net.minecraft.item.PickaxeItem;
public class NoEntityTrace extends Module {
   public BooleanSetting pickaxeOnly = new BooleanSetting("PickaxeOnly", "Only bypasses entities if you're holding a pickaxe.", false);
   public RegistryListSetting ignoredItem = new RegistryListSetting("IgnoredItem", "Do not bypasses entities if you're holding these items.", RegistryKind.ITEMS);

   public NoEntityTrace() {
      super("NoEntityTrace", "Allows you to interact with blocks, bypassing the entities between you and the block.", ModuleCategory.PLAYER);
   }

   public boolean shouldIgnoreEntities() {
      if (this.pickaxeOnly.getValue() && mc.player.getMainHandStack().getItem() instanceof PickaxeItem) {
         return true;
      } else {
         RegistryListSetting ignoredItem = this.ignoredItem;
         Item item = mc.player.getMainHandStack().getItem();
         return !ignoredItem.contains(item);
      }
   }
}
