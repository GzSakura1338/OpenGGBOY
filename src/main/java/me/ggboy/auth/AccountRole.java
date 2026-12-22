package me.ggboy.auth;

import lombok.Generated;
public enum AccountRole {
   Sender("Sender"),
   Receiver("Receiver");

   public String displayName;

   private AccountRole(Object obj) {
      this.displayName = (String)obj;
   }

   @Generated
   public String getDisplayName() {
      return this.displayName;
   }
}
