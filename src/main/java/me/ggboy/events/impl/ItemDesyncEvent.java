package me.ggboy.events.impl;

import me.ggboy.events.Event;
import net.minecraft.item.ItemStack;
public class ItemDesyncEvent extends Event {
   private ItemStack stack;

   public ItemStack getStack() {
      return this.stack;
   }

   public void setStack(ItemStack stack) {
      this.stack = stack;
   }
}
