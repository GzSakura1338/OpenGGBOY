package me.ggboy.utils.player;

import me.ggboy.utils.math.Stopwatch;
import net.minecraft.item.ItemStack;
public class InventorySnapshot {
   private final ItemStack[] stacks;
   private final int slotIndex;
   private final int prevSlotIndex;
   private Stopwatch stopwatch;

   public void markSynced() {
      this.stopwatch = new Stopwatch();
      this.stopwatch.reset();
   }

   public int getSlotIndex() {
      return this.slotIndex;
   }

   public int getPrevSlotIndex() {
      return this.prevSlotIndex;
   }

   public InventorySnapshot(ItemStack[] stacks, int i, int i2) {
      this.stacks = stacks;
      this.slotIndex = i;
      this.prevSlotIndex = i2;
      this.markSynced();
   }

   public boolean isExpired() {
      return this.stopwatch != null && this.stopwatch.hasPassed(300L);
   }

   public ItemStack getStack(int i) {
      return this.stacks[i];
   }
}
