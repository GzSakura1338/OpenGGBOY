package me.ggboy.modules.movement;

import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEndEvent;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.modules.modes.ElytraBoostMode;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.BooleanVisibility;
import me.ggboy.settings.GroupExpandedVisibility;
import me.ggboy.settings.GroupSetting;
import me.ggboy.settings.NumberSetting;
import me.ggboy.utils.math.Stopwatch;
import me.ggboy.utils.player.ArmorSlot;
import me.ggboy.utils.player.HotbarUtils;
import me.ggboy.utils.player.PlayerUtils;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.util.math.MathHelper;
public class ElytraBoost extends Module {
   public BooleanSetting p40 = new BooleanSetting("P40", "无烟花滑翔模式", false);
   public NumberSetting maxSpeed = new NumberSetting("MaxSpeed", "最高速，爬升", new BooleanVisibility(this.p40, true), 300.0F, 0.0F, 1000.0F);
   public NumberSetting minSpeed = new NumberSetting("MinSpeed", "最低速，滑翔", new BooleanVisibility(this.p40, true), 60.0F, 0.0F, 1000.0F);
   public NumberSetting upPitch = new NumberSetting("upPitch", "爬升角度", new BooleanVisibility(this.p40, true), -30.0F, -90.0F, -1.0F);
   public NumberSetting downPitch = new NumberSetting("downPitch", "滑翔角度", new BooleanVisibility(this.p40, true), 40.0F, 0.0F, 90.0F);
   public NumberSetting step = new NumberSetting("Step", "滑翔时每次叠加角度", new BooleanVisibility(this.p40, true), 0.3F, 0.1F, 2.0F);
   public BooleanSetting addSpeed = new BooleanSetting("addSpeed", "加速", new BooleanVisibility(this.p40, true), true);
   public NumberSetting speed = new NumberSetting("speed", "加速", new BooleanVisibility(this.addSpeed, true), 0.2F, 0.0F, 1.0F);
   public NumberSetting maxHight = new NumberSetting("maxHight", "确保最高高度不会超过这个高度", new BooleanVisibility(this.p40, true), 1000, 60, 10000);
   public NumberSetting speedBoost = new NumberSetting("speedBoost", "速度调整", 0.5F, 0.0F, 5.0F);
   public GroupSetting armorSwap = new GroupSetting("ArmorSwap", "盔甲切换设置");
   public BooleanSetting armorSwapEnable = new BooleanSetting("ArmorSwapEnable", "Enable", "启用盔甲切换", new GroupExpandedVisibility(this.armorSwap), false);
   public NumberSetting swapDelay = new NumberSetting("SwapDelay", "切换间隔", new GroupExpandedVisibility(this.armorSwap), 8, 0, 100);
   public BooleanSetting sneak = new BooleanSetting("Sneak", "下蹲", new GroupExpandedVisibility(this.armorSwap), false);
   public float savedYaw = -999.0F;
   public float savedPitch = -999.0F;
   public ElytraBoostMode elytraBoostMode = ElytraBoostMode.ADD;
   public Stopwatch stopwatch = new Stopwatch();

   @Override
   public void onEnable() {
      this.elytraBoostMode = ElytraBoostMode.ADD;
      this.stopwatch.reset();
   }

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      if (this.isInWorld()) {
         if (!mc.player.isOnGround()) {
            if (!mc.player.isGliding() && this.armorSwapEnable.getValue()) {
               if (mc.player.getInventory().getArmorStack(2).getItem() != Items.ELYTRA) {
                  int i = HotbarUtils.findLastItemSlot(Items.ELYTRA);
                  if (i != -1) {
                     HotbarUtils.equipArmor(i, ArmorSlot.CHESTPLATE, this.sneak.getValue());
                  }
               }

               if (mc.player.fallDistance > 0.0F) {
                  mc.player.startGliding();
                  mc.getNetworkHandler().sendPacket(new ClientCommandC2SPacket(mc.player, Mode.START_FALL_FLYING));
               }

               this.stopwatch.reset();
            }

            if (mc.player.isGliding()) {
               if (!this.p40.getValue()) {
                  if (this.armorSwapEnable.getValue() && this.stopwatch.hasPassed(this.swapDelay.getValue().intValue() * 100L)) {
                     this.stopwatch.reset();
                     int i2 = PlayerUtils.findBestArmorSlot();
                     if (i2 != -1) {
                        HotbarUtils.equipArmor(i2, ArmorSlot.CHESTPLATE, this.sneak.getValue());
                        HotbarUtils.equipArmor(i2, ArmorSlot.CHESTPLATE, this.sneak.getValue());
                        mc.player.stopGliding();
                     }
                  }

                  if (mc.player.getPitch() > 0.0F
                     && (
                        !((FlyOnFirstTime)GGBoyClient.moduleManager.getModule(FlyOnFirstTime.class)).isEnabled()
                           || !((FlyOnFirstTime)GGBoyClient.moduleManager.getModule(FlyOnFirstTime.class)).armorFly.getValue()
                     )) {
                     float f = (float)Math.toRadians(mc.player.getYaw());
                     float f2 = (float)Math.toRadians(mc.player.getPitch());
                     mc.player
                        .addVelocity(
                           -MathHelper.sin(f) * this.speedBoost.getValue().floatValue() / 10.0F,
                           MathHelper.sin(f2) * this.speedBoost.getValue().floatValue() / 10.0F,
                           MathHelper.cos(f) * this.speedBoost.getValue().floatValue() / 10.0F
                        );
                  }
               } else {
                  switch (this.elytraBoostMode) {
                     case ADD:
                        if (GGBoyClient.playerTracker.getAverageSpeed() > this.maxSpeed.getValue().floatValue()
                           && mc.player.getY() < this.maxHight.getValue().intValue()) {
                           this.elytraBoostMode = ElytraBoostMode.SLOW;
                           this.stopwatch.reset();
                           return;
                        }

                        if (this.armorSwapEnable.getValue() && this.stopwatch.hasPassed(this.swapDelay.getValue().intValue() * 100L)) {
                           this.stopwatch.reset();
                           int i3 = PlayerUtils.findBestArmorSlot();
                           if (i3 != -1) {
                              HotbarUtils.equipArmor(i3, ArmorSlot.CHESTPLATE, this.sneak.getValue());
                              HotbarUtils.equipArmor(i3, ArmorSlot.CHESTPLATE, this.sneak.getValue());
                              mc.player.stopGliding();
                           }
                        }

                        if (mc.player.getPitch() < this.downPitch.getValue().floatValue()) {
                           mc.player.setPitch(mc.player.getPitch() + this.step.getValue().floatValue());
                        }

                        if (this.addSpeed.getValue()) {
                           float f3 = (float)Math.toRadians(mc.player.getYaw());
                           float f4 = (float)Math.toRadians(mc.player.getPitch());
                           ClientPlayerEntity player = mc.player;
                           double d = -MathHelper.sin(f3) * this.speed.getValue().floatValue() / 10.0F;
                           double d2 = MathHelper.sin(f4) * this.speed.getValue().floatValue() / 10.0F;
                           double d3 = MathHelper.cos(f3) * this.speed.getValue().floatValue() / 10.0F;
                           double d4 = d2;
                           double d5 = d;
                           player.addVelocity(d5, d4, d3);
                        }
                        break;
                     case SLOW:
                        if (GGBoyClient.playerTracker.getAverageSpeed() < this.minSpeed.getValue().floatValue()
                           || mc.player.getY() > this.maxHight.getValue().intValue()) {
                           this.elytraBoostMode = ElytraBoostMode.ADD;
                           this.stopwatch.reset();
                           return;
                        }

                        if (this.armorSwapEnable.getValue() && this.stopwatch.hasPassed(this.swapDelay.getValue().intValue() * 100L)) {
                           this.stopwatch.reset();
                           int i4 = PlayerUtils.findBestArmorSlot();
                           if (i4 != -1) {
                              HotbarUtils.equipArmor(i4, ArmorSlot.CHESTPLATE, this.sneak.getValue());
                              HotbarUtils.equipArmor(i4, ArmorSlot.CHESTPLATE, this.sneak.getValue());
                              mc.player.stopGliding();
                           }
                        }

                        mc.player.setPitch(this.upPitch.getValue().floatValue());
                  }
               }
            }
         }
      }
   }

   public ElytraBoost() {
      super("ElytraBoost", "无烟花，无鞘翅耐久度飞行", ModuleCategory.MOVEMENT);
      this.setDescription("无烟花飞行");
   }

   @EventHandler
   public void onClientTickEnd(ClientTickEndEvent event) {
      if (this.isInWorld()) {
         if (this.savedYaw != -999.0F) {
            mc.player.setYaw(this.savedYaw);
         }

         if (this.savedPitch != -999.0F) {
            mc.player.setPitch(this.savedPitch);
         }
      }
   }
}
