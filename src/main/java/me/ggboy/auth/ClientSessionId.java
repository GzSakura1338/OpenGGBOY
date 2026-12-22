package me.ggboy.auth;

import java.util.UUID;
public class ClientSessionId {
   private static ClientSessionId clientSessionId = null;
   public static String sessionId = null;

   private ClientSessionId() {
      sessionId = UUID.randomUUID().toString();
   }

   public static ClientSessionId getInstance() {
      if (clientSessionId == null) {
         clientSessionId = new ClientSessionId();
      }

      return clientSessionId;
   }
}
