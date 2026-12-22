package me.ggboy.render;

import lombok.Generated;
import me.ggboy.GGBoyClient;
import me.ggboy.modules.core.Renders;
import me.ggboy.render.anim.AnimationUtils;
import me.ggboy.render.anim.Easing;
import net.minecraft.util.math.BlockPos;
public class FadingBox {
   private BlockPos pos;
   private long createdAt;

   @Generated
   public long getCreatedAt() {
      return this.createdAt;
   }

   public float getAlphaProgress() {
      return AnimationUtils.ease(
         1.0F - AnimationUtils.getProgress(this.createdAt, ((Renders)GGBoyClient.moduleManager.getModule(Renders.class)).duration.getValue().intValue()),
         Easing.EASE_IN_CUBIC
      );
   }

   public FadingBox(BlockPos pos) {
      this.pos = pos;
      this.createdAt = System.currentTimeMillis();
   }

   public boolean equals(Object obj) {
      return obj instanceof FadingBox ? ((FadingBox)obj).pos.equals(this.pos) : false;
   }

   @Generated
   public void setCreatedAt(long l) {
      this.createdAt = l;
   }

   @Generated
   public void setPos(BlockPos pos) {
      this.pos = pos;
   }

   @Generated
   public BlockPos getPos() {
      return this.pos;
   }
}
