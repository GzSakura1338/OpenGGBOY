package me.ggboy.mixins.world;

import me.ggboy.GGBoyClient;
import me.ggboy.api.MinecraftAccess;
import me.ggboy.modules.movement.NoSlow;
import net.minecraft.block.BlockState;
import net.minecraft.block.SlimeBlock;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(SlimeBlock.class)
public class SlimeBlockMixin implements MinecraftAccess {
   @Inject(method = "onSteppedOn", at = @At("HEAD"), cancellable = true)
   private void onSteppedOn(World world, BlockPos pos, BlockState state, Entity entity, CallbackInfo info) {
      if (entity == mc.player
         && ((NoSlow)GGBoyClient.moduleManager.getModule(NoSlow.class)).isEnabled()
         && ((NoSlow)GGBoyClient.moduleManager.getModule(NoSlow.class)).slimeBlocks.getValue()) {
         info.cancel();
      }
   }
}
