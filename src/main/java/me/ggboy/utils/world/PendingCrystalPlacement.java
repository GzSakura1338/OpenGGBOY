package me.ggboy.utils.world;

import me.ggboy.modules.combat.GrimCrystalAura;
import me.ggboy.utils.math.Stopwatch;
import net.minecraft.util.math.BlockPos;
public class PendingCrystalPlacement {
   public BlockPos pos;
   public BlockPos basePos;
   public Stopwatch stopwatch;

   public PendingCrystalPlacement(GrimCrystalAura grimCrystalAura, BlockPos pos, BlockPos pos2, Stopwatch stopwatch) {
      this.pos = pos;
      this.basePos = pos2;
      this.stopwatch = stopwatch;
   }
}
