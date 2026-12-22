package me.ggboy.utils.player;

import me.ggboy.api.MinecraftAccess;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
public class Rotation implements MinecraftAccess {
   public float yaw;
   public float pitch;
   public int priority = 0;
   public int secondaryPriority = 100;

   public void setYaw(float f) {
      this.yaw = f;
   }

   public Rotation(Vec3d vec) {
      float[] floats = this.calcYawPitch(mc.player.getPos().add(0.0, mc.player.getEyeHeight(mc.player.getPose()), 0.0), vec);
      this.yaw = floats[0];
      this.pitch = floats[1];
   }

   public Rotation setSecondaryPriority(int i) {
      this.secondaryPriority = i;
      return this;
   }

   public Rotation(float f, float f2) {
      this.yaw = f;
      this.pitch = f2;
   }

   public float getYaw() {
      return this.yaw;
   }

   public Rotation setPriority(int i) {
      this.priority = i;
      return this;
   }

   public float getPitch() {
      return this.pitch;
   }

   public void setPitch(float f) {
      this.pitch = f;
   }

   private float[] calcYawPitch(Object obj, Object obj2) {
      double d = ((Vec3d)obj2).x - ((Vec3d)obj).x;
      double d2 = ((Vec3d)obj2).y - ((Vec3d)obj).y;
      double d3 = ((Vec3d)obj2).z - ((Vec3d)obj).z;
      double d4 = Math.sqrt(d * d + d3 * d3);
      float f = (float)Math.toDegrees(Math.atan2(d3, d)) - 90.0F;
      float f2 = (float)(-Math.toDegrees(Math.atan2(d2, d4)));
      return new float[]{MathHelper.wrapDegrees(f), MathHelper.wrapDegrees(f2)};
   }

   public int getSecondaryPriority() {
      return this.secondaryPriority;
   }

   public int getPriority() {
      return this.priority;
   }
}
