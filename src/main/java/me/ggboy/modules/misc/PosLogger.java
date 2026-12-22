package me.ggboy.modules.misc;

import java.util.Iterator;
import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.NumberSetting;
import me.ggboy.utils.math.MillisTimer;
import me.ggboy.utils.world.WorldUtils;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
public class PosLogger extends Module {
   public NumberSetting delay = new NumberSetting("Delay", "", 1, 0, 5);
   public BooleanSetting showIDs = new BooleanSetting("ShowIDs", "", false);
   private final MillisTimer millisTimer = new MillisTimer();

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      if (!this.isOutOfWorld()) {
         PlayerEntity findNearestPlayer2 = this.findNearestPlayer();
         if (findNearestPlayer2 != null && this.millisTimer.hasElapsed(this.delay.getValue().intValue() * 1000)) {
            GGBoyClient.chatManager
               .sendMessage(
                  findNearestPlayer2.getName().getString()
                     + ", ["
                     + WorldUtils.getAxisSign(findNearestPlayer2.getMovementDirection())
                     + "], X:"
                     + findNearestPlayer2.getX()
                     + ", Y:"
                     + findNearestPlayer2.getY()
                     + ", Z:"
                     + findNearestPlayer2.getZ()
                     + ", Yaw: "
                     + findNearestPlayer2.getYaw()
                     + ", Pitch: "
                     + findNearestPlayer2.getPitch()
               );
            this.millisTimer.reset();
         }

         if (this.showIDs.getValue()) {
            for (Entity entity : mc.world.getEntities()) {
               entity.setCustomName(Text.literal(entity.getId() + ""));
               entity.setCustomNameVisible(true);
            }
         }
      }
   }

   public PosLogger() {
      super("PosLogger", "Logs the position of nearby players.", ModuleCategory.MISCELLANEOUS);
      this.setDescription("玩家坐标日志");
   }

   private PlayerEntity findNearestPlayer() {
      PlayerEntity player = null;
      Iterator iterator = mc.world.getPlayers().iterator();

      while (iterator.hasNext()) {
         PlayerEntity player2 = (PlayerEntity)iterator.next();
         if (player2 != mc.player && !player2.isDead() && !(mc.player.distanceTo(player2) > 12.0F)) {
            outerLoop:
            while (true) {
               player = player2;

               while (iterator.hasNext()) {
                  player2 = (PlayerEntity)iterator.next();
                  if (player2 != mc.player && !player2.isDead() && !(mc.player.distanceTo(player2) > 12.0F)) {
                     if (player == null) {
                        continue outerLoop;
                     }

                     if (mc.player.distanceTo(player2) < mc.player.distanceTo(player)) {
                        player = player2;
                     }
                  }
               }

               return player;
            }
         }
      }

      return player;
   }
}
