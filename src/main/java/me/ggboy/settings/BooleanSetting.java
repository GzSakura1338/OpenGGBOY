package me.ggboy.settings;

import me.ggboy.GGBoyClient;
import me.ggboy.events.impl.SettingChangedEvent;
public class BooleanSetting extends Setting {
   private boolean value;
   private final boolean defaultValue;

   public boolean getDefaultValue() {
      return this.defaultValue;
   }

   public void reset() {
      this.value = this.defaultValue;
   }

   public BooleanSetting(String s, String s2, String s3, SettingVisibility settingVisibility, boolean flag) {
      super(s, s2, s3, settingVisibility);
      this.value = flag;
      this.defaultValue = flag;
   }

   public boolean getValue() {
      return this.value;
   }

   public BooleanSetting(String s, String s2, boolean flag) {
      super(s, s, s2, new SettingVisibility());
      this.value = flag;
      this.defaultValue = flag;
   }

   public BooleanSetting(String s, String s2, String s3, boolean flag) {
      super(s, s2, s3, new SettingVisibility());
      this.value = flag;
      this.defaultValue = flag;
   }

   public void setValue(boolean flag) {
      this.value = flag;
      GGBoyClient.EVENT_BUS.post(new SettingChangedEvent(this));
   }

   public BooleanSetting(String s, String s2, SettingVisibility settingVisibility, boolean flag) {
      super(s, s, s2, settingVisibility);
      this.value = flag;
      this.defaultValue = flag;
   }
}
