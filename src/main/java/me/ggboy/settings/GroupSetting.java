package me.ggboy.settings;

import lombok.Generated;
public class GroupSetting extends Setting {
   private boolean expanded = false;

   public GroupSetting(String s, String s2, SettingVisibility settingVisibility) {
      super(s, s, s2, settingVisibility);
   }

   public GroupSetting(String s, String s2, String s3, SettingVisibility settingVisibility) {
      super(s, s2, s3, settingVisibility);
   }

   public GroupSetting(String s, String s2) {
      super(s, s, s2, new SettingVisibility());
   }

   @Generated
   public void setExpanded(boolean flag) {
      this.expanded = flag;
   }

   @Generated
   public boolean isExpanded() {
      return this.expanded;
   }

   public GroupSetting(String s, String s2, String s3) {
      super(s, s2, s3, new SettingVisibility());
   }
}
