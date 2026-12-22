package me.ggboy.modules.misc;

import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.utils.player.ContainerSlotUtils;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.SlotActionType;
public class InvSorter extends Module {
   public InvSorter() {
      super("InvSorter", "背包整理", ModuleCategory.MISCELLANEOUS);
      this.setDescription("背包整理");
   }

   public void mergeInventoryStacks() {
      int i = 9;
      ItemStack stack = mc.player.getInventory().getStack(i);
      if (!stack.isEmpty()) {
         int i2 = 10;
         ItemStack stack2 = mc.player.getInventory().getStack(i2);
         if (stack2.getItem().equals(stack.getItem()) && stack.getCount() < stack.getMaxCount() && stack.getCount() + stack2.getCount() <= stack.getMaxCount()) {
            mc.interactionManager
               .clickSlot(mc.player.currentScreenHandler.syncId, ContainerSlotUtils.getContainerSlot(i2), 0, SlotActionType.PICKUP, mc.player);
            mc.interactionManager
               .clickSlot(mc.player.currentScreenHandler.syncId, ContainerSlotUtils.getContainerSlot(i), 0, SlotActionType.PICKUP, mc.player);
         }

         while (++i2 < 36) {
            stack2 = mc.player.getInventory().getStack(i2);
            if (stack2.getItem().equals(stack.getItem())) {
               if (i2 == 10) {
                  if (stack.getCount() < stack.getMaxCount() && stack.getCount() + stack2.getCount() <= stack.getMaxCount()) {
                     mc.interactionManager
                        .clickSlot(mc.player.currentScreenHandler.syncId, ContainerSlotUtils.getContainerSlot(i2), 0, SlotActionType.PICKUP, mc.player);
                     mc.interactionManager
                        .clickSlot(mc.player.currentScreenHandler.syncId, ContainerSlotUtils.getContainerSlot(i), 0, SlotActionType.PICKUP, mc.player);
                  }
               } else {
                  ClientPlayerInteractionManager clientPlayerInteractionManager;
                  int i3;
                  int i4;
                  if (stack.getCount() + stack2.getCount() <= stack.getMaxCount()) {
                     mc.interactionManager
                        .clickSlot(mc.player.currentScreenHandler.syncId, ContainerSlotUtils.getContainerSlot(i2), 0, SlotActionType.PICKUP, mc.player);
                     clientPlayerInteractionManager = mc.interactionManager;
                     i3 = mc.player.currentScreenHandler.syncId;
                     i4 = i;
                  } else {
                     mc.interactionManager
                        .clickSlot(mc.player.currentScreenHandler.syncId, ContainerSlotUtils.getContainerSlot(i2), 0, SlotActionType.PICKUP, mc.player);
                     clientPlayerInteractionManager = mc.interactionManager;
                     i3 = mc.player.currentScreenHandler.syncId;
                     i4 = ContainerSlotUtils.getContainerSlot(i);
                     ClientPlayerEntity player = mc.player;
                     SlotActionType PICKUP = SlotActionType.PICKUP;
                     int i5 = i4;
                     int i6 = i3;
                     clientPlayerInteractionManager.clickSlot(i6, i5, 0, PICKUP, player);
                     mc.interactionManager
                        .clickSlot(mc.player.currentScreenHandler.syncId, ContainerSlotUtils.getContainerSlot(10), 0, SlotActionType.PICKUP, mc.player);
                     clientPlayerInteractionManager = mc.interactionManager;
                     i3 = mc.player.currentScreenHandler.syncId;
                     i4 = i2;
                  }

                  clientPlayerInteractionManager.clickSlot(i3, ContainerSlotUtils.getContainerSlot(i4), 0, SlotActionType.PICKUP, mc.player);
               }
            }
         }
      }

      i++;

      do {
         stack = mc.player.getInventory().getStack(i);
         if (!stack.isEmpty()) {
            for (int i7 = i + 1; i7 < 36; i7++) {
               ItemStack stack3 = mc.player.getInventory().getStack(i7);
               if (stack3.getItem().equals(stack.getItem())) {
                  if (i7 == i + 1) {
                     if (stack.getCount() < stack.getMaxCount() && stack.getCount() + stack3.getCount() <= stack.getMaxCount()) {
                        mc.interactionManager
                           .clickSlot(mc.player.currentScreenHandler.syncId, ContainerSlotUtils.getContainerSlot(i7), 0, SlotActionType.PICKUP, mc.player);
                        mc.interactionManager
                           .clickSlot(mc.player.currentScreenHandler.syncId, ContainerSlotUtils.getContainerSlot(i), 0, SlotActionType.PICKUP, mc.player);
                     }
                  } else {
                     ClientPlayerInteractionManager clientPlayerInteractionManager2;
                     int i8;
                     int i9;
                     if (stack.getCount() + stack3.getCount() <= stack.getMaxCount()) {
                        mc.interactionManager
                           .clickSlot(mc.player.currentScreenHandler.syncId, ContainerSlotUtils.getContainerSlot(i7), 0, SlotActionType.PICKUP, mc.player);
                        clientPlayerInteractionManager2 = mc.interactionManager;
                        i8 = mc.player.currentScreenHandler.syncId;
                        i9 = i;
                     } else {
                        mc.interactionManager
                           .clickSlot(mc.player.currentScreenHandler.syncId, ContainerSlotUtils.getContainerSlot(i7), 0, SlotActionType.PICKUP, mc.player);
                        clientPlayerInteractionManager2 = mc.interactionManager;
                        i8 = mc.player.currentScreenHandler.syncId;
                        i9 = ContainerSlotUtils.getContainerSlot(i);
                        ClientPlayerEntity player2 = mc.player;
                        SlotActionType PICKUP2 = SlotActionType.PICKUP;
                        int i10 = i9;
                        int i11 = i8;
                        clientPlayerInteractionManager2.clickSlot(i11, i10, 0, PICKUP2, player2);
                        mc.interactionManager
                           .clickSlot(mc.player.currentScreenHandler.syncId, ContainerSlotUtils.getContainerSlot(i + 1), 0, SlotActionType.PICKUP, mc.player);
                        clientPlayerInteractionManager2 = mc.interactionManager;
                        i8 = mc.player.currentScreenHandler.syncId;
                        i9 = i7;
                     }

                     clientPlayerInteractionManager2.clickSlot(i8, ContainerSlotUtils.getContainerSlot(i9), 0, SlotActionType.PICKUP, mc.player);
                  }
               }
            }
         }
      } while (++i < 36);
   }

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      if (!this.isOutOfWorld()) {
         if (mc.currentScreen == null) {
            this.mergeInventoryStacks();
            this.setEnabled(false);
         }
      }
   }
}
