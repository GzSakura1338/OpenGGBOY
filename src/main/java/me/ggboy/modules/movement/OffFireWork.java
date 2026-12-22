package me.ggboy.modules.movement;

import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEndEvent;
import me.ggboy.events.impl.SlotFixEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.settings.ModeSetting;
import me.ggboy.settings.NumberSetting;
import me.ggboy.utils.player.HotbarUtils;
import me.ggboy.utils.player.InventoryUtils;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.util.Hand;
public class OffFireWork extends Module {
   private int closeDelayTicks = 0;
   private int previousSlot = mc.player == null ? 0 : mc.player.getInventory().selectedSlot;
   public NumberSetting closeDelay = new NumberSetting("closeDelay", "", 4, 1, 40);
   public ModeSetting modeSetting = new ModeSetting("Switch", "鬼手模式", "Silent", HotbarUtils.SIMPLE_SWITCH_MODES);

   @EventHandler
   public void onClientTickEnd(ClientTickEndEvent event) {
      if (!this.isInWorld()) {
         this.setEnabled(false);
      } else {
         if (this.closeDelayTicks == 0) {
            HotbarUtils.selectSlot(this.modeSetting.getValue(), this.previousSlot, mc.player.getInventory().selectedSlot);
            this.setEnabled(false);
         } else {
            this.closeDelayTicks--;
         }
      }
   }

   public OffFireWork() {
      super("OffFireWork", "按键烟花", ModuleCategory.MOVEMENT);
      this.setDescription("按键烟花");
   }

   public void useFirework() {
      if (this.isInWorld()) {
         if (!mc.player.isOnGround()) {
            if (mc.player.getInventory().getStack(38).getItem() == Items.ELYTRA
               || ((FlyOnFirstTime)GGBoyClient.moduleManager.getModule(FlyOnFirstTime.class)).armorFly.getValue()) {
               if (!(mc.player.getMainHandStack().getItem() instanceof ArmorItem)) {
                  int i = mc.player.getInventory().selectedSlot;
                  if (mc.player.getMainHandStack().get(DataComponentTypes.FOOD) == null) {
                     GGBoyClient.EVENT_BUS.post(new SlotFixEvent(HotbarUtils.snapshotInventory()));
                  }

                  if (mc.player.getMainHandStack().getItem() == Items.FIREWORK_ROCKET) {
                     sendSequencedPacket(arg -> new PlayerInteractItemC2SPacket(Hand.MAIN_HAND, arg, mc.player.getYaw(), mc.player.getPitch()));
                  } else {
                     int i2;
                     if ((i2 = InventoryUtils.findItemsInHandOrHotbar(Items.FIREWORK_ROCKET).slot()) != -1) {
                        InventoryUtils.selectHotbarSlot(i2);
                        sendSequencedPacket(arg -> new PlayerInteractItemC2SPacket(Hand.MAIN_HAND, arg, mc.player.getYaw(), mc.player.getPitch()));
                        if (this.modeSetting.getValue().equals("Silent")) {
                           InventoryUtils.selectHotbarSlot(i);
                        }
                     } else if ((i2 = InventoryUtils.findInMainInventory(Items.FIREWORK_ROCKET).slot()) != -1) {
                        InventoryUtils.swapWithSelectedSlot(i2);
                        sendSequencedPacket(arg -> new PlayerInteractItemC2SPacket(Hand.MAIN_HAND, arg, mc.player.getYaw(), mc.player.getPitch()));
                        if (this.modeSetting.getValue().equals("Silent")) {
                           InventoryUtils.swapWithSelectedSlot(i2);
                        }
                     }
                  }
               }
            }
         }
      }
   }

   @Override
   public void onEnable() {
      if (!this.isInWorld()) {
         this.setEnabled(false);
      } else {
         this.useFirework();
         this.closeDelayTicks = this.closeDelay.getValue().intValue();
         this.previousSlot = mc.player == null ? 0 : mc.player.getInventory().selectedSlot;
         if (((FlyOnFirstTime)GGBoyClient.moduleManager.getModule(FlyOnFirstTime.class)).isEnabled()
            && ((FlyOnFirstTime)GGBoyClient.moduleManager.getModule(FlyOnFirstTime.class)).armorFly.getValue()) {
            Class<FlyOnFirstTime> classValue = FlyOnFirstTime.class;
            ((FlyOnFirstTime)GGBoyClient.moduleManager.getModule(classValue)).swappingArmor.set(true);
         }
      }
   }
}
