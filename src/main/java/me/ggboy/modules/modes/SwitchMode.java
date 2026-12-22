package me.ggboy.modules.modes;

import lombok.Generated;
public enum SwitchMode {
   Silent("Silent"),
   Normal("Normal"),
   AltPickup("AltPickup"),
   AltSwap("AltSwap");

   private String displayName;

   @Generated
   public String getValue() {
      return this.displayName;
   }

   private SwitchMode(Object obj) {
      this.displayName = (String)obj;
   }
}
