package me.ggboy.events.impl;

import lombok.Generated;
import me.ggboy.events.Event;
import net.minecraft.item.ItemStack;
public class ConsumeItemEvent extends Event {
   private final ItemStack stack;

   @Generated
   public ItemStack getStack() {
      return this.stack;
   }

   @Generated
   public ConsumeItemEvent(ItemStack stack) {
      this.stack = stack;
   }
}
