package me.ggboy.modules.combat;

import java.util.Objects;
import java.util.function.Predicate;
import java.util.stream.Stream;
import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.events.impl.PlayerTickPreEvent;
import me.ggboy.events.impl.TotemPopEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.modules.player.SpeedMine;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.BooleanVisibility;
import me.ggboy.settings.ModeSetting;
import me.ggboy.settings.ModeVisibility;
import me.ggboy.settings.NumberSetting;
import me.ggboy.utils.player.HotbarUtils;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.AxeItem;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.item.SwordItem;
import net.minecraft.util.math.MathHelper;
public class AutoTotem extends Module {
   public ModeSetting item = new ModeSetting(
      "Item", "The item that will be placed in your offhand slot when safety conditions are met.", "Totem", new String[]{"Totem", "Crystal", "Gapple"}
   );
   public NumberSetting health = new NumberSetting(
      "Health", "The health at which a totem will be prioritized.", new ModeVisibility(this.item, "Crystal", "Gapple"), 16, 0, 36
   );
   public BooleanSetting elytraCheck = new BooleanSetting("ElytraCheck", "Prioritizes a totem whenever you're wearing an elytra.", true);
   public NumberSetting fallDistance = new NumberSetting("FallDistance", "The fall distance at which the module will prioritize a totem.", 20.0F, 0.0F, 80.0F);
   public BooleanSetting useGapple = new BooleanSetting("UseGapple", "Switches to a golden apple in your offhand when holding right click and holding a sword.", true);
   public BooleanSetting lethalOverride = new BooleanSetting(
      "LethalOverride", "Overrides any necessity for a totem when right-click gappling.", new BooleanVisibility(this.useGapple, true), false
   );
   public BooleanSetting tickAbort = new BooleanSetting("TickAbort", "Enable the interval between switching item which is determine by player ping", true);
   public BooleanSetting smartMine = new BooleanSetting(
      "SmartMine", "Switches to a crystal whenever you start mining and a totem when you aren't mining.", new ModeVisibility(this.item, "Crystal"), false
   );
   public BooleanSetting antiMace = new BooleanSetting("AntiMace", "Switches to a totem if a player near you is trying to smash attack you with a mace.", false);
   public NumberSetting maceRange = new NumberSetting(
      "MaceRange",
      "The distance at which an enemy has to be in with a mace in order to swap to a totem.",
      new BooleanVisibility(this.antiMace, true),
      12.0F,
      0.0F,
      24.0F
   );
   private int totemCount = 0;
   private int abortTicks = 0;

   @EventHandler
   public void onTotemPop(TotemPopEvent event) {
      if (event.getPlayer() == mc.player) {
         Class<Suicide> classValue = Suicide.class;
         if (!((Suicide)GGBoyClient.moduleManager.getModule(classValue)).isEnabled()) {
            this.abortTicks = 0;
         }
      }
   }

   private Item selectOffhandItem() {
      if (this.useGapple.getValue()
         && mc.options.useKey.isPressed()
         && (this.lethalOverride.getValue() || !this.shouldForceTotem())
         && (mc.player.getMainHandStack().getItem() instanceof SwordItem || mc.player.getMainHandStack().getItem() instanceof AxeItem)) {
         Item ENCHANTED_GOLDEN_APPLE = Items.ENCHANTED_GOLDEN_APPLE;
         if (this.hasItemAvailable(ENCHANTED_GOLDEN_APPLE)) {
            return Items.ENCHANTED_GOLDEN_APPLE;
         }
      }

      Item TOTEM_OF_UNDYING = Items.TOTEM_OF_UNDYING;
      if (this.hasItemAvailable(TOTEM_OF_UNDYING)) {
         if (this.shouldForceTotem()) {
            return Items.TOTEM_OF_UNDYING;
         }

         if (Objects.equals("Crystal".toUpperCase(), this.item.getValue().toUpperCase()) && this.smartMine.getValue()) {
            Class<SpeedMine> classValue = SpeedMine.class;
            SpeedMine speedMine = (SpeedMine)GGBoyClient.moduleManager.getModule(classValue);
            if ((speedMine.getSpeedMineTask() == null || !speedMine.getSpeedMineTask().isActive()) && (speedMine.getSecondaryTask() == null || !speedMine.getSecondaryTask().isActive())) {
               return Items.TOTEM_OF_UNDYING;
            }
         }
      }

      String value = this.item.getValue();
      switch (value) {
         case "Crystal":
               if (!this.hasItemAvailable(Items.END_CRYSTAL)) {
                  return Items.TOTEM_OF_UNDYING;
               }

               return Items.END_CRYSTAL;
            
         case "Gapple":
               if (!this.hasItemAvailable(Items.ENCHANTED_GOLDEN_APPLE)) {
                  return Items.TOTEM_OF_UNDYING;
               }

               return Items.ENCHANTED_GOLDEN_APPLE;
            
      }

      return Items.TOTEM_OF_UNDYING;
   }

   private boolean shouldForceTotem() {
      if (((Suicide)GGBoyClient.moduleManager.getModule(Suicide.class)).isEnabled()) {
         Class<Suicide> classValue = Suicide.class;
         if (((Suicide)GGBoyClient.moduleManager.getModule(classValue)).offhandOverride.getValue()) {
            return false;
         }
      }

      if (mc.player.getHealth() + mc.player.getAbsorptionAmount() <= this.health.getValue().floatValue()) {
         return true;
      } else if (mc.player.fallDistance > this.fallDistance.getValue().floatValue()) {
         return true;
      } else if (this.elytraCheck.getValue() && mc.player.getEquippedStack(EquipmentSlot.CHEST).getItem() == Items.ELYTRA) {
         return true;
      } else {
         if (this.antiMace.getValue()) {
            Stream stream = mc.world.getPlayers().stream();
            Predicate predicate = arg -> ((AbstractClientPlayerEntity) arg) != mc.player
               && !GGBoyClient.friendManager.isFriend(((AbstractClientPlayerEntity) arg).getName().getString())
               && mc.player.squaredDistanceTo(((AbstractClientPlayerEntity) arg)) <= MathHelper.square(this.maceRange.getValue().floatValue())
               && ((AbstractClientPlayerEntity) arg).fallDistance >= 1.5
               && ((AbstractClientPlayerEntity) arg).getMainHandStack().getItem().equals(Items.MACE);
            if (stream.anyMatch(predicate)) {
               return true;
            }
         }

         return false;
      }
   }

   public AutoTotem() {
      super("AutoTotem", "Automatically puts a specified item in your offhand slot.", ModuleCategory.COMBAT);
      this.setDescription("自动图腾");
   }

   private boolean hasItemAvailable(Object obj) {
      return HotbarUtils.findLastItemSlot((Item)obj) != -1 || mc.player.getOffHandStack().getItem() == (Item)obj;
   }

   @EventHandler
   public void onPlayerTickPre(PlayerTickPreEvent event) {
      if (this.abortTicks > 0 && this.tickAbort.getValue()) {
         this.abortTicks--;
      } else if (mc.currentScreen instanceof InventoryScreen || !(mc.currentScreen instanceof HandledScreen)) {
         Item selectOffhandItem2 = this.selectOffhandItem();
         if (selectOffhandItem2 != null) {
            int i;
            label55: {
               if (selectOffhandItem2 == Items.TOTEM_OF_UNDYING) {
                  Class<Suicide> classValue = Suicide.class;
                  if (((Suicide)GGBoyClient.moduleManager.getModule(classValue)).isEnabled()
                     && ((Suicide)GGBoyClient.moduleManager.getModule(Suicide.class)).offhandOverride.getValue()) {
                     if (mc.player.getOffHandStack().isEmpty()) {
                        return;
                     }

                     i = HotbarUtils.findEmptySlot(0, 35);
                     break label55;
                  }
               }

               if (mc.player.getOffHandStack().getItem() == selectOffhandItem2) {
                  return;
               }

               i = HotbarUtils.findLastStorageItemSlot(selectOffhandItem2);
               if (i == -1) {
                  i = HotbarUtils.findLastItemSlot(selectOffhandItem2);
               }

               if (i == -1) {
                  if (selectOffhandItem2 != Items.TOTEM_OF_UNDYING) {
                     return;
                  }

                  i = HotbarUtils.findEmptySlot(0, 35);
               }
            }

            if (i != -1) {
               HotbarUtils.swapSlots("Pickup", i, 45);
               this.abortTicks = 2 + GGBoyClient.serverTracker.getPingTicks();
            }
         }
      }
   }

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      if (mc.player != null && mc.world != null) {
         this.totemCount = mc.player.getInventory().count(Items.TOTEM_OF_UNDYING);
      }
   }

   @Override
   public String getSuffix() {
      return String.valueOf(this.totemCount);
   }
}
