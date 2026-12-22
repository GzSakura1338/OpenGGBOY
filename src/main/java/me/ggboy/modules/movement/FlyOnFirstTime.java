package me.ggboy.modules.movement;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Function;
import java.util.stream.Stream;
import me.ggboy.GGBoyClient;
import me.ggboy.api.ducks.MutableVec3d;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEndEvent;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.events.impl.EntityMoveEvent;
import me.ggboy.events.impl.EntityRotationVectorEvent;
import me.ggboy.events.impl.KeyEvent;
import me.ggboy.events.impl.KeyInputEvent;
import me.ggboy.events.impl.MouseButtonEvent;
import me.ggboy.events.impl.PacketReceiveEvent;
import me.ggboy.events.impl.PacketSentEvent;
import me.ggboy.events.impl.PlaySoundEvent;
import me.ggboy.events.impl.SlotFixEvent;
import me.ggboy.managers.RotationPacketSender;
import me.ggboy.mixins.accessors.FireworkRocketEntityAccessor;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.modules.combat.AttackSwitchHammer;
import me.ggboy.modules.core.Rotations;
import me.ggboy.modules.misc.BaritoneHelper;
import me.ggboy.modules.modes.FlyOnFirstTimeMode;
import me.ggboy.modules.modes.SwitchMode;
import me.ggboy.settings.BindSetting;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.BooleanVisibility;
import me.ggboy.settings.GroupExpandedVisibility;
import me.ggboy.settings.GroupSetting;
import me.ggboy.settings.KeyAction;
import me.ggboy.settings.KeyBind;
import me.ggboy.settings.ModeSetting;
import me.ggboy.settings.NumberSetting;
import me.ggboy.utils.math.Stopwatch;
import me.ggboy.utils.player.ArmorSlot;
import me.ggboy.utils.player.ContainerSlotUtils;
import me.ggboy.utils.player.HotbarUtils;
import me.ggboy.utils.player.InventoryUtils;
import me.ggboy.utils.player.NameUtils;
import me.ggboy.utils.player.PlayerUtils;
import me.ggboy.utils.player.Rotation;
import net.minecraft.block.Blocks;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.AttributeModifiersComponent.Entry;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.component.type.EquippableComponent;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.entity.projectile.FireworkRocketEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket.InteractType;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.network.packet.s2c.play.EntityDamageS2CPacket;
import net.minecraft.registry.RegistryKey;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
public class FlyOnFirstTime extends Module {
   public BindSetting armorFlyBind = new BindSetting("ArmorFlyBind", "盔甲飞行按键绑定", KeyBind.createDefault().getValue());
   public BooleanSetting armorFly = new BooleanSetting("ArmorFly", "盔甲飞行", false);
   public BooleanSetting toggleOnReleaseArmorFly = new BooleanSetting("ToggleOnReleaseArmorFly", "盔甲飞行按住开，松开关", false);
   public NumberSetting swapDelay = new NumberSetting("SwapDelay", "鞘翅盔甲切换延迟", 0, 0, 100);
   public BooleanSetting autojump = new BooleanSetting("Autojump", "盔甲飞行自动起跳", false);
   public BooleanSetting sneak = new BooleanSetting("Sneak", "", true);
   public BooleanSetting grimV3 = new BooleanSetting("GrimV3", "GrimV3", false);
   public BooleanSetting resetSpeed = new BooleanSetting("ResetSpeed", "关闭甲飞时重置下速度", false);
   public BooleanSetting setStartPitch = new BooleanSetting("SetStartPitch", "低角度自动抬头", true);
   public BooleanSetting uPPitchLimit = new BooleanSetting("UPPitchLimit", "向上视角限制", false);
   public BooleanSetting downPitchLimit = new BooleanSetting("DownPitchLimit", "向下视角限制", false);
   public BooleanSetting usePeal = new BooleanSetting("UsePeal", "头顶有实体方块时 用珍珠穿过", false);
   public NumberSetting checkTime = new NumberSetting("checkTime", "开启甲飞时，在此参数范围时间内会检测是否需要丢珍珠", new BooleanVisibility(this.usePeal, true), 1.0F, 0.01F, 5.0F);
   public BooleanSetting statusCheck = new BooleanSetting("StatusCheck", "如果在开刚启甲飞时,不需要丢珍珠就不会进入珍珠检测。后续也不会自动丢珍珠", new BooleanVisibility(this.usePeal, true), true);
   public BooleanSetting suitMace = new BooleanSetting("SuitMace", "适配重锤", false);
   public BooleanSetting autoDisable = new BooleanSetting("AutoDisable", "盔甲飞行落地自动关闭", true);
   public BooleanSetting slotFix = new BooleanSetting("SlotFix", "", false);
   public BooleanSetting keyControl = new BooleanSetting("KeyControl", "按键控制", false);
   public BooleanSetting strictControl = new BooleanSetting("StrictControl", "严格性按键控制", false);
   public BooleanSetting flight = new BooleanSetting("Flight", "甲飞空中停止", false);
   public BooleanSetting flightHightCheck = new BooleanSetting("FlightHightCheck", "防止第一次卡空时在低高度进行卡空", new BooleanVisibility(this.flight, true), true);
   public NumberSetting fireDelay = new NumberSetting("FireDelay", "烟花延迟", 1.0F, 0.0F, 10.0F);
   public BooleanSetting noSound = new BooleanSetting("NoSound", "无盔甲声音", true);
   public BooleanSetting speedCheck = new BooleanSetting("SpeedCheck", "低速自动释放烟花", false);
   public NumberSetting minSpeed = new NumberSetting("MinSpeed", "最低速度", new BooleanVisibility(this.speedCheck, true), 1.0F, 0.0F, 150.0F);
   public BooleanSetting fWCheck = new BooleanSetting("FWCheck", "烟花检测防止浪费烟花", new BooleanVisibility(this.speedCheck, true), false);
   public BooleanSetting strictCheck = new BooleanSetting("StrictCheck", "严格烟花检测", new BooleanVisibility(this.fWCheck, true), false);
   public NumberSetting fwAge = new NumberSetting("fwAge", "", new BooleanVisibility(this.fWCheck, true), 4.0F, 1.0F, 10.0F);
   public BooleanSetting trackCheck = new BooleanSetting("TrackCheck", "飞行追踪时进行烟花检测", new BooleanVisibility(this.speedCheck, true), false);
   public GroupSetting speedBoost = new GroupSetting("SpeedBoost", "速度调整");
   public NumberSetting boostDelay = new NumberSetting("boostDelay", "延迟", new GroupExpandedVisibility(this.speedBoost), 1.0F, 0, 10.0F);
   public BooleanSetting pauseOnFire = new BooleanSetting("PauseOnFire", "着火时暂停加速", new GroupExpandedVisibility(this.speedBoost), true);
   public NumberSetting addSpeed = new NumberSetting("AddSpeed", "加速", new GroupExpandedVisibility(this.speedBoost), 1.0F, 0, 10.0F);
   public BooleanSetting dynamicAddSpeed = new BooleanSetting("DynamicAddSpeed", "动态加速", new GroupExpandedVisibility(this.speedBoost), true);
   public NumberSetting dynamicSpeed = new NumberSetting("DynamicSpeed", "动态加速", new BooleanVisibility(this.dynamicAddSpeed, true), 1.0F, 0, 10.0F);
   public ModeSetting animation;
   private boolean resetPending;
   private final Object2IntMap map;
   private Stopwatch stopwatch;
   private Stopwatch pauseTimer;
   private Stopwatch swapTimer;
   private Stopwatch trackTimer;
   private Stopwatch speedTimer;
   private Stopwatch boostTimer;
   public AtomicBoolean swappingArmor;
   private boolean elytraReady;
   private float savedYaw;
   private float savedPitch;
   private float lastPitch;
   private boolean needBounce;
   private boolean pauseFirework;
   private boolean canBoost;
   private Stopwatch actionTimer;
   private Stopwatch flyTrackTimer;
   private boolean groundCheckDone;
   private boolean pitchRestorePending;
   private boolean statusValid;
   private float tempYaw;
   private float tempPitch;
   private int equipTicks;
   private int jumpTicks;

   @EventHandler
   public void onClientTickEnd(ClientTickEndEvent event) {
      if (this.isInWorld()) {
         if (this.keyControl.getValue() && this.armorFly.getValue()) {
            if (this.savedYaw != -999.0F) {
               mc.player.setYaw(this.savedYaw);
               this.savedYaw = -999.0F;
            }

            if (this.savedPitch != -999.0F) {
               this.lastPitch = this.savedPitch;
               mc.player.setPitch(this.savedPitch);
               this.savedPitch = -999.0F;
            }
         }

         if (this.pitchRestorePending) {
            for (Entity entity : mc.world.getEntities()) {
               if (entity instanceof FireworkRocketEntity arg && ((FireworkRocketEntityAccessor)arg).hookWasShotByEntity() && ((FireworkRocketEntityAccessor)arg).hookGetShooter() == mc.player) {
                  this.pitchRestorePending = false;
                  break;
               }
            }

            if (this.pitchRestorePending) {
               ((OffFireWork)GGBoyClient.moduleManager.getModule(OffFireWork.class)).useFirework();
               this.stopwatch.reset();
            }
         }
      }
   }

   @EventHandler
   public void onPlaySound(PlaySoundEvent event) {
      if (this.noSound.getValue()
         && (
            event.soundInstance.getId().equals(SoundEvents.ITEM_ARMOR_EQUIP_CHAIN.value().id())
               || event.soundInstance.getId().equals(SoundEvents.ITEM_ARMOR_EQUIP_DIAMOND.value().id())
               || event.soundInstance.getId().equals(SoundEvents.ITEM_ARMOR_EQUIP_ELYTRA.value().id())
               || event.soundInstance.getId().equals(SoundEvents.ITEM_ARMOR_EQUIP_GENERIC.value().id())
               || event.soundInstance.getId().equals(SoundEvents.ITEM_ARMOR_EQUIP_GOLD.value().id())
               || event.soundInstance.getId().equals(SoundEvents.ITEM_ARMOR_EQUIP_IRON.value().id())
               || event.soundInstance.getId().equals(SoundEvents.ITEM_ARMOR_EQUIP_LEATHER.value().id())
               || event.soundInstance.getId().equals(SoundEvents.ITEM_ARMOR_EQUIP_NETHERITE.value().id())
               || event.soundInstance.getId().equals(SoundEvents.ITEM_ARMOR_EQUIP_TURTLE.value().id())
         )) {
         event.setCancelled(true);
      }
   }

   @Override
   public void onDisable() {
      this.resetPending = false;
      this.stopwatch.setElapsedMillis(10000L);
      this.elytraReady = false;
      this.needBounce = false;
      this.canBoost = true;
      this.groundCheckDone = false;
      this.pitchRestorePending = false;
      this.actionTimer.reset();
      if (this.keyControl.getValue() && this.armorFly.getValue()) {
         if (this.savedYaw != -999.0F) {
            float f = this.savedYaw;
            mc.player.setYaw(f);
            this.savedYaw = -999.0F;
         }

         if (this.savedPitch != -999.0F) {
            this.lastPitch = this.savedPitch;
            mc.player.setPitch(this.savedPitch);
            this.savedPitch = -999.0F;
         }
      }
   }

   public boolean isAirOrPassable(BlockPos pos) {
      return mc.world.getBlockState(pos).getBlock() == Blocks.AIR || mc.world.getBlockState(pos).getBlock() == Blocks.VOID_AIR;
   }

   @EventHandler
   public void onPacketSent(PacketSentEvent event) {
      if (event.getPacket() instanceof PlayerInteractEntityC2SPacket arg && arg.type.getType() == InteractType.ATTACK) {
         this.jumpTicks = 0;
      }
   }

   public float getBoostSpeed() {
      if (mc.player.isOnFire() && this.pauseOnFire.getValue()) {
         return 0.0F;
      } else if (this.pauseTimer.hasPassed(800L) && !this.pauseTimer.hasPassed(1200L)) {
         return 0.0F;
      } else if (!mc.options.backKey.isPressed() && !mc.options.leftKey.isPressed() && !mc.options.rightKey.isPressed()) {
         if (this.dynamicAddSpeed.getValue() && mc.player.getPitch() > 0.0F && !mc.options.backKey.isPressed()) {
            return this.dynamicSpeed.getValue().floatValue();
         } else {
            for (Entity entity : mc.world.getEntities()) {
               if (entity instanceof FireworkRocketEntity arg && ((FireworkRocketEntityAccessor)arg).hookWasShotByEntity() && ((FireworkRocketEntityAccessor)arg).hookGetShooter() == mc.player) {
                  return this.addSpeed.getValue().floatValue();
               }
            }

            return 0.0F;
         }
      } else {
         return 0.0F;
      }
   }

   private int getArmorProtectionScore(Object obj) {
      if (!(((ItemStack)obj).getItem() instanceof ArmorItem)) {
         return -1;
      } else {
         NameUtils.readEnchantments((ItemStack)obj, this.map);
         int i = 0 + NameUtils.getLevel(this.map, Enchantments.PROTECTION);
         i += NameUtils.getLevel(this.map, Enchantments.BLAST_PROTECTION);
         i += NameUtils.getLevel(this.map, Enchantments.FIRE_PROTECTION);
         i += NameUtils.getLevel(this.map, Enchantments.PROJECTILE_PROTECTION);
         i += NameUtils.getLevel(this.map, Enchantments.UNBREAKING);
         i += 2 * NameUtils.getLevel(this.map, Enchantments.MENDING);
         if (((ItemStack)obj).contains(DataComponentTypes.ATTRIBUTE_MODIFIERS)) {
            AttributeModifiersComponent attributeModifiersComponent = ((ItemStack)obj).get(DataComponentTypes.ATTRIBUTE_MODIFIERS);
            Iterator iterator = attributeModifiersComponent.modifiers().iterator();

            while (iterator.hasNext()) {
               Entry entry = (Entry)iterator.next();
               if (entry.attribute() == EntityAttributes.ARMOR || entry.attribute() == EntityAttributes.ARMOR_TOUGHNESS) {
                  double d = entry.modifier().value();

                  i += switch (entry.modifier().operation()) {
                     case ADD_VALUE -> (int)d;
                     case ADD_MULTIPLIED_BASE -> (int)(d * mc.player.getAttributeBaseValue(entry.attribute()));
                     case ADD_MULTIPLIED_TOTAL -> (int)(d * i);
                     default -> throw new MatchException(null, null);
                  };
               }
            }
         }

         return i;
      }
   }

   public boolean isStandingOrSwimmingSafe() {
      if (mc.player.getBoundingBox().maxY == mc.player.getBlockPos().up().getY()) {
         return true;
      } else {
         return mc.player.getPose().equals(EntityPose.SWIMMING)
               && mc.world.getBlockState(mc.player.getBlockPos().up()).isSolid()
               && !mc.world.getBlockState(mc.player.getBlockPos().up()).getBlock().equals(Blocks.COBWEB)
            ? true
            : mc.world.getBlockState(mc.player.getBlockPos().up().up()).isSolid()
               && !mc.world.getBlockState(mc.player.getBlockPos().up().up()).getBlock().equals(Blocks.COBWEB);
      }
   }

   @EventHandler
   public void onKeyInput(KeyInputEvent event) {
      if (this.isInWorld()) {
         if (this.armorFly.getValue() && this.keyControl.getValue() && event.getKey() == mc.options.jumpKey.getDefaultKey().getCode()) {
            this.pitchRestorePending = true;
            this.stopwatch.reset();
         }
      }
   }

   @EventHandler
   public void onMouseButton(MouseButtonEvent event) {
      if (this.armorFlyBind.getKey() != KeyBind.createDefault().getValue()) {
         if (-(event.getButton() + 1) == this.armorFlyBind.getKey() && KeyAction.fromId(event.getAction()).equals(KeyAction.Press)) {
            this.sendInfoMessage("盔甲飞行: " + (this.armorFly.getValue() ? "关" : "开"));
            if (!this.armorFly.getValue()) {
               ((OffFireWork)GGBoyClient.moduleManager.getModule(OffFireWork.class)).useFirework();
               if (mc.player.getInventory().getArmorStack(2).getItem() == Items.ELYTRA
                  || mc.player.getInventory().getArmorStack(2).getItem() == Items.AIR) {
                  int i = this.findBestArmorSlot();
                  if (i != -1) {
                     HotbarUtils.equipArmor(i, ArmorSlot.CHESTPLATE, this.sneak.getValue());
                  }
               }

               this.actionTimer.reset();
               this.flyTrackTimer.reset();
               if (mc.player.getPitch() > -45.0F && this.setStartPitch.getValue()) {
                  this.groundCheckDone = true;
               }

               this.pitchRestorePending = true;
               this.statusValid = !this.statusCheck.getValue() || this.isStandingOrSwimmingSafe();
            }

            BooleanSetting armorFly = this.armorFly;
            boolean flag = !this.armorFly.getValue();
            armorFly.setValue(flag);
            if (!this.armorFly.getValue()) {
               this.elytraReady = false;
               this.needBounce = false;
               if (this.keyControl.getValue()) {
                  if (this.savedYaw != -999.0F) {
                     mc.player.setYaw(this.savedYaw);
                     this.savedYaw = -999.0F;
                  }

                  if (this.savedPitch != -999.0F) {
                     this.lastPitch = this.savedPitch;
                     mc.player.setPitch(this.savedPitch);
                     this.savedPitch = -999.0F;
                  }
               }

               if (this.resetSpeed.getValue()) {
                  this.canBoost = true;
               }
            }
         }

         if (-(event.getButton() + 1) == this.armorFlyBind.getKey()) {
            KeyAction keyAction = KeyAction.fromId(event.getAction());
            KeyAction Release = KeyAction.Release;
            if (keyAction.equals(Release) && this.toggleOnReleaseArmorFly.getValue()) {
               this.sendInfoMessage("盔甲飞行: 关");
               this.armorFly.setValue(false);
               if (!this.armorFly.getValue()) {
                  this.elytraReady = false;
                  this.needBounce = false;
                  if (this.keyControl.getValue()) {
                     if (this.savedYaw != -999.0F) {
                        mc.player.setYaw(this.savedYaw);
                        this.savedYaw = -999.0F;
                     }

                     if (this.savedPitch != -999.0F) {
                        this.lastPitch = this.savedPitch;
                        mc.player.setPitch(this.savedPitch);
                        this.savedPitch = -999.0F;
                     }
                  }

                  if (this.resetSpeed.getValue()) {
                     this.canBoost = true;
                  }

                  mc.player.networkHandler.sendPacket(new ClientCommandC2SPacket(mc.player, Mode.RELEASE_SHIFT_KEY));
               }
            }
         }
      }
   }

   public static InteractType getInteractType(PlayerInteractEntityC2SPacket playerInteractEntityC2SPacket) {
      return playerInteractEntityC2SPacket.type.getType();
   }

   @EventHandler
   public void onEntityRotationVector(EntityRotationVectorEvent event) {
      if (mc.player != null && mc.world != null && !mc.player.isRiding()) {
         if (((Rotations)GGBoyClient.moduleManager.getModule(Rotations.class)).movementFix.getValue()) {
            if (this.armorFly.getValue()
               && this.keyControl.getValue()
               && event.entity == mc.player
               && (this.tempYaw != -999.0F || this.tempPitch != -999.0F)) {
               event.yaw = this.tempYaw;
               event.pitch = this.tempPitch;
               boolean flag = true;
               event.setCancelled(flag);
               this.tempYaw = -999.0F;
               this.tempPitch = -999.0F;
            }
         }
      }
   }

   @Override
   public void onEnable() {
      this.resetPending = false;
      this.stopwatch.setElapsedMillis(10000L);
      this.elytraReady = false;
      this.needBounce = false;
      this.savedYaw = -999.0F;
      this.savedPitch = -999.0F;
      this.canBoost = true;
      this.groundCheckDone = false;
      this.pitchRestorePending = false;
      this.actionTimer.reset();
   }

   @EventHandler
   public void onPacketReceive(PacketReceiveEvent event) {
      if (!this.isOutOfWorld()) {
         if (event.getPacket() instanceof EntityDamageS2CPacket arg
            && arg.entityId() == mc.player.getId()
            && (
               ((RegistryKey)arg.sourceType().getKey().get()).equals(DamageTypes.ON_FIRE)
                  || ((RegistryKey)arg.sourceType().getKey().get()).equals(DamageTypes.WITHER)
            )) {
            this.pauseTimer.reset();
         }
      }
   }

   public void applyDynamicSpeed(boolean flag) {
      if (!this.pauseFirework) {
         if (flag
            || !this.dynamicAddSpeed.getValue()
            || !(mc.player.getPitch() > 0.0F)
            || mc.options.backKey.isPressed()
            || mc.options.leftKey.isPressed()
            || mc.options.rightKey.isPressed()
            || mc.player.isOnFire()) {
            if (this.fWCheck.getValue()) {
               Iterator iterator = mc.world.getEntities().iterator();

               while (iterator.hasNext()) {
                  Entity entity = (Entity)iterator.next();
                  if (entity instanceof FireworkRocketEntity arg
                     && arg.age < this.fwAge.getValue().intValue() * 10
                     && ((FireworkRocketEntityAccessor)arg).hookWasShotByEntity()
                     && ((FireworkRocketEntityAccessor)arg).hookGetShooter() == mc.player) {
                     return;
                  }
               }
            }

            Class<OffFireWork> classValue = OffFireWork.class;
            ((OffFireWork)GGBoyClient.moduleManager.getModule(classValue)).useFirework();
            this.stopwatch.reset();
         }
      }
   }

   @EventHandler(priority = 1)
   public void onClientTick(ClientTickEvent event) {
      if (this.isInWorld()) {
         if (!((ElytraFly)GGBoyClient.moduleManager.getModule(ElytraFly.class)).isEnabled()) {
            Class<BaritoneHelper> classValue = BaritoneHelper.class;
            if (!((BaritoneHelper)GGBoyClient.moduleManager.getModule(classValue)).isEnabled()) {
               if (!((DirectFly)GGBoyClient.moduleManager.getModule(DirectFly.class)).isEnabled()
                  || !((DirectFly)GGBoyClient.moduleManager.getModule(DirectFly.class)).armorSwapEnable.getValue()) {
                  if (((ElytraBoost)GGBoyClient.moduleManager.getModule(ElytraBoost.class)).isEnabled()) {
                     Class<ElytraBoost> classValue2 = ElytraBoost.class;
                     if (((ElytraBoost)GGBoyClient.moduleManager.getModule(classValue2)).armorSwapEnable.getValue()) {
                        return;
                     }
                  }

                  if (!this.armorFly.getValue()) {
                     this.stopwatch.setElapsedMillis(10000L);
                     this.lastPitch = -999.0F;
                  }

                  if (this.canBoost
                     && !mc.player.isOnGround()
                     && !mc.player.isTouchingWater()
                     && !mc.player.isInLava()
                     && !this.armorFly.getValue()
                     && !this.resetPending
                     && this.resetSpeed.getValue()) {
                     mc.player.setVelocity(0.0, mc.player.getVelocity().y, 0.0);
                  } else {
                     this.canBoost = false;
                  }

                  if (this.keyControl.getValue() && this.armorFly.getValue()) {
                     this.savedYaw = mc.player.getYaw();
                     this.savedPitch = mc.player.getPitch();
                     if (mc.options.rightKey.isPressed()) {
                        if (this.strictControl.getValue()) {
                           if (mc.options.forwardKey.isPressed()) {
                              float f = this.savedYaw + 45.0F;
                              mc.player.setYaw(f);
                           } else if (mc.options.backKey.isPressed()) {
                              mc.player.setYaw(this.savedYaw + 135.0F);
                           } else {
                              mc.player.setYaw(this.savedYaw + 90.0F);
                           }
                        } else {
                           mc.player.setYaw(this.savedYaw + 90.0F);
                        }
                     } else if (mc.options.leftKey.isPressed()) {
                        if (this.strictControl.getValue()) {
                           if (mc.options.forwardKey.isPressed()) {
                              mc.player.setYaw(this.savedYaw - 45.0F);
                           } else if (mc.options.backKey.isPressed()) {
                              mc.player.setYaw(this.savedYaw - 135.0F);
                           } else {
                              mc.player.setYaw(this.savedYaw - 90.0F);
                           }
                        } else {
                           mc.player.setYaw(this.savedYaw - 90.0F);
                        }
                     } else if (mc.options.backKey.isPressed()) {
                        if (this.strictControl.getValue()) {
                           mc.player.setYaw(this.savedYaw + 180.0F);
                           mc.player.setPitch(0.0F);
                        } else {
                           mc.player.setYaw(this.savedYaw + 180.0F);
                           mc.player.setPitch(-this.savedPitch);
                        }
                     }

                     if (this.groundCheckDone && mc.world.getBlockState(mc.player.getBlockPos().down()).isSolid()) {
                        mc.player.setPitch(-60.0F);
                     } else {
                        this.groundCheckDone = false;
                     }

                     if (this.downPitchLimit.getValue()
                        && mc.player.getPitch() > 1.0F
                        && !((FlyTrack)GGBoyClient.moduleManager.getModule(FlyTrack.class)).isEnabled()) {
                        mc.player.setPitch(0.0F);
                     }

                     if (this.uPPitchLimit.getValue()
                        && mc.player.getPitch() < -1.0F
                        && !((FlyTrack)GGBoyClient.moduleManager.getModule(FlyTrack.class)).isEnabled()) {
                        mc.player.setPitch(0.0F);
                     }

                     if (mc.options.jumpKey.isPressed()) {
                        if (this.lastPitch != -999.0F && Math.abs(this.savedPitch - this.lastPitch) > 45.0F) {
                           this.savedPitch = this.lastPitch;
                        }

                        if (!this.strictControl.getValue()
                           || !mc.options.forwardKey.isPressed()
                              && !mc.options.backKey.isPressed()
                              && !mc.options.leftKey.isPressed()
                              && !mc.options.rightKey.isPressed()) {
                           mc.player.setPitch(-89.0F);
                        } else {
                           mc.player.setPitch(-45.0F);
                        }
                     } else if (mc.options.sneakKey.isPressed()) {
                        if (!this.strictControl.getValue()
                           || !mc.options.forwardKey.isPressed()
                              && !mc.options.backKey.isPressed()
                              && !mc.options.leftKey.isPressed()
                              && !mc.options.rightKey.isPressed()) {
                           mc.player.setPitch(89.0F);
                        } else {
                           mc.player.setPitch(45.0F);
                        }
                     }

                     this.tempYaw = mc.player.getYaw();
                     this.tempPitch = mc.player.getPitch();
                     RotationPacketSender rotationPacketSender = GGBoyClient.rotationPacketSender;
                     Rotation rotation = new Rotation(this.tempYaw, this.tempPitch);
                     rotationPacketSender.sendRotation(rotation);
                  }

                  if (this.armorFly.getValue()) {
                     if (this.suitMace.getValue()
                        && ((FlyTrack)GGBoyClient.moduleManager.getModule(FlyTrack.class)).isEnabled()
                        && !((FlyTrack)GGBoyClient.moduleManager.getModule(FlyTrack.class)).stopwatches.isEmpty()
                        && mc.player.fallDistance > 1.5
                        && ((AttackSwitchHammer)GGBoyClient.moduleManager.getModule(AttackSwitchHammer.class)).isEnabled()
                        && PlayerUtils.distanceTo((Entity)((FlyTrack)GGBoyClient.moduleManager.getModule(FlyTrack.class)).stopwatches.keySet().iterator().next()) < 4.0
                        && (
                           ((AttackSwitchHammer)GGBoyClient.moduleManager.getModule(AttackSwitchHammer.class)).invSwap.getValue()
                              ? InventoryUtils.findItems(Items.MACE).isFound()
                              : InventoryUtils.findItemsInHandOrHotbar(Items.MACE).isFound()
                        )
                        && this.jumpTicks > 2) {
                        return;
                     }

                     if (this.slotFix.getValue()
                        && (
                           mc.player.currentScreenHandler.getCursorStack().getItem() == Items.ELYTRA
                              || mc.player.currentScreenHandler.getCursorStack().getItem() instanceof ArmorItem
                        )) {
                        int i = InventoryUtils.findEmptySlot().slot();
                        if (i != -1) {
                           mc.interactionManager
                              .clickSlot(mc.player.currentScreenHandler.syncId, ContainerSlotUtils.getContainerSlot(i), 0, SlotActionType.PICKUP, mc.player);
                        }
                     }

                     this.jumpTicks++;
                     this.resetPending = false;
                     if (mc.player.isGliding()
                        && !((FlyTrack)GGBoyClient.moduleManager.getModule(FlyTrack.class)).isEnabled()
                        && this.boostTimer.hasElapsedMillis(200.0F * this.boostDelay.getValue().floatValue())) {
                        float f2 = (float)Math.toRadians(mc.player.getYaw());
                        float f3 = (float)Math.toRadians(mc.player.getPitch());
                        float f4 = this.getBoostSpeed();
                        mc.player
                           .addVelocity(-MathHelper.sin(f2) * f4 / 10.0F, MathHelper.sin(f3) * f4 / 10.0F, MathHelper.cos(f2) * f4 / 10.0F);
                        this.boostTimer.reset();
                     }

                     if (this.usePeal.getValue()
                        && !this.actionTimer.hasElapsedMillis(this.checkTime.getValue().floatValue() * 1000.0F)
                        && mc.player.isGliding()
                        && this.statusValid
                        && this.isStandingOrSwimmingSafe()) {
                        int i2 = HotbarUtils.findLastItemSlot(Items.ENDER_PEARL);
                        if (i2 != -1) {
                           if (!PlayerUtils.isUsingConsumable()) {
                              GGBoyClient.EVENT_BUS.post(new SlotFixEvent(HotbarUtils.snapshotInventory()));
                           }

                           int i3 = mc.player.getInventory().selectedSlot;
                           HotbarUtils.selectSlot(SwitchMode.AltSwap.getValue(), i2, i3);
                           sendSequencedPacket(arg -> new PlayerInteractItemC2SPacket(Hand.MAIN_HAND, arg, mc.player.getYaw(), mc.player.getPitch()));
                           HotbarUtils.restoreSlot(SwitchMode.AltSwap.getValue(), i2, i3);
                           this.actionTimer.reset();
                        }
                     }

                     label345:
                     if (this.autoDisable.getValue() && mc.player.isOnGround() && this.elytraReady) {
                        ClientWorld world = mc.world;
                        BlockPos pos = new BlockPos(mc.player.getBlockX(), (int)Math.round(mc.player.getY()), mc.player.getBlockZ());
                        if (world.getBlockState(pos).getBlock().asItem() != Items.AIR) {
                           world = mc.world;
                           BlockPos pos2 = new BlockPos(mc.player.getBlockX(), (int)Math.round(mc.player.getY()), mc.player.getBlockZ());
                           if (world.getBlockState(pos2).getBlock().asItem() != Items.SNOW) {
                              break label345;
                           }
                        }

                        if (this.flyTrackTimer.hasPassed(500L) && !((FlyTrack)GGBoyClient.moduleManager.getModule(FlyTrack.class)).isEnabled()) {
                           this.armorFly.setValue(false);
                           this.sendInfoMessage("盔甲飞行: 关");
                           this.elytraReady = false;
                           mc.player.setVelocity(0.0, 0.0, 0.0);
                           this.needBounce = false;
                           if (this.keyControl.getValue()) {
                              if (this.savedYaw != -999.0F) {
                                 float f5 = this.savedYaw;
                                 mc.player.setYaw(f5);
                                 this.savedYaw = -999.0F;
                              }

                              if (this.savedPitch != -999.0F) {
                                 mc.player.setPitch(this.savedPitch);
                                 this.savedPitch = -999.0F;
                              }
                           }

                           mc.player.networkHandler.sendPacket(new ClientCommandC2SPacket(mc.player, Mode.RELEASE_SHIFT_KEY));
                           return;
                        }
                     }

                     if (!mc.player.isOnGround()
                        && this.swapTimer.hasPassed(this.swapDelay.getValue().intValue() * 50)
                        && (
                           !this.grimV3.getValue()
                              || !mc.player.isGliding()
                              || mc.player.getEquippedStack(EquipmentSlot.CHEST).getItem() == Items.ELYTRA
                        )) {
                        this.elytraReady = true;
                        if (mc.player.getEquippedStack(EquipmentSlot.CHEST).getItem() == Items.ELYTRA) {
                           this.equipTicks++;
                        } else {
                           this.equipTicks = 0;
                        }

                        int i4 = InventoryUtils.findItemsInHandOrHotbar(Items.ELYTRA).slot();
                        if (i4 == -1) {
                           i4 = InventoryUtils.findInMainInventory(Items.ELYTRA).slot();
                        }

                        if (i4 == -1) {
                           if (mc.player.getEquippedStack(EquipmentSlot.CHEST).getItem() == Items.ELYTRA && this.equipTicks > 5) {
                              int i5 = this.findBestArmorSlot();
                              if (i5 != -1 && i5 != -1) {
                                 HotbarUtils.equipArmor(i5, ArmorSlot.CHESTPLATE, this.sneak.getValue());
                                 this.equipTicks = 0;
                              }
                           }

                           return;
                        }

                        if (mc.player.getEquippedStack(EquipmentSlot.CHEST).getItem() == Items.ELYTRA && this.equipTicks > 5) {
                           int i6 = this.findBestArmorSlot();
                           if (i6 != -1 && i6 != -1) {
                              HotbarUtils.equipArmor(i6, ArmorSlot.CHESTPLATE, this.sneak.getValue());
                              this.equipTicks = 0;
                              return;
                           }
                        }

                        if (i4 < 9) {
                           ClientPlayerInteractionManager interactionManager = mc.interactionManager;
                           int i7 = mc.player.currentScreenHandler.syncId;
                           int i8 = ArmorSlot.CHESTPLATE.getSlotIndex();
                           ClientPlayerEntity player = mc.player;
                           SlotActionType SWAP = SlotActionType.SWAP;
                           int i9 = i8;
                           int i10 = i7;
                           interactionManager.clickSlot(i10, i9, i4, SWAP, player);
                        } else {
                           ClientPlayerInteractionManager interactionManager2 = mc.interactionManager;
                           int i11 = mc.player.currentScreenHandler.syncId;
                           int i12 = ContainerSlotUtils.getContainerSlot(i4);
                           ClientPlayerEntity player2 = mc.player;
                           SlotActionType PICKUP = SlotActionType.PICKUP;
                           int i13 = i12;
                           int i14 = i11;
                           interactionManager2.clickSlot(i14, i13, 0, PICKUP, player2);
                           mc.interactionManager
                              .clickSlot(
                                 mc.player.currentScreenHandler.syncId, ArmorSlot.CHESTPLATE.getSlotIndex(), 0, SlotActionType.PICKUP, mc.player
                              );
                        }

                        if (this.sneak.getValue() && !mc.options.sneakKey.isPressed()) {
                           mc.player.networkHandler.sendPacket(new ClientCommandC2SPacket(mc.player, Mode.RELEASE_SHIFT_KEY));
                        }

                        ClientCommandC2SPacket clientCommandC2SPacket = new ClientCommandC2SPacket(mc.player, Mode.START_FALL_FLYING);
                        mc.getNetworkHandler().sendPacket(clientCommandC2SPacket);
                        mc.player.startGliding();
                        if (this.swappingArmor.get()) {
                           ((OffFireWork)GGBoyClient.moduleManager.getModule(OffFireWork.class)).useFirework();
                           this.swappingArmor.set(false);
                           this.stopwatch.reset();
                        } else {
                           Stopwatch stopwatch = this.stopwatch;
                           double d = this.fireDelay.getValue().floatValue() * 1000.0F;
                           if (stopwatch.hasElapsedDouble(d)) {
                              this.applyDynamicSpeed(false);
                              this.stopwatch.reset();
                           } else if (this.speedCheck.getValue() && this.actionTimer.hasElapsedMillis(this.checkTime.getValue().floatValue() * 1000.0F)) {
                              double d2 = GGBoyClient.playerTracker.getAverageSpeed();
                              if (!(d2 < this.minSpeed.getValue().floatValue()) || this.strictCheck.getValue() && !this.speedTimer.hasPassed(1000L)) {
                                 if (((FlyTrack)GGBoyClient.moduleManager.getModule(FlyTrack.class)).isEnabled()) {
                                    Iterator iterator = mc.world.getEntities().iterator();

                                    Entity entity;
                                    do {
                                       if (!iterator.hasNext()) {
                                          if (!this.trackCheck.getValue() || this.trackTimer.hasPassed(1500L)) {
                                             this.applyDynamicSpeed(true);
                                             this.trackTimer.reset();
                                          }
                                          break;
                                       }

                                       entity = (Entity)iterator.next();
                                    } while (
                                       !(
                                          entity instanceof FireworkRocketEntity arg2
                                             && arg2.age < this.fwAge.getValue().intValue() * 10
                                             && ((FireworkRocketEntityAccessor)arg2).hookWasShotByEntity()
                                             && ((FireworkRocketEntityAccessor)arg2).hookGetShooter() == mc.player
                                       )
                                    );
                                 }
                              } else {
                                 this.applyDynamicSpeed(true);
                                 this.speedTimer.reset();
                              }
                           }
                        }

                        if (this.actionTimer.hasElapsedDouble(this.checkTime.getValue().floatValue() * 1000.0F)
                           || mc.player.isGliding()
                              && mc.world.getBlockState(mc.player.getBlockPos().up()).getBlock().asItem() == Items.AIR
                              && !mc.world.getBlockState(mc.player.getBlockPos()).isSolid()) {
                           mc.player.setPose(EntityPose.STANDING);
                        }

                        if (i4 < 9) {
                           ClientPlayerInteractionManager interactionManager3 = mc.interactionManager;
                           int i15 = mc.player.currentScreenHandler.syncId;
                           int i16 = ArmorSlot.CHESTPLATE.getSlotIndex();
                           ClientPlayerEntity player3 = mc.player;
                           SlotActionType SWAP2 = SlotActionType.SWAP;
                           int i17 = i16;
                           int i18 = i15;
                           interactionManager3.clickSlot(i18, i17, i4, SWAP2, player3);
                        } else {
                           ClientPlayerInteractionManager interactionManager4 = mc.interactionManager;
                           int i19 = mc.player.currentScreenHandler.syncId;
                           int i20 = ArmorSlot.CHESTPLATE.getSlotIndex();
                           ClientPlayerEntity player4 = mc.player;
                           SlotActionType PICKUP2 = SlotActionType.PICKUP;
                           int i21 = i20;
                           int i22 = i19;
                           interactionManager4.clickSlot(i22, i21, 0, PICKUP2, player4);
                           mc.interactionManager
                              .clickSlot(mc.player.currentScreenHandler.syncId, ContainerSlotUtils.getContainerSlot(i4), 0, SlotActionType.PICKUP, mc.player);
                        }

                        if (this.sneak.getValue() && !mc.options.sneakKey.isPressed()) {
                           mc.player.networkHandler.sendPacket(new ClientCommandC2SPacket(mc.player, Mode.RELEASE_SHIFT_KEY));
                        }

                        this.swapTimer.reset();
                     } else if (this.grimV3.getValue() && mc.player.isGliding()) {
                        Stopwatch actionTimer = this.actionTimer;
                        double d3 = this.checkTime.getValue().floatValue() * 1000.0F;
                        if (actionTimer.hasElapsedDouble(d3)
                           || mc.player.isGliding()
                              && mc.world.getBlockState(mc.player.getBlockPos().up()).getBlock().asItem() == Items.AIR
                              && !mc.world.getBlockState(mc.player.getBlockPos()).isSolid()) {
                           EntityPose STANDING = EntityPose.STANDING;
                           mc.player.setPose(STANDING);
                        }
                     }

                     if (mc.player.isOnGround() && this.autojump.getValue()) {
                        mc.player.jump();
                     }
                  } else {
                     if (mc.player.isGliding() && !this.resetPending && mc.player.getInventory().getArmorStack(2).getItem() == Items.ELYTRA) {
                        ((OffFireWork)GGBoyClient.moduleManager.getModule(OffFireWork.class)).useFirework();
                        this.resetPending = true;
                     }

                     if (this.resetPending && (mc.player.isOnGround() || mc.player.getInventory().getArmorStack(2).getItem() != Items.ELYTRA)) {
                        this.resetPending = false;
                     }
                  }
               }
            }
         }
      }
   }

   private int getEquipmentSlotIndex(Object obj) {
      return ((ItemStack)obj).contains(DataComponentTypes.GLIDER)
         ? 2
         : ((ItemStack)obj).<EquippableComponent>get(DataComponentTypes.EQUIPPABLE).slot().getEntitySlotId();
   }

   private int findBestArmorSlot() {
      List list = HotbarUtils.findSlotsByClass(ArmorItem.class);
      if (list.size() == 0) {
         return -1;
      } else {
         ArrayList list2 = new ArrayList();

         for (int i = 0; i < list.size(); i++) {
            if (mc.player.getInventory().getStack((Integer)list.get(i)).getItem() instanceof ArmorItem) {
               PlayerInventory inventory = mc.player.getInventory();
               int i2 = (Integer)list.get(i);
               if (this.getEquipmentSlotIndex(inventory.getStack(i2)) == 2) {
                  list2.add((Integer)list.get(i));
               }
            }
         }

         if (list2.size() == 0) {
            return -1;
         } else {
            int i3 = -1;
            int i4 = 0;

            for (int j = 0; j < list2.size(); j++) {
               int i5 = this.getArmorProtectionScore(mc.player.getInventory().getStack((Integer)list2.get(j)));
               if (i5 > i4) {
                  i4 = i5;
                  i3 = (Integer)list2.get(j);
               }
            }

            return i3;
         }
      }
   }

   @EventHandler
   public void onEntityMove(EntityMoveEvent event) {
      if (this.isInWorld()) {
         label88: {
            if (this.armorFly.getValue()
               && this.flight.getValue()
               && !mc.options.forwardKey.isPressed()
               && !mc.options.backKey.isPressed()
               && !mc.options.leftKey.isPressed()
               && !mc.options.rightKey.isPressed()
               && !mc.options.jumpKey.isPressed()
               && !mc.options.sneakKey.isPressed()) {
               Class<FlyTrack> classValue = FlyTrack.class;
               if (!((FlyTrack)GGBoyClient.moduleManager.getModule(classValue)).isEnabled()
                  || ((FlyTrack)GGBoyClient.moduleManager.getModule(FlyTrack.class)).stopwatches.isEmpty()) {
                  if (!this.flightHightCheck.getValue()) {
                     break label88;
                  }

                  if (this.isAirOrPassable(mc.player.getBlockPos())
                     && this.isAirOrPassable(mc.player.getBlockPos().up())
                     && this.isAirOrPassable(mc.player.getBlockPos().up().up())
                     && this.isAirOrPassable(mc.player.getBlockPos().down())) {
                     BlockPos pos = mc.player.getBlockPos().add(0, -2, 0);
                     if (this.isAirOrPassable(pos)
                        && this.isAirOrPassable(mc.player.getBlockPos().add(0, -3, 0))
                        && this.isAirOrPassable(mc.player.getBlockPos().add(0, -4, 0))
                        && this.isAirOrPassable(mc.player.getBlockPos().add(0, -5, 0))
                        && this.isAirOrPassable(mc.player.getBlockPos().add(0, -6, 0))
                        && this.isAirOrPassable(mc.player.getBlockPos().add(0, -7, 0))) {
                        break label88;
                     }
                  }

                  if (this.needBounce) {
                     break label88;
                  }
               }
            }

            this.pauseFirework = false;
            return;
         }

         this.needBounce = true;
         this.pauseFirework = true;
         ((MutableVec3d)event.movement).setY(0.0);
         ((MutableVec3d)event.movement).setXZ(0.0, 0.0);
      }
   }

   public static Entity getTargetEntity(PlayerInteractEntityC2SPacket playerInteractEntityC2SPacket) {
      return mc.world == null ? null : mc.world.getEntityById(playerInteractEntityC2SPacket.entityId);
   }

   public FlyOnFirstTime() {
      super("FlyOnFirstTime", "甲飞/烟花释放", ModuleCategory.MOVEMENT);
      String s = FlyOnFirstTimeMode.MOVE.name();
      Stream stream = Arrays.stream(FlyOnFirstTimeMode.values());
      Function function = refArg -> ((Enum) refArg).name();
      this.animation = new ModeSetting("Animation", "动画", s, (String[])stream.map(function).toArray(String[]::new));
      this.resetPending = false;
      this.map = new Object2IntOpenHashMap();
      this.stopwatch = new Stopwatch();
      this.pauseTimer = new Stopwatch();
      this.swapTimer = new Stopwatch();
      this.trackTimer = new Stopwatch();
      this.speedTimer = new Stopwatch();
      this.boostTimer = new Stopwatch();
      this.swappingArmor = new AtomicBoolean(false);
      this.elytraReady = false;
      this.savedYaw = -999.0F;
      this.savedPitch = -999.0F;
      this.lastPitch = -999.0F;
      this.needBounce = false;
      this.pauseFirework = false;
      this.canBoost = false;
      this.actionTimer = new Stopwatch();
      this.flyTrackTimer = new Stopwatch();
      this.groundCheckDone = false;
      this.pitchRestorePending = false;
      this.statusValid = false;
      this.tempYaw = -999.0F;
      this.tempPitch = -999.0F;
      this.equipTicks = 0;
      this.jumpTicks = 0;
      this.setDescription("甲飞/烟花释放");
   }

   @EventHandler
   public void onKey(KeyEvent event) {
      if (this.armorFlyBind.getKey() != KeyBind.createDefault().getValue()) {
         if (mc.currentScreen == null || !(mc.currentScreen instanceof ChatScreen)) {
            if (event.getKey() == this.armorFlyBind.getKey()) {
               KeyAction keyAction = KeyAction.fromId(event.getAction());
               KeyAction Press = KeyAction.Press;
               if (keyAction.equals(Press)) {
                  this.sendInfoMessage("盔甲飞行: " + (this.armorFly.getValue() ? "关" : "开"));
                  if (!this.armorFly.getValue()) {
                     Class<OffFireWork> classValue = OffFireWork.class;
                     ((OffFireWork)GGBoyClient.moduleManager.getModule(classValue)).useFirework();
                     if (mc.player.getInventory().getArmorStack(2).getItem() == Items.ELYTRA
                        || mc.player.getInventory().getArmorStack(2).getItem() == Items.AIR) {
                        int i = this.findBestArmorSlot();
                        if (i != -1) {
                           HotbarUtils.equipArmor(i, ArmorSlot.CHESTPLATE, this.sneak.getValue());
                        }
                     }

                     this.actionTimer.reset();
                     this.flyTrackTimer.reset();
                     if (mc.player.getPitch() > -45.0F && this.setStartPitch.getValue()) {
                        this.groundCheckDone = true;
                     }

                     this.pitchRestorePending = true;
                     this.statusValid = !this.statusCheck.getValue() || this.isStandingOrSwimmingSafe();
                  }

                  this.armorFly.setValue(!this.armorFly.getValue());
                  if (!this.armorFly.getValue()) {
                     this.elytraReady = false;
                     this.needBounce = false;
                     if (this.keyControl.getValue()) {
                        if (this.savedYaw != -999.0F) {
                           mc.player.setYaw(this.savedYaw);
                           this.savedYaw = -999.0F;
                        }

                        if (this.savedPitch != -999.0F) {
                           this.lastPitch = this.savedPitch;
                           mc.player.setPitch(this.savedPitch);
                           this.savedPitch = -999.0F;
                        }
                     }

                     if (this.resetSpeed.getValue()) {
                        this.canBoost = true;
                     }
                  }
               }
            }

            if (event.getKey() == this.armorFlyBind.getKey()
               && KeyAction.fromId(event.getAction()).equals(KeyAction.Release)
               && this.toggleOnReleaseArmorFly.getValue()) {
               this.sendInfoMessage("盔甲飞行: 关");
               this.armorFly.setValue(false);
               if (!this.armorFly.getValue()) {
                  this.elytraReady = false;
                  this.needBounce = false;
                  if (this.keyControl.getValue()) {
                     if (this.savedYaw != -999.0F) {
                        mc.player.setYaw(this.savedYaw);
                        this.savedYaw = -999.0F;
                     }

                     if (this.savedPitch != -999.0F) {
                        this.lastPitch = this.savedPitch;
                        mc.player.setPitch(this.savedPitch);
                        this.savedPitch = -999.0F;
                     }
                  }

                  if (this.resetSpeed.getValue()) {
                     this.canBoost = true;
                  }

                  mc.player.networkHandler.sendPacket(new ClientCommandC2SPacket(mc.player, Mode.RELEASE_SHIFT_KEY));
               }
            }
         }
      }
   }
}
