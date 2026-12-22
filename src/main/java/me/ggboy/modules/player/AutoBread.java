package me.ggboy.modules.player;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEndEvent;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.modules.modes.SwingMode;
import me.ggboy.settings.NumberSetting;
import me.ggboy.utils.math.Stopwatch;
import me.ggboy.utils.player.AngleUtils;
import me.ggboy.utils.player.InventoryUtils;
import me.ggboy.utils.player.PlayerUtils;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
public class AutoBread extends Module {
   public NumberSetting range = new NumberSetting("range", "范围", 6.0F, 1.0F, 8.0F);
   public NumberSetting delay = new NumberSetting("Delay", "延迟", 1, 0, 50);
   private final List list = new ArrayList();
   public float savedYaw = -999.0F;
   public float savedPitch = -999.0F;
   public Stopwatch stopwatch = new Stopwatch();

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      if (this.isInWorld()) {
         Stopwatch stopwatch = this.stopwatch;
         long l = this.delay.getValue().intValue() * 100L;
         if (stopwatch.hasPassed(l)) {
            Iterator iterator = mc.world.getEntities().iterator();

            while (iterator.hasNext()) {
               Entity entity = (Entity)iterator.next();
               if (entity instanceof AnimalEntity arg
                  && arg.getType() == EntityType.TURTLE
                  && !arg.isBaby()
                  && !this.list.contains(arg)
                  && mc.player.distanceTo(entity) < this.range.getValue().doubleValue()) {
                  float f = (float)AngleUtils.getYawTo(arg);
                  float f2 = (float)AngleUtils.getBodyCenterY(arg);
                  this.savedYaw = mc.player.getYaw();
                  this.savedPitch = mc.player.getPitch();
                  mc.player.setYaw(f);
                  mc.player.setPitch(f2);
                  int i = mc.player.getInventory().selectedSlot;
                  int i2 = InventoryUtils.findItemsInHandOrHotbar(Items.SEAGRASS).slot();
                  if (i2 == -1) {
                     i2 = InventoryUtils.findInMainInventory(Items.SEAGRASS).slot();
                  }

                  if (i2 == -1) {
                     this.sendInfoMessage("没有找到食物");
                     this.setEnabled(false);
                     return;
                  }

                  if (i2 < 9 && i2 != i) {
                     InventoryUtils.selectHotbarSlot(i2);
                  } else {
                     InventoryUtils.swapWithSelectedSlot(i2);
                  }

                  PlayerUtils.swingHand(Hand.MAIN_HAND, SwingMode.All);
                  mc.options.useKey.setPressed(true);
                  Hand MAIN_HAND = Hand.MAIN_HAND;
                  mc.player.interact(arg, MAIN_HAND);
                  this.list.add(arg);
                  this.stopwatch.reset();
                  if (i2 < 9 && i2 != i) {
                     InventoryUtils.selectHotbarSlot(i);
                  } else {
                     InventoryUtils.swapWithSelectedSlot(i2);
                  }

                  return;
               }
            }
         }
      }
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void onEnable() {
      this.list.clear();
   }

   @EventHandler
   public void onClientTickEnd(ClientTickEndEvent event) {
      if (this.isInWorld()) {
         if (this.savedYaw != -999.0F) {
            mc.player.setYaw(this.savedYaw);
            this.savedYaw = -999.0F;
         }

         if (this.savedPitch != -999.0F) {
            float f = this.savedPitch;
            mc.player.setPitch(f);
            this.savedPitch = -999.0F;
         }
      }
   }

   public AutoBread() {
      super("AutoBread", "自动喂食", ModuleCategory.PLAYER);
      String s = "自动喂食";
      this.setDescription(s);
   }
}
