package me.ggboy.events.impl;

import lombok.Generated;
import me.ggboy.events.Event;
import me.ggboy.settings.Setting;
public class SettingChangedEvent extends Event {
   private final Setting setting;

   @Generated
   public Setting getSetting() {
      return this.setting;
   }

   @Generated
   public SettingChangedEvent(Setting setting) {
      this.setting = setting;
   }
}
