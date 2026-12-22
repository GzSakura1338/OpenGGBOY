package me.ggboy.modules.player;

import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.PacketSendEvent;
import me.ggboy.events.impl.PlayerTickPostEvent;
import me.ggboy.mixins.accessors.PlayerMoveC2SPacketAccessor;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.settings.BooleanSetting;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
public class AntiHunger extends Module {
   public BooleanSetting ground = new BooleanSetting("Ground", "Modifies movement packets to decrease hunger consumption.", true);
   public BooleanSetting sprint = new BooleanSetting("Sprint", "Spoofs sprinting packets to decrease hunger consumption.", true);
   private boolean wasOnGround = false;
   private boolean pendingGroundPacket = false;

   public AntiHunger() {
      super("AntiHunger", "Reduces the amount of hunger consumption.", ModuleCategory.PLAYER);
      this.setDescription("反饥饿");
   }

   @EventHandler
   public void onPacketSend(PacketSendEvent event) {
      if (mc.player != null && mc.world != null) {
         if (this.pendingGroundPacket && event.getPacket() instanceof PlayerMoveC2SPacket) {
            this.pendingGroundPacket = false;
         } else if (!mc.player.hasVehicle() && !mc.player.isTouchingWater() && !mc.player.isSubmergedInWater()) {
            if (event.getPacket() instanceof PlayerMoveC2SPacket arg
               && this.ground.getValue()
               && mc.player.isOnGround()
               && mc.player.fallDistance <= 0.0
               && !mc.interactionManager.isBreakingBlock()) {
               ((PlayerMoveC2SPacketAccessor)arg).setOnGround(false);
            }

            if (event.getPacket() instanceof ClientCommandC2SPacket arg2 && this.sprint.getValue() && arg2.getMode() == Mode.START_SPRINTING) {
               event.setCancelled(true);
            }
         }
      }
   }

   @Override
   public void onEnable() {
      if (mc.player != null) {
         this.wasOnGround = mc.player.isOnGround();
      }
   }

   @EventHandler
   public void onPlayerTickPost(PlayerTickPostEvent event) {
      if (mc.player != null && mc.world != null) {
         if (mc.player.isOnGround() && !this.wasOnGround && this.ground.getValue()) {
            this.pendingGroundPacket = true;
         }

         this.wasOnGround = mc.player.isOnGround();
      }
   }
}
