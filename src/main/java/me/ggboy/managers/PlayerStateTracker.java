package me.ggboy.managers;

import lombok.Generated;
import me.ggboy.GGBoyClient;
import me.ggboy.api.MinecraftAccess;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.PacketSendEvent;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
public class PlayerStateTracker implements MinecraftAccess {
   private double serverX;
   private double serverY;
   private double serverZ;
   private boolean serverOnGround;
   private boolean sneaking;
   private boolean sprinting;
   private int selectedSlot;

   public PlayerStateTracker() {
      GGBoyClient.EVENT_BUS.subscribe(this);
   }

   @Generated
   public boolean isSneaking() {
      return this.sneaking;
   }

   @Generated
   public double getServerX() {
      return this.serverX;
   }

   @Generated
   public double getServerY() {
      return this.serverY;
   }

   @EventHandler
   public void onPacketSend(PacketSendEvent event) {
      if (mc.player != null) {
         if (event.getPacket() instanceof PlayerMoveC2SPacket playerMoveC2SPacket) {
            if (playerMoveC2SPacket.changesPosition()) {
               double d = mc.player.getX();
               this.serverX = playerMoveC2SPacket.getX(d);
               this.serverY = playerMoveC2SPacket.getY(mc.player.getY());
               this.serverZ = playerMoveC2SPacket.getZ(mc.player.getZ());
            }

            this.serverOnGround = playerMoveC2SPacket.isOnGround();
         }

         if (event.getPacket() instanceof UpdateSelectedSlotC2SPacket updateSelectedSlotC2SPacket) {
            this.selectedSlot = updateSelectedSlotC2SPacket.getSelectedSlot();
         }

         if (event.getPacket() instanceof ClientCommandC2SPacket clientCommandC2SPacket) {
            switch (clientCommandC2SPacket.getMode()) {
               case START_SPRINTING:
                  this.sneaking = true;
                  break;
               case STOP_SPRINTING:
                  this.sneaking = false;
                  break;
               case PRESS_SHIFT_KEY:
                  this.sprinting = true;
                  break;
               case RELEASE_SHIFT_KEY:
                  this.sprinting = false;
            }
         }
      }
   }

   @Generated
   public double getServerZ() {
      return this.serverZ;
   }

   @Generated
   public boolean isServerOnGround() {
      return this.serverOnGround;
   }

   @Generated
   public boolean isSprinting() {
      return this.sprinting;
   }

   @Generated
   public int getSelectedSlot() {
      return this.selectedSlot;
   }
}
