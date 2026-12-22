package me.ggboy.modules.visuals;

import java.util.Arrays;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.SettingChangedEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.render.color.ColorUtil;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.BooleanVisibility;
import me.ggboy.settings.ColorSetting;
import me.ggboy.settings.GroupExpandedVisibility;
import me.ggboy.settings.GroupSetting;
import me.ggboy.settings.ModeSetting;
import me.ggboy.settings.ModeVisibility;
import me.ggboy.settings.NumberSetting;
import me.ggboy.utils.world.WeatherType;
import me.ggboy.utils.world.WorldUtils;
public class Atmosphere extends Module {
   public GroupSetting time = new GroupSetting("Time", "修改世界时间");
   public BooleanSetting modifyTime = new BooleanSetting("ModifyTime", "Modifies the world's time.", new GroupExpandedVisibility(this.time), true);
   public NumberSetting time2 = new NumberSetting("Time", "The time that the world will be set to.", new BooleanVisibility(this.modifyTime, true), 0, 0, 240);
   public GroupSetting fog = new GroupSetting("Fog", "修改迷雾");
   public BooleanSetting modifyFog = new BooleanSetting("ModifyFog", "Modifies certain things about the world's fog.", new GroupExpandedVisibility(this.fog), false);
   public NumberSetting fogStart = new NumberSetting("FogStart", "The start value of the world's fog.", new BooleanVisibility(this.modifyFog, true), 50, 0, 300);
   public NumberSetting fogEnd = new NumberSetting("FogEnd", "The end value of the world's fog.", new BooleanVisibility(this.modifyFog, true), 150, 0, 300);
   public ColorSetting dayFogColor = new ColorSetting("DayFogColor", "白天迷雾颜色", new BooleanVisibility(this.modifyFog, true), ColorUtil.getLightBlue120());
   public ColorSetting nightFogColor = new ColorSetting("NightFogColor", "晚上迷雾颜色", new BooleanVisibility(this.modifyFog, true), ColorUtil.getLightBlue120());
   public ColorSetting netherColor = new ColorSetting("NetherColor", "地狱迷雾颜色", new BooleanVisibility(this.modifyFog, true), ColorUtil.getLightBlue120());
   public GroupSetting sky = new GroupSetting("Sky", "修改天空颜色");
   public BooleanSetting modifySky = new BooleanSetting("ModifySky", "Modifies certain things about the sky", new GroupExpandedVisibility(this.sky), false);
   public ColorSetting daySkyColor = new ColorSetting("DaySkyColor", "白天天空颜色", new BooleanVisibility(this.modifySky, true), ColorUtil.getLightBlue120());
   public ColorSetting nightSkyColor = new ColorSetting("NightSkyColor", "晚上天空颜色", new BooleanVisibility(this.modifySky, true), ColorUtil.getLightBlue120());
   public GroupSetting star = new GroupSetting("Star", "修改星星");
   public BooleanSetting modifyStar = new BooleanSetting("ModifyStar", "修改星星", new GroupExpandedVisibility(this.star), false);
   public NumberSetting starMultiple = new NumberSetting("StarMultiple", "数量倍数", new BooleanVisibility(this.modifyStar, true), 1.0F, 0.1F, 10.0F);
   public NumberSetting starSize = new NumberSetting("StarSize", "星星大小", new BooleanVisibility(this.modifyStar, true), 1.0F, 0.1F, 3.0F);
   public BooleanSetting shine = new BooleanSetting("Shine", "闪动", new BooleanVisibility(this.modifyStar, true), false);
   public GroupSetting weather = new GroupSetting("Weather", "修改天气");
   public BooleanSetting modifyWeather = new BooleanSetting("ModifyWeather", "修改天气", new GroupExpandedVisibility(this.weather), false);
   public ModeSetting weather2 = new ModeSetting(
      "Weather",
      "天气",
      new BooleanVisibility(this.modifyWeather, true),
      WeatherType.NONE.name(),
      (String[])Arrays.stream(WeatherType.values()).map(Enum::name).toArray(String[]::new)
   );
   public NumberSetting strength = new NumberSetting(
      "Strength", "下雨或下雪强度", new ModeVisibility(this.weather2, WeatherType.RAIN.name(), WeatherType.SNOW.name()), 0.5F, 0.1F, 1.0F
   );
   public static boolean skyOverrideActive = false;

   public java.awt.Color computeFogColor() {
      if (WorldUtils.isInNether()) {
         return this.netherColor.getColor();
      } else {
         java.awt.Color color2 = this.dayFogColor.getColor();
         java.awt.Color color3 = this.nightFogColor.getColor();
         long l = mc.world.getTimeOfDay() % 24000L;
         if (l < 0L) {
            l += 24000L;
         }

         int i = color2.getRed() - color3.getRed();
         int i2 = color2.getGreen() - color3.getGreen();
         int i3 = color2.getBlue() - color3.getBlue();
         float f;
         if (l < 500L) {
            f = (float)l / 500.0F;
         } else {
            if (l < 11500L) {
               return this.dayFogColor.getColor();
            }

            if (l >= 12000L) {
               return this.nightFogColor.getColor();
            }

            f = 1.0F - (float)(l - 11500L) / 500.0F;
         }

         double d = color3.getRed() + i * f;
         this.getClass();
         int i4 = Math.max(0, Math.min(255, (int)Math.round(d)));
         double d2 = color3.getGreen() + i2 * f;
         this.getClass();
         int i5 = Math.max(0, Math.min(255, (int)Math.round(d2)));
         double d3 = color3.getBlue() + i3 * f;
         this.getClass();
         int i6 = Math.max(0, Math.min(255, (int)Math.round(d3)));
         return new java.awt.Color(i4, i5, i6);
      }
   }

   private int clampColorByte(double d) {
      return Math.max(0, Math.min(255, (int)Math.round(d)));
   }

   @EventHandler
   public void onSettingChanged(SettingChangedEvent event) {
      if (event.getSetting().equals(this.starMultiple) || event.getSetting().equals(this.starSize) || event.getSetting().equals(this.shine)) {
         skyOverrideActive = true;
      }
   }

   public Atmosphere() {
      super("Atmosphere", "Modifies the world's atmosphere, such as time and color.", ModuleCategory.VISUALS);
      this.setDescription("环境修改");
   }

   public java.awt.Color computeSkyColor() {
      java.awt.Color color2 = this.daySkyColor.getColor();
      java.awt.Color color3 = this.nightSkyColor.getColor();
      long l = mc.world.getTimeOfDay() % 24000L;
      if (l < 0L) {
         l += 24000L;
      }

      int i = color2.getRed() - color3.getRed();
      int i2 = color2.getGreen() - color3.getGreen();
      int i3 = color2.getBlue() - color3.getBlue();
      float f;
      if (l < 500L) {
         f = (float)l / 500.0F;
      } else {
         if (l < 11500L) {
            return this.daySkyColor.getColor();
         }

         if (l >= 12000L) {
            return this.nightSkyColor.getColor();
         }

         f = 1.0F - (float)(l - 11500L) / 500.0F;
      }

      double d = color3.getRed() + i * f;
      this.getClass();
      int i4 = Math.max(0, Math.min(255, (int)Math.round(d)));
      double d2 = color3.getGreen() + i2 * f;
      this.getClass();
      int i5 = Math.max(0, Math.min(255, (int)Math.round(d2)));
      double d3 = color3.getBlue() + i3 * f;
      this.getClass();
      int i6 = Math.max(0, Math.min(255, (int)Math.round(d3)));
      return new java.awt.Color(i4, i5, i6);
   }
}
