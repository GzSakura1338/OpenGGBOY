package me.ggboy.events.impl;

import lombok.Generated;
import me.ggboy.events.Event;
import net.minecraft.network.packet.Packet;
public class PacketSendEvent extends Event {
   private final Packet packet;

   @Generated
   public PacketSendEvent(Packet packet) {
      this.packet = packet;
   }

   @Generated
   public Packet getPacket() {
      return this.packet;
   }
}
