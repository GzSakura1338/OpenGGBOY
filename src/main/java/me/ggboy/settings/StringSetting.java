package me.ggboy.settings;

import lombok.Generated;
import me.ggboy.GGBoyClient;
import me.ggboy.events.impl.SettingChangedEvent;
public class StringSetting extends Setting {
   private String value;
   private final String defaultValue;

   public StringSetting(String s, String s2, SettingVisibility settingVisibility, String s3) {
      super(s, s, s2, settingVisibility);
      this.value = s3;
      this.defaultValue = s3;
   }

   public StringSetting(String s, String s2, String s3, String s4) {
      super(s, s2, s3, new SettingVisibility());
      this.value = s4;
      this.defaultValue = s4;
   }

   public StringSetting(String s, String s2, String s3) {
      super(s, s, s2, new SettingVisibility());
      this.value = s3;
      this.defaultValue = s3;
   }

   @Generated
   public String getDefaultValue() {
      return this.defaultValue;
   }

   public StringSetting(String s, String s2, String s3, SettingVisibility settingVisibility, String s4) {
      super(s, s2, s3, settingVisibility);
      this.value = s4;
      this.defaultValue = s4;
   }

   public void reset() {
      this.value = this.defaultValue;
   }

   @Generated
   public String getValue() {
      return this.value;
   }

   public void setValue(String s) {
      this.value = s;
      GGBoyClient.EVENT_BUS.post(new SettingChangedEvent(this));
   }
}
