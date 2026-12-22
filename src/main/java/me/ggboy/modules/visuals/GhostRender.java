package me.ggboy.modules.visuals;

import java.util.Iterator;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Predicate;
import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.events.impl.Render3DEvent;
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
import me.ggboy.utils.player.BlinkPlayerEntity;
import me.ggboy.utils.player.GhostPlayerEntity;
import me.ggboy.utils.player.PlayerUtils;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.player.PlayerEntity;
public class GhostRender extends Module {
   public NumberSetting duration = new NumberSetting("Duration", "渲染持续时间", 1500, 500, 10000);
   public ModeSetting mode = new ModeSetting("Mode", "The rendering that will be applied to the pop chams.", "Both", new String[]{"Fill", "Outline", "Both"});
   public ColorSetting fillColor = new ColorSetting(
      "FillColor", "The color used for the fill rendering.", new ModeVisibility(this.mode, "Fill", "Both"), ColorUtil.getLightBlue40()
   );
   public ColorSetting outlineColor = new ColorSetting(
      "OutlineColor", "The color used for the outline rendering.", new ModeVisibility(this.mode, "Outline", "Both"), ColorUtil.getLightBlue120()
   );
   public NumberSetting delay = new NumberSetting("Delay", "", 1, 0, 50);
   public NumberSetting scale = new NumberSetting("Scale", "", 0.9F, 0.5, 1);
   public BooleanSetting healthCheck = new BooleanSetting("HealthCheck", "当血量低时才渲染", false);
   public NumberSetting health = new NumberSetting("Health", "", new BooleanVisibility(this.healthCheck, true), 10, 1, 36);
   public BooleanSetting ignoreFriend = new BooleanSetting("IgnoreFriend", "忽略好友", true);
   public CopyOnWriteArrayList<GhostPlayerEntity> ghostPlayerEntities = new CopyOnWriteArrayList<>();
   public int delayTicks = 0;

   public GhostRender() {
      super("GhostRender", "在玩家身后渲染个幽灵", ModuleCategory.VISUALS);
      this.setDescription("幽灵渲染");
   }

   public boolean shouldSpawnGhost(PlayerEntity player) {
      double d = player.getPos().x - player.prevX;
      double d2 = player.getPos().z - player.prevZ;
      double d3 = player.getPos().y - player.prevY;
      if (Math.abs(d) < 0.1 && Math.abs(d2) < 0.1 && Math.abs(d3) < 0.1 && !(player instanceof BlinkPlayerEntity)) {
         return false;
      } else {
         Iterator iterator = this.ghostPlayerEntities.iterator();

         while (iterator.hasNext()) {
            GhostPlayerEntity ghostPlayerEntity = (GhostPlayerEntity)iterator.next();
            if (PlayerUtils.distanceBetween(player.getX(), player.getY(), player.getZ(), ghostPlayerEntity.getX(), ghostPlayerEntity.getY(), ghostPlayerEntity.getZ()) < 0.3) {
               return false;
            }
         }

         return true;
      }
   }

   @EventHandler
   public void onRender3D(Render3DEvent event) {
      CopyOnWriteArrayList ghostPlayerEntities = this.ghostPlayerEntities;
      Predicate predicate = arg -> ((GhostPlayerEntity) arg) == null || ((GhostPlayerEntity) arg).stopwatch.getElapsedMillis() > this.duration.getValue().intValue();
      ghostPlayerEntities.removeIf(predicate);

      for (int i = 0; i < this.ghostPlayerEntities.size(); i++) {
         GhostPlayerEntity ghostPlayerEntity = (GhostPlayerEntity)this.ghostPlayerEntities.get(i);
         if (!this.isOutOfWorld()
            && ghostPlayerEntity != null
            && RenderUtils.isInFrustum(ghostPlayerEntity.getBoundingBox())
            && ghostPlayerEntity.stopwatch.getElapsedMillis() <= this.duration.getValue().intValue()) {
            long l = ghostPlayerEntity.stopwatch.getElapsedMillis();
            double d = 1.0 - (double)l / this.duration.getValue().intValue();
            if (d < 0.0) {
               d = 0.0;
            }

            java.awt.Color color2 = ColorUtil.withAlpha(this.fillColor.getColor(), (int)(this.fillColor.getColor().getAlpha() * d));
            java.awt.Color color3 = ColorUtil.withAlpha(this.outlineColor.getColor(), (int)(this.outlineColor.getColor().getAlpha() * d));
            String value = this.mode.getValue();
            boolean flag = Objects.equals("Fill", value) || this.mode.getValue().equals("Both");
            boolean flag2 = Objects.equals("Outline", this.mode.getValue()) || this.mode.getValue().equals("Both");
            float f = this.scale.getValue().floatValue();
            boolean flag3 = flag2;
            boolean flag4 = flag;
            ghostPlayerEntity.renderFade(event, flag4, color2, flag3, color3, f);
         }
      }
   }

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      if (this.isInWorld()) {
         if (this.delayTicks < this.delay.getValue().intValue()) {
            this.delayTicks++;
         } else {
            this.delayTicks = 0;

            for (Entity entity : mc.world.getEntities()) {
               if (entity instanceof PlayerEntity arg
                  && entity != mc.player
                  && entity.getPose() != EntityPose.SWIMMING
                  && this.shouldSpawnGhost((PlayerEntity)entity)
                  && (!this.ignoreFriend.getValue() || !GGBoyClient.friendManager.isFriend(arg.getName().getString()))
                  && (!this.healthCheck.getValue() || !(arg.getHealth() > this.health.getValue().intValue()))) {
                  this.ghostPlayerEntities.add(new GhostPlayerEntity((PlayerEntity)entity));
               }
            }
         }
      }
   }
}
