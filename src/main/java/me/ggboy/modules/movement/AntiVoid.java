package me.ggboy.modules.movement;

import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.PlayerMoveEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndOnGround;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
public class AntiVoid extends Module {
   @EventHandler
   public void onPlayerMove(PlayerMoveEvent event) {
      if (mc.player != null && mc.world != null) {
         if (this.isAboveVoid()) {
            boolean flag = true;
            event.setCancelled(flag);
            event.setMovement(new Vec3d(event.getMovement().x, 0.0, event.getMovement().z));
            mc.getNetworkHandler()
               .sendPacket(
                  new PositionAndOnGround(mc.player.getX(), mc.player.getY(), mc.player.getZ(), true, mc.player.horizontalCollision)
               );
         }
      }
   }

   public AntiVoid() {
      super("AntiVoid", "Prevents you from falling into the void.", ModuleCategory.MOVEMENT);
      this.setDescription("防虚空");
   }

   private boolean isAboveVoid() {
      for (int i = (int)mc.player.getY(); i >= -64; i--) {
         if (!mc.world.isAir(BlockPos.ofFloored(mc.player.getX(), i, mc.player.getZ()))) {
            return false;
         }
      }

      return mc.player.fallDistance > 0.0F;
   }
}
