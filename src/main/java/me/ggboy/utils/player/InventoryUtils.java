package me.ggboy.utils.player;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Predicate;
import me.ggboy.GGBoyClient;
import me.ggboy.api.MinecraftAccess;
import me.ggboy.api.ducks.SyncSelectedAccess;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.component.ComponentChanges;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.component.type.PotionContentsComponent;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.PotionItem;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtInt;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket;
import net.minecraft.potion.Potion;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;
public class InventoryUtils implements MinecraftAccess {
   private static final InventoryClicker inventoryClicker = new InventoryClicker();
   public static int savedHotbarSlot = -1;
   public static int pendingSlot = -1;
   public static int swapBackTarget = -1;
   public static int swapBackOriginal = -1;

   public static int getPotionAmplifier(ItemStack stack, StatusEffect statusEffect) {
      if (!(stack.getItem() instanceof PotionItem)) {
         return -1;
      } else {
         Item item = stack.getItem();
         if (item == Items.SPLASH_POTION && stack.hasChangedComponent(DataComponentTypes.POTION_CONTENTS)) {
            ComponentChanges componentChanges = stack.getComponentChanges();
            if (componentChanges != null && componentChanges.<PotionContentsComponent>get(DataComponentTypes.POTION_CONTENTS) != null) {
               Optional optional = componentChanges.get(DataComponentTypes.POTION_CONTENTS);
               PotionContentsComponent potionContentsComponent = (PotionContentsComponent)optional.get();
               RegistryEntry registryEntry = (RegistryEntry)potionContentsComponent.potion().get();
               if (registryEntry != null) {
                  Potion value = (Potion)registryEntry.value();
                  AtomicInteger atomicInteger = new AtomicInteger(-1);
                  value.getEffects().stream().forEach(arg -> {
                     if (arg.getEffectType().value() == statusEffect) {
                        atomicInteger.set(arg.getAmplifier());
                     }
                  });
                  return atomicInteger.get();
               }
            }
         }

         return -1;
      }
   }

   public static boolean isHighHashSword(ItemStack stack) {
      Item item = stack.getItem();
      if (item.getRegistryEntry().isIn(ItemTags.SWORDS)) {
         Integer integer = getOriginalHash(stack);
         if (integer != null && integer >= 1296) {
            return true;
         }

         Text customName = stack.getCustomName();
         if (customName != null) {
            String string = customName.getString();
            if (string.contains("1.21.11") && string.contains("Spear")) {
               return true;
            }
         }
      }

      return false;
   }

   public static SlotResult findStack(Predicate predicate) {
      return mc.player == null ? new SlotResult(0, 0) : findStackInRange(predicate, 0, mc.player.getInventory().size());
   }

   public static SlotResult findItems(Item... value) {
      return findStack(arg -> {
         for (Item item : value) {
            if (((ItemStack) arg).getItem() == item) {
               return true;
            }
         }

         return false;
      });
   }

   public static int findByTranslationKey(String s) {
      int i = 0;

      do {
         ItemStack stack = mc.player.getInventory().getStack(i);
         if (stack != ItemStack.EMPTY) {
            if (stack.getItem().getTranslationKey().contains(s)) {
               return i < 9 ? i + 36 : i;
            }

            if (stack.getItem() instanceof BlockItem) {
               return i < 9 ? i + 36 : i;
            }
         }
      } while (++i < 45);

      return -1;
   }

   public static SlotResult findStackInRange(Predicate predicate, int i, int i2) {
      if (mc.player == null) {
         return new SlotResult(0, 0);
      } else {
         int i3 = -1;
         int i4 = 0;

         for (int i5 = i; i5 <= i2; i5++) {
            ItemStack stack = mc.player.getInventory().getStack(i5);
            if (predicate.test(stack)) {
               while (true) {
                  i3 = i5;

                  do {
                     i4 += stack.getCount();

                     do {
                        if (++i5 > i2) {
                           return new SlotResult(i3, i4);
                        }

                        stack = mc.player.getInventory().getStack(i5);
                     } while (!predicate.test(stack));
                  } while (i3 != -1);
               }
            }
         }

         return new SlotResult(i3, i4);
      }
   }

   public static void selectHotbarSlot(int i) {
      if (i >= 0 && i <= 8) {
         if (i != GGBoyClient.hotbarSlotTracker.getServerSlot()) {
            if (i != mc.player.getInventory().selectedSlot) {
               mc.player.getInventory().selectedSlot = i;
               mc.interactionManager.syncSelectedSlot();
               ItemStack[] stacks = new ItemStack[9];
               int i2 = 0;

               do {
                  stacks[i2] = mc.player.getInventory().getStack(i2);
               } while (++i2 < 9);

               GGBoyClient.hotbarSlotTracker.inventorySnapshots.add(new InventorySnapshot(stacks, GGBoyClient.hotbarSlotTracker.getServerSlot(), i));
            }
         }
      }
   }

   public static void pickupSwapRaw(int i, int i2) {
      mc.interactionManager.clickSlot(mc.player.currentScreenHandler.syncId, ContainerSlotUtils.getContainerSlot(i), 0, SlotActionType.PICKUP, mc.player);
      mc.interactionManager.clickSlot(mc.player.currentScreenHandler.syncId, i2, 0, SlotActionType.PICKUP, mc.player);
      mc.interactionManager.clickSlot(mc.player.currentScreenHandler.syncId, ContainerSlotUtils.getContainerSlot(i), 0, SlotActionType.PICKUP, mc.player);
      mc.player.networkHandler.sendPacket(new ClientCommandC2SPacket(mc.player, Mode.RELEASE_SHIFT_KEY));
   }

   public static int findHotbarContainerSlot(Item item) {
      int i = 0;

      do {
         ItemStack stack = mc.player.getInventory().getStack(i);
         if (stack.getItem() == item) {
            return i + 36;
         }
      } while (++i < 9);

      return -1;
   }

   public static void dropCursorStack() {
      if (!mc.player.currentScreenHandler.getCursorStack().isEmpty()) {
         mc.interactionManager.clickSlot(mc.player.currentScreenHandler.syncId, -999, 0, SlotActionType.PICKUP, mc.player);
      }
   }

   public static int findFirstSlotByClass(Class clazz) {
      int i = 0;

      while (!clazz.isInstance(mc.player.getInventory().getStack(i).getItem())) {
         if (++i >= 36) {
            return -1;
         }
      }

      return i;
   }

   public static boolean hasAnyItem(Item... value) {
      Predicate predicate = arg -> {
         for (Item item : value) {
            if (((ItemStack) arg).isOf(item)) {
               return true;
            }
         }

         return false;
      };
      return predicate.test(mc.player.getOffHandStack());
   }

   public static SlotResult findInHandOrHotbar(Predicate predicate) {
      if (predicate.test(mc.player.getOffHandStack())) {
         return new SlotResult(45, mc.player.getOffHandStack().getCount());
      } else {
         return predicate.test(mc.player.getMainHandStack())
            ? new SlotResult(mc.player.getInventory().selectedSlot, mc.player.getMainHandStack().getCount())
            : findStackInRange(predicate, 0, 8);
      }
   }

   public static InventoryClicker quickMoveClick() {
      inventoryClicker.actionType = SlotActionType.QUICK_MOVE;
      return inventoryClicker;
   }

   public static int findBlockSlot(Block block) {
      return findSlotIncludingOffhand(Item.fromBlock(block));
   }

   public static SlotResult findEmptySlot() {
      return findStack(refArg -> ((ItemStack) refArg).isEmpty());
   }

   public static boolean isMainHandAny(Item... value) {
      return matchesMainHand(arg -> {
         for (Item item : value) {
            if (((ItemStack) arg).isOf(item)) {
               return true;
            }
         }

         return false;
      }) || matchesOffhand(arg -> {
         for (Item item : value) {
            if (((ItemStack) arg).isOf(item)) {
               return true;
            }
         }

         return false;
      });
   }

   public static int findContainerSlotByClass(Class clazz) {
      int i = 0;

      do {
         ItemStack stack = mc.player.getInventory().getStack(i);
         if (stack != ItemStack.EMPTY) {
            if (clazz.isInstance(stack.getItem())) {
               return i < 9 ? i + 36 : i;
            }

            if (stack.getItem() instanceof BlockItem && clazz.isInstance(((BlockItem)stack.getItem()).getBlock())) {
               return i < 9 ? i + 36 : i;
            }
         }
      } while (++i < 45);

      return -1;
   }

   public static SlotResult findInMainInventory(Item item) {
      return findStackInRange(arg -> ((ItemStack) arg).getItem() == item, 9, 35);
   }

   public static boolean matchesOffhand(Predicate predicate) {
      return predicate.test(mc.player.getOffHandStack());
   }

   public static SlotResult findItemsInHandOrHotbar(Item... value) {
      return findInHandOrHotbar(arg -> {
         for (Item item : value) {
            if (((ItemStack) arg).getItem() == item) {
               return true;
            }
         }

         return false;
      });
   }

   public static Integer getOriginalHash(ItemStack stack) {
      NbtComponent nbtComponent = stack.get(DataComponentTypes.CUSTOM_DATA);
      if (nbtComponent != null) {
         NbtCompound nbt = nbtComponent.getNbt();
         if (nbt != null && nbt.get("VV|original_hashes") instanceof NbtCompound arg && arg.get("id") instanceof NbtInt nbtInt) {
            return nbtInt.intValue();
         }

         if (nbt != null && nbt.get("VB|Protocol1_21_11To1_21_9|id") instanceof NbtInt nbtInt2) {
            return nbtInt2.intValue();
         }
      }

      return null;
   }

   public static int findSplashPotion(StatusEffect statusEffect, int i) {
      int i2 = 0;

      do {
         ItemStack stack = mc.player.getInventory().getStack(i2);
         if (stack.getItem() == Items.SPLASH_POTION && hasSplashPotionEffect(stack, statusEffect, i)) {
            return i2;
         }
      } while (++i2 < 9);

      return -1;
   }

   public static void pickupSwap(int i, int i2) {
      mc.interactionManager.clickSlot(mc.player.currentScreenHandler.syncId, ContainerSlotUtils.getContainerSlot(i), 0, SlotActionType.PICKUP, mc.player);
      mc.interactionManager.clickSlot(mc.player.currentScreenHandler.syncId, ContainerSlotUtils.getContainerSlot(i2), 0, SlotActionType.PICKUP, mc.player);
      mc.interactionManager.clickSlot(mc.player.currentScreenHandler.syncId, ContainerSlotUtils.getContainerSlot(i), 0, SlotActionType.PICKUP, mc.player);
   }

   public static InventoryClicker pickup() {
      inventoryClicker.actionType = SlotActionType.PICKUP;
      inventoryClicker.oneShot = true;
      return inventoryClicker;
   }

   public static boolean hasSplashPotionEffect(ItemStack stack, StatusEffect statusEffect, int i) {
      if (!(stack.getItem() instanceof PotionItem)) {
         return false;
      } else {
         Item item = stack.getItem();
         if (item == Items.SPLASH_POTION && stack.hasChangedComponent(DataComponentTypes.POTION_CONTENTS)) {
            ComponentChanges componentChanges = stack.getComponentChanges();
            if (componentChanges != null && componentChanges.<PotionContentsComponent>get(DataComponentTypes.POTION_CONTENTS) != null) {
               Optional optional = componentChanges.get(DataComponentTypes.POTION_CONTENTS);
               PotionContentsComponent potionContentsComponent = (PotionContentsComponent)optional.get();
               RegistryEntry registryEntry = (RegistryEntry)potionContentsComponent.potion().get();
               if (registryEntry != null) {
                  Potion value = (Potion)registryEntry.value();
                  AtomicBoolean atomicBoolean = new AtomicBoolean(false);
                  value.getEffects().stream().forEach(arg -> {
                     if (arg.getEffectType().value() == statusEffect && arg.getAmplifier() >= i) {
                        atomicBoolean.set(true);
                     }
                  });
                  return atomicBoolean.get();
               }
            }
         }

         return false;
      }
   }

   public static void swapWithOffhand(int i) {
      pickupSwapRaw(i, 45);
   }

   public static boolean restoreHotbarSlot() {
      if (savedHotbarSlot == -1) {
         return false;
      } else {
         boolean flag = selectHotbarAndSave(savedHotbarSlot, false);
         savedHotbarSlot = -1;
         return flag;
      }
   }

   public static SlotResult findBestTool(BlockState state) {
      float f = 1.0F;
      int i = -1;
      int i2 = 0;

      do {
         ItemStack stack = mc.player.getInventory().getStack(i2);
         if (stack.isSuitableFor(state)) {
            float f2 = stack.getMiningSpeedMultiplier(state);
            if (f2 > f) {
               f = f2;
               i = i2;
            }
         }
      } while (++i2 < 9);

      return new SlotResult(i, 1);
   }

   public static SlotResult findItemSlot(boolean flag, Item... value) {
      Predicate predicate = arg -> {
         for (Item item : value) {
            if (((ItemStack) arg).getItem() == item) {
               return true;
            }
         }

         return false;
      };
      if (flag) {
         return findInHandOrHotbar(predicate);
      } else {
         return predicate.test(mc.player.getMainHandStack())
            ? new SlotResult(mc.player.getInventory().selectedSlot, mc.player.getMainHandStack().getCount())
            : findStackInRange(predicate, 0, 8);
      }
   }

   public static boolean hasItemInInventory(Item... value) {
      Predicate predicate = arg -> {
         for (Item item : value) {
            if (((ItemStack) arg).isOf(item)) {
               return true;
            }
         }

         return false;
      };
      return predicate.test(mc.player.getMainHandStack());
   }

   public static int findSplashPotionAlt(StatusEffect statusEffect, int i) {
      int i2 = 0;
      ItemStack stack = mc.player.getInventory().getStack(i2);
      if (stack.getItem() != Items.SPLASH_POTION) {
         i2++;
      } else {
         if (hasSplashPotionEffect(stack, statusEffect, i)) {
            return i2 < 9 ? i2 + 36 : i2;
         }

         if (++i2 >= 36) {
            return -1;
         }
      }

      do {
         stack = mc.player.getInventory().getStack(i2);
         if (stack.getItem() == Items.SPLASH_POTION && hasSplashPotionEffect(stack, statusEffect, i)) {
            return i2 < 9 ? i2 + 36 : i2;
         }
      } while (++i2 < 36);

      return -1;
   }

   public static int indexOfItem(Item item) {
      int i = 0;
      ItemStack stack = mc.player.getInventory().getStack(0);
      if (stack.getItem() != item) {
         stack = mc.player.getInventory().getStack(++i);
         if (stack.getItem() != item) {
            do {
               if (++i >= 45) {
                  return -1;
               }

               stack = mc.player.getInventory().getStack(i);
            } while (stack.getItem() != item);

            if (i >= 9) {
               return i;
            }
         }
      }

      return i + 36;
   }

   public static InventoryClicker throwClick() {
      inventoryClicker.actionType = SlotActionType.THROW;
      inventoryClicker.button = 1;
      return inventoryClicker;
   }

   public static List findAllSlotsByClass(Class clazz) {
      ArrayList list = new ArrayList();
      int i = 0;

      do {
         if (clazz.isInstance(mc.player.getInventory().getStack(i).getItem())) {
            list.add(i);
         }
      } while (++i < 36);

      return list;
   }

   public static boolean hasItemMatching(Predicate predicate) {
      if (matchesHeldItem(predicate)) {
         return true;
      } else {
         int i = 0;

         do {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (predicate.test(stack)) {
               return true;
            }
         } while (++i < 8);

         return false;
      }
   }

   private InventoryUtils() {
   }

   public static InventoryClicker swapClick() {
      inventoryClicker.actionType = SlotActionType.SWAP;
      return inventoryClicker;
   }

   public static int findBestSplashPotion(StatusEffect statusEffect) {
      int i = -1;
      int i2 = -1;
      int i3 = 0;

      do {
         ItemStack stack = mc.player.getInventory().getStack(i3);
         if (stack.getItem() == Items.SPLASH_POTION) {
            int i4 = getPotionAmplifier(stack, statusEffect);
            if (i4 > i2) {
               outerLoop:
               while (true) {
                  i2 = i4;
                  i = i3;

                  while (++i3 < 36) {
                     stack = mc.player.getInventory().getStack(i3);
                     if (stack.getItem() == Items.SPLASH_POTION) {
                        i4 = getPotionAmplifier(stack, statusEffect);
                        if (i4 > i2) {
                           continue outerLoop;
                        }
                     }
                  }

                  if (i >= 0) {
                     return i < 9 ? i + 36 : i;
                  }

                  return i;
               }
            }
         }
      } while (++i3 < 36);

      return i;
   }

   public static void swapWithSelectedSlot(int i) {
      swapSlotWithHotbar(i, mc.player.getInventory().selectedSlot);
   }

   public static int findBestSplashPotionAlt(StatusEffect statusEffect) {
      int i = -1;
      int i2 = -1;
      int i3 = 0;

      do {
         ItemStack stack = mc.player.getInventory().getStack(i3);
         if (stack.getItem() == Items.SPLASH_POTION) {
            int i4 = getPotionAmplifier(stack, statusEffect);
            if (i4 > i2) {
               i2 = i4;
               i = i3;
            }
         }
      } while (++i3 < 9);

      return i;
   }

   public static int findMainSlot(Item item) {
      int i = 9;

      do {
         ItemStack stack = mc.player.getInventory().getStack(i);
         if (stack.getItem() == item) {
            return i;
         }
      } while (++i < 45);

      return -1;
   }

   public static boolean hasAnyItemInAll(Item... value) {
      return hasItemMatching(arg -> {
         for (Item item : value) {
            if (((ItemStack) arg).isOf(item)) {
               return true;
            }
         }

         return false;
      });
   }

   public static int findSlotIncludingOffhand(Item item) {
      int i = 0;
      ItemStack stack = mc.player.getInventory().getStack(i);
      if (stack.getItem() != item) {
         do {
            if (++i >= 45) {
               return -1;
            }

            stack = mc.player.getInventory().getStack(i);
         } while (stack.getItem() != item);

         if (i >= 9) {
            return i;
         }
      }

      return i + 36;
   }

   public static boolean matchesHeldItem(Predicate predicate) {
      return predicate.test(mc.player.getMainHandStack()) || predicate.test(mc.player.getOffHandStack());
   }

   public static void swapWithSelectedHotbarSlot(int i) {
      swapSlotWithHotbar(i, mc.player.getInventory().selectedSlot);
   }

   public static boolean selectHotbarAndSave(int i, boolean flag) {
      if (i == 45) {
         return true;
      } else if (i >= 0 && i <= 8) {
         if (flag && savedHotbarSlot == -1) {
            savedHotbarSlot = mc.player.getInventory().selectedSlot;
         } else if (!flag) {
            savedHotbarSlot = -1;
         }

         mc.player.getInventory().selectedSlot = i;
         ((SyncSelectedAccess)mc.interactionManager).meteor$syncSelected();
         return true;
      } else {
         return false;
      }
   }

   public static List findAllItemSlots(Item item) {
      ArrayList list = new ArrayList();
      Item[] items = new Item[]{item};
      if (!findStack(arg -> {
         for (Item item2 : items) {
            if (((ItemStack) arg).getItem() == item2) {
               return true;
            }
         }

         return false;
      }).isFound()) {
         return list;
      } else {
         int i = 0;

         do {
            if (mc.player.getInventory().getStack(i).getItem() == item) {
               list.add(i);
            }
         } while (++i < 36);

         return list;
      }
   }

   public static List getPotionEffects(ItemStack stack) {
      ArrayList list = new ArrayList();
      if (stack == null) {
         return list;
      } else {
         Item item = stack.getItem();
         if (item != Items.POTION && item != Items.SPLASH_POTION && item != Items.LINGERING_POTION) {
            return list;
         } else {
            ComponentChanges componentChanges = stack.getComponentChanges();
            if (componentChanges != null && componentChanges.<PotionContentsComponent>get(DataComponentTypes.POTION_CONTENTS) != null) {
               Optional optional = componentChanges.get(DataComponentTypes.POTION_CONTENTS);
               PotionContentsComponent potionContentsComponent = (PotionContentsComponent)optional.get();
               RegistryEntry registryEntry = (RegistryEntry)potionContentsComponent.potion().get();
               if (registryEntry != null) {
                  Potion value = (Potion)registryEntry.value();
                  return value.getEffects();
               }
            }

            return list;
         }
      }
   }

   public static int findBlockSlotByClass(Class clazz) {
      int i = 0;

      do {
         ItemStack stack = mc.player.getInventory().getStack(i);
         if (!stack.isEmpty()
            && stack.getItem() instanceof BlockItem
            && clazz.isInstance(((BlockItem)mc.player.getInventory().getStack(i).getItem()).getBlock())) {
            return i;
         }
      } while (++i < 36);

      return -1;
   }

   public static void closeHandledScreen() {
      mc.player.networkHandler.sendPacket(new CloseHandledScreenC2SPacket(mc.player.currentScreenHandler.syncId));
   }

   public static boolean matchesMainHand(Predicate predicate) {
      return predicate.test(mc.player.getMainHandStack());
   }

   public static SlotResult findNonMatchingHotbarSlot(Item item) {
      return findStackInRange(arg -> ((ItemStack) arg).getItem() != item, 0, 8);
   }

   public static InventoryClicker pickupClick() {
      inventoryClicker.actionType = SlotActionType.PICKUP;
      return inventoryClicker;
   }

   public static void swapSlotWithHotbar(int i, int i2) {
      if (i == swapBackTarget) {
         selectHotbarSlot(swapBackOriginal);
         swapBackTarget = -1;
         swapBackOriginal = -1;
      } else if (i - 36 != i2) {
         mc.interactionManager.clickSlot(mc.player.currentScreenHandler.syncId, i, i2, SlotActionType.SWAP, mc.player);
      }
   }
}
