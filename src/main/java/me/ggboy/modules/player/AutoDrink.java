package me.ggboy.modules.player;

import java.util.List;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.events.impl.PacketSendEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.NumberSetting;
import me.ggboy.utils.math.Stopwatch;
import me.ggboy.utils.player.InventoryUtils;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.OminousBottleAmplifierComponent;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.util.Hand;
public class AutoDrink extends Module {
   private boolean drinking = false;
   private int previousSlot = -1;
   private int bottleSlot = -1;
   public NumberSetting drinkDelay = new NumberSetting("drinkDelay", "喝药水间隔", 30, 30, 50);
   public BooleanSetting withKillAura = new BooleanSetting("WithKillAura", "和杀戮光环联动", true);
   private long lastDrinkTime = 0L;
   private Stopwatch stopwatch = new Stopwatch();

   public void finishDrinking() {
      this.drinking = false;
      if (this.bottleSlot != -1 && this.previousSlot != -1 && this.bottleSlot != this.previousSlot) {
         if (this.bottleSlot < 9) {
            InventoryUtils.selectHotbarSlot(this.previousSlot);
         } else {
            InventoryUtils.swapWithSelectedSlot(this.bottleSlot);
         }

         this.bottleSlot = -1;
         this.previousSlot = -1;
      }

      this.lastDrinkTime = System.currentTimeMillis();
   }

   public boolean shouldDrink() {
      int i = this.findBottleSlot();
      if (i == -1) {
         return false;
      } else {
         for (StatusEffectInstance statusEffectInstance : mc.player.getStatusEffects()) {
            if (statusEffectInstance.getEffectType() == StatusEffects.RAID_OMEN
               || statusEffectInstance.getEffectType() == StatusEffects.BAD_OMEN
               || System.currentTimeMillis() - this.lastDrinkTime < this.drinkDelay.getValue().intValue() * 1000) {
               return false;
            }
         }

         return true;
      }
   }

   @Override
   public void onEnable() {
      this.drinking = false;
      this.previousSlot = -1;
      this.bottleSlot = -1;
      this.lastDrinkTime = 0L;
      this.stopwatch.reset();
   }

   public void startDrinking() {
      this.bottleSlot = this.findBottleSlot();
      this.previousSlot = mc.player.getInventory().selectedSlot;
      if (this.bottleSlot != -1) {
         if (this.bottleSlot != this.previousSlot) {
            if (this.bottleSlot < 9) {
               InventoryUtils.selectHotbarSlot(this.bottleSlot);
            } else {
               InventoryUtils.swapWithSelectedSlot(this.bottleSlot);
            }
         }

         Module.sendSequencedPacket(arg -> new PlayerInteractItemC2SPacket(Hand.MAIN_HAND, arg, mc.player.getYaw(), mc.player.getPitch()));
         this.drinking = true;
         this.stopwatch.reset();
      }
   }

   public AutoDrink() {
      super("AutoDrink", "自动喝药水", ModuleCategory.PLAYER);
      this.setDescription("自动喝袭击药水");
   }

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      if (this.isInWorld()) {
         if (this.shouldDrink()) {
            if (mc.player.getInventory().getStack(mc.player.getInventory().selectedSlot).getItem() != Items.OMINOUS_BOTTLE
               && mc.player.getInventory().getStack(mc.player.getInventory().selectedSlot).getItem() != Items.HONEY_BOTTLE) {
               this.startDrinking();
            }

            if (!this.drinking || this.stopwatch.hasPassed(2000L)) {
               this.startDrinking();
            }
         } else if (this.drinking) {
            this.finishDrinking();
         }
      }
   }

   public int findBottleSlot() {
      List list = InventoryUtils.findAllItemSlots(Items.OMINOUS_BOTTLE);
      if (list.isEmpty()) {
         return InventoryUtils.findItems(Items.HONEY_BOTTLE).slot();
      } else {
         int i = -1;
         int i2 = -1;
         if (list.size() > 0) {
            for (int i3 : (Iterable<Integer>) (list)) {
               if (((OminousBottleAmplifierComponent)mc.player
                        .getInventory()
                        .getStack(i3)
                        .getItem()
                        .getComponents()
                        .get(DataComponentTypes.OMINOUS_BOTTLE_AMPLIFIER))
                     .value()
                  > i2) {
                  i2 = ((OminousBottleAmplifierComponent)mc.player
                        .getInventory()
                        .getStack(i3)
                        .getItem()
                        .getComponents()
                        .get(DataComponentTypes.OMINOUS_BOTTLE_AMPLIFIER))
                     .value();
                  i = i3;
               }
            }

            return i;
         } else {
            return -1;
         }
      }
   }

   @EventHandler
   public void onPacketSend(PacketSendEvent event) {
      if (event.getPacket() instanceof PlayerActionC2SPacket arg && arg.getAction() == Action.RELEASE_USE_ITEM) {
         event.setCancelled(true);
      }
   }
}
