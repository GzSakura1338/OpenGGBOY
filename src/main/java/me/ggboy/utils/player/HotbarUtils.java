package me.ggboy.utils.player;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;
import me.ggboy.GGBoyClient;
import me.ggboy.api.MinecraftAccess;
import me.ggboy.mixins.accessors.ClientPlayerInteractionManagerAccessor;
import net.minecraft.block.BlockState;
import net.minecraft.client.gui.screen.ingame.CreativeInventoryScreen;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.gui.screen.ingame.ShulkerBoxScreen;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.Hand;
public class HotbarUtils implements MinecraftAccess {
   public static String[] SWITCH_MODES = new String[]{"None", "Normal", "Silent", "AltPickup", "AltSwap"};
   public static String[] SIMPLE_SWITCH_MODES = new String[]{"Normal", "Silent"};
   public static int HOTBAR_START = 0;
   public static int HOTBAR_END = 8;
   public static int INV_START = 9;
   public static int INV_END = 35;

   public static void restoreSlot(String s, int i, int i2) {
      if (!Objects.equals("None".toUpperCase(), s.toUpperCase())) {
         if (i2 != -1) {
            switch (s) {
               case "Silent":
                     if (i2 == GGBoyClient.playerStateTracker.getSelectedSlot()) {
                        return;
                     }

                     mc.getNetworkHandler().sendPacket(new UpdateSelectedSlotC2SPacket(i2));
                  
                  break;
               case "AltPickup":
                     swapSlots("Pickup", i, i2);
                  
                  break;
               case "AltSwap":
                     swapSlots("Swap", i, i2);
                  
            }
         }
      }
   }

   public static List findSlotsByClass(Class clazz) {
      ArrayList list = new ArrayList();
      int i = 0;

      do {
         if (clazz.isInstance(mc.player.getInventory().getStack(i).getItem())) {
            list.add(i);
         }
      } while (++i < 36);

      return list;
   }

   public static Hand getHandForSlot(int i) {
      if (i == 45) {
         return Hand.OFF_HAND;
      } else {
         return i == mc.player.getInventory().selectedSlot ? Hand.MAIN_HAND : null;
      }
   }

   public static int findSlotByType(Class clazz) {
      return findSlotByTypeInRange(clazz, 0, 35);
   }

   public static void equipArmor(int i, ArmorSlot armorSlot, boolean flag) {
      if (armorSlot != null) {
         mc.interactionManager
            .clickSlot(mc.player.currentScreenHandler.syncId, ContainerSlotUtils.getContainerSlot(i), 0, SlotActionType.PICKUP, mc.player);
         mc.interactionManager.clickSlot(mc.player.currentScreenHandler.syncId, armorSlot.getSlotIndex(), 0, SlotActionType.PICKUP, mc.player);
         mc.interactionManager
            .clickSlot(mc.player.currentScreenHandler.syncId, ContainerSlotUtils.getContainerSlot(i), 0, SlotActionType.PICKUP, mc.player);
         if (flag) {
            mc.player.networkHandler.sendPacket(new ClientCommandC2SPacket(mc.player, Mode.RELEASE_SHIFT_KEY));
         }
      }
   }

   public static int findHardestBlockSlot(int i, int i2) {
      float f = -1.0F;
      int i3 = -1;

      for (int i4 = i; i4 <= i2; i4++) {
         if (mc.player.getInventory().getStack(i4).getItem() instanceof BlockItem blockItem) {
            float f2 = blockItem.getBlock().getHardness();
            if (f2 == -1.0F) {
               return i4;
            }

            if (f2 > f) {
               f = f2;
               i3 = i4;
            }
         }
      }

      return i3;
   }

   public static int findBestToolSlot(BlockState state, int i, int i2) {
      double d = -1.0;
      int i3 = -1;

      for (int i4 = i; i4 <= i2; i4++) {
         double d2 = mc.player.getInventory().getStack(i4).getMiningSpeedMultiplier(state);
         if (d2 > d) {
            d = d2;
            i3 = i4;
         }
      }

      return i3;
   }

   public static void closeHandledScreen() {
      mc.player.networkHandler.sendPacket(new CloseHandledScreenC2SPacket(mc.player.currentScreenHandler.syncId));
   }

   public static int findSlotWithMinCount(Item item, int i) {
      int i2 = 35;

      do {
         ItemStack stack = mc.player.getInventory().getStack(i2);
         if (stack.getItem() == item && mc.player.getInventory().getStack(i2).getCount() >= i) {
            return i2;
         }
      } while (--i2 >= 9);

      return -1;
   }

   public static int findFirstItemSlotInRange(Item item, int i, int i2) {
      for (int i3 = i; i3 <= i2; i3++) {
         ItemStack stack = mc.player.getInventory().getStack(i3);
         if (stack.getItem() == item) {
            return i3;
         }
      }

      return -1;
   }

   public static int hotbarToContainerSlot(int i) {
      return i >= 0 && i <= 8 ? 36 + i : i;
   }

   public static int findFirstDifferentSlot(Item item) {
      int i = 8;

      do {
         ItemStack stack = mc.player.getInventory().getStack(i);
         if (stack.getItem() != item) {
            return i;
         }
      } while (--i >= 0);

      return -1;
   }

   public static boolean isOffhandSlot(int i) {
      return getHandForSlot(i) == Hand.OFF_HAND;
   }

   public static boolean isInventoryScreenOpen() {
      return mc.currentScreen instanceof InventoryScreen
         || mc.currentScreen instanceof CreativeInventoryScreen
         || mc.currentScreen instanceof GenericContainerScreen
         || mc.currentScreen instanceof ShulkerBoxScreen;
   }

   public static int findSlotByTypeInRange(Class clazz, int i, int i2) {
      for (int i3 = i2; i3 >= i; i3--) {
         ItemStack stack = mc.player.getInventory().getStack(i3);
         if (stack.getItem().getClass().isAssignableFrom(clazz)) {
            return i3;
         }
      }

      return -1;
   }

   public static int findStorageSlotByType(Class clazz) {
      return findSlotByTypeInRange(clazz, 9, 35);
   }

   public static int findLastHotbarItemSlot(Item item) {
      return findLastItemSlotInRange(item, 0, 8);
   }

   public static int findHotbarSlotByType(Class clazz) {
      return findSlotByTypeInRange(clazz, 0, 8);
   }

   public static void selectSlot(String s, int i, int i2) {
      if (!Objects.equals("None".toUpperCase(), s.toUpperCase())) {
         if (i != -1 && i2 != -1 && i != GGBoyClient.playerStateTracker.getSelectedSlot()) {
            switch (s) {
               case "Normal":
                     mc.player.getInventory().selectedSlot = i;
                     ((ClientPlayerInteractionManagerAccessor)mc.interactionManager).invokeSyncSelectedSlot();
                  
                  break;
               case "Silent":
                     mc.getNetworkHandler().sendPacket(new UpdateSelectedSlotC2SPacket(i));
                  
                  break;
               case "AltPickup":
                     swapSlots("Pickup", i, i2);
                  
                  break;
               case "AltSwap":
                     swapSlots("Swap", i, i2);
                  
            }
         }
      }
   }

   public static int findLastStorageItemSlot(Item item) {
      return findLastItemSlotInRange(item, 9, 35);
   }

   public static int findFirstItemSlot(Item item) {
      return findFirstItemSlotInRange(item, 0, 35);
   }

   public static int findBestUtilityItemSlot(int i, int i2) {
      int i3 = -1;
      int i4 = -1;
      int i5 = -1;
      int i6 = -1;
      int i7 = -1;
      int i8 = -1;

      for (int i9 = i2; i9 >= i; i9--) {
         ItemStack stack = mc.player.getInventory().getStack(i9);
         if (stack.getItem() == Items.NETHERITE_SWORD) {
            i3 = i9;
         }

         if (stack.getItem() == Items.DIAMOND_SWORD) {
            i4 = i9;
         }

         if (stack.getItem() == Items.IRON_SWORD) {
            i5 = i9;
         }

         if (stack.getItem() == Items.GOLDEN_SWORD) {
            i6 = i9;
         }

         if (stack.getItem() == Items.STONE_SWORD) {
            i7 = i9;
         }

         if (stack.getItem() == Items.WOODEN_SWORD) {
            i8 = i9;
         }
      }

      if (i3 != -1) {
         return i3;
      } else if (i4 != -1) {
         return i4;
      } else if (i5 != -1) {
         return i5;
      } else if (i6 != -1) {
         return i6;
      } else {
         return i7 != -1 ? i7 : i8;
      }
   }

   public static HashMap snapshotInventory() {
      HashMap map = new HashMap();
      int i = 0;

      do {
         map.put(i, mc.player.getInventory().getStack(i).getItem());
      } while (++i < 9);

      return map;
   }

   public static int countItem(Item item) {
      int i = 0;
      int i2 = 35;

      do {
         ItemStack stack = mc.player.getInventory().getStack(i2);
         if (stack.getItem() == item) {
            i += stack.getCount();
         }
      } while (--i2 >= 0);

      return i;
   }

   public static void swapSlots(String s, int i, int i2) {
      switch (s) {
         case "Pickup":
               mc.interactionManager.clickSlot(mc.player.currentScreenHandler.syncId, hotbarToContainerSlot(i), 0, SlotActionType.PICKUP, mc.player);
               mc.interactionManager.clickSlot(mc.player.currentScreenHandler.syncId, hotbarToContainerSlot(i2), 0, SlotActionType.PICKUP, mc.player);
               mc.interactionManager.clickSlot(mc.player.currentScreenHandler.syncId, hotbarToContainerSlot(i), 0, SlotActionType.PICKUP, mc.player);
            
            break;
         case "Swap":
               mc.interactionManager.clickSlot(mc.player.currentScreenHandler.syncId, hotbarToContainerSlot(i), i2, SlotActionType.SWAP, mc.player);
            
      }
   }

   public static int findLastItemSlot(Item item) {
      return findLastItemSlotInRange(item, 0, 35);
   }

   public static int findEmptySlot(int i, int i2) {
      for (int i3 = i2; i3 >= i; i3--) {
         ItemStack stack = mc.player.getInventory().getStack(i3);
         if (stack.isEmpty()) {
            return i3;
         }
      }

      return -1;
   }

   public static boolean isMainHandSlot(int i) {
      return getHandForSlot(i) == Hand.MAIN_HAND;
   }

   public static int findLastItemSlotInRange(Item item, int i, int i2) {
      for (int i3 = i2; i3 >= i; i3--) {
         ItemStack stack = mc.player.getInventory().getStack(i3);
         if (stack.getItem() == item) {
            return i3;
         }
      }

      return -1;
   }
}
