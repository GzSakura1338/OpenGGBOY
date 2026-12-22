package me.ggboy.events.impl;

import me.ggboy.events.Event;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;
public class PlayerMotionEvent extends Event {
   public Vec3d vec;
   public Vec2f rotation;
   public Boolean onGroundOverride = null;
   public Vec2f prevRotation = null;

   public PlayerMotionEvent(Vec3d vec, Vec2f vec2) {
      this.vec = vec;
      this.rotation = vec2;
   }
}
