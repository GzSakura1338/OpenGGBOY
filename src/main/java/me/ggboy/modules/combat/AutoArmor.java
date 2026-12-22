package me.ggboy.modules.combat;

import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.KeyInputEvent;
import me.ggboy.events.impl.PlayerTickPreEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.ModeSetting;
import me.ggboy.settings.NumberSetting;
import me.ggboy.utils.player.EntityInfoUtils;
import me.ggboy.utils.player.HotbarUtils;
import me.ggboy.utils.world.ExplosionDamage;
import net.minecraft.component.ComponentType;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.EquippableComponent;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ExperienceBottleItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;
public class AutoArmor extends Module {
   public ModeSetting health = new ModeSetting("Health", "The health priority to apply.", "Highest", new String[]{"Highest", "Lowest", "Any"});
   public BooleanSetting elytraPriority = new BooleanSetting("ElytraPriority", "Prioritizes elytra over armor pieces.", true);
   public BooleanSetting preserve = new BooleanSetting("Preserve", "Preserve low health armor to avoid it from breaking.", false);
   public NumberSetting preserveHealth = new NumberSetting("PreserveHealth", "The minimum health of armor to preserve it.", 20.0F, 10.0F, 50.0F);
   public BooleanSetting elytra = new BooleanSetting("Elytra", "Equips an elytra instead of a chestplate.", false);
   public BooleanSetting smartElytra = new BooleanSetting("SmartElytra", "Chooses when to enable elytra in a more convenient way.", false);
   private int cooldownTicks = 0;

   private int pickBetterElytra(int i, int i2) {
      if (i2 == -1) {
         return i;
      } else if (mc.player.getInventory().getStack(i).getItem() != Items.ELYTRA) {
         return i2;
      } else if (this.health.getValue().equals("Highest") && this.getDurabilityPercent(i) < this.getDurabilityPercent(i2)) {
         return i2;
      } else {
         return this.health.getValue().equals("Lowest") && this.getDurabilityPercent(i) > this.getDurabilityPercent(i2) ? i2 : i;
      }
   }

   private EquipmentSlot getEquipmentSlot(Object obj) {
      if (((ItemStack)obj).contains(DataComponentTypes.GLIDER)) {
         return EquipmentSlot.CHEST;
      } else {
         ItemStack stack = (ItemStack)obj;
         ComponentType EQUIPPABLE = DataComponentTypes.EQUIPPABLE;
         return stack.<EquippableComponent>get(EQUIPPABLE).slot();
      }
   }

   private int pickBetterArmor(int i, int i2, boolean flag) {
      if (i2 == -1) {
         return i;
      } else if (!(mc.player.getInventory().getStack(i).getItem() instanceof ArmorItem)) {
         return i2;
      } else if (ExplosionDamage.getProtectionPoints(mc.player.getInventory().getStack(i)) < ExplosionDamage.getProtectionPoints(mc.player.getInventory().getStack(i2))) {
         return i2;
      } else if (this.preserve.getValue() && this.getDurabilityPercent(i) < this.preserveHealth.getValue().floatValue()) {
         return this.getDurabilityPercent(i) < this.getDurabilityPercent(i2) ? i2 : i;
      } else {
         if (!flag) {
            if (this.health.getValue().equals("Highest") && this.getDurabilityPercent(i) < this.getDurabilityPercent(i2)) {
               return i2;
            }

            if (this.health.getValue().equals("Lowest") && this.getDurabilityPercent(i) > this.getDurabilityPercent(i2)) {
               return i2;
            }
         }

         return i;
      }
   }

   public AutoArmor() {
      super("AutoArmor", "Automatically equips the best armor.", ModuleCategory.COMBAT);
      this.setDescription("自动穿甲");
   }

   @EventHandler
   public void onKeyInput(KeyInputEvent event) {
      if (!this.isOutOfWorld() && this.smartElytra.getValue()) {
         if (event.getKey() == 32 && !this.elytra.getValue() && !mc.player.isOnGround() && !EntityInfoUtils.isInCobweb(mc.player)) {
            this.elytra.setValue(true);
         }
      }
   }

   private float getDurabilityPercent(int i) {
      ItemStack stack = mc.player.getInventory().getStack(i);
      return (stack.getMaxDamage() - stack.getDamage()) * 100.0F / stack.getMaxDamage();
   }

   private void equipBestForSlot(Object obj, int i) {
      int i2 = this.findBestElytraSlot();
      int i3;
      int i4;
      int i5;
      if (this.elytra.getValue() && (EquipmentSlot)obj == EquipmentSlot.CHEST) {
         i3 = (EquipmentSlot)obj == EquipmentSlot.HEAD
            ? 39
            : ((EquipmentSlot)obj == EquipmentSlot.CHEST ? 38 : ((EquipmentSlot)obj == EquipmentSlot.LEGS ? 37 : 36));
         i4 = i2;
         byte b = 38;
         i5 = this.pickBetterElytra(b, i2);
      } else {
         i3 = (EquipmentSlot)obj == EquipmentSlot.HEAD
            ? 39
            : ((EquipmentSlot)obj == EquipmentSlot.CHEST ? 38 : ((EquipmentSlot)obj == EquipmentSlot.LEGS ? 37 : 36));
         i4 = this.findBestArmorSlot((EquipmentSlot)obj);
         boolean flag = true;
         i5 = this.pickBetterArmor(i3, i4, flag);
      }

      int i6 = i5;
      if (i4 != -1 && i6 != i3) {
         mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, i, 0, SlotActionType.PICKUP, mc.player);
         mc.interactionManager
            .clickSlot(mc.player.playerScreenHandler.syncId, HotbarUtils.hotbarToContainerSlot(i4), 0, SlotActionType.PICKUP, mc.player);
         mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, i, 0, SlotActionType.PICKUP, mc.player);
         this.cooldownTicks = 2 + GGBoyClient.serverTracker.getPingTicks();
      }
   }

   private int findBestElytraSlot() {
      int i = -1;
      int i2 = 0;
      ItemStack stack = mc.player.getInventory().getStack(i2);
      if (stack.getItem() != Items.ELYTRA) {
         i2++;
      } else {
         i = this.pickBetterElytra(i2, i);
         if (++i2 > 35) {
            return i;
         }
      }

      do {
         stack = mc.player.getInventory().getStack(i2);
         if (stack.getItem() == Items.ELYTRA) {
            i = this.pickBetterElytra(i2, i);
         }
      } while (++i2 <= 35);

      return i;
   }

   private int findBestArmorSlot(Object obj) {
      int i = -1;
      int i2 = 0;

      do {
         ItemStack stack = mc.player.getInventory().getStack(i2);
         if (stack.getItem() instanceof ArmorItem && this.getEquipmentSlot(stack).equals((EquipmentSlot)obj)) {
            i = this.pickBetterArmor(i2, i, false);
         }
      } while (++i2 <= 35);

      return i;
   }

   @EventHandler
   public void onPlayerTickPre(PlayerTickPreEvent event) {
      if (mc.player != null && mc.world != null) {
         if (this.smartElytra.getValue()
            && this.elytra.getValue()
            && (
               mc.player.isOnGround() && !(mc.player.getMainHandStack().getItem() instanceof ExperienceBottleItem)
                  || EntityInfoUtils.isInCobweb(mc.player)
            )) {
            this.elytra.setValue(false);
         }

         if (this.cooldownTicks <= 0) {
            if (HotbarUtils.isInventoryScreenOpen()) {
               return;
            }

            this.equipBestForSlot(EquipmentSlot.HEAD, 5);
            if (!this.elytraPriority.getValue() || mc.player.getInventory().getStack(38).getItem() != Items.ELYTRA || this.elytra.getValue()) {
               this.equipBestForSlot(EquipmentSlot.CHEST, 6);
            }

            this.equipBestForSlot(EquipmentSlot.LEGS, 7);
            this.equipBestForSlot(EquipmentSlot.FEET, 8);
         }

         this.cooldownTicks--;
      }
   }
}
