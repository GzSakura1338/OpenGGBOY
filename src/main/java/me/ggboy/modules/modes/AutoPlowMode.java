package me.ggboy.modules.modes;

import lombok.Generated;
public enum AutoPlowMode {
   PLOWANDPLANT("PLOWANDPLANT"),
   PLOW("PLOW"),
   PLANT("PLANT");

   public String displayName;

   private AutoPlowMode(Object obj) {
      this.displayName = (String)obj;
   }

   @Generated
   public String getDisplayName() {
      return this.displayName;
   }
}
