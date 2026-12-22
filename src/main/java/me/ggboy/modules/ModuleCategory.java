package me.ggboy.modules;

import lombok.Generated;
public enum ModuleCategory {
   COMBAT("Combat"),
   PLAYER("Player"),
   VISUALS("Visuals"),
   MOVEMENT("Movement"),
   MISCELLANEOUS("Miscellaneous"),
   CORE("Core");

   private final String displayName;

   private ModuleCategory(Object obj) {
      this.displayName = (String)obj;
   }

   @Generated
   public String getDisplayName() {
      return this.displayName;
   }
}
