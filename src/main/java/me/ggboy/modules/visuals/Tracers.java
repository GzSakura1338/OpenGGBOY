package me.ggboy.modules.visuals;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.function.Predicate;
import java.util.stream.Stream;
import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.Render3DEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.render.RenderUtils;
import me.ggboy.render.color.ColorUtil;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.ColorSetting;
import me.ggboy.settings.ModeSetting;
import me.ggboy.settings.NumberSetting;
import me.ggboy.utils.player.EntityInfoUtils;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
public class Tracers extends Module {
   public BooleanSetting antiBot = new BooleanSetting("AntiBot", "Prevents bots from having arrow tracers rendered for them.", false);
   public BooleanSetting ignoreFriend = new BooleanSetting("ignoreFriend", "忽略好友", false);
   public NumberSetting height = new NumberSetting("height", "高度", 0.0F, 0.0F, 2.0F);
   public ModeSetting mode = new ModeSetting("Mode", "The mode for the tracers color.", "Distance", new String[]{"Distance", "Custom"});
   public ColorSetting color = new ColorSetting("Color", "The color used for the fill rendering.", ColorUtil.getLightBlue120());

   public static float getTickDelta() {
      return mc.getRenderTickCounter().getTickDelta(true);
   }

   @EventHandler
   public void onRender3D(Render3DEvent event) {
      if (!this.isOutOfWorld()) {
         if (mc.player != null) {
            boolean flag = mc.options.getBobView().getValue();
            mc.options.getBobView().setValue(false);
            double d = mc.player.prevX + (mc.player.getX() - mc.player.prevX) * mc.getRenderTickCounter().getTickDelta(true);
            double d2 = mc.player.getEyeHeight(mc.player.getPose())
               + mc.player.prevY
               + (mc.player.getY() - mc.player.prevY) * mc.getRenderTickCounter().getTickDelta(true);
            double d3 = mc.player.prevZ + (mc.player.getZ() - mc.player.prevZ) * mc.getRenderTickCounter().getTickDelta(true);
            Vec3d vec = new Vec3d(0.0, 0.0, 75.0);
            float f = -((float)Math.toRadians(mc.gameRenderer.getCamera().getPitch()));
            vec = vec.rotateX(f);
            float f2 = -((float)Math.toRadians(mc.gameRenderer.getCamera().getYaw()));
            Vec3d vec2 = vec.rotateY(f2).add(d, d2, d3);
            Iterator iterator = mc.world.getPlayers().iterator();

            while (iterator.hasNext()) {
               PlayerEntity player = (PlayerEntity)iterator.next();
               if (player != mc.player
                  && (!EntityInfoUtils.isRealPlayer(player) || !this.antiBot.getValue())
                  && (!this.ignoreFriend.getValue() || !GGBoyClient.friendManager.isFriend(player.getName().getString()))) {
                  Vec3d vec3 = EntityInfoUtils.getInterpolatedPos(player, event.getTickDelta());
                  int i = 0;

                  while (true) {
                     RenderUtils.queueLine(event.getMatrices(), vec2, vec3.add(0.0, this.height.getValue().doubleValue(), 0.0), this.resolveTargetColor(player));
                     if (++i < 10) {
                        continue;
                     }
                  }
               }
            }

            mc.options.getBobView().setValue(flag);
         }
      }
   }

   public Tracers() {
      super("Tracers", "Renders a line showing where other players are located.", ModuleCategory.VISUALS);
      this.setDescription("追踪线");
   }

   private java.awt.Color resolveTargetColor(Object obj) {
      ArrayList list = GGBoyClient.friendManager.getList();
      Stream stream = list.stream();
      Predicate predicate = refArg -> ((PlayerEntity)obj).getName().getString().equalsIgnoreCase((String) refArg);
      if (stream.anyMatch(predicate)) {
         return GGBoyClient.friendManager.getFriendColorWithAlpha(this.color.getColor().getAlpha());
      } else if (this.mode.getValue().equals("Custom")) {
         return this.color.getColor();
      } else {
         float f = MathHelper.clamp(mc.player.distanceTo((PlayerEntity)obj), 0.0F, 80.0F);
         return new java.awt.Color((80.0F - f) / 80.0F, 1.0F - (80.0F - f) / 80.0F, 0.0F, this.color.getColor().getAlpha() / 255.0F);
      }
   }
}
