package me.ggboy.utils.world;

import fi.dy.masa.litematica.world.WorldSchematic;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
public class SchematicBlockState {
   public final World world;
   public final WorldSchematic schematic;
   public final BlockPos blockPos;
   public final BlockState targetState;
   public final BlockState currentState;

   public SchematicBlockState offset(Direction direction) {
      return new SchematicBlockState(this.world, this.schematic, this.blockPos.offset(direction));
   }

   public SchematicBlockState(World world, WorldSchematic worldSchematic, BlockPos pos) {
      this.world = world;
      this.schematic = worldSchematic;
      this.blockPos = pos;
      this.targetState = worldSchematic.getBlockState(pos);
      this.currentState = world.getBlockState(pos);
   }

   public String toString() {
      return "SchematicBlockState{world="
         + this.world
         + ", schematic="
         + this.schematic
         + ", blockPos="
         + this.blockPos
         + ", targetState="
         + this.targetState
         + ", currentState="
         + this.currentState
         + "}";
   }
}
