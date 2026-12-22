package me.ggboy.modules.modes;

import lombok.Generated;
public enum FeetPlaceMode {
   Normal("Normal"),
   Super("Super"),
   SuperPlus("SuperPlus");

   private String displayName = "";

   @Generated
   public String getValue() {
      return this.displayName;
   }

   private FeetPlaceMode(Object obj) {
      this.displayName = (String)obj;
   }
}
