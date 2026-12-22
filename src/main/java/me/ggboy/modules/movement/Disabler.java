package me.ggboy.modules.movement;

import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.PacketSendEvent;
import me.ggboy.mixins.accessors.PlayerMoveC2SPacketAccessor;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.utils.network.PacketUtils;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.Full;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.LookAndOnGround;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
public class Disabler extends Module {
   public Disabler() {
      super("Disabler", "Disables Grim.", ModuleCategory.MOVEMENT);
   }

   @EventHandler
   public void onPacketSend(PacketSendEvent event) {
      if (event.getPacket() instanceof PlayerMoveC2SPacket playerMoveC2SPacket) {
         if (playerMoveC2SPacket.changesLook()) {
            if (playerMoveC2SPacket.changesPosition()) {
               double d = mc.player.getX();
               PacketUtils.sendPacket(
                  new Full(
                     playerMoveC2SPacket.getX(d),
                     playerMoveC2SPacket.getY(mc.player.getY()),
                     playerMoveC2SPacket.getZ(mc.player.getZ()),
                     playerMoveC2SPacket.getYaw(mc.player.getYaw()) + 1.1813401E7F,
                     playerMoveC2SPacket.getPitch(mc.player.getPitch()),
                     playerMoveC2SPacket.isOnGround(),
                     playerMoveC2SPacket.horizontalCollision()
                  )
               );
            } else {
               PacketUtils.sendPacket(
                  new LookAndOnGround(
                     playerMoveC2SPacket.getYaw(mc.player.getYaw()) + 1.1813401E7F,
                     playerMoveC2SPacket.getPitch(mc.player.getPitch()),
                     playerMoveC2SPacket.isOnGround(),
                     playerMoveC2SPacket.horizontalCollision()
                  )
               );
            }

            PlayerMoveC2SPacketAccessor playerMoveC2SPacketAccessor = (PlayerMoveC2SPacketAccessor)playerMoveC2SPacket;
            float f = mc.player.getYaw();
            playerMoveC2SPacketAccessor.setYaw(playerMoveC2SPacket.getYaw(f) + 1.18134E7F);
         } else if (playerMoveC2SPacket.changesPosition()) {
            double d2 = playerMoveC2SPacket.getX(mc.player.getX());
            double d3 = playerMoveC2SPacket.getY(mc.player.getY());
            double d4 = playerMoveC2SPacket.getZ(mc.player.getZ());
            float f2 = playerMoveC2SPacket.getYaw(mc.player.getYaw()) + 1.1813401E7F;
            float f3 = mc.player.getPitch();
            PacketUtils.sendPacket(new Full(d2, d3, d4, f2, playerMoveC2SPacket.getPitch(f3), playerMoveC2SPacket.isOnGround(), playerMoveC2SPacket.horizontalCollision()));
            PacketUtils.sendPacket(
               new Full(
                  playerMoveC2SPacket.getX(mc.player.getX()),
                  playerMoveC2SPacket.getY(mc.player.getY()),
                  playerMoveC2SPacket.getZ(mc.player.getZ()),
                  playerMoveC2SPacket.getYaw(mc.player.getYaw()) + 1.18134E7F,
                  playerMoveC2SPacket.getPitch(mc.player.getPitch()),
                  playerMoveC2SPacket.isOnGround(),
                  playerMoveC2SPacket.horizontalCollision()
               )
            );
            event.setCancelled(true);
         } else {
            float f4 = mc.player.getYaw();
            float f5 = playerMoveC2SPacket.getYaw(f4) + 1.1813401E7F;
            float f6 = mc.player.getPitch();
            PacketUtils.sendPacket(new LookAndOnGround(f5, playerMoveC2SPacket.getPitch(f6), playerMoveC2SPacket.isOnGround(), playerMoveC2SPacket.horizontalCollision()));
            PacketUtils.sendPacket(
               new LookAndOnGround(
                  playerMoveC2SPacket.getYaw(mc.player.getYaw()) + 1.18134E7F, playerMoveC2SPacket.getPitch(mc.player.getPitch()), playerMoveC2SPacket.isOnGround(), playerMoveC2SPacket.horizontalCollision()
               )
            );
            event.setCancelled(true);
         }
      }
   }
}
