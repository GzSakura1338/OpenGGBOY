package me.ggboy.modules.misc;

import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.PlayerTickPreEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.RegistryKind;
import me.ggboy.settings.RegistryListSetting;
import me.ggboy.utils.player.HotbarUtils;
import net.minecraft.client.gui.screen.ingame.CreativeInventoryScreen;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.gui.screen.ingame.ShulkerBoxScreen;
import net.minecraft.item.Item;
import net.minecraft.screen.slot.SlotActionType;
public class InventoryCleaner extends Module {
   public BooleanSetting hotbar = new BooleanSetting("Hotbar", "Include the hotbar when cleaning the inventory.", false);
   public BooleanSetting require = new BooleanSetting("Require", "Only clean inventory when you are in the inventory screen.", false);
   public RegistryListSetting whitelist = new RegistryListSetting("Whitelist", "The list of whitelisted items.", RegistryKind.ITEMS);
   private int delayTicks = 0;

   @Override
   public String getSuffix() {
      return String.valueOf(this.whitelist.getEntries().size());
   }

   public InventoryCleaner() {
      super("InventoryCleaner", "Drops unwanted items from inventory.", ModuleCategory.MISCELLANEOUS);
      this.setDescription("背包清理");
   }

   @EventHandler
   public void onPlayerTickPre(PlayerTickPreEvent event) {
      if (mc.player != null && mc.world != null) {
         label50:
         if (this.delayTicks <= 0) {
            if (mc.currentScreen instanceof CreativeInventoryScreen
               || mc.currentScreen instanceof GenericContainerScreen
               || mc.currentScreen instanceof ShulkerBoxScreen
               || !(mc.currentScreen instanceof InventoryScreen) && this.require.getValue()
               || mc.currentScreen instanceof InventoryScreen && !this.require.getValue()) {
               return;
            }

            int i;
            if (this.hotbar.getValue()) {
               i = 0;
            } else {
               i = 9;
               if (i >= 36) {
                  break label50;
               }
            }

            do {
               if (!mc.player.getInventory().getStack(i).isEmpty()) {
                  Item item = mc.player.getInventory().getStack(i).getItem();
                  if (!this.whitelist.contains(item)) {
                     mc.interactionManager
                        .clickSlot(mc.player.playerScreenHandler.syncId, HotbarUtils.hotbarToContainerSlot(i), 0, SlotActionType.PICKUP, mc.player);
                     mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, -999, 0, SlotActionType.PICKUP, mc.player);
                     this.delayTicks = 2 + GGBoyClient.serverTracker.getPingTicks();
                  }
               }
            } while (++i < 36);
         }

         this.delayTicks--;
      }
   }
}
