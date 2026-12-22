package me.ggboy.utils.world;

import me.ggboy.api.MinecraftAccess;
import net.minecraft.block.BlockState;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.fluid.Fluid;
import net.minecraft.fluid.Fluids;
import net.minecraft.util.math.BlockPos.Mutable;
import net.minecraft.world.GameMode;
public class WorldEntityChecks implements MinecraftAccess {
   public static boolean isAboveSolidBlock(Entity entity) {
      Mutable mutableCopy = entity.getBlockPos().mutableCopy();
      int i = 0;

      while (true) {
         BlockState state = mc.world.getBlockState(mutableCopy);
         if (state.blocksMovement()) {
            break;
         }

         Fluid fluid = state.getFluidState().getFluid();
         if (fluid != Fluids.WATER && fluid != Fluids.FLOWING_WATER) {
            mutableCopy.move(0, -1, 0);
            if (++i < 64) {
               continue;
            }
            break;
         }

         return true;
      }

      return false;
   }

   public static GameMode getGameMode(PlayerEntity player) {
      if (player == null) {
         return null;
      } else {
         PlayerListEntry playerListEntry = mc.getNetworkHandler().getPlayerListEntry(player.getUuid());
         return playerListEntry == null ? null : playerListEntry.getGameMode();
      }
   }
}
