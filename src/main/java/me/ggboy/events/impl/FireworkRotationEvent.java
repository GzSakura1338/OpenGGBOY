package me.ggboy.events.impl;

import lombok.Generated;
import me.ggboy.events.Event;
import net.minecraft.entity.projectile.FireworkRocketEntity;
public class FireworkRotationEvent extends Event {
   private final FireworkRocketEntity firework;

   @Generated
   public FireworkRocketEntity getFirework() {
      return this.firework;
   }

   @Generated
   public FireworkRotationEvent(FireworkRocketEntity fireworkRocketEntity) {
      this.firework = fireworkRocketEntity;
   }
}
