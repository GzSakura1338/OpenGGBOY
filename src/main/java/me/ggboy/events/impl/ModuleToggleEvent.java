package me.ggboy.events.impl;

import lombok.Generated;
import me.ggboy.events.Event;
import me.ggboy.modules.Module;
public class ModuleToggleEvent extends Event {
   private final Module module;
   private final boolean enabled;

   @Generated
   public boolean isEnabled() {
      return this.enabled;
   }

   @Generated
   public ModuleToggleEvent(Module module, boolean flag) {
      this.module = module;
      this.enabled = flag;
   }

   @Generated
   public Module getModule() {
      return this.module;
   }
}
