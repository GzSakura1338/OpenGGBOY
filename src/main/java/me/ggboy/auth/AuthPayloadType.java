package me.ggboy.auth;
public enum AuthPayloadType {
   BYTEARRAY(0),
   STRING(1),
   NONE(2);

   private final byte code;

   public static AuthPayloadType fromCode(byte b) {
      for (AuthPayloadType authPayloadType : values()) {
         authPayloadType.getClass();
         if (authPayloadType.code == b) {
            return authPayloadType;
         }
      }

      return NONE;
   }

   private AuthPayloadType(Object obj) {
      this.code = (Byte)obj;
   }

   public byte getCode() {
      return this.code;
   }
}
