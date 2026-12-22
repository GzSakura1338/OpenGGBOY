package me.ggboy.auth;

import java.util.Arrays;
public class AuthPacketCodec {
   public static AuthProtocolPacket decodePacket(byte[] bytes) {
      if (bytes[0] != 88 || bytes[1] != 77 || bytes.length < 7) {
         return new AuthProtocolPacket(AuthProtocolPacket.PROTOCOL_VERSION, AuthClientType.ERROR, AuthSenderType.ERROR, AuthResponseCode.ERROR, AuthPayloadType.NONE, null);
      } else if (bytes[2] != AuthProtocolPacket.PROTOCOL_VERSION) {
         return new AuthProtocolPacket(bytes[2], AuthClientType.ERROR, AuthSenderType.ERROR, AuthResponseCode.ERROR, AuthPayloadType.NONE, null);
      } else if (bytes[6] == AuthPayloadType.NONE.getCode()) {
         return new AuthProtocolPacket(bytes[2], AuthClientType.fromCode(bytes[3]), AuthSenderType.fromCode(bytes[4]), AuthResponseCode.fromCode(bytes[5]), AuthPayloadType.NONE, null);
      } else {
         byte[] bytes2 = Arrays.copyOfRange(bytes, 7, bytes.length);
         return new AuthProtocolPacket(
            bytes[2], AuthClientType.fromCode(bytes[3]), AuthSenderType.fromCode(bytes[4]), AuthResponseCode.fromCode(bytes[5]), AuthPayloadType.fromCode(bytes[6]), bytes2
         );
      }
   }

   public static byte[] encodePacket(AuthProtocolPacket authProtocolPacket) {
      byte[] bytes = new byte[]{
         88, 77, (byte)authProtocolPacket.packetVersion, authProtocolPacket.authClientType.getCode(), authProtocolPacket.authSenderType.getCode(), authProtocolPacket.authResponseCode.getCode(), authProtocolPacket.authPayloadType.getCode()
      };
      if (authProtocolPacket.payload != null) {
         bytes = Arrays.copyOf(bytes, bytes.length + authProtocolPacket.payload.length);
         System.arraycopy(authProtocolPacket.payload, 0, bytes, bytes.length - authProtocolPacket.payload.length, authProtocolPacket.payload.length);
      }

      return bytes;
   }
}
