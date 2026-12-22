package me.ggboy.events.impl;

import lombok.Generated;
import me.ggboy.events.Event;
import net.minecraft.network.packet.Packet;
public class PacketReceiveEvent extends Event {
   private final Packet packet;

   @Generated
   public Packet getPacket() {
      return this.packet;
   }

   @Generated
   public PacketReceiveEvent(Packet packet) {
      this.packet = packet;
   }
}
