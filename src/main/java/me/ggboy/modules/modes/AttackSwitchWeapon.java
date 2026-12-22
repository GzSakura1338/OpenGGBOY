package me.ggboy.modules.modes;

import lombok.Generated;
public enum AttackSwitchWeapon {
   Sword("Sword"),
   None("None"),
   Axe("Axe");

   public String displayName;

   private AttackSwitchWeapon(Object obj) {
      this.displayName = (String)obj;
   }

   @Generated
   public String getDisplayName() {
      return this.displayName;
   }
}
