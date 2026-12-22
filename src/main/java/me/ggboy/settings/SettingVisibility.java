package me.ggboy.settings;

import lombok.Generated;
public class SettingVisibility {
   private final Setting setting;
   private boolean visible = true;

   public void update() {
   }

   @Generated
   public boolean isVisible() {
      return this.visible;
   }

   @Generated
   public SettingVisibility(Setting setting) {
      this.setting = setting;
   }

   public SettingVisibility() {
      this.setting = null;
   }

   @Generated
   public Setting getSetting() {
      return this.setting;
   }

   public SettingVisibility setVisible(boolean flag) {
      this.visible = flag;
      return this;
   }
}
