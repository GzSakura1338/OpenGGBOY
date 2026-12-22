package me.ggboy.events.impl;

import me.ggboy.events.Event;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
public class ModelRenderEvent extends Event {
   private ItemStack stack;
   private Identifier id;

   public void setId(Identifier id) {
      this.id = id;
   }

   public ItemStack getStack() {
      return this.stack;
   }

   public void setStack(ItemStack stack) {
      this.stack = stack;
   }

   public Identifier getId() {
      return this.id;
   }

   public ModelRenderEvent(ItemStack stack, Identifier id) {
      this.stack = stack;
      this.id = id;
   }
}
