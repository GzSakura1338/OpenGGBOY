package me.ggboy.modules.misc;

import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.PacketReceiveEvent;
import me.ggboy.events.impl.Render2DEvent;
import me.ggboy.managers.FontManager;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.render.color.ColorUtil;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.ColorSetting;
import me.ggboy.utils.math.MathUtils;
import me.ggboy.utils.math.MillisTimer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.util.math.Vec3d;
public class LagNotify extends Module {
   public BooleanSetting server = new BooleanSetting("Server", "Notifies you when the server stops responding.", true);
   public BooleanSetting lagback = new BooleanSetting("Lagback", "Notifies you when you lagback.", true);
   public ColorSetting color = new ColorSetting("Color", "The color of the notification text.", ColorUtil.getLightBlue120());
   public Vec3d vec = null;
   public double lastLagDistance;
   public long lastLagTime = System.currentTimeMillis();

   @EventHandler
   public void onRender2D(Render2DEvent event) {
      if (!this.isOutOfWorld()) {
         FontManager fontManager;
         DrawContext context;
         String s2;
         int i;
         int i2;
         int i3;
         label34: {
            int i4 = mc.getWindow().getScaledWidth() / 2;
            int i5 = mc.getWindow().getScaledHeight() / 4;
            if (this.server.getValue()) {
               MillisTimer packetTimer = GGBoyClient.serverTracker.getPacketTimer();
               Integer integer = 1000;
               if (packetTimer.hasElapsed(integer)) {
                  String s3 = "Detected server not responding for "
                     + MathUtils.round((float)GGBoyClient.serverTracker.getPacketTimer().getElapsedMs() / 1000.0F, 1)
                     + "s.";
                  GGBoyClient.fontManager
                     .drawString(
                        event.getContext(),
                        s3,
                        i4 - GGBoyClient.fontManager.getStringWidth(s3) / 2,
                        i5 - GGBoyClient.fontManager.getFontHeight(),
                        this.color.getColor()
                     );
                  if (!this.lagback.getValue() || System.currentTimeMillis() - this.lastLagTime >= 3000L) {
                     return;
                  }

                  s3 = "Detected lagback of "
                     + MathUtils.round(this.lastLagDistance, 1)
                     + " blocks "
                     + MathUtils.round((float)(System.currentTimeMillis() - this.lastLagTime) / 1000.0F, 1)
                     + "s.";
                  fontManager = GGBoyClient.fontManager;
                  context = event.getContext();
                  s2 = s3;
                  i = i4 - GGBoyClient.fontManager.getStringWidth(s3) / 2;
                  i2 = i5 - GGBoyClient.fontManager.getFontHeight();
                  i3 = GGBoyClient.fontManager.getFontHeight();
                  break label34;
               }
            }

            if (!this.lagback.getValue() || System.currentTimeMillis() - this.lastLagTime >= 3000L) {
               return;
            }

            String s4 = "Detected lagback of "
               + MathUtils.round(this.lastLagDistance, 1)
               + " blocks "
               + MathUtils.round((float)(System.currentTimeMillis() - this.lastLagTime) / 1000.0F, 1)
               + "s.";
            fontManager = GGBoyClient.fontManager;
            context = event.getContext();
            s2 = s4;
            i = i4 - GGBoyClient.fontManager.getStringWidth(s4) / 2;
            i2 = i5 - GGBoyClient.fontManager.getFontHeight();
            i3 = 0;
         }

         i2 += i3;
         java.awt.Color color = this.color.getColor();
         int i6 = i2;
         int i7 = i;
         String s5 = s2;
         DrawContext context2 = context;
         fontManager.drawString(context2, s5, i7, i6, color);
      }
   }

   @EventHandler
   public void onPacketReceive(PacketReceiveEvent event) {
      if (!this.isOutOfWorld()) {
         if (event.getPacket() instanceof PlayerPositionLookS2CPacket playerPositionLookS2CPacket) {
            this.vec = new Vec3d(playerPositionLookS2CPacket.change().position().getX(), playerPositionLookS2CPacket.change().position().getY(), playerPositionLookS2CPacket.change().position().getZ());
            this.lastLagDistance = mc.player.getPos().distanceTo(this.vec);
            this.lastLagTime = System.currentTimeMillis();
         }
      }
   }

   public LagNotify() {
      super("LagNotify", "Notifies you when you lag.", ModuleCategory.MISCELLANEOUS);
   }
}
