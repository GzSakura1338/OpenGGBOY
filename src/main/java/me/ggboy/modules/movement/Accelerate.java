package me.ggboy.modules.movement;

import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.PlayerMoveEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.utils.player.MovementUtils;
import net.minecraft.block.Blocks;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import org.joml.Vector2d;
public class Accelerate extends Module {
   public BooleanSetting air = new BooleanSetting("Air", "Increases your speed while off ground.", true);
   public BooleanSetting speedInWater = new BooleanSetting("SpeedInWater", "Increases your speed while in water.", false);

   public Accelerate() {
      super("Accelerate", "Gives you more precise movement instantly.", ModuleCategory.MOVEMENT);
      this.setDescription("灵活移动");
   }

   @EventHandler
   public void onPlayerMove(PlayerMoveEvent event) {
      if (!this.isOutOfWorld()) {
         Class<HoleSnap> classValue = HoleSnap.class;
         if ((!((HoleSnap)GGBoyClient.moduleManager.getModule(classValue)).isEnabled() || ((HoleSnap)GGBoyClient.moduleManager.getModule(HoleSnap.class)).box == null)
            && !((Speed)GGBoyClient.moduleManager.getModule(Speed.class)).isEnabled()) {
            if (!(mc.player.fallDistance >= 5.0F) && !mc.player.isSneaking() && !mc.player.isClimbing()) {
               ClientWorld world = mc.world;
               BlockPos blockPos = mc.player.getBlockPos();
               if (world.getBlockState(blockPos).getBlock() != Blocks.COBWEB && !mc.player.getAbilities().flying && !mc.player.isGliding()) {
                  if (!mc.player.isOnGround() && !this.air.getValue()) {
                     return;
                  }

                  if ((mc.player.isTouchingWater() || mc.player.isInLava()) && !this.speedInWater.getValue()) {
                     return;
                  }

                  Vector2d vector2d = MovementUtils.getDirectionalInput(MovementUtils.applySpeedEffects(0.2873));
                  Vec3d vec = new Vec3d(vector2d.x, event.getMovement().getY(), event.getMovement().getZ());
                  event.setMovement(vec);
                  event.setMovement(new Vec3d(event.getMovement().getX(), event.getMovement().getY(), vector2d.y));
                  event.setCancelled(true);
                  return;
               }
            }

            return;
         }
      }
   }
}
