package me.ggboy.events.impl;

import lombok.Generated;
import me.ggboy.events.Event;
public class KeyOutputEvent extends Event {
   private final int key;
   private final int modifiers;

   @Generated
   public int getModifiers() {
      return this.modifiers;
   }

   @Generated
   @Override
   public boolean equals(Object obj) {
      if (obj == this) {
         return true;
      } else if (!(obj instanceof KeyOutputEvent event)) {
         return false;
      } else if (!event.canEqual(this)) {
         return false;
      } else if (!super.equals(obj)) {
         return false;
      } else {
         return this.getKey() != event.getKey() ? false : this.getModifiers() == event.getModifiers();
      }
   }

   @Generated
   @Override
   public int hashCode() {
      int i = super.hashCode();
      i = i * 59 + this.getKey();
      return i * 59 + this.getModifiers();
   }

   @Generated
   @Override
   public String toString() {
      return "KeyOutputEvent(key=" + this.getKey() + ", modifiers=" + this.getModifiers() + ")";
   }

   @Generated
   public KeyOutputEvent(int i, int i2) {
      this.key = i;
      this.modifiers = i2;
   }

   @Generated
   public int getKey() {
      return this.key;
   }

   @Generated
   @Override
   protected boolean canEqual(Object obj) {
      return obj instanceof KeyOutputEvent;
   }
}
