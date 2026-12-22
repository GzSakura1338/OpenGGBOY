package me.ggboy.settings;

import lombok.Generated;
import me.ggboy.GGBoyClient;
import me.ggboy.events.impl.SettingChangedEvent;
public class BindSetting extends Setting {
   private int value;
   private final int defaultValue;

   @Generated
   public int getDefaultValue() {
      return this.defaultValue;
   }

   public void setKey(int i) {
      this.value = i;
      GGBoyClient.EVENT_BUS.post(new SettingChangedEvent(this));
   }

   @Generated
   public int getKey() {
      return this.value;
   }

   public void reset() {
      this.value = this.defaultValue;
   }

   public BindSetting(String s, String s2, String s3, int i) {
      super(s, s2, s3, new SettingVisibility());
      this.value = i;
      this.defaultValue = i;
   }

   public BindSetting(String s, String s2, int i) {
      super(s, s, s2, new SettingVisibility());
      this.value = i;
      this.defaultValue = i;
   }

   public BindSetting(String s, String s2, String s3, SettingVisibility settingVisibility, int i) {
      super(s, s2, s3, settingVisibility);
      this.value = i;
      this.defaultValue = i;
   }

   public BindSetting(String s, String s2, SettingVisibility settingVisibility, int i) {
      super(s, s, s2, settingVisibility);
      this.value = i;
      this.defaultValue = i;
   }
}
