package me.ggboy.events.impl;

import lombok.Generated;
import me.ggboy.events.Event;
public class KeyEvent extends Event {
   private final int key;
   private final int scancode;
   private final int action;
   private final int modifiers;

   @Generated
   public KeyEvent(int i, int i2, int i3, int i4) {
      this.key = i;
      this.scancode = i2;
      this.action = i3;
      this.modifiers = i4;
   }

   @Generated
   public int getScancode() {
      return this.scancode;
   }

   @Generated
   public int getKey() {
      return this.key;
   }

   @Generated
   public int getAction() {
      return this.action;
   }

   @Generated
   public int getModifiers() {
      return this.modifiers;
   }
}
