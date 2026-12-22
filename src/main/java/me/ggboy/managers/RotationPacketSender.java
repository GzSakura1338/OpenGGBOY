package me.ggboy.managers;

import me.ggboy.GGBoyClient;
import me.ggboy.api.MinecraftAccess;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.utils.math.Stopwatch;
import me.ggboy.utils.player.Rotation;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.Full;
public class RotationPacketSender implements MinecraftAccess {
   public float lastYaw;
   public float lastPitch;
   public Rotation rotation = null;
   public Rotation pendingRotation = new Rotation(0.0F, 0.0F);
   public Rotation lastSentRotation = new Rotation(0.0F, 0.0F);
   public Stopwatch stopwatch = new Stopwatch();
   public static float targetYaw;
   public static float targetPitch;
   public static int ticksSinceUpdate;

   public static void setTargetAngles(double d, double d2) {
      targetYaw = (float)d;
      targetPitch = (float)d2;
      ticksSinceUpdate = 0;
   }

   public void syncRotation() {
      mc.player
         .networkHandler
         .sendPacket(
            new Full(
               mc.player.getX(),
               mc.player.getY(),
               mc.player.getZ(),
               mc.player.getYaw(),
               mc.player.getPitch(),
               mc.player.isOnGround(),
               mc.player.horizontalCollision
            )
         );
      this.rotation = null;
   }

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      ticksSinceUpdate++;
   }

   public RotationPacketSender() {
      GGBoyClient.EVENT_BUS.subscribe(this);
   }

   public boolean sendRotation(Rotation rotation) {
      if (this.rotation != null && this.rotation.getPriority() > rotation.getPriority()) {
         return false;
      } else {
         this.rotation = rotation;
         this.stopwatch.reset();
         mc.player
            .networkHandler
            .sendPacket(
               new Full(
                  mc.player.getX(),
                  mc.player.getY(),
                  mc.player.getZ(),
                  rotation.getYaw(),
                  rotation.getPitch(),
                  mc.player.isOnGround(),
                  mc.player.horizontalCollision
               )
            );
         double d = rotation.getYaw();
         double d2 = rotation.getPitch();
         double d3 = d;
         targetYaw = (float)d3;
         targetPitch = (float)d2;
         ticksSinceUpdate = 0;
         return true;
      }
   }
}
