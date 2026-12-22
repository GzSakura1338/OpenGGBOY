package me.ggboy.modules.movement;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEndEvent;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.events.impl.DisconnectEvent;
import me.ggboy.events.impl.EntityRotationVectorEvent;
import me.ggboy.events.impl.KillEvent;
import me.ggboy.events.impl.PacketReceiveEvent;
import me.ggboy.events.impl.PacketSentEvent;
import me.ggboy.events.impl.Render3DEvent;
import me.ggboy.managers.RotationPacketSender;
import me.ggboy.mixins.accessors.FireworkRocketEntityAccessor;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.modules.core.Rotations;
import me.ggboy.render.RenderUtils;
import me.ggboy.render.color.ColorUtil;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.BooleanVisibility;
import me.ggboy.settings.ColorSetting;
import me.ggboy.settings.GroupExpandedVisibility;
import me.ggboy.settings.GroupSetting;
import me.ggboy.settings.NumberSetting;
import me.ggboy.utils.math.Stopwatch;
import me.ggboy.utils.player.AngleUtils;
import me.ggboy.utils.player.InventoryUtils;
import me.ggboy.utils.player.PlayerUtils;
import me.ggboy.utils.player.Rotation;
import me.ggboy.utils.world.DamageSourceType;
import me.ggboy.utils.world.DamageUtils;
import net.minecraft.block.Blocks;
import net.minecraft.client.option.Perspective;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.mob.EndermanEntity;
import net.minecraft.entity.mob.ZombifiedPiglinEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.FireworkRocketEntity;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket.InteractType;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.s2c.play.EntityDamageS2CPacket;
import net.minecraft.registry.RegistryKey;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
public class FlyTrack extends Module {
   public BooleanSetting onlyFly = new BooleanSetting("OnlyFly", "只追踪飞行玩家", true);
   public BooleanSetting freeCam = new BooleanSetting("FreeCam", "自由视角", true);
   public BooleanSetting pauseOnSpear = new BooleanSetting("PauseOnSpear", "使用长矛时关闭自由视角", new BooleanVisibility(this.freeCam, true), false);
   public NumberSetting trackTime = new NumberSetting("TrackTime", "追踪时间", 5.0F, 0.0F, 20.0F);
   public BooleanSetting setThreePerson = new BooleanSetting("SetThreePerson", "设置第三人称", false);
   public GroupSetting space = new GroupSetting("Space", "拉开距离");
   public BooleanSetting autoSpace = new BooleanSetting("AutoSpace", "攻击后自动拉开距离", new GroupExpandedVisibility(this.space), false);
   public BooleanSetting fallPause = new BooleanSetting("fallPause", "目标下落时停止拉升", new BooleanVisibility(this.autoSpace, true), true);
   public NumberSetting fallSpeed = new NumberSetting("fallSpeed", "目标下落速度高于这个值，停止拉升", new BooleanVisibility(this.fallPause, true), 0.5F, 0.1F, 5.0F);
   public NumberSetting maceSpace = new NumberSetting("MaceSpace", "重锤拉开的距离", new BooleanVisibility(this.autoSpace, true), 2.0F, 2.0F, 15.0F);
   public NumberSetting spearSpace = new NumberSetting("spearSpace", "长矛拉开的距离", new BooleanVisibility(this.autoSpace, true), 2.0F, 2.0F, 15.0F);
   public BooleanSetting custom = new BooleanSetting("custom", "固定pitch", new BooleanVisibility(this.autoSpace, true), false);
   public BooleanSetting setBack = new BooleanSetting("setBack", "后退", new BooleanVisibility(this.custom, true), false);
   public NumberSetting customPitch = new NumberSetting("customPitch", "移动预判", new BooleanVisibility(this.custom, true), -30.0F, -90.0F, -30.0F);
   public BooleanSetting minDis = new BooleanSetting("MinDis", "过近拉开", new BooleanVisibility(this.autoSpace, true), false);
   public NumberSetting spearDis = new NumberSetting("spearDis", "长矛距离", new BooleanVisibility(this.minDis, true), 4.0F, 0.0F, 10.0F);
   public NumberSetting maceDis = new NumberSetting("maceDis", "长矛距离", new BooleanVisibility(this.minDis, true), 4.0F, 0.0F, 10.0F);
   public BooleanSetting predict = new BooleanSetting("Predict", "移动预判", false);
   public NumberSetting predictTick = new NumberSetting("PredictTick", "预判tick数", new BooleanVisibility(this.predict, true), 0.0F, 0.0F, 10.0F);
   public NumberSetting predictY = new NumberSetting("PredictY", "预判Ytick数", new BooleanVisibility(this.predict, true), 0.0F, 0.0F, 10.0F);
   public NumberSetting trackY = new NumberSetting("TrackY", "", 1.5F, -2.0F, 10.0F);
   public GroupSetting targets = new GroupSetting("Targets", "目标列表");
   public BooleanSetting player = new BooleanSetting("Player", "玩家", new GroupExpandedVisibility(this.targets), true);
   public BooleanSetting hostiles = new BooleanSetting("Hostiles", "敌对生物", new GroupExpandedVisibility(this.targets), false);
   public BooleanSetting passives = new BooleanSetting("Passives", "攻击不带仇恨的末影人和猪人", new BooleanVisibility(this.hostiles, true), false);
   public BooleanSetting ignorNamed = new BooleanSetting("IgnorNamed", "忽略被命名的敌对生物", new BooleanVisibility(this.hostiles, true), true);
   public BooleanSetting safeCheck = new BooleanSetting("SafeCheck", "检测对面离地高度", false);
   public NumberSetting safeHeight = new NumberSetting("SafeHeight", "对面离地安全高度", new BooleanVisibility(this.safeCheck, true), 5, 0.0F, 10);
   public NumberSetting speedBoostDown = new NumberSetting("SpeedBoostDown", "速度优化", 0.0F, 0.0F, 8.0F);
   public NumberSetting speedBoostUp = new NumberSetting("SpeedBoostUp", "速度优化", 0.0F, 0.0F, 8.0F);
   public GroupSetting attackRotation = new GroupSetting("AttackRotation", "攻击后向后后飞");
   public BooleanSetting attackRotation2 = new BooleanSetting("AttackRotation", "enable", "", new GroupExpandedVisibility(this.attackRotation), false);
   public NumberSetting rotationYaw = new NumberSetting("RotationYaw", "", new GroupExpandedVisibility(this.attackRotation), 180, 0, 180);
   public BooleanSetting limitPitch = new BooleanSetting("LimitPitch", "攻击后防抬头", new GroupExpandedVisibility(this.attackRotation), false);
   public NumberSetting rotationPitch = new NumberSetting("RotationPitch", "", new BooleanVisibility(this.limitPitch, true), -90.0F, -90.0F, -15.0F);
   public NumberSetting rotationTime = new NumberSetting("RotationTime", "后转时间", new GroupExpandedVisibility(this.attackRotation), 5.0F, 0.0F, 10.0F);
   public GroupSetting render = new GroupSetting("Render", "Contains all of the settings relating to target rendering.");
   public BooleanSetting enable = new BooleanSetting("enable", "开启渲染", new GroupExpandedVisibility(this.render), false);
   public ColorSetting fillColor = new ColorSetting("FillColor", "面渲染", new GroupExpandedVisibility(this.render), ColorUtil.getLightBlue40());
   public ColorSetting outlineColor = new ColorSetting("OutlineColor", "线条渲染", new GroupExpandedVisibility(this.render), ColorUtil.getLightBlue120());
   public List<Entity> entities = new ArrayList<>();
   public List<PlayerEntity> players = new ArrayList<>();
   public HashMap<Entity, Stopwatch> stopwatches = new HashMap<>();
   public boolean targetLocked = false;
   public boolean active = false;
   public Stopwatch stopwatch = new Stopwatch();
   public Box box = null;
   private float savedYaw = -999.0F;
   private float savedPitch = -999.0F;
   private float tempYaw = -999.0F;
   private float tempPitch = -999.0F;
   private float lastTargetPitch = -999.0F;

   public static InteractType getInteractType(PlayerInteractEntityC2SPacket playerInteractEntityC2SPacket) {
      return playerInteractEntityC2SPacket.type.getType();
   }

   public static Entity getTargetEntity(PlayerInteractEntityC2SPacket playerInteractEntityC2SPacket) {
      return mc.world == null ? null : mc.world.getEntityById(playerInteractEntityC2SPacket.entityId);
   }

   @EventHandler
   public void onPacketReceive(PacketReceiveEvent event) {
      if (this.isInWorld()) {
         if (event.getPacket() instanceof EntityDamageS2CPacket arg
            && arg.sourceCauseId() == mc.player.getId()
            && mc.world.getEntityById(arg.entityId()) instanceof LivingEntity arg2
            && (
               DamageUtils.matchesDamageType((RegistryKey)arg.sourceType().getKey().orElse(null), DamageSourceType.spear.name())
                  || DamageUtils.matchesDamageType((RegistryKey)arg.sourceType().getKey().orElse(null), DamageSourceType.mace_smash.name())
                  || DamageUtils.matchesDamageType((RegistryKey)arg.sourceType().getKey().orElse(null), DamageSourceType.player_attack.name())
            )) {
            if (this.attackRotation2.getValue()) {
               this.targetLocked = true;
               this.stopwatch.reset();
            }

            if (this.autoSpace.getValue()) {
               this.active = true;
            }
         }
      }
   }

   @EventHandler
   public void onDisconnect(DisconnectEvent event) {
      this.setEnabled(false);
   }

   @EventHandler
   public void onPacketSent(PacketSentEvent event) {
      if ((this.attackRotation2.getValue() || this.autoSpace.getValue())
         && event.getPacket() instanceof PlayerInteractEntityC2SPacket arg
         && arg.type.getType() == InteractType.ATTACK
         && !(getTargetEntity(arg) instanceof EndCrystalEntity)) {
         if (this.attackRotation2.getValue()) {
            this.targetLocked = true;
            this.stopwatch.reset();
         }

         if (this.autoSpace.getValue()) {
            this.active = true;
            this.lastTargetPitch = -999.0F;
         }
      }
   }

   @Override
   public String getSuffix() {
      return this.stopwatches.isEmpty() ? "none" : ((Entity)this.stopwatches.keySet().iterator().next()).getName().getString();
   }

   @Override
   public void onEnable() {
      this.stopwatches.clear();
      this.targetLocked = false;
      if (this.setThreePerson.getValue()) {
         mc.options.setPerspective(Perspective.THIRD_PERSON_BACK);
      }

      this.box = null;
      this.active = false;
      this.lastTargetPitch = -999.0F;
   }

   @EventHandler
   public void onEntityRotationVector(EntityRotationVectorEvent event) {
      if (mc.player != null && mc.world != null && !mc.player.isRiding()) {
         if (((Rotations)GGBoyClient.moduleManager.getModule(Rotations.class)).movementFix.getValue()) {
            if (event.entity == mc.player && (this.tempYaw != -999.0F || this.tempPitch != -999.0F)) {
               event.yaw = this.tempYaw;
               event.pitch = this.tempPitch;
               event.setCancelled(true);
               this.tempYaw = -999.0F;
               this.tempPitch = -999.0F;
            }
         }
      }
   }

   public boolean isSafeHeight(Entity entity) {
      if (!this.safeCheck.getValue()) {
         return true;
      } else if (mc.world.getBlockState(entity.getBlockPos()).getBlock() == Blocks.AIR
         && mc.world.getBlockState(entity.getBlockPos().up()).getBlock() == Blocks.AIR
         && mc.world.getBlockState(entity.getBlockPos().up().up()).getBlock() == Blocks.AIR) {
         for (int i = 0; i < this.safeHeight.getValue().intValue(); i++) {
            if (mc.world.getBlockState(entity.getBlockPos().add(0, -1 * i, 0)).getBlock() != Blocks.AIR) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   @Override
   public void onDisable() {
      this.stopwatches.clear();
      this.targetLocked = false;
      if (this.setThreePerson.getValue()) {
         mc.options.setPerspective(Perspective.FIRST_PERSON);
      }
   }

   @EventHandler
   public void onClientTickEnd(ClientTickEndEvent event) {
      if (this.isInWorld()) {
         if (mc.player.isDead()) {
            this.setEnabled(false);
         }

         if (this.savedYaw != -999.0F) {
            mc.player.setYaw(this.savedYaw);
            this.savedYaw = -999.0F;
         }

         if (this.savedPitch != -999.0F) {
            mc.player.setPitch(this.savedPitch);
            this.savedPitch = -999.0F;
         }
      }
   }

   public boolean isArmorFlyEnabled() {
      if (((FlyOnFirstTime)GGBoyClient.moduleManager.getModule(FlyOnFirstTime.class)).isEnabled()) {
         Class<FlyOnFirstTime> classValue = FlyOnFirstTime.class;
         if (((FlyOnFirstTime)GGBoyClient.moduleManager.getModule(classValue)).armorFly.getValue()) {
            return true;
         }
      }

      return mc.player.isGliding();
   }

   @EventHandler(priority = -2)
   public void onClientTick(ClientTickEvent event) {
      if (this.isInWorld()) {
         this.box = null;
         if (mc.player.isDead()) {
            this.setEnabled(false);
         } else if (!((FlyOnFirstTime)GGBoyClient.moduleManager.getModule(FlyOnFirstTime.class)).isEnabled()
            || !((FlyOnFirstTime)GGBoyClient.moduleManager.getModule(FlyOnFirstTime.class)).armorFly.getValue()
            || !mc.options.backKey.isPressed()
               && !mc.options.leftKey.isPressed()
               && !mc.options.rightKey.isPressed()
               && !mc.options.jumpKey.isPressed()
               && !mc.options.sneakKey.isPressed()
               && !mc.options.forwardKey.isPressed()) {
            if (!this.stopwatches.isEmpty()) {
               for (Entity entity : this.stopwatches.keySet()) {
                  if (((Stopwatch)this.stopwatches.get(entity)).hasPassed(this.trackTime.getValue().intValue() * 1000) || !this.isSafeHeight(entity)) {
                     this.stopwatches.remove(entity);
                  } else if (!entity.isAlive()) {
                     this.stopwatches.remove(entity);
                  }
               }
            }

            if (this.stopwatches.isEmpty()) {
               this.entities.clear();
               this.players.clear();
               Iterator iterator = mc.world.getEntities().iterator();

               while (iterator.hasNext()) {
                  Entity entity2 = (Entity)iterator.next();
                  if (entity2.isAlive()) {
                     if (this.player.getValue()
                        && entity2 instanceof PlayerEntity arg
                        && arg != mc.player
                        && !GGBoyClient.friendManager.isFriend(arg.getName().getString())
                        && (arg.isGliding() || !this.onlyFly.getValue())
                        && this.isSafeHeight(arg)) {
                        this.players.add(arg);
                     }

                     if (this.hostiles.getValue()
                        && entity2.getType().getSpawnGroup() == SpawnGroup.MONSTER
                        && (!this.ignorNamed.getValue() || !entity2.hasCustomName())
                        && (!(!this.passives.getValue() && entity2 instanceof EndermanEntity endermanEntity) || endermanEntity.isAngry())
                        && (!(!this.passives.getValue() && entity2 instanceof ZombifiedPiglinEntity zombifiedPiglinEntity) || zombifiedPiglinEntity.isAttacking())) {
                        this.entities.add(entity2);
                     }
                  }
               }

               if (this.entities.isEmpty() && this.players.isEmpty()) {
                  return;
               }

               this.players.sort(Comparator.comparingDouble(arg2 -> PlayerUtils.distanceTo(arg2)));
               this.entities.sort(Comparator.comparingDouble(arg2 -> PlayerUtils.distanceTo(arg2)));
               this.entities.addAll(0, this.players);
               this.stopwatches.put((Entity)this.entities.get(0), new Stopwatch());
            }

            if (this.isArmorFlyEnabled()) {
               if (!this.stopwatches.isEmpty()) {
                  if (this.minDis.getValue()
                     && mc.options.useKey.isPressed()
                     && InventoryUtils.isHighHashSword(mc.player.getMainHandStack())
                     && PlayerUtils.distanceTo((Entity)this.stopwatches.keySet().iterator().next()) < this.spearDis.getValue().floatValue()) {
                     this.active = true;
                     this.lastTargetPitch = -999.0F;
                  } else if (this.autoSpace.getValue()
                     && PlayerUtils.distanceTo((Entity)this.stopwatches.keySet().iterator().next()) < this.maceDis.getValue().floatValue()) {
                     this.active = true;
                     this.lastTargetPitch = -999.0F;
                  }

                  this.savedYaw = mc.player.getYaw();
                  this.savedPitch = mc.player.getPitch();
                  float f = this.savedYaw;
                  float f2 = this.savedPitch;
                  if (this.targetLocked && !this.stopwatch.hasElapsedMillis(this.rotationTime.getValue().floatValue() * 1000.0F) && this.attackRotation2.getValue()) {
                     f2 = -f2;
                     if (f2 > 0.0F && this.limitPitch.getValue()) {
                        f2 = this.rotationPitch.getValue().floatValue();
                     }

                     f += this.rotationYaw.getValue().intValue();
                  } else {
                     Entity entity3 = (Entity)this.entities.get(0);
                     Box boundingBox = entity3.getBoundingBox();
                     if (this.predict.getValue() && !PlayerUtils.isUsingInventoryItem(mc.player)) {
                        Vec3d vec = new Vec3d(
                           (entity3.getX() - entity3.prevX) * this.predictTick.getValue().floatValue(),
                           (entity3.getY() - entity3.prevY) * this.predictY.getValue().floatValue(),
                           (entity3.getZ() - entity3.prevZ) * this.predictTick.getValue().floatValue()
                        );
                        boundingBox = boundingBox.offset(vec);
                     }

                     this.box = boundingBox;
                     Vec3d center = boundingBox.getCenter();
                     double d = this.trackY.getValue().floatValue();
                     f = (float)AngleUtils.getYawTo(center.add(0.0, d, 0.0));
                     f2 = (float)AngleUtils.getPitchTo(boundingBox.getCenter().add(0.0, this.trackY.getValue().floatValue(), 0.0));
                     if (this.autoSpace.getValue() && !this.isFallingTarget(entity3) && this.active) {
                        if (InventoryUtils.isHighHashSword(mc.player.getMainHandStack())
                           ? !(PlayerUtils.distanceTo(entity3) >= this.spearSpace.getValue().floatValue())
                           : !(mc.player.getY() - entity3.getBoundingBox().maxY >= this.maceSpace.getValue().floatValue())
                              && !(PlayerUtils.distanceTo(entity3) >= 20.0)) {
                           if (this.custom.getValue()) {
                              f2 = this.customPitch.getValue().floatValue();
                              if (this.lastTargetPitch == -999.0F) {
                                 if (this.setBack.getValue()) {
                                    f += 180.0F;
                                 }

                                 this.lastTargetPitch = f;
                              } else {
                                 f = this.lastTargetPitch;
                              }
                           } else {
                              f2 = (float)AngleUtils.getPitchTo(
                                 boundingBox.getCenter().add(0.0, this.trackY.getValue().floatValue() + this.maceSpace.getValue().floatValue(), 0.0)
                              );
                           }
                        } else {
                           this.active = false;
                           this.lastTargetPitch = -999.0F;
                        }
                     }

                     this.targetLocked = false;
                  }

                  RotationPacketSender rotationPacketSender = GGBoyClient.rotationPacketSender;
                  Rotation rotation = new Rotation(f, f2);
                  rotationPacketSender.sendRotation(rotation);
                  mc.player.setYaw(f);
                  mc.player.setPitch(f2);
                  if (f2 > 0.0F) {
                     float f3 = (float)Math.toRadians(mc.player.getYaw());
                     float f4 = (float)Math.toRadians(mc.player.getPitch());
                     float f5 = this.speedBoostDown.getValue().floatValue();
                     mc.player
                        .addVelocity(-MathHelper.sin(f3) * f5 / 10.0F, MathHelper.sin(f4) * f5 / 10.0F, MathHelper.cos(f3) * f5 / 10.0F);
                  } else if (this.hasActiveFirework() && this.isArmorFlyEnabled()) {
                     Vec3d rotationVector = mc.player.getRotationVector();
                     Vec3d velocity = mc.player.getVelocity();
                     float f6 = this.speedBoostUp.getValue().floatValue();
                     mc.player
                        .setVelocity(
                           velocity.add(
                              rotationVector.x * 0.1 + (rotationVector.x * f6 - velocity.x) * 0.5,
                              rotationVector.y * 0.1 + (rotationVector.y * f6 - velocity.y) * 0.5,
                              rotationVector.z * 0.1 + (rotationVector.z * f6 - velocity.z) * 0.5
                           )
                        );
                  }

                  this.tempYaw = f;
                  this.tempPitch = f2;
                  if (!this.freeCam.getValue() || this.pauseOnSpear.getValue() && PlayerUtils.isUsingInventoryItem(mc.player) && !this.active) {
                     this.savedYaw = f;
                     this.savedPitch = f2;
                  }
               }
            }
         } else {
            this.targetLocked = false;
            this.active = false;
            this.lastTargetPitch = -999.0F;
         }
      }
   }

   public FlyTrack() {
      super("FlyTrack", "飞行追踪", ModuleCategory.MOVEMENT);
      this.setDescription("飞行追踪");
   }

   @EventHandler
   public void onKill(KillEvent event) {
      if (this.isInWorld()) {
         if (event.getPlayer() == mc.player) {
            this.setEnabled(false);
         }
      }
   }

   @EventHandler
   public void onRender3D(Render3DEvent event) {
      if (this.box != null && this.enable.getValue()) {
         RenderUtils.queueBoxOutline(event.getMatrices(), this.box, this.outlineColor.getColor());
         RenderUtils.queueFilledBox(event.getMatrices(), this.box, this.fillColor.getColor());
      }
   }

   private boolean hasActiveFirework() {
      for (Entity entity : mc.world.getEntities()) {
         if (entity instanceof FireworkRocketEntity arg && ((FireworkRocketEntityAccessor)arg).hookWasShotByEntity() && ((FireworkRocketEntityAccessor)arg).hookGetShooter() == mc.player) {
            return true;
         }
      }

      return false;
   }

   public boolean isFallingTarget(Entity entity) {
      return !this.fallPause.getValue()
         ? false
         : entity.getVelocity().y < -1.0F * this.fallSpeed.getValue().floatValue() && mc.player.getY() > entity.getY();
   }
}
