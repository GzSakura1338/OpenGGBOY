package me.ggboy.auth;
public class AuthProtocolPacket {
   public static Byte PROTOCOL_VERSION = 11;
   public int packetVersion;
   public AuthClientType authClientType;
   public AuthSenderType authSenderType;
   public AuthResponseCode authResponseCode;
   public AuthPayloadType authPayloadType;
   public byte[] payload;

   public AuthProtocolPacket(int i, AuthClientType authClientType, AuthSenderType authSenderType, AuthResponseCode authResponseCode, AuthPayloadType authPayloadType, byte[] bytes) {
      this.packetVersion = i;
      this.authClientType = authClientType;
      this.authSenderType = authSenderType;
      this.authResponseCode = authResponseCode;
      this.authPayloadType = authPayloadType;
      this.payload = bytes;
   }
}
