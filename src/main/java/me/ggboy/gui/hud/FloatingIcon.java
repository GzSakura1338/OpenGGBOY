package me.ggboy.gui.hud;

import java.awt.Color;
import lombok.Generated;
import me.ggboy.api.MinecraftAccess;
import me.ggboy.modules.modes.TeleportItem;
import me.ggboy.modules.visuals.Icons;
import me.ggboy.render.Render2DUtils;
import me.ggboy.render.anim.Animation;
import me.ggboy.render.anim.Easing;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Vec3d;
public class FloatingIcon {
   private final Vec3d vec;
   public final Animation animation;
   public final TeleportItem teleportItem;
   public final long createdAt;
   public final Icons iconsModule;

   @Generated
   public Animation getAnimation() {
      return this.animation;
   }

   @Generated
   public Vec3d getVec() {
      return this.vec;
   }

   public FloatingIcon(Icons icons, Vec3d vec, TeleportItem teleportItem) {
      this.iconsModule = icons;
      this.vec = vec;
      this.animation = new Animation(0.0F, 1.0F, 600, Easing.EASE_IN_OUT_ELASTIC);
      this.teleportItem = teleportItem;
      this.createdAt = System.currentTimeMillis();
   }

   @Generated
   public TeleportItem getTeleportItem() {
      return this.teleportItem;
   }

   public void render(MatrixStack matrices, float f, Runnable task, Color color) {
      float f2 = this.animation.animateTo(f);
      float f3 = (float)Math.sqrt(
         MinecraftAccess.mc.getEntityRenderDispatcher().camera.getPos().squaredDistanceTo(this.vec.x, this.vec.y, this.vec.z)
      );
      float f4 = 0.0018F + this.iconsModule.scale.getValue().floatValue() / 10000.0F * f3;
      if (f3 <= 4.0) {
         f4 = 0.0245F;
      }

      Vec3d vec = new Vec3d(
         this.vec.x - MinecraftAccess.mc.getEntityRenderDispatcher().camera.getPos().x,
         this.vec.y - MinecraftAccess.mc.getEntityRenderDispatcher().camera.getPos().y,
         this.vec.z - MinecraftAccess.mc.getEntityRenderDispatcher().camera.getPos().z
      );
      matrices.push();
      matrices.translate(vec.x, vec.y, vec.z);
      matrices.multiply(MinecraftAccess.mc.getEntityRenderDispatcher().getRotation());
      matrices.scale(f4, -f4, f4);
      matrices.scale(f2, f2, 1.0F);
      Render2DUtils.drawCircle(matrices, 0.0F, 0.0F, 12.0F, new Color(0, 0, 0, 100));
      Render2DUtils.drawCircle(matrices, 0.0F, 0.0F, 10.0F, color);
      task.run();
      matrices.pop();
   }

   @Generated
   public long getCreatedAt() {
      return this.createdAt;
   }
}
