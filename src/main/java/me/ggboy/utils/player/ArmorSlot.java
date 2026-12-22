package me.ggboy.utils.player;
public enum ArmorSlot {
   HELMET(5),
   CHESTPLATE(6),
   LEGGINGS(7),
   BOOTS(8);

   private final int slotIndex;

   public int getSlotIndex() {
      return this.slotIndex;
   }

   public static ArmorSlot fromSlotIndex(int i) {
      return i == 0 ? BOOTS : (i == 1 ? LEGGINGS : (i == 2 ? CHESTPLATE : (i == 3 ? HELMET : null)));
   }

   private ArmorSlot(int i) {
      this.slotIndex = i;
   }
}
