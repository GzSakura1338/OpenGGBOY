package me.ggboy.modules.movement;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.events.impl.EntityFallEvent;
import me.ggboy.mixins.accessors.FireworkRocketEntityAccessor;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.modules.modes.DirectFlyMode;
import me.ggboy.modules.modes.DirectFlyPhase;
import me.ggboy.modules.modes.DirectFlySpeedMode;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.BooleanVisibility;
import me.ggboy.settings.GroupExpandedVisibility;
import me.ggboy.settings.GroupSetting;
import me.ggboy.settings.ModeSetting;
import me.ggboy.settings.ModeVisibility;
import me.ggboy.settings.NumberSetting;
import me.ggboy.utils.math.Stopwatch;
import me.ggboy.utils.player.AngleUtils;
import me.ggboy.utils.player.ArmorSlot;
import me.ggboy.utils.player.HotbarUtils;
import me.ggboy.utils.player.InventoryUtils;
import me.ggboy.utils.player.NameUtils;
import me.ggboy.utils.player.PlayerUtils;
import me.ggboy.utils.player.SlotResult;
import me.ggboy.utils.world.HorizontalDirection;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.AttributeModifiersComponent.Entry;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.component.type.EquippableComponent;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.Entity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.projectile.FireworkRocketEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.s2c.common.DisconnectS2CPacket;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
public class DirectFly extends Module {
   public ModeSetting mode;
   public NumberSetting upY;
   public NumberSetting step;
   public NumberSetting scanNums;
   public NumberSetting startRange;
   public ModeSetting startDirection;
   public NumberSetting targetPosX;
   public NumberSetting targetPosY;
   public NumberSetting targetPosZ;
   public BooleanSetting replaceElytra;
   public NumberSetting elytraDamage;
   public NumberSetting glidePitch;
   public NumberSetting upPitch;
   public NumberSetting glideY;
   public BooleanSetting safeFly;
   public NumberSetting fireworkNums;
   public NumberSetting safeY;
   public GroupSetting noFireWork;
   public BooleanSetting noFireWorkEnable;
   public NumberSetting maxSpeed;
   public NumberSetting minSpeed;
   public NumberSetting noFwUpPitch;
   public NumberSetting downPitch;
   public NumberSetting pitchStep;
   public BooleanSetting addSpeed;
   public NumberSetting speed;
   public NumberSetting maxHight;
   public GroupSetting armorSwap;
   public BooleanSetting armorSwapEnable;
   public NumberSetting swapDelay;
   public BooleanSetting sneak;
   private boolean reconnecting;
   private int stepTicks;
   private double heightDiff;
   private Stopwatch stopwatch;
   public DirectFlyPhase directFlyPhase;
   public DirectFlySpeedMode directFlySpeedMode;
   public Direction direction;
   public BlockPos pos;
   private final Object2IntMap map;
   public int scanCount;
   public int stepIndex;
   public Stopwatch stopwatch2;

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      if (this.isInWorld()) {
         if (mc.world.getRegistryKey().getValue().toString().equals("minecraft:nether")) {
            this.sendInfoMessage("use baritone on nether!");
            this.setEnabled(false);
         } else {
            if (this.replaceElytra.getValue() && this.hasUsableElytra()) {
               int i = this.findUsableElytraSlot();
               if (i != -1) {
                  HotbarUtils.equipArmor(i, ArmorSlot.CHESTPLATE, true);
               }
            }

            String value = this.mode.getValue();
            if (Objects.equals(DirectFlyMode.Scan.name(), value)) {
               if (this.pos == null) {
                  this.pos = mc.player.getBlockPos();
               }

               if (this.scanCount >= this.scanNums.getValue().intValue()) {
                  this.disconnectWithReason("扫图结束");
                  this.setEnabled(false);
                  return;
               }

               double d = PlayerUtils.distanceTo(new BlockPos(this.pos.getX(), mc.player.getBlockY(), this.pos.getZ()));
               if (this.direction == Direction.SOUTH) {
                  if (d > this.startRange.getValue().intValue() + (this.stepIndex + 1) * this.step.getValue().intValue()) {
                     this.stepIndex++;
                     this.pos = mc.player.getBlockPos();
                     this.direction = this.rotateDirection(this.direction);
                  }
               } else if (this.direction == Direction.NORTH && this.stepIndex != 0) {
                  if (d > this.startRange.getValue().intValue() + (this.stepIndex + 1) * this.step.getValue().intValue()) {
                     this.stepIndex++;
                     this.scanCount++;
                     this.pos = mc.player.getBlockPos();
                     this.direction = this.rotateDirection(this.direction);
                  }
               } else if (d > this.startRange.getValue().intValue() + this.stepIndex * this.step.getValue().intValue()) {
                  this.pos = mc.player.getBlockPos();
                  this.direction = this.rotateDirection(this.direction);
               }
            }

            float f = -999.0F;
            if (this.mode.getValue().equals(DirectFlyMode.Direct.name())) {
               f = (float)AngleUtils.getYawTo(
                  new BlockPos(this.targetPosX.getValue().intValue(), this.targetPosY.getValue().intValue(), this.targetPosZ.getValue().intValue())
               );
            } else {
               switch (this.direction) {
                  case NORTH:
                     f = 180.0F;
                     break;
                  case SOUTH:
                     f = 0.0F;
                     break;
                  case WEST:
                     f = 90.0F;
                     break;
                  case EAST:
                     f = -90.0F;
               }
            }

            if (this.directFlyPhase == DirectFlyPhase.Start && mc.player.isGliding()) {
               ClientPlayerEntity player = mc.player;
               float f2 = this.upPitch.getValue().floatValue();
               player.setPitch(f2);
               mc.player.setYaw(f);
               SlotResult slotResult = InventoryUtils.findItems(Items.FIREWORK_ROCKET);
               if (this.safeFly.getValue()) {
                  if (slotResult.count() < this.fireworkNums.getValue().intValue()) {
                     this.disconnectWithReason("firework not enough");
                     this.setEnabled(false);
                     return;
                  }

                  if (this.hasUsableElytra()) {
                     this.disconnectWithReason("elytra damage not enough");
                     this.setEnabled(false);
                     return;
                  }
               }

               if (mc.player.fallDistance > 1.0F) {
                  if (this.reconnecting) {
                     if (this.stepTicks < 4) {
                        this.stepTicks++;
                     } else {
                        this.reconnecting = false;
                     }
                  } else {
                     Iterator iterator = mc.world.getEntities().iterator();

                     Entity entity;
                     do {
                        if (!iterator.hasNext()) {
                           ((OffFireWork)GGBoyClient.moduleManager.getModule(OffFireWork.class)).useFirework();
                           this.reconnecting = true;
                           this.stepTicks = 0;
                           break;
                        }

                        entity = (Entity)iterator.next();
                     } while (
                        !(
                           entity instanceof FireworkRocketEntity arg
                              && ((FireworkRocketEntityAccessor)arg).hookWasShotByEntity()
                              && ((FireworkRocketEntityAccessor)arg).hookGetShooter() == mc.player
                        )
                     );
                  }
               }

               if (mc.player.getY() > this.glideY.getValue().intValue()) {
                  this.directFlyPhase = DirectFlyPhase.Glide;
                  this.directFlySpeedMode = DirectFlySpeedMode.ADD;
                  this.stopwatch2.reset();
               }
            }

            if (this.directFlyPhase == DirectFlyPhase.Up) {
               if (!mc.player.isGliding()) {
                  if (mc.player.getInventory().getArmorStack(2).getItem() != Items.ELYTRA) {
                     int i2 = HotbarUtils.findLastItemSlot(Items.ELYTRA);
                     if (i2 != -1) {
                        HotbarUtils.equipArmor(i2, ArmorSlot.CHESTPLATE, this.sneak.getValue());
                     }
                  }

                  if (mc.player.fallDistance > 0.0F) {
                     mc.player.startGliding();
                     mc.getNetworkHandler().sendPacket(new ClientCommandC2SPacket(mc.player, Mode.START_FALL_FLYING));
                  }

                  this.stopwatch2.reset();
               }

               if (this.armorSwapEnable.getValue()) {
                  Stopwatch stopwatch2 = this.stopwatch2;
                  long l = this.swapDelay.getValue().intValue() * 100L;
                  if (stopwatch2.hasPassed(l)) {
                     this.stopwatch2.reset();
                     int i3 = this.findBestArmorSlot();
                     if (i3 != -1) {
                        HotbarUtils.equipArmor(i3, ArmorSlot.CHESTPLATE, this.sneak.getValue());
                        HotbarUtils.equipArmor(i3, ArmorSlot.CHESTPLATE, this.sneak.getValue());
                        mc.player.stopGliding();
                     }
                  }
               }

               mc.player.setPitch(this.upPitch.getValue().floatValue());
               mc.player.setYaw(f);
               if (this.hasFireworks()) {
                  if (mc.player.fallDistance > 1.0F) {
                     if (this.reconnecting) {
                        if (this.stepTicks < 4) {
                           this.stepTicks++;
                        } else {
                           this.reconnecting = false;
                        }
                     } else {
                        Iterator iterator2 = mc.world.getEntities().iterator();

                        Entity entity2;
                        do {
                           if (!iterator2.hasNext()) {
                              Class<OffFireWork> classValue = OffFireWork.class;
                              ((OffFireWork)GGBoyClient.moduleManager.getModule(classValue)).useFirework();
                              this.reconnecting = true;
                              this.stepTicks = 0;
                              break;
                           }

                           entity2 = (Entity)iterator2.next();
                        } while (
                           !(
                              entity2 instanceof FireworkRocketEntity arg2
                                 && ((FireworkRocketEntityAccessor)arg2).hookWasShotByEntity()
                                 && ((FireworkRocketEntityAccessor)arg2).hookGetShooter() == mc.player
                           )
                        );
                     }
                  }

                  if (mc.player.getY() > this.glideY.getValue().intValue()) {
                     this.directFlyPhase = DirectFlyPhase.Glide;
                     this.directFlySpeedMode = DirectFlySpeedMode.ADD;
                     this.stopwatch2.reset();
                  }
               }
            }

            if (this.directFlyPhase == DirectFlyPhase.Glide) {
               mc.player.setYaw(f);
               if (this.noFireWorkEnable.getValue()) {
                  switch (this.directFlySpeedMode) {
                     case ADD:
                        if (GGBoyClient.playerTracker.getAverageSpeed() > this.maxSpeed.getValue().floatValue()
                           && mc.player.getY() < this.maxHight.getValue().intValue()) {
                           this.directFlySpeedMode = DirectFlySpeedMode.SLOW;
                           return;
                        }

                        if (mc.player.getPitch() < this.downPitch.getValue().floatValue()) {
                           mc.player.setPitch(mc.player.getPitch() + this.pitchStep.getValue().floatValue());
                        }

                        if (this.addSpeed.getValue()) {
                           float f3 = (float)Math.toRadians(mc.player.getYaw());
                           float f4 = (float)Math.toRadians(mc.player.getPitch());
                           mc.player
                              .addVelocity(
                                 -MathHelper.sin(f3) * this.speed.getValue().floatValue() / 10.0F,
                                 MathHelper.sin(f4) * this.speed.getValue().floatValue() / 10.0F,
                                 MathHelper.cos(f3) * this.speed.getValue().floatValue() / 10.0F
                              );
                        }
                        break;
                     case SLOW:
                        if (GGBoyClient.playerTracker.getAverageSpeed() < this.minSpeed.getValue().floatValue()
                           || mc.player.getY() > this.maxHight.getValue().intValue()) {
                           this.directFlySpeedMode = DirectFlySpeedMode.ADD;
                           return;
                        }

                        ClientPlayerEntity player2 = mc.player;
                        float f5 = this.noFwUpPitch.getValue().floatValue();
                        player2.setPitch(f5);
                  }
               } else {
                  mc.player.setPitch(this.glidePitch.getValue().floatValue());
               }

               if (!mc.player.isGliding()) {
                  if (mc.player.getInventory().getArmorStack(2).getItem() != Items.ELYTRA) {
                     int i4 = HotbarUtils.findLastItemSlot(Items.ELYTRA);
                     if (i4 != -1) {
                        HotbarUtils.equipArmor(i4, ArmorSlot.CHESTPLATE, this.sneak.getValue());
                     }
                  }

                  if (mc.player.fallDistance > 0.0F) {
                     mc.player.startGliding();
                     mc.getNetworkHandler().sendPacket(new ClientCommandC2SPacket(mc.player, Mode.START_FALL_FLYING));
                  }

                  this.stopwatch2.reset();
               }

               if (this.armorSwapEnable.getValue()) {
                  Stopwatch stopwatch22 = this.stopwatch2;
                  long l2 = this.swapDelay.getValue().intValue() * 100L;
                  if (stopwatch22.hasPassed(l2)) {
                     this.stopwatch2.reset();
                     int i5 = this.findBestArmorSlot();
                     if (i5 != -1) {
                        HotbarUtils.equipArmor(i5, ArmorSlot.CHESTPLATE, this.sneak.getValue());
                        HotbarUtils.equipArmor(i5, ArmorSlot.CHESTPLATE, this.sneak.getValue());
                        mc.player.stopGliding();
                     }
                  }
               }

               if (this.hasFireworks()) {
                  double d2 = mc.player.getY();
                  String value2 = this.mode.getValue();
                  if (d2 < (Objects.equals(DirectFlyMode.Direct.name(), value2) ? this.targetPosY.getValue().intValue() : this.upY.getValue().intValue())) {
                     this.directFlyPhase = DirectFlyPhase.Up;
                  }
               }
            }
         }
      }
   }

   @EventHandler
   public void onEntityFall(EntityFallEvent event) {
      this.heightDiff = -event.heightDifference;
   }

   private void disconnectWithReason(Object obj) {
      mc.player.networkHandler.onDisconnect(new DisconnectS2CPacket(Text.literal("[AutoLog] " + (String)obj)));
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

            for (Entry entry : attributeModifiersComponent.modifiers()) {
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

   public Direction rotateDirection(Direction direction) {
      switch (direction) {
         case NORTH:
            return Direction.EAST;
         case SOUTH:
            return Direction.WEST;
         case WEST:
            return Direction.NORTH;
         case EAST:
            return Direction.SOUTH;
         default:
            return Direction.NORTH;
      }
   }

   public DirectFly() {
      super("DirectFly", "主世界末地定向飞行", ModuleCategory.MOVEMENT);
      String s = DirectFlyMode.Direct.name();
      Stream stream = Arrays.stream(DirectFlyMode.values());
      Function function = refArg -> ((Enum) refArg).name();
      this.mode = new ModeSetting("mode", "模式", s, (String[])stream.map(function).toList().toArray(new String[0]));
      this.upY = new NumberSetting("UpY", "低于于此值向上飞行", new ModeVisibility(this.mode, DirectFlyMode.Scan.name()), 250, -3000, 300000);
      this.step = new NumberSetting("Step", "间距", new ModeVisibility(this.mode, DirectFlyMode.Scan.name()), 200, 100, 30000);
      this.scanNums = new NumberSetting("ScanNums", "扫图圈数", new ModeVisibility(this.mode, DirectFlyMode.Scan.name()), 0, 1, 300);
      this.startRange = new NumberSetting("StartRange", "起始距离", new ModeVisibility(this.mode, DirectFlyMode.Scan.name()), 100, 100, 300000);
      this.startDirection = new ModeSetting(
         "startDirection",
         "起始方向",
         new ModeVisibility(this.mode, DirectFlyMode.Scan.name()),
         HorizontalDirection.NORTH.name(),
         (String[])Arrays.stream(HorizontalDirection.values()).map(Enum::name).toList().toArray(new String[0])
      );
      this.targetPosX = new NumberSetting("targetPosX", "x坐标", new ModeVisibility(this.mode, DirectFlyMode.Direct.name()), 0, -30000000, 30000000);
      this.targetPosY = new NumberSetting("targetPosY", "y坐标", new ModeVisibility(this.mode, DirectFlyMode.Direct.name()), 0, -300, 300000);
      this.targetPosZ = new NumberSetting("targetPosZ", "z坐标", new ModeVisibility(this.mode, DirectFlyMode.Direct.name()), 0, -30000000, 30000000);
      this.replaceElytra = new BooleanSetting("replaceElytra", "自动更换鞘翅", true);
      this.elytraDamage = new NumberSetting("elytraDamage", "鞘翅耐久度低于此值自动切换", 20, 10, 50);
      this.glidePitch = new NumberSetting("GlidePitch", "滑翔角度", 35.0F, 0.0F, 90.0F);
      this.upPitch = new NumberSetting("UpPitch", "上升角度", -45.0F, -90.0F, 0.0F);
      this.glideY = new NumberSetting("GlideY", "高于这个开始滑翔", 1500, -3000, 300000);
      this.safeFly = new BooleanSetting("safeFly", "档烟花、鞘翅耐久度低于设定值或者高度低于安全高度 自动log", true);
      this.fireworkNums = new NumberSetting("fireworkNums", "烟花数量低于此值自动log", new BooleanVisibility(this.safeFly, true), 20, 15, 64);
      this.safeY = new NumberSetting("SafeY", "y坐标低于此值自动log", new BooleanVisibility(this.safeFly, true), 100, -100, 300);
      this.noFireWork = new GroupSetting("noFireWork", "无烟花飞行");
      this.noFireWorkEnable = new BooleanSetting("noFireWorkEnable", "Enable", "启用无烟花飞行", new GroupExpandedVisibility(this.noFireWork), false);
      this.maxSpeed = new NumberSetting("MaxSpeed", "最高速，爬升", new GroupExpandedVisibility(this.noFireWork), 200.0F, 0.0F, 500.0F);
      this.minSpeed = new NumberSetting("MinSpeed", "最低速，滑翔", new GroupExpandedVisibility(this.noFireWork), 60.0F, 0.0F, 500.0F);
      this.noFwUpPitch = new NumberSetting("noFwUpPitch", "无烟花爬升角度", new GroupExpandedVisibility(this.noFireWork), -30.0F, -90.0F, -1.0F);
      this.downPitch = new NumberSetting("downPitch", "滑翔角度", new GroupExpandedVisibility(this.noFireWork), 40.0F, 0.0F, 90.0F);
      this.pitchStep = new NumberSetting("pitchStep", "滑翔时每次叠加角度", new GroupExpandedVisibility(this.noFireWork), 0.2F, 0.1F, 2.0F);
      this.addSpeed = new BooleanSetting("addSpeed", "加速", new GroupExpandedVisibility(this.noFireWork), true);
      this.speed = new NumberSetting("speed", "加速", new BooleanVisibility(this.addSpeed, true), 0.2F, 0.0F, 5.0F);
      this.maxHight = new NumberSetting("maxHight", "确保最高高度不会超过这个高度", new GroupExpandedVisibility(this.noFireWork), 1000, 60, 10000);
      this.armorSwap = new GroupSetting("ArmorSwap", "盔甲切换设置");
      this.armorSwapEnable = new BooleanSetting("ArmorSwapEnable", "Enable", "启用盔甲切换", new GroupExpandedVisibility(this.armorSwap), false);
      this.swapDelay = new NumberSetting("SwapDelay", "切换间隔", new GroupExpandedVisibility(this.armorSwap), 8, 0, 100);
      this.sneak = new BooleanSetting("Sneak", "下蹲", new GroupExpandedVisibility(this.armorSwap), true);
      this.reconnecting = false;
      this.stepTicks = 0;
      this.heightDiff = 0.0;
      this.stopwatch = new Stopwatch();
      this.directFlyPhase = DirectFlyPhase.Start;
      this.directFlySpeedMode = DirectFlySpeedMode.ADD;
      this.direction = Direction.NORTH;
      this.pos = null;
      this.map = new Object2IntOpenHashMap();
      this.scanCount = 0;
      this.stepIndex = 0;
      this.stopwatch2 = new Stopwatch();
      this.setDescription("主世界末地定向飞行");
   }

   @Override
   public void onEnable() {
      this.reconnecting = false;
      this.stepTicks = 0;
      this.heightDiff = 0.0;
      this.directFlyPhase = DirectFlyPhase.Start;
      this.stopwatch.reset();
      this.direction = HorizontalDirection.valueOf(this.startDirection.getValue()).getDirection();
      this.scanCount = 0;
      this.stepIndex = 0;
      this.stopwatch2.reset();
      this.pos = null;
   }

   public boolean hasUsableElytra() {
      ItemStack stack = mc.player.getInventory().getArmorStack(2);
      if (stack.isEmpty() || !stack.getItem().equals(Items.ELYTRA)) {
         return false;
      } else {
         return stack.getMaxDamage() == 0
            ? true
            : (stack.getMaxDamage() - stack.getDamage()) * 100 / stack.getMaxDamage() <= this.elytraDamage.getValue().intValue();
      }
   }

   private int findBestArmorSlot() {
      List list = HotbarUtils.findSlotsByClass(ArmorItem.class);
      if (list.size() == 0) {
         return -1;
      } else {
         ArrayList list2 = new ArrayList();

         for (int i = 0; i < list.size(); i++) {
            if (mc.player.getInventory().getStack((Integer)list.get(i)).getItem() instanceof ArmorItem
               && this.getEquipmentSlotIndex(mc.player.getInventory().getStack((Integer)list.get(i))) == 2) {
               list2.add((Integer)list.get(i));
            }
         }

         if (list2.size() == 0) {
            return -1;
         } else {
            int i2 = -1;
            int i3 = 0;

            for (int j = 0; j < ((List)list2).size(); j++) {
               int i4 = this.getArmorProtectionScore(mc.player.getInventory().getStack((Integer)list2.get(j)));
               if (i4 > i3) {
                  i3 = i4;
                  i2 = (Integer)list2.get(j);
               }
            }

            return i2;
         }
      }
   }

   public int findUsableElytraSlot() {
      List list = InventoryUtils.findAllItemSlots(Items.ELYTRA);
      Stream stream = list.stream()
         .filter(
            arg -> mc.player.getInventory().getStack(((int) arg)).getMaxDamage() - mc.player.getInventory().getStack(((int) arg)).getDamage()
               > this.elytraDamage.getValue().intValue()
         );
      Collector toList = Collectors.toList();
      list = (List)stream.collect(toList);
      return list.size() > 0 ? (Integer)list.get(0) : -1;
   }

   public boolean hasFireworks() {
      if (this.safeFly.getValue()) {
         int i = 0;
         int i2 = 0;

         outerLoop:
         while (true) {
            if (mc.player.getInventory().getStack(i2).getItem() != Items.FIREWORK_ROCKET) {
               if (++i2 < 36) {
                  continue;
               }

               if (i < this.fireworkNums.getValue().intValue()) {
               }
               break;
            }

            outerLoop2:
            while (true) {
               i += mc.player.getInventory().getStack(i2).getCount();

               while (++i2 < 36) {
                  if (mc.player.getInventory().getStack(i2).getItem() == Items.FIREWORK_ROCKET) {
                     continue outerLoop2;
                  }
               }

               if (i < this.fireworkNums.getValue().intValue() && i != 0) {
                  String s = "firework not enough.  " + i + "<" + this.fireworkNums.getValue().intValue();
                  this.disconnectWithReason(s);
                  this.setEnabled(false);
                  return false;
               }
               break outerLoop;
            }
         }

         if (this.replaceElytra.getValue() && this.hasUsableElytra()) {
            ItemStack stack = mc.player.getInventory().getArmorStack(2);
            String maxDamage = "elytra damage not enough. localDamage:" + (stack.getMaxDamage() - stack.getDamage()) * 100 / stack.getMaxDamage();
            this.disconnectWithReason(maxDamage);
            this.setEnabled(false);
            return false;
         }

         if (mc.player.getY() < this.safeY.getValue().intValue()) {
            String s2 = "y too low. localY：" + mc.player.getY();
            this.disconnectWithReason(s2);
            boolean flag = false;
            this.setEnabled(flag);
            return false;
         }
      }

      return true;
   }

   private int getEquipmentSlotIndex(Object obj) {
      return ((ItemStack)obj).contains(DataComponentTypes.GLIDER)
         ? 2
         : ((ItemStack)obj).<EquippableComponent>get(DataComponentTypes.EQUIPPABLE).slot().getEntitySlotId();
   }

   @Override
   public void onDisable() {
      this.reconnecting = false;
      this.directFlyPhase = DirectFlyPhase.Start;
      this.stopwatch.reset();
      this.stepTicks = 0;
      this.direction = Direction.NORTH;
      this.scanCount = 0;
      this.stepIndex = 0;
      this.pos = null;
   }
}
