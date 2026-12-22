package me.ggboy.modules.player;

import java.util.Objects;
import me.ggboy.GGBoyClient;
import me.ggboy.events.impl.SlotFixEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.ModeSetting;
import me.ggboy.utils.player.HotbarUtils;
import me.ggboy.utils.player.InventoryUtils;
import me.ggboy.utils.player.PlayerUtils;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.HandSwingC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.util.Hand;
public class ThrowPearl extends Module {
   public ModeSetting switchMode = new ModeSetting(
      "Switch", "The mode that will be used for automatically switching to necessary items.", "Silent", HotbarUtils.SIMPLE_SWITCH_MODES
   );
   public BooleanSetting rotate = new BooleanSetting("Rotate", "Sends a packet rotation right before throwing the pearl.", true);

   public ThrowPearl() {
      super("ThrowPearl", "Automatically switches to pearls and throws them.", ModuleCategory.PLAYER);
      this.setDescription("丢珍珠");
   }

   @Override
   public void onEnable() {
      if (mc.player != null && mc.world != null) {
         if (Objects.equals("None".toUpperCase(), this.switchMode.getValue().toUpperCase())
            && mc.player.getMainHandStack().getItem() != Items.ENDER_PEARL) {
            GGBoyClient.chatManager.addTaggedMessage("You are currently not holding any pearls.", this.getName());
            this.setEnabled(false);
         } else if (mc.player.getItemCooldownManager().isCoolingDown(new ItemStack(Items.ENDER_PEARL))) {
            this.setEnabled(false);
         } else {
            int i = InventoryUtils.findItems(Items.ENDER_PEARL).slot();
            int i2 = mc.player.getInventory().selectedSlot;
            if (i == -1) {
               GGBoyClient.chatManager.addTaggedMessage("No pearls could be found in your hotbar.", this.getName());
               this.setEnabled(false);
            } else {
               if (!PlayerUtils.isUsingConsumable()) {
                  GGBoyClient.EVENT_BUS.post(new SlotFixEvent(HotbarUtils.snapshotInventory()));
               }

               if (i < 9) {
                  InventoryUtils.selectHotbarSlot(i);
               } else {
                  InventoryUtils.swapWithSelectedSlot(i);
               }

               GGBoyClient.rotationManager.sendAnglesIfChanged(mc.player.getYaw(), mc.player.getPitch());
               sendSequencedPacket(arg -> new PlayerInteractItemC2SPacket(Hand.MAIN_HAND, arg, mc.player.getYaw(), mc.player.getPitch()));
               mc.getNetworkHandler().sendPacket(new HandSwingC2SPacket(Hand.MAIN_HAND));
               String value = this.switchMode.getValue();
               if (Objects.equals("Silent".toUpperCase(), value.toUpperCase())) {
                  if (i < 9) {
                     InventoryUtils.selectHotbarSlot(i2);
                  } else {
                     InventoryUtils.swapWithSelectedSlot(i);
                  }
               }

               this.setEnabled(false);
            }
         }
      } else {
         this.setEnabled(false);
      }
   }
}
