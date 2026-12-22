package me.ggboy.modules.player;

import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.events.impl.KeyEvent;
import me.ggboy.events.impl.SlotFixEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.modules.modes.SwingMode;
import me.ggboy.modules.movement.FlyOnFirstTime;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.BooleanVisibility;
import me.ggboy.settings.KeyAction;
import me.ggboy.settings.ModeSetting;
import me.ggboy.settings.NumberSetting;
import me.ggboy.utils.player.AngleUtils;
import me.ggboy.utils.player.HotbarUtils;
import me.ggboy.utils.player.InventoryUtils;
import me.ggboy.utils.player.PlayerUtils;
import me.ggboy.utils.player.Rotation;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
public class ThrowXP extends Module {
   public NumberSetting delay = new NumberSetting("Delay", "The delay in ticks between throwing experience bottles.", 1, 0, 20);
   public NumberSetting repeat = new NumberSetting("Repeat", "Allows you to throw a lot more XP bottles at once.", 1, 1, 15);
   public ModeSetting antiWaste = new ModeSetting("AntiWaste", "放置浪费", "Avoid", new String[]{"None", "Avoid", "Disable"});
   public BooleanSetting rotate = new BooleanSetting("Rotate", "是否转头看脚下", true);
   public BooleanSetting fly = new BooleanSetting("Fly", "飞行时朝上丢", new BooleanVisibility(this.rotate, true), true);
   public BooleanSetting toggleOnRelease = new BooleanSetting("toggleOnRelease", "松开时停止", true);
   public ModeSetting swing = new ModeSetting("Swing", "", SwingMode.All.name(), (String[])Arrays.stream(SwingMode.values()).map(Enum::name).toArray(String[]::new));
   private int delayTicks = 0;

   private boolean hasLowArmorDurability() {
      for (ItemStack stack : mc.player.getArmorItems()) {
         if (!stack.isEmpty()
            && stack.getItem() instanceof ArmorItem
            && Math.round((stack.getMaxDamage() - stack.getDamage()) * 100.0F / stack.getMaxDamage()) < 100.0F) {
            return true;
         }
      }

      return false;
   }

   public ThrowXP() {
      super("ThrowXP", "Automatically switches to experience bottles and throws them.", ModuleCategory.PLAYER);
      String s = "丢经验瓶";
      this.setDescription(s);
   }

   @EventHandler
   public void onKey(KeyEvent event) {
      if (this.isInWorld() && this.toggleOnRelease.getValue()) {
         if (event.getKey() == this.getBindKey() && KeyAction.fromId(event.getAction()) == KeyAction.Release) {
            this.setEnabled(false);
         }
      }
   }

   @Override
   public void onEnable() {
      if (mc.player == null || mc.world == null) {
         this.setEnabled(false);
      }
   }

   public boolean isAboveSolidBlock() {
      return !mc.world.getBlockState(mc.player.getBlockPos()).isSolid()
            && !mc.world.getBlockState(mc.player.getBlockPos().down()).isSolid()
         ? mc.player.isOnGround()
         : true;
   }

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      if (this.isInWorld()) {
         if (this.delayTicks < this.delay.getValue().intValue()) {
            this.delayTicks++;
         } else if (!this.hasLowArmorDurability() && !this.antiWaste.getValue().equals("None")) {
            if (this.antiWaste.getValue().equals("Disable")) {
               this.setEnabled(false);
            }
         } else {
            int i = InventoryUtils.indexOfItem(Items.EXPERIENCE_BOTTLE);
            int i2 = mc.player.getInventory().selectedSlot;
            if (i == -1) {
               GGBoyClient.chatManager.addTaggedMessage("No experience bottles could be found in your hotbar.", this.getName());
               this.setEnabled(false);
            } else {
               if (!PlayerUtils.isUsingConsumable()) {
                  GGBoyClient.EVENT_BUS.post(new SlotFixEvent(HotbarUtils.snapshotInventory()));
               }

               if (i > 35 && i2 != i) {
                  InventoryUtils.selectHotbarSlot(i - 36);
               } else {
                  InventoryUtils.swapWithSelectedSlot(i);
               }

               float f = mc.player.getYaw();
               float f2 = mc.player.getPitch();
               if (this.rotate.getValue()) {
                  f2 = 90.0F;
                  if (this.isAboveSolidBlock() && mc.world.getBlockState(mc.player.getBlockPos().down()).getBlock().asItem() == Items.AIR) {
                     List list = PlayerUtils.getOccupiedPositions(mc.player);
                     Iterator iterator = list.iterator();

                     while (iterator.hasNext()) {
                        BlockPos pos = (BlockPos)iterator.next();
                        if (mc.world.getBlockState(pos.down()).getBlock().asItem() != Items.AIR) {
                           f2 = (float)AngleUtils.getPitchTo(pos.down());
                           f = (float)AngleUtils.getYawTo(pos.down());
                           break;
                        }
                     }
                  } else if (this.fly.getValue()
                     && mc.player.isGliding()
                     && (
                        mc.world.getBlockState(mc.player.getBlockPos().up()).getBlock().asItem() != Items.AIR
                           || ((FlyOnFirstTime)GGBoyClient.moduleManager.getModule(FlyOnFirstTime.class)).isEnabled()
                              && ((FlyOnFirstTime)GGBoyClient.moduleManager.getModule(FlyOnFirstTime.class)).armorFly.getValue()
                              && mc.world.getBlockState(mc.player.getBlockPos().up().up()).getBlock().asItem() != Items.AIR
                     )) {
                     BlockPos pos2 = mc.player.getBlockPos().up();
                     if (((FlyOnFirstTime)GGBoyClient.moduleManager.getModule(FlyOnFirstTime.class)).isEnabled()) {
                        Class<FlyOnFirstTime> classValue = FlyOnFirstTime.class;
                        if (((FlyOnFirstTime)GGBoyClient.moduleManager.getModule(classValue)).armorFly.getValue()) {
                           pos2 = pos2.up();
                        }
                     }

                     f2 = (float)AngleUtils.getPitchTo(pos2);
                     f = (float)AngleUtils.getYawTo(pos2);
                  }

                  GGBoyClient.rotationPacketSender.sendRotation((new Rotation(f, f2)).setPriority(10));
               }

               float f3 = f;
               float f4 = f2;

               for (int i3 = 0; i3 < this.repeat.getValue().intValue(); i3++) {
                  sendSequencedPacket(arg -> new PlayerInteractItemC2SPacket(Hand.MAIN_HAND, arg, f3, f4));
               }

               PlayerUtils.swingHand(Hand.MAIN_HAND, SwingMode.valueOf(this.swing.getValue()));
               if (i > 35 && i2 != i) {
                  InventoryUtils.selectHotbarSlot(i2);
               } else {
                  InventoryUtils.swapWithSelectedSlot(i);
               }

               if (this.rotate.getValue()) {
                  GGBoyClient.rotationPacketSender.syncRotation();
               }

               this.delayTicks = 0;
            }
         }
      }
   }
}
