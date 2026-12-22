package me.ggboy.auth;
public enum AuthClientType {
   Other(2),
   Custom(3),
   None(98),
   ERROR(99);

   private final byte code;

   private AuthClientType(Object obj) {
      this.code = (Byte)obj;
   }

   public static AuthClientType fromCode(byte b) {
      for (AuthClientType authClientType : values()) {
         authClientType.getClass();
         if (authClientType.code == b) {
            return authClientType;
         }
      }

      return ERROR;
   }

   public byte getCode() {
      return this.code;
   }
}
