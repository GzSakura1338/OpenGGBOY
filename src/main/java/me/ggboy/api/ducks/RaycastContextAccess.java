package me.ggboy.api.ducks;

import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
public interface RaycastContextAccess {
   void set(Vec3d vec, Vec3d vec2, ShapeType shapeType, FluidHandling fluidHandling, Entity entity);
}
