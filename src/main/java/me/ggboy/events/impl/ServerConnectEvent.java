package me.ggboy.events.impl;

import lombok.Generated;
import me.ggboy.events.Event;
import net.minecraft.client.network.ServerAddress;
import net.minecraft.client.network.ServerInfo;
public class ServerConnectEvent extends Event {
   private final ServerAddress address;
   private final ServerInfo serverInfo;

   @Generated
   public ServerConnectEvent(ServerAddress serverAddress, ServerInfo serverInfo) {
      this.address = serverAddress;
      this.serverInfo = serverInfo;
   }

   @Generated
   public ServerInfo getServerInfo() {
      return this.serverInfo;
   }

   @Generated
   public ServerAddress getAddress() {
      return this.address;
   }
}
