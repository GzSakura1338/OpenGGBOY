package me.ggboy.auth;

import me.ggboy.modules.misc.Handshake;
public enum AuthSenderType {
   User(2),
   Handshake(3),
   SERVER(98),
   ERROR(99);

   private final byte code;

   public static AuthSenderType fromCode(byte b) {
      for (AuthSenderType authSenderType : values()) {
         authSenderType.getClass();
         if (authSenderType.code == b) {
            return authSenderType;
         }
      }

      return ERROR;
   }

   private AuthSenderType(Object obj) {
      this.code = (Byte)obj;
   }

   public byte getCode() {
      return this.code;
   }
}
