package me.ggboy.events.impl;

import me.ggboy.events.Event;
import net.minecraft.network.packet.s2c.play.PlaySoundS2CPacket;
public class PlaySoundPacketEvent extends Event {
   private static final PlaySoundPacketEvent playSoundPacketEvent = new PlaySoundPacketEvent();
   public PlaySoundS2CPacket packet;

   public static PlaySoundPacketEvent create(PlaySoundS2CPacket playSoundS2CPacket) {
      playSoundPacketEvent.packet = playSoundS2CPacket;
      return playSoundPacketEvent;
   }
}
