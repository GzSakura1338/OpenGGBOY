package me.ggboy.modules.visuals;

import java.util.Iterator;
import java.util.Objects;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.Render2DEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.render.Render2DUtils;
import me.ggboy.render.RenderUtils;
import me.ggboy.render.color.ColorUtil;
import me.ggboy.render.color.ColorValue;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.ColorSetting;
import me.ggboy.settings.ModeSetting;
import me.ggboy.settings.ModeVisibility;
import me.ggboy.settings.NumberSetting;
import me.ggboy.utils.player.EntityInfoUtils;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
public class ArrowTracers extends Module {
   public NumberSetting width = new NumberSetting("Width", "The width of the arrows being rendered.", 3.0F, 0.5F, 15.0F);
   public NumberSetting height = new NumberSetting("Height", "The height of the arrows being rendered.", 6.0F, 0.5F, 15.0F);
   public NumberSetting distance = new NumberSetting("Distance", "The distance that will be between the crosshair and the arrows.", 45, 5, 200);
   public BooleanSetting antiBot = new BooleanSetting("AntiBot", "Prevents bots from having arrow tracers rendered for them.", false);
   public BooleanSetting onScreen = new BooleanSetting("OnScreen", "Renders the arrow tracers even for players who are on screen.", false);
   public ModeSetting alpha = new ModeSetting("Alpha", "The alpha that will be used in the arrow rendering.", "Fade", new String[]{"Default", "Fade"});
   public NumberSetting fadeDistance = new NumberSetting(
      "FadeDistance", "The distance at which the arrows will start fading.", new ModeVisibility(this.alpha, "Fade"), 100.0F, 10.0F, 200.0F
   );
   public ModeSetting mode = new ModeSetting("Mode", "The rendering that will be applied to the arrows", "Both", new String[]{"Fill", "Outline", "Both"});
   public ColorSetting fillColor = new ColorSetting(
      "FillColor", "The color used for the fill rendering.", new ModeVisibility(this.mode, "Fill", "Both"), ColorUtil.getLightBlue120()
   );
   public ColorSetting outlineColor = new ColorSetting(
      "OutlineColor",
      "The color used for the outline rendering.",
      new ModeVisibility(this.mode, "Outline", "Both"),
      new ColorValue(new java.awt.Color(0, 0, 0), true, false)
   );

   @EventHandler
   public void onRender2D(Render2DEvent event) {
      if (!this.isOutOfWorld()) {
         MatrixStack matrices = event.getContext().getMatrices();
         Iterator iterator = mc.world.getPlayers().iterator();

         while (iterator.hasNext()) {
            PlayerEntity player = (PlayerEntity)iterator.next();
            if (player != mc.player
               && (!EntityInfoUtils.isRealPlayer(player) || !this.antiBot.getValue())
               && (this.onScreen.getValue() || !RenderUtils.isInFrustum(player.getBoundingBox()))) {
               Vec3d vec = EntityInfoUtils.getInterpolatedPos(mc.player, event.getTickDelta());
               Vec3d vec2 = EntityInfoUtils.getInterpolatedPos(player, event.getTickDelta());
               int i = (int)MathHelper.clamp(
                  255.0F - 255.0F / this.fadeDistance.getValue().floatValue() * mc.player.distanceTo(player), 100.0F, 255.0F
               );
               matrices.push();
               matrices.translate(mc.getWindow().getScaledWidth() / 2.0F, mc.getWindow().getScaledHeight() / 2.0F, 0.0F);
               matrices.multiply(
                  RotationAxis.POSITIVE_Z
                     .rotationDegrees((float)(-(Math.atan2(vec2.x - vec.x, vec2.z - vec.z) * (180.0 / Math.PI))) - mc.player.getYaw())
               );
               matrices.translate(-(mc.getWindow().getScaledWidth() / 2.0F), -(mc.getWindow().getScaledHeight() / 2.0F), 0.0F);
               if (Objects.equals("Fill".toUpperCase(), this.mode.getValue().toUpperCase())
                  || Objects.equals("Both".toUpperCase(), this.mode.getValue().toUpperCase())) {
                  Render2DUtils.drawTriangle(
                     matrices,
                     mc.getWindow().getScaledWidth() / 2.0F,
                     mc.getWindow().getScaledHeight() / 2.0F - this.distance.getValue().intValue(),
                     this.width.getValue().floatValue(),
                     this.height.getValue().floatValue(),
                     Objects.equals("Fade".toUpperCase(), this.alpha.getValue().toUpperCase())
                        ? ColorUtil.withAlpha(this.fillColor.getColor(), i)
                        : this.fillColor.getColor()
                  );
               }

               if (Objects.equals("Outline".toUpperCase(), this.mode.getValue().toUpperCase())
                  || Objects.equals("Both".toUpperCase(), this.mode.getValue().toUpperCase())) {
                  Render2DUtils.drawTriangleOutline(
                     matrices,
                     mc.getWindow().getScaledWidth() / 2.0F,
                     mc.getWindow().getScaledHeight() / 2.0F - this.distance.getValue().intValue(),
                     this.width.getValue().floatValue(),
                     this.height.getValue().floatValue(),
                     Objects.equals("Fade".toUpperCase(), this.alpha.getValue().toUpperCase())
                        ? ColorUtil.withAlpha(this.outlineColor.getColor(), i)
                        : this.outlineColor.getColor()
                  );
               }

               matrices.pop();
            }
         }
      }
   }

   public ArrowTracers() {
      super("ArrowTracers", "Renders arrows towards players who are off screen.", ModuleCategory.VISUALS);
      this.setDescription("玩家指示标");
   }
}
