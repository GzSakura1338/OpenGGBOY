package me.ggboy.events.impl;

import me.ggboy.events.Event;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
public class EntityRotationVectorEvent extends Event {
   private static final EntityRotationVectorEvent entityRotationVectorEvent = new EntityRotationVectorEvent();
   public LivingEntity entity;
   public float pitch;
   public float yaw;

   public static EntityRotationVectorEvent create(LivingEntity entity, float f, float f2) {
      entityRotationVectorEvent.entity = entity;
      entityRotationVectorEvent.yaw = f;
      entityRotationVectorEvent.pitch = f2;
      entityRotationVectorEvent.setCancelled(false);
      return entityRotationVectorEvent;
   }

   private EntityRotationVectorEvent() {
   }

   public final Vec3d getRotationVector() {
      float f = this.pitch * (float) (Math.PI / 180.0);
      float f2 = -this.yaw * (float) (Math.PI / 180.0);
      float f3 = MathHelper.cos(f2);
      float f4 = MathHelper.sin(f2);
      float f5 = MathHelper.cos(f);
      float f6 = MathHelper.sin(f);
      return new Vec3d(f4 * f5, -f6, f3 * f5);
   }
}
