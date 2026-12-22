package me.ggboy.render;

import java.awt.Color;
import me.ggboy.events.impl.Render3DEvent;
import net.minecraft.util.math.BlockPos.Mutable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
public class BlockBox {
   public Mutable pos = new Mutable();
   public Color color;
   public Color outlineColor;
   public RenderMode renderMode;
   public int fadeDuration;
   public int ticksRemaining;
   public int totalTicks;
   public boolean shrink;
   public boolean fadeAlpha;

   public void tick() {
      this.ticksRemaining--;
   }

   public BlockBox set(BlockPos pos, Color color, Color color2, RenderMode renderMode, int i, int i2, boolean flag, boolean flag2) {
      this.pos.set(pos);
      this.color = color;
      this.outlineColor = color2;
      this.renderMode = renderMode;
      this.fadeDuration = i;
      this.shrink = flag;
      this.fadeAlpha = flag2;
      this.ticksRemaining = i2;
      this.totalTicks = i2;
      return this;
   }

   public void render(Render3DEvent event) {
      int i = this.color.getAlpha();
      int i2 = this.outlineColor.getAlpha();
      double d = this.pos.getX();
      double d2 = this.pos.getY();
      double d3 = this.pos.getZ();
      double d4 = this.pos.getX() + 1;
      double d5 = this.pos.getY() + 1;
      double d6 = this.pos.getZ() + 1;
      double d7 = (double)(this.ticksRemaining - event.getTickDelta()) / this.totalTicks;
      if (this.shrink) {
         this.color = new Color(this.color.getRed(), this.color.getGreen(), this.color.getBlue(), (int)(this.color.getAlpha() * d7));
         this.outlineColor = new Color(this.outlineColor.getRed(), this.outlineColor.getGreen(), this.outlineColor.getBlue(), (int)(this.outlineColor.getAlpha() * d7));
      }

      if (this.fadeAlpha) {
         d += d7;
         d2 += d7;
         d3 += d7;
         d4 -= d7;
         d5 -= d7;
         d6 -= d7;
      }

      if (this.renderMode.hasLines()) {
         RenderUtils.queueBoxOutline(event.getMatrices(), new Box(d, d2, d3, d4, d5, d6), this.outlineColor);
      }

      if (this.renderMode.hasSides()) {
         RenderUtils.queueFilledBox(event.getMatrices(), new Box(d, d2, d3, d4, d5, d6), this.color);
      }

      this.color = new Color(this.color.getRed(), this.color.getGreen(), this.color.getBlue(), i);
      this.outlineColor = new Color(this.outlineColor.getRed(), this.outlineColor.getGreen(), this.outlineColor.getBlue(), i2);
   }
}
