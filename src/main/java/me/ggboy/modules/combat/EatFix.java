package me.ggboy.modules.combat;

import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.events.impl.MouseButtonEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.BooleanVisibility;
import me.ggboy.settings.KeyAction;
import me.ggboy.settings.NumberSetting;
import me.ggboy.utils.math.Stopwatch;
import net.minecraft.component.ComponentType;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
public class EatFix extends Module {
   public BooleanSetting eatWait = new BooleanSetting("EatWait", "进食前等待一段时间后再进食", false);
   public NumberSetting eatWaitTimer = new NumberSetting("EatWaitTimer", "等待时间", new BooleanVisibility(this.eatWait, true), 100, 0, 2000);
   public BooleanSetting quickEat = new BooleanSetting("QuickEat", "提前结束吃", false);
   public NumberSetting coolDown = new NumberSetting("CoolDown", "吃东西加速", new BooleanVisibility(this.quickEat, true), 0, 0, 20);
   private boolean usePending;
   private Stopwatch stopwatch = new Stopwatch();
   public boolean active = false;
   public int savedCooldown = -999;

   private boolean isUsingConsumableItem() {
      return mc.player.getMainHandStack().getItem() == Items.BOW
         || mc.player.getMainHandStack().getItem() == Items.TRIDENT
         || mc.player.getMainHandStack().getItem() == Items.CROSSBOW
         || mc.player.getMainHandStack().getItem().getComponents().contains(DataComponentTypes.FOOD);
   }

   public EatFix() {
      super("EatFix", "副手吃东西修复", ModuleCategory.COMBAT);
      this.setDescription("副手吃东西修复");
   }

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      if (this.isInWorld()) {
         if (this.eatWait.getValue() && mc.player.getActiveHand() == Hand.OFF_HAND) {
            if (mc.options.useKey.isPressed() && mc.itemUseCooldown == 0 && !mc.player.isUsingItem() && !this.active) {
               this.stopwatch.reset();
               this.active = true;
            }

            if (this.active
               && this.usePending
               && this.stopwatch.hasPassed(this.savedCooldown == -999 ? this.eatWaitTimer.getValue().intValue() : this.savedCooldown)) {
               mc.options.useKey.setPressed(true);
               this.active = false;
               if (this.savedCooldown != -999) {
                  this.savedCooldown = -999;
               }
            } else if (this.active && this.usePending) {
               mc.options.useKey.setPressed(false);
            }
         }

         if (mc.player.getActiveHand() == Hand.OFF_HAND) {
            ItemStack offHandStack = mc.player.getOffHandStack();
            ComponentType FOOD = DataComponentTypes.FOOD;
            if (offHandStack.get(FOOD) != null && this.quickEat.getValue() && mc.player.itemUseTimeLeft < this.coolDown.getValue().intValue()) {
               mc.player.consumeItem();
            }
         }
      }
   }

   @EventHandler
   public void onMouseButton(MouseButtonEvent event) {
      if (this.eatWait.getValue()) {
         boolean flag;
         label27: {
            if (mc.currentScreen == null) {
               Class<Offhand> classValue = Offhand.class;
               if (!((Offhand)GGBoyClient.moduleManager.getModule(classValue)).forceTotem
                  && !this.isUsingConsumableItem()
                  && !mc.player.isUsingItem()
                  && KeyAction.fromId(event.getAction()) == KeyAction.Press
                  && event.getButton() == 1) {
                  flag = true;
                  break label27;
               }
            }

            flag = false;
         }

         this.usePending = flag;
         if (this.usePending) {
            this.active = true;
            this.stopwatch.reset();
            this.savedCooldown = 220;
         }
      }
   }

   @Override
   public void onEnable() {
      this.usePending = false;
      this.active = false;
      this.savedCooldown = -999;
   }
}
