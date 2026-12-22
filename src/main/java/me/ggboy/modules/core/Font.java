package me.ggboy.modules.core;

import java.util.Objects;
import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.SettingChangedEvent;
import me.ggboy.managers.FontManager;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.render.font.CustomFont;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.GroupExpandedVisibility;
import me.ggboy.settings.GroupSetting;
import me.ggboy.settings.ModeSetting;
import me.ggboy.settings.ModeVisibility;
import me.ggboy.settings.NumberSetting;
public class Font extends Module {
   public GroupSetting customFont = new GroupSetting("CustomFont", "The category for settings relating to custom fonts.");
   public BooleanSetting customFont2 = new BooleanSetting("CustomFont", "Enabled", "Enables custom font rendering.", new GroupExpandedVisibility(this.customFont), true);
   public ModeSetting name = new ModeSetting(
      "Name",
      "The name of the font that will be rendered.",
      new GroupExpandedVisibility(this.customFont),
      "DengXian",
      new String[]{
         "Microsoft YaHei",
         "DengXian",
         "SimHei",
         "Noto Sans SC",
         "Yu Gothic UI",
         "Microsoft JhengHei",
         "SimSun",
         "NSimSun",
         "FangSong",
         "KaiTi",
         "MingLiU",
         "Noto Serif SC"
      }
   );
   public NumberSetting size = new NumberSetting("Size", "The size of the custom font that will be rendered.", new GroupExpandedVisibility(this.customFont), 11, 8, 48);
   public ModeSetting style = new ModeSetting(
      "Style",
      "The style that will be used in the font's rendering.",
      new GroupExpandedVisibility(this.customFont),
      "Bold",
      new String[]{"Plain", "Bold", "Italic", "BoldItalic"}
   );
   public BooleanSetting global = new BooleanSetting("Global", "Applies the custom font rendering on every part of the game.", new GroupExpandedVisibility(this.customFont), false);
   public BooleanSetting chinese = new BooleanSetting("Chinese", "切换中文", false);
   public GroupSetting offsets = new GroupSetting("Offsets", "Allows you to offset the custom font rendering to make it render perfectly.");
   public NumberSetting xOffset = new NumberSetting("XOffset", "The offset that will be applied to the font on the X axis.", new GroupExpandedVisibility(this.offsets), 0, -10, 10);
   public NumberSetting yOffset = new NumberSetting("YOffset", "The offset that will be applied to the font on the Y axis.", new GroupExpandedVisibility(this.offsets), 0, -10, 10);
   public NumberSetting widthOffset = new NumberSetting(
      "WidthOffset", "The offset that will be applied to the font on the X axis.", new GroupExpandedVisibility(this.offsets), 0, -10, 10
   );
   public NumberSetting heightOffset = new NumberSetting("HeightOffset", "The font's offset on the Y axis.", new GroupExpandedVisibility(this.offsets), 0, -10, 10);
   public GroupSetting shadows = new GroupSetting("Shadows", "The category for settings related to font shadows.");
   public ModeSetting shadowMode = new ModeSetting(
      "ShadowMode", "Mode", "The way that the shadow will be rendered.", new GroupExpandedVisibility(this.shadows), "None", new String[]{"None", "Default", "Custom"}
   );
   public NumberSetting shadowOffset = new NumberSetting(
      "ShadowOffset", "Offset", "The distance of the shadow from the text being rendered.", new ModeVisibility(this.shadowMode, "Custom"), 0.5F, -2.0F, 2.0F
   );

   @EventHandler
   public void onSettingChanged(SettingChangedEvent event) {
      if (event.getSetting() == this.name || event.getSetting() == this.size || event.getSetting() == this.style) {
         this.applySelectedFont();
      }
   }

   public void applySelectedFont() {
      FontManager fontManager = GGBoyClient.fontManager;
      java.awt.Font[] fonts2 = new java.awt.Font[1];
      byte b = 0;
      java.awt.Font[] fonts3 = fonts2;
      java.awt.Font[] fonts4 = fonts2;
      String value = this.name.getValue();
      boolean flag = Objects.equals("BoldItalic".toUpperCase(), this.style.getValue().toUpperCase());
      String s2 = value;
      byte b2;
      if (flag) {
         b2 = 3;
      } else {
         flag = Objects.equals("Bold".toUpperCase(), this.style.getValue().toUpperCase());
         if (flag) {
            b2 = 1;
         } else {
            flag = Objects.equals("Italic".toUpperCase(), this.style.getValue().toUpperCase());
            if (flag) {
               b2 = 2;
            } else {
               b2 = 0;
            }
         }
      }

      int i = this.size.getValue().intValue();
      fonts3[b] = new java.awt.Font(s2, b2, i);
      float f = this.size.getValue().floatValue() / 2.0F;
      fontManager.setCustomFont(new CustomFont(fonts4, f));
      fontManager = GGBoyClient.fontManager;
      fonts2 = new java.awt.Font[1];
      b = 0;
      fonts3 = fonts2;
      fonts4 = fonts2;
      value = this.name.getValue();
      flag = Objects.equals("BoldItalic".toUpperCase(), this.style.getValue().toUpperCase());
      s2 = value;
      if (flag) {
         b2 = 3;
      } else {
         flag = Objects.equals("Bold".toUpperCase(), this.style.getValue().toUpperCase());
         if (flag) {
            b2 = 1;
         } else {
            String value2 = this.style.getValue();
            flag = Objects.equals("Italic".toUpperCase(), value2.toUpperCase());
            if (flag) {
               b2 = 2;
            } else {
               b2 = 0;
            }
         }
      }

      int i2 = this.size.getValue().intValue();
      fonts3[b] = new java.awt.Font(s2, b2, i2);
      float f2 = ((HUD)GGBoyClient.moduleManager.getModule(HUD.class)).fontSize.getValue().floatValue() / 2.0F;
      fontManager.setSecondaryFont(new CustomFont(fonts4, f2));
      fontManager = GGBoyClient.fontManager;
      fonts2 = new java.awt.Font[1];
      b = 0;
      fonts3 = fonts2;
      fonts4 = fonts2;
      value = this.name.getValue();
      flag = Objects.equals("BoldItalic".toUpperCase(), this.style.getValue().toUpperCase());
      s2 = value;
      if (flag) {
         b2 = 3;
      } else {
         String value3 = this.style.getValue();
         flag = Objects.equals("Bold".toUpperCase(), value3.toUpperCase());
         if (flag) {
            b2 = 1;
         } else {
            flag = Objects.equals("Italic".toUpperCase(), this.style.getValue().toUpperCase());
            if (flag) {
               b2 = 2;
            } else {
               b2 = 0;
            }
         }
      }

      int i3 = this.size.getValue().intValue();
      fonts3[b] = new java.awt.Font(s2, b2, i3);
      float f3 = this.size.getValue().floatValue() / 3.0F;
      fontManager.setFallbackFont(new CustomFont(fonts4, f3));
   }

   public Font() {
      super("Font", "Manages the client and the game's font rendering.", ModuleCategory.CORE, false, true, false, 0);
      this.setDescription("客户端字体修改");
   }

   @Override
   public void onEnable() {
      this.applySelectedFont();
   }
}
