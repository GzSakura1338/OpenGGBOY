package me.ggboy.settings;

import java.util.Arrays;
import java.util.List;
import lombok.Generated;
import me.ggboy.GGBoyClient;
import me.ggboy.events.impl.SettingChangedEvent;
public class ModeSetting extends Setting {
   private String value;
   private final String defaultValue;
   private final List modes;
   private boolean translateValues = false;

   public ModeSetting(String s, String s2, SettingVisibility settingVisibility, String s3, String[] strings) {
      super(s, s, s2, settingVisibility);
      this.value = s3;
      this.defaultValue = s3;
      this.modes = Arrays.asList(strings);
   }

   public ModeSetting setTranslateValues(boolean flag) {
      this.translateValues = flag;
      return this;
   }

   public ModeSetting(String s, String s2, String s3, SettingVisibility settingVisibility, String s4, String[] strings) {
      super(s, s2, s3, settingVisibility);
      this.value = s4;
      this.defaultValue = s4;
      this.modes = Arrays.asList(strings);
   }

   public ModeSetting(String s, String s2, String s3, String[] strings) {
      super(s, s, s2, new SettingVisibility());
      this.value = s3;
      this.defaultValue = s3;
      this.modes = Arrays.asList(strings);
   }

   public ModeSetting(String s, String s2, String s3, String s4, String[] strings) {
      super(s, s2, s3, new SettingVisibility());
      this.value = s4;
      this.defaultValue = s4;
      this.modes = Arrays.asList(strings);
   }

   public void setValue(String s) {
      if (this.modes.contains(s)) {
         this.value = s;
         GGBoyClient.EVENT_BUS.post(new SettingChangedEvent(this));
      }
   }

   @Generated
   public List getModes() {
      return this.modes;
   }

   public boolean isTranslateValues() {
      return this.translateValues;
   }

   @Generated
   public String getDefaultValue() {
      return this.defaultValue;
   }

   public void reset() {
      this.value = this.defaultValue;
   }

   @Generated
   public String getValue() {
      return this.value;
   }
}
