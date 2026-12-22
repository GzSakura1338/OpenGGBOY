package me.ggboy.modules.modes;

import lombok.Generated;
public enum MapPrinterMode {
   STRICT("STRICT"),
   LEGIT("LEGIT");

   public String displayName;

   @Generated
   public String getDisplayName() {
      return this.displayName;
   }

   private MapPrinterMode(Object obj) {
      this.displayName = (String)obj;
   }
}
