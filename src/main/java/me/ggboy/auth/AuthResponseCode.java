package me.ggboy.auth;

import me.ggboy.modules.misc.Handshake;
public enum AuthResponseCode {
   SUCCESS(0),
   SUCCESSConfig(1),
   WRONG(2),
   BLOCK(3),
   LOGIN(31),
   CheckVersion(35),
   UserFileDecrypt(36),
   Handshake(97),
   ERROR(99);

   private final byte code;

   public static AuthResponseCode fromCode(byte b) {
      for (AuthResponseCode authResponseCode : values()) {
         authResponseCode.getClass();
         if (authResponseCode.code == b) {
            return authResponseCode;
         }
      }

      return ERROR;
   }

   public byte getCode() {
      return this.code;
   }

   private AuthResponseCode(Object obj) {
      this.code = (Byte)obj;
   }
}
