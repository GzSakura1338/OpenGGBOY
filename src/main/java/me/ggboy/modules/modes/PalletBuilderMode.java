package me.ggboy.modules.modes;

import lombok.Generated;
public enum PalletBuilderMode {
   BlOCKS("BlOCKS"),
   UPSLAP("UPSLAP"),
   DOWNSLAP("DOWNSLAP");

   public String displayName;

   private PalletBuilderMode(Object obj) {
      this.displayName = (String)obj;
   }

   @Generated
   public String getDisplayName() {
      return this.displayName;
   }
}
