package me.ggboy.utils.player;

import me.ggboy.api.MinecraftAccess;
import net.minecraft.screen.AnvilScreenHandler;
import net.minecraft.screen.BeaconScreenHandler;
import net.minecraft.screen.BlastFurnaceScreenHandler;
import net.minecraft.screen.BrewingStandScreenHandler;
import net.minecraft.screen.CartographyTableScreenHandler;
import net.minecraft.screen.CraftingScreenHandler;
import net.minecraft.screen.EnchantmentScreenHandler;
import net.minecraft.screen.FurnaceScreenHandler;
import net.minecraft.screen.Generic3x3ContainerScreenHandler;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.GrindstoneScreenHandler;
import net.minecraft.screen.HopperScreenHandler;
import net.minecraft.screen.LecternScreenHandler;
import net.minecraft.screen.LoomScreenHandler;
import net.minecraft.screen.MerchantScreenHandler;
import net.minecraft.screen.PlayerScreenHandler;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.ShulkerBoxScreenHandler;
import net.minecraft.screen.SmokerScreenHandler;
import net.minecraft.screen.StonecutterScreenHandler;
public class ContainerSlotUtils implements MinecraftAccess {
   public static final int HOTBAR_START = 0;
   public static final int HOTBAR_END = 8;
   public static final int OFFHAND_SLOT = 45;
   public static final int INV_START = 9;
   public static final int INV_END = 35;
   public static final int ARMOR_START = 36;
   public static final int ARMOR_END = 39;

   private static int toFurnaceSlot(int i) {
      if (isHotbarSlot(i)) {
         return 30 + i;
      } else {
         return isMainInventorySlot(i) ? 3 + (i - 9) : -1;
      }
   }

   public static int getContainerSlot(int i) {
      if (mc.player == null) {
         return -1;
      } else {
         ScreenHandler currentScreenHandler = mc.player.currentScreenHandler;
         if (currentScreenHandler instanceof PlayerScreenHandler) {
            return toPlayerContainerSlot(i);
         } else if (currentScreenHandler instanceof GenericContainerScreenHandler genericContainerScreenHandler) {
            return toChestSlot(i, genericContainerScreenHandler.getRows());
         } else if (currentScreenHandler instanceof CraftingScreenHandler) {
            return toCraftingTableSlot(i);
         } else if (currentScreenHandler instanceof FurnaceScreenHandler) {
            return toFurnaceSlot(i);
         } else if (currentScreenHandler instanceof BlastFurnaceScreenHandler) {
            return toFurnaceSlot(i);
         } else if (currentScreenHandler instanceof SmokerScreenHandler) {
            return toFurnaceSlot(i);
         } else if (currentScreenHandler instanceof Generic3x3ContainerScreenHandler) {
            return toDispenserSlot(i);
         } else if (currentScreenHandler instanceof EnchantmentScreenHandler) {
            return toEnchantmentSlot(i);
         } else if (currentScreenHandler instanceof BrewingStandScreenHandler) {
            return toBrewingStandSlot(i);
         } else if (currentScreenHandler instanceof MerchantScreenHandler) {
            return toMerchantSlot(i);
         } else if (currentScreenHandler instanceof BeaconScreenHandler) {
            return toBeaconSlot(i);
         } else if (currentScreenHandler instanceof AnvilScreenHandler) {
            return toAnvilSlot(i);
         } else if (currentScreenHandler instanceof HopperScreenHandler) {
            return toHopperSlot(i);
         } else if (currentScreenHandler instanceof ShulkerBoxScreenHandler) {
            return toChestSlot(i, 3);
         } else if (currentScreenHandler instanceof CartographyTableScreenHandler) {
            return toCartographySlot(i);
         } else if (currentScreenHandler instanceof GrindstoneScreenHandler) {
            return toGrindstoneSlot(i);
         } else if (currentScreenHandler instanceof LecternScreenHandler) {
            return -1;
         } else if (currentScreenHandler instanceof LoomScreenHandler) {
            return toLoomSlot(i);
         } else {
            return currentScreenHandler instanceof StonecutterScreenHandler ? toStonecutterSlot(i) : -1;
         }
      }
   }

   private static int toEnchantmentSlot(int i) {
      if (isHotbarSlot(i)) {
         return 29 + i;
      } else {
         return isMainInventorySlot(i) ? 2 + (i - 9) : -1;
      }
   }

   public static boolean isMainInventorySlot(int i) {
      return i >= 9 && i <= 35;
   }

   private static int toChestSlot(int i, int i2) {
      if (isHotbarSlot(i)) {
         return (i2 + 3) * 9 + i;
      } else {
         return isMainInventorySlot(i) ? i2 * 9 + (i - 9) : -1;
      }
   }

   private static int toLoomSlot(int i) {
      if (isHotbarSlot(i)) {
         return 31 + i;
      } else {
         return isMainInventorySlot(i) ? 4 + (i - 9) : -1;
      }
   }

   public static boolean isArmorSlot(int i) {
      return i >= 36 && i <= 39;
   }

   private static int toPlayerContainerSlot(int i) {
      if (isHotbarSlot(i)) {
         return 36 + i;
      } else {
         return isArmorSlot(i) ? 5 + (i - 36) : i;
      }
   }

   private static int toDispenserSlot(int i) {
      if (isHotbarSlot(i)) {
         return 36 + i;
      } else {
         return isMainInventorySlot(i) ? i : -1;
      }
   }

   private static int toAnvilSlot(int i) {
      if (isHotbarSlot(i)) {
         return 30 + i;
      } else {
         return isMainInventorySlot(i) ? 3 + (i - 9) : -1;
      }
   }

   private static int toBrewingStandSlot(int i) {
      if (isHotbarSlot(i)) {
         return 32 + i;
      } else {
         return isMainInventorySlot(i) ? 5 + (i - 9) : -1;
      }
   }

   public static boolean isHotbarSlot(int i) {
      return i >= 0 && i <= 8;
   }

   private static int toBeaconSlot(int i) {
      if (isHotbarSlot(i)) {
         return 28 + i;
      } else {
         return isMainInventorySlot(i) ? 1 + (i - 9) : -1;
      }
   }

   private static int toCartographySlot(int i) {
      if (isHotbarSlot(i)) {
         return 30 + i;
      } else {
         return isMainInventorySlot(i) ? 3 + (i - 9) : -1;
      }
   }

   private static int toHopperSlot(int i) {
      if (isHotbarSlot(i)) {
         return 32 + i;
      } else {
         return isMainInventorySlot(i) ? 5 + (i - 9) : -1;
      }
   }

   private static int toStonecutterSlot(int i) {
      if (isHotbarSlot(i)) {
         return 29 + i;
      } else {
         return isMainInventorySlot(i) ? 2 + (i - 9) : -1;
      }
   }

   private static int toMerchantSlot(int i) {
      if (isHotbarSlot(i)) {
         return 30 + i;
      } else {
         return isMainInventorySlot(i) ? 3 + (i - 9) : -1;
      }
   }

   private static int toGrindstoneSlot(int i) {
      if (isHotbarSlot(i)) {
         return 30 + i;
      } else {
         return isMainInventorySlot(i) ? 3 + (i - 9) : -1;
      }
   }

   private static int toCraftingTableSlot(int i) {
      if (isHotbarSlot(i)) {
         return 37 + i;
      } else {
         return isMainInventorySlot(i) ? i + 1 : -1;
      }
   }
}
