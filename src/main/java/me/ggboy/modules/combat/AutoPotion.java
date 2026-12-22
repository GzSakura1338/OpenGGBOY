package me.ggboy.modules.combat;

import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import me.ggboy.GGBoyClient;
import me.ggboy.api.ducks.MutableVec3d;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.events.impl.EntityMoveEvent;
import me.ggboy.events.impl.KeyEvent;
import me.ggboy.events.impl.SlotFixEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.modules.core.HUD;
import me.ggboy.modules.modes.AutoPotionMode;
import me.ggboy.modules.movement.Blink;
import me.ggboy.modules.movement.FlyOnFirstTime;
import me.ggboy.settings.BindSetting;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.BooleanVisibility;
import me.ggboy.settings.GroupExpandedVisibility;
import me.ggboy.settings.GroupSetting;
import me.ggboy.settings.KeyAction;
import me.ggboy.settings.KeyBind;
import me.ggboy.settings.ModeSetting;
import me.ggboy.settings.ModeVisibility;
import me.ggboy.settings.NumberSetting;
import me.ggboy.utils.math.Stopwatch;
import me.ggboy.utils.player.AngleUtils;
import me.ggboy.utils.player.HotbarUtils;
import me.ggboy.utils.player.InventoryUtils;
import me.ggboy.utils.player.PlayerUtils;
import me.ggboy.utils.player.Rotation;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.entity.Entity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
public class AutoPotion extends Module {
   private ModeSetting mode = new ModeSetting(
      "Mode", "丢药水模式", AutoPotionMode.Toggle.name(), (String[])Arrays.stream(AutoPotionMode.values()).map(Enum::name).toArray(String[]::new)
   );
   private NumberSetting targetRange = new NumberSetting("targetRange", "玩家检测距离", new ModeVisibility(this.mode, AutoPotionMode.Auto.name()), 8.0F, 0.1F, 14.0F);
   private NumberSetting waitTick = new NumberSetting("WaitTick", "丢过之后等待多少tick", new ModeVisibility(this.mode, AutoPotionMode.Auto.name()), 1, 1, 20);
   private BooleanSetting groundOnly = new BooleanSetting("GroundOnly", "", new ModeVisibility(this.mode, AutoPotionMode.Auto.name()), false);
   private BooleanSetting healthCheck = new BooleanSetting("HealthCheck", "血量检测", new ModeVisibility(this.mode, AutoPotionMode.Auto.name()), false);
   private NumberSetting health = new NumberSetting("Health", "低于这个血量才丢", new BooleanVisibility(this.healthCheck, true), 10, 1, 36);
   private BooleanSetting tortoise = new BooleanSetting("Tortoise", "是否丢神乌龟药水", false);
   private BooleanSetting strength = new BooleanSetting("Strength", "是否丢神力量药水", false);
   private NumberSetting leftTime = new NumberSetting("LeftTime", "剩余多少时间时可以丢", 0, 1, 15);
   private BooleanSetting rotation = new BooleanSetting("Rotation", "是否丢脚下", false);
   private BooleanSetting fly = new BooleanSetting("Fly", "飞行时，如果头顶有方块朝上丢", new BooleanVisibility(this.rotation, true), false);
   public GroupSetting binds = new GroupSetting("Binds", "按键绑定");
   public BindSetting tortoiseBind = new BindSetting("TortoiseBind", "按键丢神龟", new GroupExpandedVisibility(this.binds), KeyBind.createDefault().getValue());
   public BindSetting strengthBind = new BindSetting("StrengthBind", "按键丢力量", new GroupExpandedVisibility(this.binds), KeyBind.createDefault().getValue());
   private BooleanSetting airThrow = new BooleanSetting("AirThrow", "飞行时,朝上丢药水", new GroupExpandedVisibility(this.binds), false);
   private BooleanSetting packetFlight = new BooleanSetting("PacketFlight", "发包停空", new GroupExpandedVisibility(this.binds), false);
   private NumberSetting flightTime = new NumberSetting("FlightTime", "卡空时间", new GroupExpandedVisibility(this.binds), 0, 1, 15);
   private int cooldownTicks = 30;
   private boolean throwing = false;
   public Stopwatch stopwatch = new Stopwatch();
   public boolean throwSpeed = false;
   public boolean throwStrength = false;

   @EventHandler
   public void onKey(KeyEvent event) {
      if (this.isInWorld()) {
         if (mc.currentScreen == null || !(mc.currentScreen instanceof ChatScreen)) {
            if (event.getKey() == this.tortoiseBind.getKey() && KeyAction.fromId(event.getAction()).equals(KeyAction.Press)) {
               if (!this.airThrow.getValue()
                  || !mc.player.isGliding()
                     && (
                        !((FlyOnFirstTime)GGBoyClient.moduleManager.getModule(FlyOnFirstTime.class)).isEnabled()
                           || !((FlyOnFirstTime)GGBoyClient.moduleManager.getModule(FlyOnFirstTime.class)).armorFly.getValue()
                     )) {
                  int i = InventoryUtils.findBestSplashPotionAlt(StatusEffects.RESISTANCE.value());
                  if (i == -1) {
                     i = InventoryUtils.findBestSplashPotion(StatusEffects.RESISTANCE.value());
                  }

                  this.throwPotionSlot(i);
               } else {
                  this.throwing = true;
                  this.stopwatch.reset();
                  this.throwSpeed = true;
               }
            }

            if (event.getKey() == this.strengthBind.getKey() && KeyAction.fromId(event.getAction()).equals(KeyAction.Press)) {
               if (this.airThrow.getValue() && mc.player.isGliding()) {
                  this.throwing = true;
                  this.stopwatch.reset();
                  this.throwStrength = true;
               } else {
                  int i2 = InventoryUtils.findBestSplashPotionAlt(StatusEffects.STRENGTH.value());
                  if (i2 == -1) {
                     i2 = InventoryUtils.findBestSplashPotion(StatusEffects.STRENGTH.value());
                  }

                  this.throwPotionSlot(i2);
               }
            }
         }
      }
   }

   @EventHandler
   public void onEntityMove(EntityMoveEvent event) {
      if (this.isInWorld()) {
         Stopwatch stopwatch = this.stopwatch;
         long l = this.flightTime.getValue().intValue() * 100;
         if (!stopwatch.hasPassed(l) && !this.isHeadBlocked()) {
            ((MutableVec3d)event.movement).setY(0.0);
            ((MutableVec3d)event.movement).setXZ(0.0, 0.0);
            if (this.throwing) {
               int i = -1;
               if (this.throwSpeed) {
                  i = InventoryUtils.findBestSplashPotionAlt(StatusEffects.RESISTANCE.value());
                  if (i == -1) {
                     i = InventoryUtils.findBestSplashPotion(StatusEffects.RESISTANCE.value());
                  }

                  this.throwSpeed = false;
               } else if (this.throwStrength) {
                  i = InventoryUtils.findBestSplashPotionAlt(StatusEffects.STRENGTH.value());
                  if (i == -1) {
                     i = InventoryUtils.findBestSplashPotion(StatusEffects.STRENGTH.value());
                  }

                  this.throwStrength = false;
               }

               this.throwPotionSlot(i);
            }
         }
      }
   }

   public int getRemainingEffectSeconds(RegistryEntry registryEntry) {
      if (mc.player.hasStatusEffect(registryEntry)) {
         String s2 = ((HUD)GGBoyClient.moduleManager.getModule(HUD.class)).formatEffectText(mc.player.getStatusEffect(registryEntry));
         String[] strings = s2.split(":");
         if (strings.length < 2) {
            return -1;
         }

         String s3 = strings[1].replace("s", "").replace(" ", "");
         if (!s3.equals("**")) {
            return Integer.parseInt(s3);
         }
      }

      return -1;
   }

   @Override
   public void onEnable() {
      this.cooldownTicks = 30;
      this.throwSpeed = false;
      this.throwStrength = false;
   }

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      if (this.isInWorld()) {
         if (!((Blink)GGBoyClient.moduleManager.getModule(Blink.class)).isEnabled()) {
            if (!this.mode.getValue().equals(AutoPotionMode.None.name())) {
               if (this.mode.getValue().equals(AutoPotionMode.Auto.name())) {
                  if (this.groundOnly.getValue() && !this.isOnSolidGround() && (!this.fly.getValue() || !mc.player.isGliding())) {
                     return;
                  }

                  if (this.fly.getValue() && mc.player.isGliding() && !this.isHeadBlocked()) {
                     return;
                  }

                  if (this.healthCheck.getValue() && mc.player.getHealth() > this.health.getValue().floatValue()) {
                     return;
                  }

                  if (this.cooldownTicks < this.waitTick.getValue().intValue()) {
                     this.cooldownTicks++;
                     return;
                  }

                  Iterator iterator = mc.world.getEntities().iterator();

                  Entity entity;
                  do {
                     if (!iterator.hasNext()) {
                        return;
                     }

                     entity = (Entity)iterator.next();
                  } while (
                     !(entity instanceof PlayerEntity)
                        || entity == mc.player
                        || !(mc.player.distanceTo(entity) < this.targetRange.getValue().floatValue())
                        || GGBoyClient.friendManager.isFriend(entity.getName().getString())
                  );

                  while (iterator.hasNext()) {
                     entity = (Entity)iterator.next();
                     if (entity instanceof PlayerEntity
                        && entity != mc.player
                        && mc.player.distanceTo(entity) < this.targetRange.getValue().floatValue()
                        && !GGBoyClient.friendManager.isFriend(entity.getName().getString())) {
                     }
                  }
               }

               List toList = mc.player.getStatusEffects().stream().toList();
               int i = 0;

               while (true) {
                  label235: {
                     label236: {
                        label189: {
                           int i2;
                           label188: {
                              label187: {
                                 label186: {
                                    label244: {
                                       if (i < toList.size()) {
                                          StatusEffectInstance statusEffectInstance = (StatusEffectInstance)toList.get(i);
                                          if (statusEffectInstance.getEffectType() == StatusEffects.RESISTANCE && this.tortoise.getValue()) {
                                             int i3 = InventoryUtils.findSplashPotion(StatusEffects.RESISTANCE.value(), statusEffectInstance.getAmplifier() + 1);
                                             if (i3 == -1) {
                                                i3 = InventoryUtils.findSplashPotionAlt(StatusEffects.RESISTANCE.value(), statusEffectInstance.getAmplifier() + 1);
                                                if (i3 == -1) {
                                                   break label235;
                                                }

                                                i2 = i3;
                                             } else {
                                                i2 = i3;
                                             }
                                          } else {
                                             if (statusEffectInstance.getEffectType() != StatusEffects.STRENGTH || !this.strength.getValue()) {
                                                break label235;
                                             }

                                             int i4 = InventoryUtils.findSplashPotion(StatusEffects.STRENGTH.value(), statusEffectInstance.getAmplifier() + 1);
                                             if (i4 == -1) {
                                                i4 = InventoryUtils.findSplashPotionAlt(StatusEffects.STRENGTH.value(), statusEffectInstance.getAmplifier() + 1);
                                                if (i4 == -1) {
                                                   break label235;
                                                }

                                                i2 = i4;
                                             } else {
                                                i2 = i4;
                                             }
                                          }

                                          if (i2 != -1) {
                                             break label188;
                                          }

                                          if (this.hasSufficientEffect(StatusEffects.RESISTANCE) && this.hasSufficientEffect(StatusEffects.STRENGTH)) {
                                             break label236;
                                          }

                                          if (!this.hasSufficientEffect(StatusEffects.RESISTANCE) || this.hasSufficientEffect(StatusEffects.STRENGTH)) {
                                             RegistryEntry STRENGTH = StatusEffects.STRENGTH;
                                             if (this.hasSufficientEffect(STRENGTH)) {
                                                RegistryEntry RESISTANCE = StatusEffects.RESISTANCE;
                                                if (!this.hasSufficientEffect(RESISTANCE)) {
                                                   if (!this.tortoise.getValue()) {
                                                      break label188;
                                                   }
                                                   break label244;
                                                }
                                             }

                                             if (!this.tortoise.getValue()) {
                                                if (!this.strength.getValue()) {
                                                   break label188;
                                                }
                                                break label187;
                                             }
                                             break label186;
                                          }

                                          if (!this.strength.getValue()) {
                                             break label188;
                                          }
                                       } else {
                                          if (this.hasSufficientEffect(StatusEffects.RESISTANCE) && this.hasSufficientEffect(StatusEffects.STRENGTH)) {
                                             break label236;
                                          }

                                          if (!this.hasSufficientEffect(StatusEffects.RESISTANCE) || this.hasSufficientEffect(StatusEffects.STRENGTH)) {
                                             RegistryEntry STRENGTH2 = StatusEffects.STRENGTH;
                                             if (this.hasSufficientEffect(STRENGTH2)) {
                                                RegistryEntry RESISTANCE2 = StatusEffects.RESISTANCE;
                                                if (!this.hasSufficientEffect(RESISTANCE2)) {
                                                   if (!this.tortoise.getValue()) {
                                                      break label189;
                                                   }
                                                   break label244;
                                                }
                                             }

                                             if (!this.tortoise.getValue()) {
                                                if (!this.strength.getValue()) {
                                                   break label189;
                                                }
                                                break label187;
                                             }
                                             break label186;
                                          }

                                          if (!this.strength.getValue()) {
                                             break label189;
                                          }
                                       }

                                       i2 = InventoryUtils.findBestSplashPotionAlt(StatusEffects.STRENGTH.value());
                                       if (i2 == -1) {
                                          i2 = InventoryUtils.findBestSplashPotion(StatusEffects.STRENGTH.value());
                                       }
                                       break label188;
                                    }

                                    i2 = InventoryUtils.findBestSplashPotionAlt(StatusEffects.RESISTANCE.value());
                                    if (i2 == -1) {
                                       i2 = InventoryUtils.findBestSplashPotion(StatusEffects.RESISTANCE.value());
                                    }
                                    break label188;
                                 }

                                 i2 = InventoryUtils.findBestSplashPotionAlt(StatusEffects.RESISTANCE.value());
                                 if (i2 == -1) {
                                    i2 = InventoryUtils.findBestSplashPotion(StatusEffects.RESISTANCE.value());
                                    if (i2 == -1 && this.strength.getValue()) {
                                       i2 = InventoryUtils.findBestSplashPotionAlt(StatusEffects.STRENGTH.value());
                                       if (i2 == -1) {
                                          i2 = InventoryUtils.findBestSplashPotion(StatusEffects.STRENGTH.value());
                                       }
                                    }
                                 }
                                 break label188;
                              }

                              i2 = InventoryUtils.findBestSplashPotionAlt(StatusEffects.STRENGTH.value());
                              if (i2 == -1) {
                                 i2 = InventoryUtils.findBestSplashPotion(StatusEffects.STRENGTH.value());
                              }
                           }

                           if (i2 != -1) {
                              this.throwPotionSlot(i2);
                              return;
                           }
                        }

                        if (this.mode.getValue().equals(AutoPotionMode.Toggle.name())) {
                           this.sendInfoMessage("没有找到合适的药水...");
                           this.setEnabled(false);
                        }

                        return;
                     }

                     if (this.mode.getValue().equals(AutoPotionMode.Toggle.name())) {
                        this.sendInfoMessage("没有找到更高等级的神龟、力量药水！");
                        this.setEnabled(false);
                     }

                     return;
                  }

                  i++;
               }
            }
         }
      }
   }

   public void throwPotionSlot(int i) {
      if (i != -1) {
         float f = mc.player.getPitch();
         float f2 = mc.player.getYaw();
         if (this.rotation.getValue()) {
            if (this.isOnSolidGround() && mc.world.getBlockState(mc.player.getBlockPos().down()).getBlock().asItem() == Items.AIR) {
               List list = PlayerUtils.getOccupiedPositions(mc.player);
               Iterator iterator = list.iterator();

               while (iterator.hasNext()) {
                  BlockPos pos = (BlockPos)iterator.next();
                  if (mc.world.getBlockState(pos.down()).getBlock().asItem() != Items.AIR) {
                     f = (float)AngleUtils.getPitchTo(pos.down());
                     f2 = (float)AngleUtils.getYawTo(pos.down());
                     break;
                  }
               }
            } else if (this.fly.getValue() && mc.player.isGliding() && this.isHeadBlocked()) {
               BlockPos pos2 = mc.player.getBlockPos().up();
               if (((FlyOnFirstTime)GGBoyClient.moduleManager.getModule(FlyOnFirstTime.class)).isEnabled()
                  && ((FlyOnFirstTime)GGBoyClient.moduleManager.getModule(FlyOnFirstTime.class)).armorFly.getValue()) {
                  pos2 = pos2.up();
               }

               f = (float)AngleUtils.getPitchTo(pos2);
               f2 = (float)AngleUtils.getYawTo(pos2);
            } else if (this.airThrow.getValue() && mc.player.isGliding() && this.throwing) {
               this.throwing = false;
               f = -89.0F;
            } else {
               f = (float)AngleUtils.getPitchTo(mc.player.getBlockPos().down());
               f2 = (float)AngleUtils.getYawTo(mc.player.getBlockPos().down());
            }

            GGBoyClient.rotationPacketSender.sendRotation(new Rotation(f2, f).setPriority(10));
         }

         int i2 = mc.player.getInventory().selectedSlot;
         float f3 = f;
         float f4 = f2;
         if (i == mc.player.getInventory().selectedSlot) {
            sendSequencedPacket(arg -> new PlayerInteractItemC2SPacket(Hand.MAIN_HAND, arg, f4, f3));
            if (this.mode.getValue().equals(AutoPotionMode.Toggle.name())) {
               this.setEnabled(false);
            }

            this.cooldownTicks = 0;
         } else if (i < 9) {
            InventoryUtils.selectHotbarSlot(i);
            sendSequencedPacket(arg -> new PlayerInteractItemC2SPacket(Hand.MAIN_HAND, arg, f4, f3));
            InventoryUtils.selectHotbarSlot(i2);
            if (Objects.equals(AutoPotionMode.Toggle.name(), this.mode.getValue())) {
               this.setEnabled(false);
            }

            this.cooldownTicks = 0;
         } else {
            GGBoyClient.EVENT_BUS.post(new SlotFixEvent(HotbarUtils.snapshotInventory()));
            InventoryUtils.swapWithSelectedSlot(i);
            sendSequencedPacket(arg -> new PlayerInteractItemC2SPacket(Hand.MAIN_HAND, arg, f4, f3));
            InventoryUtils.swapWithSelectedSlot(i);
            if (this.mode.getValue().equals(AutoPotionMode.Toggle.name())) {
               this.setEnabled(false);
            }

            this.cooldownTicks = 0;
         }

         if (this.rotation.getValue()) {
            GGBoyClient.rotationPacketSender.syncRotation();
         }
      }
   }

   public boolean isOnSolidGround() {
      return !mc.world.getBlockState(mc.player.getBlockPos()).isSolid()
            && !mc.world.getBlockState(mc.player.getBlockPos().down()).isSolid()
         ? mc.player.isOnGround()
         : true;
   }

   public AutoPotion() {
      super("AutoPotion", "自动丢药水", ModuleCategory.COMBAT);
      this.setDescription("自动丢药水");
   }

   public boolean isHeadBlocked() {
      return mc.world.getBlockState(mc.player.getBlockPos().up()).getBlock().asItem() != Items.AIR
         || ((FlyOnFirstTime)GGBoyClient.moduleManager.getModule(FlyOnFirstTime.class)).isEnabled()
            && ((FlyOnFirstTime)GGBoyClient.moduleManager.getModule(FlyOnFirstTime.class)).armorFly.getValue()
            && mc.world.getBlockState(mc.player.getBlockPos().up().up()).getBlock().asItem() != Items.AIR;
   }

   public boolean hasSufficientEffect(RegistryEntry registryEntry) {
      return mc.player.hasStatusEffect(registryEntry) && this.getRemainingEffectSeconds(registryEntry) > this.leftTime.getValue().intValue();
   }
}
