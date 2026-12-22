package me.ggboy.modules.core;

import java.util.HashMap;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEndEvent;
import me.ggboy.events.impl.SlotFixEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.BooleanVisibility;
import me.ggboy.settings.NumberSetting;
import me.ggboy.settings.RegistryKind;
import me.ggboy.settings.RegistryListSetting;
import me.ggboy.utils.math.Stopwatch;
import me.ggboy.utils.player.ContainerSlotUtils;
import me.ggboy.utils.player.InventoryUtils;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;
public class HotBarFix extends Module {
   public NumberSetting delay = new NumberSetting("Delay", "延迟", 4, 0, 40);
   public BooleanSetting noCursorItem = new BooleanSetting("NoCursorItem", "不卡鼠标物品", false);
   public BooleanSetting fixAtDiff = new BooleanSetting("FixAtDiff", "", false);
   public BooleanSetting noRepeat = new BooleanSetting("NoRepeat", "出现重复物品不进行修复", true);
   public RegistryListSetting repeatItem = new RegistryListSetting("RepeatItem", "", new BooleanVisibility(this.noRepeat, true), RegistryKind.ITEMS);
   public BooleanSetting showMsg = new BooleanSetting("ShowMsg", "提示修复信息", false);
   public HashMap<Object, Item> items = new HashMap<>();
   private Stopwatch stopwatch = new Stopwatch();

   @EventHandler
   public void onClientTickEnd(ClientTickEndEvent event) {
      if (this.isInWorld()) {
         if (!this.items.isEmpty() && this.stopwatch.hasPassed(this.delay.getValue().intValue() * 50)) {
            int i = 0;
            if (this.items.get(i) != Items.AIR
               && mc.player.getInventory().getStack(i).getItem() != this.items.get(i)
               && (
                  !mc.options.useKey.isPressed()
                     || mc.player.getMainHandStack().getItem().getComponents().get(DataComponentTypes.FOOD) == null
                        && !InventoryUtils.isHighHashSword(mc.player.getMainHandStack())
                     || i != mc.player.getInventory().selectedSlot
               )
               && (this.items.get(i) != Items.ELYTRA || !(mc.player.getInventory().getStack(i).getItem() instanceof ArmorItem))
               && (!(this.items.get(i) instanceof ArmorItem) || mc.player.getInventory().getStack(i).getItem() != Items.ELYTRA)) {
               int i2 = InventoryUtils.findItems((Item)this.items.get(i)).slot();
               if (i2 != -1) {
                  if (this.showMsg.getValue()) {
                     this.sendInfoMessage(
                        "修复快捷栏: "
                           + mc.player.getInventory().getStack(i).getItem().getName().getString()
                           + " -> "
                           + ((Item)this.items.get(i)).getName().getString()
                     );
                  }

                  InventoryUtils.swapSlotWithHotbar(ContainerSlotUtils.getContainerSlot(i2), i);
               }
            }

            i++;

            do {
               if (this.items.get(i) != Items.AIR
                  && mc.player.getInventory().getStack(i).getItem() != this.items.get(i)
                  && (
                     !mc.options.useKey.isPressed()
                        || mc.player.getMainHandStack().getItem().getComponents().get(DataComponentTypes.FOOD) == null
                           && !InventoryUtils.isHighHashSword(mc.player.getMainHandStack())
                        || i != mc.player.getInventory().selectedSlot
                  )
                  && (this.items.get(i) != Items.ELYTRA || !(mc.player.getInventory().getStack(i).getItem() instanceof ArmorItem))
                  && (!(this.items.get(i) instanceof ArmorItem) || mc.player.getInventory().getStack(i).getItem() != Items.ELYTRA)) {
                  int i3 = InventoryUtils.findItems((Item)this.items.get(i)).slot();
                  if (i3 != -1) {
                     if (this.showMsg.getValue()) {
                        this.sendInfoMessage(
                           "修复快捷栏: "
                              + mc.player.getInventory().getStack(i).getItem().getName().getString()
                              + " -> "
                              + ((Item)this.items.get(i)).getName().getString()
                        );
                     }

                     InventoryUtils.swapSlotWithHotbar(ContainerSlotUtils.getContainerSlot(i3), i);
                  }
               }
            } while (++i < 9);

            this.items.clear();
            if (!mc.player.currentScreenHandler.getCursorStack().isEmpty()
               && mc.player.currentScreenHandler.getCursorStack().getItem() != Items.ELYTRA
               && this.noCursorItem.getValue()) {
               i = -1;
               int i4 = 35;
               if (mc.player.getInventory().getStack(i4).getItem().equals(Items.AIR)) {
                  i = i4;
               } else {
                  while (true) {
                     if (--i4 >= 0) {
                        if (!mc.player.getInventory().getStack(i4).getItem().equals(Items.AIR)) {
                           continue;
                        }

                        i = i4;
                     }

                     if (i == -1) {
                        return;
                     }
                     break;
                  }
               }

               this.sendInfoMessage("修复指针物品: " + mc.player.currentScreenHandler.getCursorStack().getItem().getName().getString() + " -> " + i);
               mc.interactionManager
                  .clickSlot(mc.player.currentScreenHandler.syncId, ContainerSlotUtils.getContainerSlot(i), 0, SlotActionType.PICKUP, mc.player);
            }
         }
      }
   }

   public HotBarFix() {
      super("HotBarFix", "快捷栏修复", ModuleCategory.CORE);
   }

   @EventHandler
   public void onSlotFix(SlotFixEvent event) {
      if (!this.items.isEmpty() && !this.items.equals(event.getHotBarMsg()) && this.fixAtDiff.getValue()) {
         int i = 0;
         HashMap items = this.items;
         Integer integer = i;
         if (items.get(integer) != Items.AIR && mc.player.getInventory().getStack(i).getItem() != this.items.get(i)) {
            items = this.items;
            Integer integer2 = i;
            if ((items.get(integer2) != Items.ELYTRA || !(mc.player.getInventory().getStack(i).getItem() instanceof ArmorItem))
               && (!(this.items.get(i) instanceof ArmorItem) || mc.player.getInventory().getStack(i).getItem() != Items.ELYTRA)
               && (
                  !mc.options.useKey.isPressed()
                     || mc.player.getMainHandStack().getItem().getComponents().get(DataComponentTypes.FOOD) == null
                     || i != mc.player.getInventory().selectedSlot
               )) {
               int i2 = InventoryUtils.findItems((Item)this.items.get(i)).slot();
               if (i2 != -1) {
                  if (this.showMsg.getValue()) {
                     String s = "修复快捷栏: "
                        + mc.player.getInventory().getStack(i).getItem().getName().getString()
                        + " -> "
                        + ((Item)this.items.get(i)).getName().getString();
                     this.sendInfoMessage(s);
                  }

                  InventoryUtils.swapSlotWithHotbar(ContainerSlotUtils.getContainerSlot(i2), i);
               }
            }
         }

         i++;

         do {
            items = this.items;
            integer = i;
            if (items.get(integer) != Items.AIR && mc.player.getInventory().getStack(i).getItem() != this.items.get(i)) {
               items = this.items;
               Integer integer3 = i;
               if ((items.get(integer3) != Items.ELYTRA || !(mc.player.getInventory().getStack(i).getItem() instanceof ArmorItem))
                  && (!(this.items.get(i) instanceof ArmorItem) || mc.player.getInventory().getStack(i).getItem() != Items.ELYTRA)
                  && (
                     !mc.options.useKey.isPressed()
                        || mc.player.getMainHandStack().getItem().getComponents().get(DataComponentTypes.FOOD) == null
                        || i != mc.player.getInventory().selectedSlot
                  )) {
                  int i3 = InventoryUtils.findItems((Item)this.items.get(i)).slot();
                  if (i3 != -1) {
                     if (this.showMsg.getValue()) {
                        String s2 = "修复快捷栏: "
                           + mc.player.getInventory().getStack(i).getItem().getName().getString()
                           + " -> "
                           + ((Item)this.items.get(i)).getName().getString();
                        this.sendInfoMessage(s2);
                     }

                     InventoryUtils.swapSlotWithHotbar(ContainerSlotUtils.getContainerSlot(i3), i);
                  }
               }
            }
         } while (++i < 9);
      } else if (this.items.isEmpty() && this.allowsRepeatedHotbarItems(event.getHotBarMsg())) {
         this.items = event.getHotBarMsg();
      }

      this.stopwatch.reset();
   }

   public boolean allowsRepeatedHotbarItems(HashMap map) {
      if (!this.noRepeat.getValue()) {
         return true;
      } else {
         int i = 0;
         if (this.repeatItem.getEntries().contains(mc.player.getInventory().getStack(i).getItem())) {
            int i2 = 1;

            do {
               if (mc.player.getInventory().getStack(i).getItem().equals(mc.player.getInventory().getStack(i2).getItem())) {
                  return false;
               }
            } while (++i2 < 9);
         }

         i++;

         do {
            if (this.repeatItem.getEntries().contains(mc.player.getInventory().getStack(i).getItem()) && i != 8) {
               for (int i3 = i + 1; i3 < 9; i3++) {
                  if (mc.player.getInventory().getStack(i).getItem().equals(mc.player.getInventory().getStack(i3).getItem())) {
                     return false;
                  }
               }
            }
         } while (++i < 9);

         return true;
      }
   }

   @Override
   public void onEnable() {
      this.items.clear();
   }
}
