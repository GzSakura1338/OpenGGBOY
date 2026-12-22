package me.ggboy.modules.modes;

import lombok.Generated;
public enum PrinterMode {
   STRICT("STRICT"),
   LEGIT("LEGIT");

   public String displayName;

   private PrinterMode(Object obj) {
      this.displayName = (String)obj;
   }

   @Generated
   public String getDisplayName() {
      return this.displayName;
   }
}
