package me.ggboy.modules.modes;

import net.minecraft.block.AbstractRailBlock;
import net.minecraft.block.ButtonBlock;
import net.minecraft.block.SlabBlock;
import net.minecraft.block.TrapdoorBlock;
public enum AttachableBlockType {
   SLAB(SlabBlock.class),
   TRAPDOOR(TrapdoorBlock.class),
   BUTTON(ButtonBlock.class),
   RAIL(AbstractRailBlock.class);

   private Class blockClass;

   private AttachableBlockType(Object obj) {
      this.blockClass = (Class)obj;
   }

   public Class getBlockClass() {
      return this.blockClass;
   }
}
