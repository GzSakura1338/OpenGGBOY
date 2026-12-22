package me.ggboy.mixins.world;

import me.ggboy.GGBoyClient;
import me.ggboy.api.MinecraftAccess;
import me.ggboy.modules.movement.FastWeb;
import net.minecraft.block.BlockState;
import net.minecraft.block.CobwebBlock;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(CobwebBlock.class)
public class CobwebBlockMixin implements MinecraftAccess {
   @Inject(method = "onEntityCollision", at = @At("HEAD"), cancellable = true)
   private void onEntityCollision(BlockState state, World world, BlockPos pos, Entity entity, CallbackInfo info) {
      if (((FastWeb)GGBoyClient.moduleManager.getModule(FastWeb.class)).isEnabled() && entity == mc.player) {
         if (((FastWeb)GGBoyClient.moduleManager.getModule(FastWeb.class)).sneak.getValue() && !mc.player.isSneaking()) {
            return;
         }

         if (((FastWeb)GGBoyClient.moduleManager.getModule(FastWeb.class)).pauseOnFly.getValue() && mc.player.isGliding()) {
            return;
         }

         if (((FastWeb)GGBoyClient.moduleManager.getModule(FastWeb.class)).mode.getValue().equalsIgnoreCase("Ignore")) {
            entity.onLanding();
            info.cancel();
         }

         if (((FastWeb)GGBoyClient.moduleManager.getModule(FastWeb.class)).mode.getValue().equalsIgnoreCase("Strong")) {
            entity.slowMovement(
               state,
               new Vec3d(
                  ((FastWeb)GGBoyClient.moduleManager.getModule(FastWeb.class)).horizontal.getValue().doubleValue(),
                  ((FastWeb)GGBoyClient.moduleManager.getModule(FastWeb.class)).vertical.getValue().doubleValue(),
                  ((FastWeb)GGBoyClient.moduleManager.getModule(FastWeb.class)).horizontal.getValue().doubleValue()
               )
            );
            info.cancel();
         }
      }
   }
}
