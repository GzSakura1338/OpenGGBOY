package me.ggboy.modules.combat;

import java.util.concurrent.ConcurrentLinkedQueue;
import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.PlayerTickPreEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.ModeSetting;
import me.ggboy.settings.NumberSetting;
import me.ggboy.utils.player.HotbarUtils;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.item.TippedArrowItem;
public class SelfBow extends Module {
   public BooleanSetting manual = new BooleanSetting("Manual", "Whether or not to do the self bow manually.", false);
   public ModeSetting modeSetting = new ModeSetting("Switch", "The mode that will be used for switching slots.", "Normal", new String[]{"None", "Normal"});
   public NumberSetting chargeTime = new NumberSetting("ChargeTime", "The amount of ticks that the module will be charging the bow for.", 4, 0, 20);
   public BooleanSetting effectCycle = new BooleanSetting("EffectCycle", "Fires multiple arrows in case of having more than one arrow type.", false);
   private boolean switching = false;
   private boolean charging = false;
   private boolean shotFired = false;
   private int previousSlot = -1;
   private int chargeTicks = 0;
   private int arrowSlot = -1;
   private final ConcurrentLinkedQueue<Integer> queue = new ConcurrentLinkedQueue<>();

   @Override
   public void onDisable() {
      if (mc.player != null && mc.world != null) {
         if (this.switching) {
            HotbarUtils.selectSlot(this.modeSetting.getValue(), this.previousSlot, this.previousSlot);
         }

         mc.options.useKey.setPressed(false);
      }
   }

   private void findTippedArrowSlot() {
      this.arrowSlot = -1;
      int i = 9;

      do {
         if (!mc.player.getInventory().getStack(i).isEmpty()) {
            Item item = mc.player.getInventory().getStack(i).getItem();
            if (item instanceof TippedArrowItem) {
               if (this.arrowSlot == -1) {
                  this.arrowSlot = i;
               }

               ConcurrentLinkedQueue queue = this.queue;
               Integer integer = i;
               queue.add(integer);
            }
         }
      } while (++i < 36);
   }

   @Override
   public void onEnable() {
      if (!this.isOutOfWorld()) {
         if (this.effectCycle.getValue() && !this.manual.getValue()) {
            this.findTippedArrowSlot();
         }

         this.previousSlot = mc.player.getInventory().selectedSlot;
      }
   }

   @Override
   public String getSuffix() {
      int i = mc.player.getInventory().getMainHandStack().getItem() == Items.BOW ? mc.player.getItemUseTime() : 0;
      return String.valueOf(i);
   }

   public SelfBow() {
      super("SelfBow", "Automatically shoots arrows at you in order to give yourself potion effects.", ModuleCategory.COMBAT);
   }

   @EventHandler
   public void onPlayerTickPre(PlayerTickPreEvent event) {
      if (mc.player != null && mc.world != null) {
         int i = HotbarUtils.findLastHotbarItemSlot(Items.BOW);
         if (this.manual.getValue()) {
            if (mc.player.isUsingItem() && mc.player.getInventory().getMainHandStack().getItem() == Items.BOW && !this.charging) {
               if (this.effectCycle.getValue()) {
                  this.findTippedArrowSlot();
               }

               this.charging = true;
               this.shotFired = true;
            }

            if (this.charging) {
               if (mc.player.getInventory().getMainHandStack().getItem() != Items.BOW) {
                  this.charging = false;
                  mc.options.useKey.setPressed(false);
                  return;
               }

               mc.options.useKey.setPressed(true);
            }

            if (!this.charging) {
               return;
            }
         } else {
            if (this.modeSetting.getValue().equals("None") && mc.player.getInventory().getMainHandStack().getItem() != Items.BOW) {
               GGBoyClient.chatManager.addTaggedMessage("You are currently not holding a bow.", this.getName());
               this.setEnabled(false);
               return;
            }

            if (!this.modeSetting.getValue().equals("None") && i == -1) {
               GGBoyClient.chatManager.addTaggedMessage("Could not find a bow in your hotbar.", this.getName());
               this.setEnabled(false);
               return;
            }

            if (mc.player.getMainHandStack().getItem() != Items.BOW) {
               HotbarUtils.selectSlot(this.modeSetting.getValue(), i, this.previousSlot);
               this.switching = true;
            }

            mc.options.useKey.setPressed(true);
         }

         if (this.chargeTicks < this.chargeTime.getValue().intValue() - (this.shotFired ? 1 : 0)) {
            this.chargeTicks++;
         } else {
            if (this.effectCycle.getValue() && !this.queue.isEmpty()) {
               int i2 = (Integer)this.queue.poll();
               if (i2 != this.arrowSlot) {
                  HotbarUtils.swapSlots("Pickup", i2, this.arrowSlot);
               }
            }

            GGBoyClient.rotationManager.sendAnglesIfChanged(mc.player.getYaw(), -90.0F);
            mc.options.useKey.setPressed(false);
            mc.interactionManager.stopUsingItem(mc.player);
            this.chargeTicks = 0;
            this.shotFired = false;
            if (!this.effectCycle.getValue() || this.queue.isEmpty()) {
               if (this.manual.getValue()) {
                  this.charging = false;
                  mc.options.useKey.setPressed(false);
               } else {
                  this.setEnabled(false);
               }
            }
         }
      }
   }
}
