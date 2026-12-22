package me.ggboy.settings;

import lombok.Generated;
public class Setting {
   private final String id;
   private final String displayName;
   private final String description;
   private final SettingVisibility visibility;

   @Generated
   public SettingVisibility getVisibility() {
      return this.visibility;
   }

   @Generated
   public Setting(String s, String s2, String s3, SettingVisibility settingVisibility) {
      this.id = s;
      this.displayName = s2;
      this.description = s3;
      this.visibility = settingVisibility;
   }

   @Generated
   public String getDescription() {
      return this.description;
   }

   @Generated
   public String getId() {
      return this.id;
   }

   @Generated
   public String getDisplayName() {
      return this.displayName;
   }
}
