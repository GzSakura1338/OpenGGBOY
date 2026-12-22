package me.ggboy.modules.misc;

import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.PacketReceiveEvent;
import me.ggboy.managers.ChatManager;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.settings.StringSetting;
import me.ggboy.utils.math.MillisTimer;
import net.minecraft.network.packet.s2c.play.GameMessageS2CPacket;
public class AutoLogin extends Module {
   public StringSetting password = new StringSetting("Password", "The password to use when logging in.", "password");
   private final MillisTimer millisTimer = new MillisTimer();

   @EventHandler
   public void onPacketReceive(PacketReceiveEvent event) {
      if (!this.isOutOfWorld() && this.millisTimer.hasElapsed(10000)) {
         if (event.getPacket() instanceof GameMessageS2CPacket gameMessageS2CPacket) {
            String toLowerCase = gameMessageS2CPacket.content().getString().toLowerCase();
            if (toLowerCase.contains("/register")) {
               mc.getNetworkHandler().sendChatCommand("register " + this.password.getValue() + " " + this.password.getValue());
               ChatManager chatManager = GGBoyClient.chatManager;
               String name = this.getName();
               chatManager.addTaggedMessage("Registered successfully.", name);
               this.millisTimer.reset();
            } else if (toLowerCase.contains("/login")) {
               mc.getNetworkHandler().sendChatCommand("login " + this.password.getValue());
               GGBoyClient.chatManager.addTaggedMessage("Logged in as " + mc.getSession().getUsername() + ".", this.getName());
               this.millisTimer.reset();
            }
         }
      }
   }

   public AutoLogin() {
      super("AutoLogin", "Automatically logs in on cracked servers.", ModuleCategory.MISCELLANEOUS);
      this.setDescription("自动登录");
   }
}
