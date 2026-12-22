package me.ggboy.modules.visuals;

import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.Render3DEvent;
import me.ggboy.events.impl.TotemPopEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.render.RenderUtils;
import me.ggboy.render.color.ColorUtil;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.BooleanVisibility;
import me.ggboy.settings.ColorSetting;
import me.ggboy.settings.ModeSetting;
import me.ggboy.settings.ModeVisibility;
import me.ggboy.settings.NumberSetting;
import me.ggboy.utils.player.GhostPlayerEntity;
public class PopChams extends Module {
   public NumberSetting duration = new NumberSetting("Duration", "The duration for the pop chams fade.", 1500, 500, 5000);
   public BooleanSetting move = new BooleanSetting("Move", "Whether the pop chams should move or not.", true);
   public NumberSetting height = new NumberSetting("Height", "The height of the pop chams.", new BooleanVisibility(this.move, true), 5, -20, 20);
   public NumberSetting scale = new NumberSetting("Scale", "The Scale of the pop chams.", new BooleanVisibility(this.move, true), 1.0F, 0.0F, 2.0F);
   public NumberSetting speed = new NumberSetting("Speed", "The Scale of the pop chams.", new BooleanVisibility(this.move, true), 1, 1, 20);
   public ModeSetting mode = new ModeSetting("Mode", "The rendering that will be applied to the pop chams.", "Both", new String[]{"Fill", "Outline", "Both"});
   public ColorSetting fillColor = new ColorSetting(
      "FillColor", "The color used for the fill rendering.", new ModeVisibility(this.mode, "Fill", "Both"), ColorUtil.getLightBlue40()
   );
   public ColorSetting outlineColor = new ColorSetting(
      "OutlineColor", "The color used for the outline rendering.", new ModeVisibility(this.mode, "Outline", "Both"), ColorUtil.getLightBlue120()
   );
   public CopyOnWriteArrayList<GhostPlayerEntity> ghostPlayerEntities = new CopyOnWriteArrayList<>();

   @EventHandler
   public void onTotemPop(TotemPopEvent event) {
      if (event.getPlayer() != mc.player) {
         this.ghostPlayerEntities.add(new GhostPlayerEntity(event.getPlayer()));
      }
   }

   @EventHandler
   public void onRender3D(Render3DEvent event) {
      this.ghostPlayerEntities.removeIf(arg -> arg == null || arg.stopwatch.getElapsedMillis() > this.duration.getValue().intValue());

      for (int i = 0; i < this.ghostPlayerEntities.size(); i++) {
         GhostPlayerEntity ghostPlayerEntity = (GhostPlayerEntity)this.ghostPlayerEntities.get(i);
         if (!this.isOutOfWorld()
            && ghostPlayerEntity != null
            && RenderUtils.isInFrustum(ghostPlayerEntity.getBoundingBox())
            && ghostPlayerEntity.stopwatch.getElapsedMillis() <= this.duration.getValue().intValue()) {
            long l = ghostPlayerEntity.stopwatch.getElapsedMillis();
            double d = 1.0 - Math.pow((double)l / this.duration.getValue().intValue(), this.speed.getValue().intValue());
            if (d < 0.0) {
               d = 0.0;
            }

            java.awt.Color color2;
            java.awt.Color color3;
            float f;
            label111: {
               color2 = ColorUtil.withAlpha(this.fillColor.getColor(), (int)(this.fillColor.getColor().getAlpha() * d));
               color3 = ColorUtil.withAlpha(this.outlineColor.getColor(), (int)(this.outlineColor.getColor().getAlpha() * d));
               Class<EntityModifier> classValue = EntityModifier.class;
               if (((EntityModifier)GGBoyClient.moduleManager.getModule(classValue)).isEnabled()) {
                  Class<EntityModifier> classValue2 = EntityModifier.class;
                  if (((EntityModifier)GGBoyClient.moduleManager.getModule(classValue2)).players2.getValue()) {
                     Class<EntityModifier> classValue3 = EntityModifier.class;
                     f = ((EntityModifier)GGBoyClient.moduleManager.getModule(classValue3)).playerScale.getValue().floatValue();
                     break label111;
                  }
               }

               f = 1.0F;
            }

            float f2 = f;
            if (this.move.getValue()) {
               float f3;
               boolean flag;
               label94: {
                  f3 = (float)l / this.duration.getValue().floatValue();
                  double d2 = this.height.getValue().intValue()
                     * ((double)l / this.duration.getValue().intValue())
                     * Math.pow(f3, this.speed.getValue().intValue());
                  ghostPlayerEntity.setPos(ghostPlayerEntity.getX(), ghostPlayerEntity.vec.getY() + d2, ghostPlayerEntity.getZ());
                  ghostPlayerEntity.copyPositionAndRotation(ghostPlayerEntity);
                  if (!this.mode.getValue().equals("Fill")) {
                     String value = this.mode.getValue();
                     if (!Objects.equals("Both", value)) {
                        flag = false;
                        break label94;
                     }
                  }

                  flag = true;
               }

               ghostPlayerEntity.renderFade(
                  event,
                  flag,
                  color2,
                  this.mode.getValue().equals("Outline") || this.mode.getValue().equals("Both"),
                  color3,
                  f2 + (this.scale.getValue().floatValue() - 1.0F) * ((float)l / this.duration.getValue().intValue())
               );

               for (int j = 0; j < 5; j++) {
                  ghostPlayerEntity.renderFade(
                     event,
                     false,
                     color2,
                     true,
                     color3,
                     f2 + (this.scale.getValue().floatValue() - 1.0F) * ((float)l / this.duration.getValue().intValue())
                  );
               }

               if (f3 < 0.3) {
                  for (int k = 0; k < 5; k++) {
                     boolean flag2;
                     label70: {
                        flag = this.mode.getValue().equals("Fill") || this.mode.getValue().equals("Both");
                        if (!Objects.equals("Outline", this.mode.getValue())) {
                           String value2 = this.mode.getValue();
                           if (!Objects.equals("Both", value2)) {
                              flag2 = false;
                              break label70;
                           }
                        }

                        flag2 = true;
                     }

                     float f4 = f2 + (this.scale.getValue().floatValue() - 1.0F) * ((float)l / this.duration.getValue().intValue());
                     boolean flag3 = flag2;
                     boolean flag4 = flag;
                     ghostPlayerEntity.renderFade(event, flag4, color2, flag3, color3, f4);
                  }
               }
            } else {
               String value3 = this.mode.getValue();
               ghostPlayerEntity.renderFade(
                  event,
                  Objects.equals("Fill", value3) || this.mode.getValue().equals("Both"),
                  color2,
                  this.mode.getValue().equals("Outline") || this.mode.getValue().equals("Both"),
                  color3,
                  f2
               );
            }
         }
      }
   }

   public PopChams() {
      super("PopChams", "Renders chams when an entity pops a totem.", ModuleCategory.VISUALS);
      this.setDescription("POP渲染");
   }
}
