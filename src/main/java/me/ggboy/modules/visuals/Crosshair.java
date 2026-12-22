package me.ggboy.modules.visuals;

import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.Render2DEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.render.Render2DUtils;
import me.ggboy.render.color.ColorUtil;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.ColorSetting;
import me.ggboy.settings.NumberSetting;
import me.ggboy.utils.player.MovementUtils;
import net.minecraft.client.util.math.MatrixStack;
public class Crosshair extends Module {
   public NumberSetting width = new NumberSetting("Width", "The width of the crosshair.", 1.5F, 0.0F, 5.0F);
   public NumberSetting height = new NumberSetting("Height", "The height of the crosshair.", 4.0F, 0.0F, 10.0F);
   public NumberSetting gap = new NumberSetting("Gap", "The gap of the crosshair.", 2.0F, 0.0F, 10.0F);
   public BooleanSetting dynamic = new BooleanSetting("Dynamic", "Makes the crosshair dynamic.", false);
   public BooleanSetting outline = new BooleanSetting("Outline", "Whether or not to render an outline for the crosshair.", true);
   public ColorSetting color = new ColorSetting("Color", "The color used for the rendering.", ColorUtil.getLightBlue());

   public Crosshair() {
      super("Crosshair", "Renders a custom crosshair.", ModuleCategory.VISUALS);
      String s = "准星";
      this.setDescription(s);
   }

   @EventHandler
   public void onRender2D(Render2DEvent event) {
      if (!this.isOutOfWorld()) {
         MatrixStack matrices = event.getMatrices();
         float f = mc.getWindow().getScaledWidth() / 2.0F;
         float f2 = mc.getWindow().getScaledHeight() / 2.0F;
         float f3 = this.width.getValue().floatValue() / 2.0F;
         float f4 = this.height.getValue().floatValue();
         float f5 = this.gap.getValue().floatValue() + (this.shouldExpand() ? 2 : 0);
         Render2DUtils.fillRect(matrices, f - f3, f2 - f4 - f5, f + f3, f2 - f5, this.color.getColor());
         Render2DUtils.fillRect(matrices, f + f5, f2 - f3, f + f4 + f5, f2 + f3, this.color.getColor());
         Render2DUtils.fillRect(matrices, f - f3, f2 + f5, f + f3, f2 + f4 + f5, this.color.getColor());
         Render2DUtils.fillRect(matrices, f - f4 - f5, f2 - f3, f - f5, f2 + f3, this.color.getColor());
         if (this.outline.getValue()) {
            Render2DUtils.drawVerticalLine(matrices, f - f3, f2 - f4 - f5, f + f3, f2 - f5, java.awt.Color.BLACK);
            Render2DUtils.drawVerticalLine(matrices, f + f5, f2 - f3, f + f4 + f5, f2 + f3, java.awt.Color.BLACK);
            Render2DUtils.drawVerticalLine(matrices, f - f3, f2 + f5, f + f3, f2 + f4 + f5, java.awt.Color.BLACK);
            Render2DUtils.drawVerticalLine(matrices, f - f4 - f5, f2 - f3, f - f5, f2 + f3, java.awt.Color.BLACK);
         }
      }
   }

   private boolean shouldExpand() {
      return (mc.player.isSneaking() || MovementUtils.isMoving() || !mc.player.isOnGround()) && this.dynamic.getValue();
   }
}
