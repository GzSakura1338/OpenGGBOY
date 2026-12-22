package me.ggboy.modules.player;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.events.impl.CrosshairTargetEvent;
import me.ggboy.events.impl.PacketSendEvent;
import me.ggboy.managers.PathManagerProvider;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.modules.combat.GrimAnchorAura;
import me.ggboy.modules.combat.GrimCrystalAura;
import me.ggboy.modules.combat.KillAura;
import me.ggboy.modules.modes.AutoEatCondition;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.ModeSetting;
import me.ggboy.settings.NumberSetting;
import me.ggboy.settings.RegistryKind;
import me.ggboy.settings.RegistryListSetting;
import me.ggboy.utils.math.Stopwatch;
import me.ggboy.utils.player.InventoryUtils;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.FoodComponent;
import net.minecraft.item.Item;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.util.Hand;
public class AutoEat extends Module {
   private static final Class[] PAUSED_MODULES = new Class[]{KillAura.class, GrimCrystalAura.class, GrimAnchorAura.class, Nuker.class};
   public RegistryListSetting blacklist = new RegistryListSetting("blacklist", "不吃这些", RegistryKind.ITEMS);
   public BooleanSetting pauseAuras = new BooleanSetting("pauseAuras", "暂停所有光环", true);
   public BooleanSetting packetEat = new BooleanSetting("PacketEat", "发包进食", false);
   public BooleanSetting pauseBaritone = new BooleanSetting("pauseBaritone", "暂停baritone", true);
   public ModeSetting thresholdMode = new ModeSetting("thresholdMode", "阈值模式", "Any", new String[]{"Any", "Health", "Hunger", "Both"});
   public NumberSetting healthThreshold = new NumberSetting("healthThreshold", "低于此血量开始吃东西", 10, 1, 19);
   public NumberSetting hungerThreshold = new NumberSetting("hungerThreshold", "低于此饥饿开始吃东西", 10, 1, 19);
   public boolean eating;
   private int foodSlot;
   private int previousSlot;
   private final List list = new ArrayList();
   private boolean pausedBaritone = false;
   public boolean packetEatStarted = false;
   public Stopwatch stopwatch = new Stopwatch();

   public AutoEat() {
      super("AutoEat", "自动进食", ModuleCategory.PLAYER);
      this.setDescription("自动进食");
   }

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      if (this.isInWorld()) {
         if (this.eating) {
            if (this.shouldEat()) {
               if (mc.player.getInventory().getStack(this.foodSlot).get(DataComponentTypes.FOOD) != null) {
                  int i = this.findBestFoodSlot();
                  if (i == -1) {
                     this.stopEating();
                     return;
                  }

                  this.getClass();
                  InventoryUtils.selectHotbarAndSave(i, false);
                  this.foodSlot = i;
               }

               this.beginUseFood();
            } else {
               this.stopEating();
            }
         } else if (this.shouldEat()) {
            this.foodSlot = this.findBestFoodSlot();
            if (this.foodSlot != -1) {
               this.startEating();
            }
         }
      }
   }

   @Override
   public void onEnable() {
      this.packetEatStarted = false;
   }

   private void selectFoodSlot(int i) {
      InventoryUtils.selectHotbarAndSave(i, false);
      this.foodSlot = i;
   }

   public boolean shouldEat() {
      boolean flag = mc.player.getHealth() <= this.healthThreshold.getValue().intValue();
      boolean flag2 = mc.player.getHungerManager().getFoodLevel() <= this.hungerThreshold.getValue().intValue();
      if (mc.player.getHungerManager().getFoodLevel() >= 20) {
         return false;
      } else {
         String value = this.thresholdMode.getValue();
         switch (value) {
            case "Health":
                  return AutoEatCondition.Health.test(flag, flag2);
               
            case "Hunger":
                  return AutoEatCondition.Hunger.test(flag, flag2);
               
            case "Any":
                  return AutoEatCondition.Any.test(flag, flag2);
               
            case "Both":
                  return AutoEatCondition.Both.test(flag, flag2);
               
         }

         return false;
      }
   }

   @EventHandler
   public void onPacketSend(PacketSendEvent event) {
      if (this.isInWorld()) {
         if (this.shouldEat()
            && this.packetEat.getValue()
            && event.getPacket() instanceof PlayerActionC2SPacket arg
            && arg.getAction() == Action.RELEASE_USE_ITEM) {
            event.setCancelled(true);
         }
      }
   }

   private void startEating() {
      this.previousSlot = mc.player.getInventory().selectedSlot;
      this.beginUseFood();
      this.list.clear();
      if (this.pauseAuras.getValue()) {
         for (Class clazz : PAUSED_MODULES) {
            Module module = GGBoyClient.moduleManager.getModule(clazz);
            if (module.isEnabled()) {
               this.list.add(clazz);
               module.setEnabled(false);
            }
         }
      }

      if (this.pauseBaritone.getValue() && PathManagerProvider.getPathManager().isPathing() && !this.pausedBaritone) {
         this.pausedBaritone = true;
         PathManagerProvider.getPathManager().pausePathing();
      }
   }

   private int findBestFoodSlot() {
      int i = -1;
      int i2 = -1;
      int i3 = 0;

      do {
         Item item = mc.player.getInventory().getStack(i3).getItem();
         FoodComponent foodComponent = item.getComponents().get(DataComponentTypes.FOOD);
         if (foodComponent != null) {
            int i4 = foodComponent.nutrition();
            if (i4 > i2 && !this.blacklist.getEntries().contains(item)) {
               i = i3;
               i2 = i4;
            }
         }
      } while (++i3 < 9);

      Item item2 = mc.player.getOffHandStack().getItem();
      if (item2.getComponents().get(DataComponentTypes.FOOD) != null
         && !this.blacklist.getEntries().contains(item2)
         && item2.getComponents().get(DataComponentTypes.FOOD).nutrition() > i2) {
         i = 45;
      }

      return i;
   }

   private void beginUseFood() {
      int i = this.foodSlot;
      this.getClass();
      InventoryUtils.selectHotbarAndSave(i, false);
      this.foodSlot = i;
      if (this.packetEat.getValue()) {
         if (!this.packetEatStarted) {
            this.packetEatStarted = true;
            this.stopwatch.reset();
            sendSequencedPacket(arg -> new PlayerInteractItemC2SPacket(Hand.MAIN_HAND, arg, mc.player.getYaw(), mc.player.getPitch()));
         } else if (this.stopwatch.hasPassed(2100L)) {
            this.packetEatStarted = false;
         }
      } else {
         this.getClass();
         mc.options.useKey.setPressed(true);
      }

      this.eating = true;
   }

   private void stopEating() {
      int i = this.previousSlot;
      this.getClass();
      InventoryUtils.selectHotbarAndSave(i, false);
      this.foodSlot = i;
      this.getClass();
      mc.options.useKey.setPressed(false);
      this.eating = false;
      if (this.pauseAuras.getValue()) {
         for (Class clazz : PAUSED_MODULES) {
            Module module = GGBoyClient.moduleManager.getModule(clazz);
            if (this.list.contains(clazz) && !module.isEnabled()) {
               module.setEnabled(true);
            }
         }
      }

      if (this.pauseBaritone.getValue() && this.pausedBaritone) {
         this.pausedBaritone = false;
         PathManagerProvider.getPathManager().resumePathing();
      }
   }

   @EventHandler
   public void onCrosshairTarget(CrosshairTargetEvent event) {
      if (this.eating) {
         event.hitResult = null;
      }
   }

   private void setUseKeyPressed(boolean flag) {
      mc.options.useKey.setPressed(flag);
   }

   @Override
   public void onDisable() {
      if (this.eating) {
         this.stopEating();
      }
   }
}
