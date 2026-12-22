package me.ggboy.modules.player;

import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.PacketSendEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
public class PacketEat extends Module {
   @EventHandler
   public void onPacketSend(PacketSendEvent event) {
      if (event.getPacket() instanceof PlayerActionC2SPacket arg && arg.getAction() == Action.RELEASE_USE_ITEM) {
         event.setCancelled(true);
      }
   }

   public PacketEat() {
      super("PacketEat", "发包进食", ModuleCategory.PLAYER);
      String s = "发包进食";
      this.setDescription(s);
   }
}
