package me.ggboy.utils.player;

import me.ggboy.api.MinecraftAccess;
import net.minecraft.util.Hand;
public record SlotResult(int slot, int count) implements MinecraftAccess {
   public boolean isMainInventory() {
      return this.slot >= 9 && this.slot <= 35;
   }

   public boolean isFound() {
      return this.slot != -1;
   }

   public boolean isMainHand() {
      return this.getHand() == Hand.MAIN_HAND;
   }

   public boolean isHotbar() {
      return this.slot >= 0 && this.slot <= 8;
   }

   public boolean isOffHand() {
      return this.getHand() == Hand.OFF_HAND;
   }

   public Hand getHand() {
      if (this.slot == 45) {
         return Hand.OFF_HAND;
      } else {
         return this.slot == mc.player.getInventory().selectedSlot ? Hand.MAIN_HAND : null;
      }
   }

   public boolean isArmor() {
      return this.slot >= 36 && this.slot <= 39;
   }
}
