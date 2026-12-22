package me.ggboy.mixins.world;

import me.ggboy.api.ducks.RaycastContextAccess;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import net.minecraft.world.RaycastContext;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
@Mixin(RaycastContext.class)
public abstract class RaycastContextMixin implements RaycastContextAccess {
   @Shadow
   @Final
   @Mutable
   private Vec3d start;
   @Shadow
   @Final
   @Mutable
   private Vec3d end;
   @Shadow
   @Final
   @Mutable
   private ShapeType shapeType;
   @Shadow
   @Final
   @Mutable
   private FluidHandling fluid;
   @Shadow
   @Final
   @Mutable
   private ShapeContext shapeContext;

   @Override
   public void set(Vec3d start, Vec3d end, ShapeType shapeType, FluidHandling fluidHandling, Entity entity) {
      this.start = start;
      this.end = end;
      this.shapeType = shapeType;
      this.fluid = fluidHandling;
      this.shapeContext = ShapeContext.of(entity);
   }
}
