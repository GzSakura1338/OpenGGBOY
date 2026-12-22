package me.ggboy.modules.player;

import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.PacketSendEvent;
import me.ggboy.events.impl.ScreenOpenedEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket;
public class XCarry extends Module {
   public Screen screen = null;
   public int syncId = -1;

   @EventHandler
   public void onScreenOpened(ScreenOpenedEvent event) {
      if (this.isInWorld()) {
         if (event.screen instanceof InventoryScreen) {
            this.syncId = mc.player.currentScreenHandler.syncId;
         }
      }
   }

   public XCarry() {
      super("XCarry", "Allows you to carry items in your crafting slots.", ModuleCategory.PLAYER);
      this.setDescription("背包携带");
   }

   @EventHandler
   public void onPacketSend(PacketSendEvent event) {
      if (this.isInWorld()) {
         if (event.getPacket() instanceof CloseHandledScreenC2SPacket arg && arg.getSyncId() == this.syncId) {
            event.setCancelled(true);
         }
      }
   }
}
