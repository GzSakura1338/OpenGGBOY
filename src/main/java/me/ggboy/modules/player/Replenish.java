package me.ggboy.modules.player;

import java.util.Objects;
import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.PlayerTickPreEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.settings.ModeSetting;
import me.ggboy.settings.NumberSetting;
import me.ggboy.utils.player.HotbarUtils;
import net.minecraft.component.ComponentMap;
import net.minecraft.component.ComponentType;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.FireworksComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;
public class Replenish extends Module {
   public ModeSetting modeSetting = new ModeSetting("Switch", "The mode that will be used for switching items.", "Swap", new String[]{"Pickup", "Swap", "Quick"});
   public NumberSetting threshold = new NumberSetting("Threshold", "The minimum amount of items in a stack before that stack is replaced.", 12, 1, 64);
   public NumberSetting minimumCount = new NumberSetting("MinimumCount", "The minimum amount of items that should be in the new stack.", 48, 1, 64);
   private int cooldownTicks;

   @EventHandler
   public void onPlayerTickPre(PlayerTickPreEvent event) {
      if (mc.player != null
         && mc.world != null
         && !HotbarUtils.isInventoryScreenOpen()
         && mc.player.currentScreenHandler.getStacks().size() == 46
         && mc.currentScreen == null) {
         label69:
         if (this.cooldownTicks <= 0) {
            int i = 0;
            ItemStack stack2 = mc.player.getInventory().getStack(i);
            if (!stack2.isStackable()) {
               i++;

               while (true) {
                  stack2 = mc.player.getInventory().getStack(i);
                  if (stack2.isStackable()) {
                     break;
                  }

                  if (++i > 8) {
                     break label69;
                  }
               }
            }

            outerLoop:
            while (true) {
               if (stack2.getCount() <= (int)(this.threshold.getValue().floatValue() / 64.0F * stack2.getMaxCount())
                  && !stack2.isEmpty()
                  && stack2.getItem() != Items.PAINTING) {
                  int i2 = HotbarUtils.findSlotWithMinCount(stack2.getItem(), (int)(this.minimumCount.getValue().intValue() / 64.0F * stack2.getMaxCount()));
                  label48:
                  if (i2 != -1) {
                     if (stack2.getItem() == Items.FIREWORK_ROCKET && mc.player.getInventory().getStack(i2).getItem() == Items.FIREWORK_ROCKET) {
                        ComponentMap components = stack2.getComponents();
                        ComponentType FIREWORKS = DataComponentTypes.FIREWORKS;
                        if (components.<FireworksComponent>get(FIREWORKS).flightDuration()
                           != mc.player.getInventory().getStack(i2).getComponents().get(DataComponentTypes.FIREWORKS).flightDuration()) {
                           break label48;
                        }
                     }

                     if (Objects.equals("Quick".toUpperCase(), this.modeSetting.getValue().toUpperCase())) {
                        mc.interactionManager
                           .clickSlot(mc.player.currentScreenHandler.syncId, HotbarUtils.hotbarToContainerSlot(i2), 0, SlotActionType.QUICK_MOVE, mc.player);
                     } else {
                        HotbarUtils.swapSlots(this.modeSetting.getValue(), i2, i);
                     }

                     this.cooldownTicks = 2 + GGBoyClient.serverTracker.getPingTicks();
                  }
               }

               do {
                  if (++i > 8) {
                     break outerLoop;
                  }

                  stack2 = mc.player.getInventory().getStack(i);
               } while (!stack2.isStackable());
            }
         }

         this.cooldownTicks--;
      }
   }

   public Replenish() {
      super("Replenish", "Automatically replenishes stacks in your hotbar with new ones when they meet a specified threshold.", ModuleCategory.PLAYER);
      this.setDescription("自动补给");
   }

   @Override
   public String getSuffix() {
      return String.valueOf(this.threshold.getValue().intValue());
   }
}
