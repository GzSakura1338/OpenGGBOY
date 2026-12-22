package me.ggboy.modules.combat;

import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.events.impl.DisconnectEvent;
import me.ggboy.events.impl.PacketReceiveEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.BooleanVisibility;
import me.ggboy.settings.NumberSetting;
import net.minecraft.client.gui.screen.DownloadingTerrainScreen;
import net.minecraft.item.Items;
import net.minecraft.network.packet.s2c.common.DisconnectS2CPacket;
import net.minecraft.network.packet.s2c.play.HealthUpdateS2CPacket;
import net.minecraft.text.Text;
public class AutoLog extends Module {
   public BooleanSetting healthCheck = new BooleanSetting("HealthCheck", "Checks if you are at a specific health to log out.", false);
   public NumberSetting health = new NumberSetting("Health", "The health the player must be at to log out.", new BooleanVisibility(this.healthCheck, true), 10, 0, 20);
   public BooleanSetting totemCheck = new BooleanSetting("TotemCheck", "Checks if you ran out of totems to be able to log out.", true);
   public NumberSetting totems = new NumberSetting(
      "Totems", "The amount of totems to have in your inventory to log out.", new BooleanVisibility(this.totemCheck, true), 2, 0, 9
   );
   public BooleanSetting selfDisable = new BooleanSetting("SelfDisable", "Toggles off the module after logging out.", true);
   public BooleanSetting envCheck = new BooleanSetting("EnvCheck", "防止登陆服退出.", true);
   private boolean disconnected = false;

   @Override
   public void onEnable() {
      this.disconnected = false;
   }

   @Override
   public void onDisable() {
      this.disconnected = false;
   }

   @EventHandler
   public void onPacketReceive(PacketReceiveEvent event) {
      if (event.getPacket() instanceof HealthUpdateS2CPacket arg && this.envCheck.getValue()) {
         this.disconnected = true;
      }
   }

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      if (!this.isOutOfWorld()) {
         if (!this.disconnected && (mc.player.isGliding() || mc.player.isOnFire() || mc.player.isInLava())) {
            this.disconnected = true;
         }

         if (!this.envCheck.getValue() || this.disconnected) {
            if (!(mc.currentScreen instanceof DownloadingTerrainScreen)) {
               int i = mc.player.getInventory().count(Items.TOTEM_OF_UNDYING);
               if (this.healthCheck.getValue() && mc.player.getHealth() <= this.health.getValue().intValue()) {
                  mc.getNetworkHandler()
                     .onDisconnect(new DisconnectS2CPacket(Text.literal("Health was lower than or equal to " + this.health.getValue().intValue() + ".")));
                  if (this.selfDisable.getValue()) {
                     this.setEnabled(false);
                  }
               }

               if (this.totemCheck.getValue() && i <= this.totems.getValue().intValue()) {
                  mc.getNetworkHandler().onDisconnect(new DisconnectS2CPacket(Text.literal("Couldn't find totems in your inventory.")));
                  if (this.selfDisable.getValue()) {
                     this.setEnabled(false);
                  }
               }
            }
         }
      }
   }

   @EventHandler
   public void onDisconnect(DisconnectEvent event) {
      if (this.selfDisable.getValue()) {
         this.setEnabled(false);
      }
   }

   public AutoLog() {
      super("AutoLog", "Logs out automatically to avoid dying.", ModuleCategory.COMBAT);
      this.setDescription("自动登出");
   }
}
