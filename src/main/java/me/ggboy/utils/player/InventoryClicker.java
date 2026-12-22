package me.ggboy.utils.player;

import me.ggboy.api.MinecraftAccess;
import net.minecraft.screen.slot.SlotActionType;
public class InventoryClicker {
   public SlotActionType actionType = null;
   public boolean oneShot = false;
   private int fromSlot = -1;
   private int toSlot = -1;
   public int button = 0;
   private boolean active = false;

   public InventoryClicker fromArmor(int i) {
      return this.fromInventorySlot(36 + (3 - i));
   }

   public void toHotbar(int i) {
      this.toInventorySlot(0 + i);
   }

   public void quickClickSlot(int i) {
      this.click(ContainerSlotUtils.getContainerSlot(i));
   }

   private void executeClick() {
      boolean flag = MinecraftAccess.mc.player.currentScreenHandler.getCursorStack().isEmpty();
      if (this.actionType == SlotActionType.SWAP) {
         this.button = this.fromSlot;
         this.fromSlot = this.toSlot;
      }

      if (this.actionType != null && this.fromSlot != -1 && this.toSlot != -1) {
         this.sendClickSlot(this.fromSlot);
         if (this.oneShot) {
            this.sendClickSlot(this.toSlot);
         }
      }

      SlotActionType actionType = this.actionType;
      boolean flag2 = this.oneShot;
      int i = this.fromSlot;
      int i2 = this.toSlot;
      this.actionType = null;
      this.oneShot = false;
      this.fromSlot = -1;
      this.toSlot = -1;
      this.button = 0;
      if (!this.active
         && flag
         && actionType == SlotActionType.PICKUP
         && flag2
         && i != -1
         && i2 != -1
         && !MinecraftAccess.mc.player.currentScreenHandler.getCursorStack().isEmpty()) {
         this.active = true;
         InventoryUtils.pickupClick().click(i);
         this.active = false;
      }
   }

   public void toContainerSlot(int i) {
      this.toSlot = i;
      this.executeClick();
   }

   public void quickClickMain(int i) {
      this.quickClickSlot(9 + i);
   }

   public InventoryClicker fromMain(int i) {
      return this.fromInventorySlot(9 + i);
   }

   public void toMain(int i) {
      this.toInventorySlot(9 + i);
   }

   public InventoryClicker fromInventorySlot(int i) {
      return this.fromContainerSlot(ContainerSlotUtils.getContainerSlot(i));
   }

   public void quickClickOffhand() {
      this.quickClickSlot(45);
   }

   public InventoryClicker fromOffhand() {
      return this.fromInventorySlot(45);
   }

   private void sendClickSlot(int i) {
      MinecraftAccess.mc
         .interactionManager
         .clickSlot(MinecraftAccess.mc.player.currentScreenHandler.syncId, i, this.button, this.actionType, MinecraftAccess.mc.player);
   }

   public void quickClickHotbar(int i) {
      this.quickClickSlot(0 + i);
   }

   public void toInventorySlot(int i) {
      this.toContainerSlot(ContainerSlotUtils.getContainerSlot(i));
   }

   public InventoryClicker fromHotbar(int i) {
      return this.fromInventorySlot(0 + i);
   }

   public void click(int i) {
      this.fromSlot = this.toSlot = i;
      this.executeClick();
   }

   public void toOffhand() {
      this.toInventorySlot(45);
   }

   public void quickClickArmor(int i) {
      this.quickClickSlot(36 + (3 - i));
   }

   public void toArmor(int i) {
      this.toInventorySlot(36 + (3 - i));
   }

   public InventoryClicker fromContainerSlot(int i) {
      this.fromSlot = i;
      return this;
   }
}
