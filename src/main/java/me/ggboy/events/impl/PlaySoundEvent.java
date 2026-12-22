package me.ggboy.events.impl;

import me.ggboy.events.Event;
import net.minecraft.client.sound.SoundInstance;
public class PlaySoundEvent extends Event {
   public SoundInstance soundInstance;

   public PlaySoundEvent(SoundInstance soundInstance) {
      this.setCancelled(false);
      this.soundInstance = soundInstance;
   }
}
