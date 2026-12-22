package me.ggboy.modules.combat;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEndEvent;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.events.impl.KeyEvent;
import me.ggboy.events.impl.PacketSendEvent;
import me.ggboy.events.impl.Render3DEvent;
import me.ggboy.mixins.accessors.LivingEntityAccessor;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.modules.modes.AttackDelayMode;
import me.ggboy.modules.modes.SwingMode;
import me.ggboy.modules.modes.TargetFilter;
import me.ggboy.modules.movement.Blink;
import me.ggboy.modules.movement.FlyOnFirstTime;
import me.ggboy.modules.player.AutoDrink;
import me.ggboy.modules.player.PacketMine;
import me.ggboy.modules.player.ThrowXP;
import me.ggboy.render.RenderUtils;
import me.ggboy.render.anim.AnimationType;
import me.ggboy.render.color.ColorUtil;
import me.ggboy.settings.BindSetting;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.BooleanVisibility;
import me.ggboy.settings.ColorSetting;
import me.ggboy.settings.GroupExpandedVisibility;
import me.ggboy.settings.GroupSetting;
import me.ggboy.settings.KeyAction;
import me.ggboy.settings.KeyBind;
import me.ggboy.settings.ModeSetting;
import me.ggboy.settings.ModeVisibility;
import me.ggboy.settings.NumberSetting;
import me.ggboy.utils.math.Stopwatch;
import me.ggboy.utils.player.EntityInfoUtils;
import me.ggboy.utils.player.HotbarUtils;
import me.ggboy.utils.player.InventoryUtils;
import me.ggboy.utils.player.PlayerUtils;
import me.ggboy.utils.player.Rotation;
import me.ggboy.utils.player.TargetEntityFilter;
import me.ggboy.utils.world.KillAuraTargetState;
import me.ggboy.utils.world.WorldUtils;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.EndermanEntity;
import net.minecraft.entity.mob.EvokerEntity;
import net.minecraft.entity.mob.IllagerEntity;
import net.minecraft.entity.mob.RavagerEntity;
import net.minecraft.entity.mob.VexEntity;
import net.minecraft.entity.mob.WitchEntity;
import net.minecraft.entity.mob.ZombifiedPiglinEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.FireballEntity;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.item.Items;
import net.minecraft.item.SwordItem;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.HandSwingC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket.InteractType;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
public class KillAura extends Module {
   public static Entity entity;
   public NumberSetting range = new NumberSetting("Range", "攻击距离", 4.0F, 0.1F, 7.0);
   public NumberSetting wallRange = new NumberSetting("WallRange", "穿墙攻击距离", 6.0F, 0.1F, 7.0);
   public NumberSetting targetRange = new NumberSetting("TargetRange", "玩家检测距离", 8.0F, 0.1F, 14.0F);
   public BooleanSetting extraRange = new BooleanSetting("ExtraRange", "额外攻击距离,在第一次击中敌人后触发", false);
   public ModeSetting cooldownMode = new ModeSetting(
      "CooldownMode", "攻击间隔模式", AttackDelayMode.Delay.name(), (String[])Arrays.stream(AttackDelayMode.values()).map(Enum::name).toArray(String[]::new)
   );
   public NumberSetting attckDelay = new NumberSetting("AttckDelay", "攻击间隔tick", new ModeVisibility(this.cooldownMode, AttackDelayMode.Delay.name()), 10, 0, 120);
   public BooleanSetting reset = new BooleanSetting("Reset", "攻击间隔重置", new ModeVisibility(this.cooldownMode, AttackDelayMode.Delay.name()), true);
   public ModeSetting swing = new ModeSetting("Swing", "挥手模式", SwingMode.All.name(), (String[])Arrays.stream(SwingMode.values()).map(Enum::name).toArray(String[]::new));
   public NumberSetting hurtTime = new NumberSetting("HurtTime", "HurtTime", new ModeVisibility(this.cooldownMode, AttackDelayMode.Vanilla.name()), 10, 0, 10);
   public NumberSetting cooldown = new NumberSetting("Cooldown", "cooldown", new ModeVisibility(this.cooldownMode, AttackDelayMode.Vanilla.name()), 1.1F, 0.0F, 1.2F);
   public NumberSetting miningCooldown = new NumberSetting("MiningCooldown", "挖掘时的cooldown", new ModeVisibility(this.cooldownMode, AttackDelayMode.Vanilla.name()), 1.1F, 0.0F, 2.0F);
   public GroupSetting armorBreaker = new GroupSetting("ArmorBreaker", "破甲");
   public BindSetting armorBreakBind = new BindSetting("ArmorBreakBind", "破甲", new GroupExpandedVisibility(this.armorBreaker), KeyBind.createDefault().getValue());
   public NumberSetting bADelay = new NumberSetting("BADelay", "破甲延迟", new GroupExpandedVisibility(this.armorBreaker), 10, 0.0F, 20);
   public NumberSetting atackTimes = new NumberSetting("AtackTimes", "攻击次数", new GroupExpandedVisibility(this.armorBreaker), 2, 1, 10);
   public NumberSetting maceAtackTimes = new NumberSetting("MaceAtackTimes", "手持重锤时攻击次数", new GroupExpandedVisibility(this.armorBreaker), 2, 1, 10);
   public BooleanSetting postAttack = new BooleanSetting("PostAttack", "post攻击", new GroupExpandedVisibility(this.armorBreaker), true);
   public BooleanSetting tGAB = new BooleanSetting("TGAB", "按下开，送开关", new GroupExpandedVisibility(this.armorBreaker), true);
   public BooleanSetting pauseOnUse = new BooleanSetting("PauseOnUse", "吃东西时停止", false);
   public BooleanSetting onlyMainHand = new BooleanSetting("OnlyMainHand", "只有主手吃东西时才暂停", new BooleanVisibility(this.pauseOnUse, true), true);
   public BooleanSetting weaponOnly = new BooleanSetting("WeaponOnly", "手中持有武器时在进行攻击", true);
   public BooleanSetting suitMace = new BooleanSetting("SuitMace", "适配切锤", true);
   public GroupSetting targets = new GroupSetting("Targets", "攻击目标");
   public BooleanSetting players = new BooleanSetting("Players", "Automatically attacks player entities.", new GroupExpandedVisibility(this.targets), true);
   public BooleanSetting friends = new BooleanSetting("Friends", "Automatically attacks player entities that you have friended.", new GroupExpandedVisibility(this.targets), false);
   public BooleanSetting animals = new BooleanSetting("Animals", "Automatically attacks animal entities.", new GroupExpandedVisibility(this.targets), false);
   public BooleanSetting hostiles = new BooleanSetting("Hostiles", "Automatically attacks hostile entities.", new GroupExpandedVisibility(this.targets), false);
   public BooleanSetting passives = new BooleanSetting("Passives", "攻击不带仇恨的末影人和猪人", new BooleanVisibility(this.hostiles, true), false);
   public BooleanSetting ignorNamed = new BooleanSetting("IgnorNamed", "忽略被命名的敌对生物", new BooleanVisibility(this.hostiles, true), true);
   public BooleanSetting ambient = new BooleanSetting("Ambient", "Automatically attacks ambient entities.", new GroupExpandedVisibility(this.targets), false);
   public BooleanSetting invisibles = new BooleanSetting("Invisibles", "Automatically attacks invisible entities.", new GroupExpandedVisibility(this.targets), false);
   public BooleanSetting boats = new BooleanSetting("Boats", "Automatically attacks boat entities.", new GroupExpandedVisibility(this.targets), false);
   public BooleanSetting shulkerBullets = new BooleanSetting("ShulkerBullets", "Automatically attacks shulker bullets.", new GroupExpandedVisibility(this.targets), true);
   public BooleanSetting armorStand = new BooleanSetting("ArmorStand", "Automatically attacks armorStand.", new GroupExpandedVisibility(this.targets), true);
   public BooleanSetting fireball = new BooleanSetting("Fireball", "恶魂火球.", new GroupExpandedVisibility(this.targets), true);
   private final ModeSetting filter = new ModeSetting(
      "Filter", "过滤模式", TargetFilter.DISTANCE.name(), (String[])Arrays.stream(TargetFilter.values()).map(Enum::name).toArray(String[]::new)
   );
   private final BooleanSetting armorLow = new BooleanSetting("ArmorLow", "攻击低护甲玩家", true);
   public ModeSetting rotate = new ModeSetting(
      "Rotate", "Automatically rotates to the target whenever attacking.", "Hold", new String[]{"None", "Normal", "Hold", "Packet"}
   );
   public BooleanSetting autoSwitch = new BooleanSetting("AutoSwitch", "自动选择武器", true);
   public GroupSetting render = new GroupSetting("Render", "Contains all of the settings relating to target rendering.");
   public ModeSetting mode = new ModeSetting(
      "Mode", "The rendering that will be applied to the target entity.", new GroupExpandedVisibility(this.render), "Both", new String[]{"None", "Fill", "Outline", "Both"}
   );
   public BooleanSetting dashedLine = new BooleanSetting("DashedLine", "虚线", new ModeVisibility(this.mode, "Outline", "Both"), false);
   public ColorSetting fillColor = new ColorSetting(
      "FillColor", "The color that will be used for the fill rendering.", new ModeVisibility(this.mode, "Fill", "Both"), ColorUtil.getLightBlue40()
   );
   public ColorSetting outlineColor = new ColorSetting(
      "OutlineColor", "The color that will be used for the outline rendering.", new ModeVisibility(this.mode, "Outline", "Both"), ColorUtil.getLightBlue120()
   );
   public GroupSetting animation = new GroupSetting("Animation", "动画", new GroupExpandedVisibility(this.render));
   public BooleanSetting animationEnable = new BooleanSetting("AnimationEnable", "Enable", "动画", new GroupExpandedVisibility(this.animation), false);
   public ModeSetting animationType = new ModeSetting(
      "AnimationType",
      "The rendering that will be applied to the target entity.",
      new GroupExpandedVisibility(this.animation),
      AnimationType.SCOPE.name(),
      (String[])Arrays.stream(AnimationType.values()).map(Enum::name).toArray(String[]::new)
   );
   public NumberSetting scope = new NumberSetting("Scope", "范围", new GroupExpandedVisibility(this.animation), 3, 2, 30);
   public NumberSetting scanimationSpeed = new NumberSetting("ScanimationSpeed", "扩散速度", new GroupExpandedVisibility(this.animation), 3.0F, 0.0F, 15.0F);
   public ModeSetting animationMode = new ModeSetting(
      "AnimationMode",
      "The rendering that will be applied to the target entity.",
      new GroupExpandedVisibility(this.animation),
      "Both",
      new String[]{"Fill", "Outline", "Both"}
   );
   public ColorSetting animationFillColor = new ColorSetting(
      "AnimationFillColor", "The color that will be used for the fill rendering.", new GroupExpandedVisibility(this.animation), ColorUtil.getLightBlue40()
   );
   public ColorSetting animationOutLineColor = new ColorSetting(
      "AnimationOutLineColor", "The color that will be used for the outline rendering.", new GroupExpandedVisibility(this.animation), ColorUtil.getLightBlue120()
   );
   public GroupSetting gradient = new GroupSetting("Gradient", "渐变", new GroupExpandedVisibility(this.render));
   public BooleanSetting gradient2 = new BooleanSetting("Gradient", "Enable", "渐变", new GroupExpandedVisibility(this.gradient), false);
   public ColorSetting fillColorEnd = new ColorSetting(
      "FillColorEnd", "The color that will be used for the fill rendering.", new GroupExpandedVisibility(this.gradient), ColorUtil.getLightBlue40()
   );
   public ColorSetting outlineColorEnd = new ColorSetting(
      "OutlineColorEnd", "The color that will be used for the outline rendering.", new GroupExpandedVisibility(this.gradient), ColorUtil.getLightBlue120()
   );
   public GroupSetting particle = new GroupSetting("Particle", "粒子", new GroupExpandedVisibility(this.render));
   public BooleanSetting particleEnable = new BooleanSetting("ParticleEnable", "Enable", "", new GroupExpandedVisibility(this.particle), false);
   public ColorSetting particleColor = new ColorSetting("ParticleColor", "粒子颜色", new GroupExpandedVisibility(this.particle), ColorUtil.getLightBlue120());
   public NumberSetting particleSize = new NumberSetting("ParticleSize", "粒子数量", new GroupExpandedVisibility(this.particle), 36, 18, 360);
   public NumberSetting radius = new NumberSetting("Radius", "半径", new GroupExpandedVisibility(this.particle), 0.7F, 0.3F, 10.0F);
   public NumberSetting scale = new NumberSetting("Scale", "粒子大小", new GroupExpandedVisibility(this.particle), 0.3F, 0.1F, 3.0F);
   public NumberSetting speedY = new NumberSetting("SpeedY", "", new GroupExpandedVisibility(this.particle), 0.0F, 0.0F, 3.0F);
   private final Stopwatch stopwatch = new Stopwatch();
   public Vec3d vec = null;
   public int attackDelayTicks = 0;
   public int breakArmorDelayTicks = 0;
   public boolean shieldBreakPending = false;
   public boolean postAttackPending = false;
   public ArrayList<KillAuraTargetState> killAuraTargetStates = new ArrayList<>();
   public List list = new ArrayList();

   private boolean canAttack() {
      if (((Blink)GGBoyClient.moduleManager.getModule(Blink.class)).isEnabled()) {
         return false;
      } else if (((AttackSwitchHammer)GGBoyClient.moduleManager.getModule(AttackSwitchHammer.class)).isEnabled()
         && mc.player.fallDistance >= 1.5
         && this.suitMace.getValue()) {
         return true;
      } else if (this.shieldBreakPending) {
         return true;
      } else if (Objects.equals(AttackDelayMode.Delay.name(), this.cooldownMode.getValue())) {
         if (this.attackDelayTicks < this.attckDelay.getValue().intValue()) {
            this.attackDelayTicks++;
            return false;
         } else {
            this.attackDelayTicks = 0;
            return true;
         }
      } else {
         int i = (int)(this.stopwatch.getElapsedMillis() / 50L);
         if (this.cooldownMode.getValue() == AttackDelayMode.Vanilla.name()) {
            i = ((LivingEntityAccessor)mc.player).getLastAttackedTicks();
         }

         i = (int)(i * GGBoyClient.serverTracker.getTpsFactor());
         if (!(Math.max(i / (float)(1.0 / mc.player.getAttributeValue(EntityAttributes.ATTACK_SPEED) * 20.0), 0.0F) >= this.getAttackCooldownFloat())) {
            return false;
         } else if (entity instanceof LivingEntity arg && arg.hurtTime > this.hurtTime.getValue().intValue()) {
            return false;
         } else if (!this.pauseOnUse.getValue()
            || this.onlyMainHand.getValue()
            || InventoryUtils.isHighHashSword(mc.player.getMainHandStack())
            || !mc.player.isUsingItem()
               && (
                  !mc.options.useKey.isPressed()
                     || mc.player.getMainHandStack().getItem().getComponents().get(DataComponentTypes.FOOD) == null
                        && mc.player.getOffHandStack().getItem().getComponents().get(DataComponentTypes.FOOD) == null
               )) {
            return this.pauseOnUse.getValue()
                  && !InventoryUtils.isHighHashSword(mc.player.getMainHandStack())
                  && this.onlyMainHand.getValue()
                  && mc.player.isUsingItem()
                  && mc.player.getActiveHand().equals(Hand.MAIN_HAND)
               ? false
               : !this.pauseOnUse.getValue() || !mc.player.isUsingItem() || InventoryUtils.isHighHashSword(mc.player.getMainHandStack());
         } else {
            return false;
         }
      }
   }

   @EventHandler
   public void onClientTickEnd(ClientTickEndEvent event) {
      if (this.isInWorld()) {
         if (this.postAttackPending && this.postAttack.getValue() && this.shieldBreakPending) {
            for (int i = 0; i < this.getAttackCooldownTicks(); i++) {
               this.performAttack();
            }
         }
      }
   }

   @EventHandler
   public void onKey(KeyEvent event) {
      if (this.tGAB.getValue() && event.getKey() == this.armorBreakBind.getKey()) {
         if (KeyAction.fromId(event.getAction()).equals(KeyAction.Press)) {
            this.sendInfoMessage("破甲: 开");
            this.shieldBreakPending = true;
         } else if (KeyAction.fromId(event.getAction()).equals(KeyAction.Release)) {
            this.sendInfoMessage("破甲: 关");
            this.shieldBreakPending = false;
         }
      } else if (event.getKey() == this.armorBreakBind.getKey()) {
         KeyAction keyAction = KeyAction.fromId(event.getAction());
         KeyAction Press = KeyAction.Press;
         if (keyAction.equals(Press)) {
            this.sendInfoMessage("破甲: " + (!this.shieldBreakPending ? "开" : "关"));
            this.shieldBreakPending = !this.shieldBreakPending;
         }
      }
   }

   @EventHandler
   public void onPacketSend(PacketSendEvent event) {
      if (this.reset.getValue()) {
         Packet packet = event.getPacket();
         if (!(packet instanceof HandSwingC2SPacket)) {
            if (!(packet instanceof PlayerInteractEntityC2SPacket)) {
               return;
            }

            Criticals criticals = (Criticals)GGBoyClient.moduleManager.getModule(Criticals.class);
            if (Criticals.getInteractType((PlayerInteractEntityC2SPacket)packet) != InteractType.ATTACK) {
               return;
            }
         }

         this.stopwatch.reset();
      }
   }

   public boolean sendAimRotation(Vec3d vec) {
      return GGBoyClient.rotationPacketSender.sendRotation(new Rotation(vec));
   }

   public int getAttackCooldownTicks() {
      if (!this.shieldBreakPending) {
         return 1;
      } else {
         return mc.player.getMainHandStack().getItem() == Items.MACE
               && !((ThrowXP)GGBoyClient.moduleManager.getModule(ThrowXP.class)).isEnabled()
               && (
                  !((GrimCrystalAura)GGBoyClient.moduleManager.getModule(GrimCrystalAura.class)).isEnabled()
                     || ((GrimCrystalAura)GGBoyClient.moduleManager.getModule(GrimCrystalAura.class)).map.isEmpty()
               )
               && !mc.player.isGliding()
            ? this.maceAtackTimes.getValue().intValue()
            : this.atackTimes.getValue().intValue();
      }
   }

   private void performAttack() {
      if (this.canAttack()) {
         Vec3d vec = this.calculateAimPoint(entity);
         if (!this.rotate.getValue().equals("Packet") || this.sendAimRotation(vec)) {
            if (this.autoSwitch.getValue()
               && mc.player.getMainHandStack().getItem() != Items.TOTEM_OF_UNDYING
               && mc.player.getMainHandStack().getItem() != Items.GOLDEN_APPLE
               && mc.player.getMainHandStack().getItem() != Items.GOLDEN_CARROT
               && mc.player.getMainHandStack().getItem() != Items.ENCHANTED_GOLDEN_APPLE
               && !this.shieldBreakPending) {
               int i = HotbarUtils.findBestUtilityItemSlot(0, 35);
               if (i != mc.player.getInventory().selectedSlot) {
                  if (i < 9) {
                     InventoryUtils.selectHotbarSlot(i);
                  } else {
                     InventoryUtils.swapWithSelectedSlot(i);
                  }
               }
            }

            mc.getNetworkHandler().sendPacket(PlayerInteractEntityC2SPacket.attack(entity, mc.player.isSneaking()));
            if (!this.list.contains(entity)) {
               this.list.add(entity);
            }

            mc.player.resetLastAttackedTicks();
            PlayerUtils.swingHand(Hand.MAIN_HAND, SwingMode.valueOf(this.swing.getValue()));
            if (this.shieldBreakPending) {
               this.postAttackPending = true;
            }

            this.stopwatch.reset();
            String value = this.rotate.getValue();
            if (Objects.equals("Packet", value)) {
               GGBoyClient.rotationPacketSender.syncRotation();
            }

            if (this.animationEnable.getValue()
               && !this.shieldBreakPending
               && entity instanceof PlayerEntity
               && mc.player.getMainHandStack().getItem() instanceof SwordItem) {
               List list = PlayerUtils.getOccupiedPositions((PlayerEntity)entity);
               ArrayList killAuraTargetStates = this.killAuraTargetStates;
               KillAuraTargetState killAuraTargetState = new KillAuraTargetState(this, list, (PlayerEntity)entity);
               killAuraTargetStates.add(killAuraTargetState);
            }
         }
      }
   }

   public static float getAttackCooldown() {
      return (float)(1.0 / mc.player.getAttributeValue(EntityAttributes.ATTACK_SPEED) * 20.0);
   }

   @EventHandler
   public void onRender3D(Render3DEvent event) {
      if (this.isInWorld()) {
         if (this.animationEnable.getValue() && !this.killAuraTargetStates.isEmpty()) {
            if (Objects.equals(AnimationType.SCOPE.name().toUpperCase(), this.animationType.getValue().toUpperCase())) {
               this.killAuraTargetStates
                  .removeIf(
                     arg -> arg.hitCount > this.scope.getValue().intValue()
                        && arg.stopwatch.hasElapsedMillis(100.0F * this.scanimationSpeed.getValue().floatValue())
                  );
               Iterator iterator = this.killAuraTargetStates.iterator();

               outerLoop:
               while (iterator.hasNext()) {
                  KillAuraTargetState killAuraTargetState = (KillAuraTargetState)iterator.next();
                  Object obj;
                  if (killAuraTargetState.stopwatch.hasElapsedMillis(100.0F * this.scanimationSpeed.getValue().floatValue())) {
                     obj = killAuraTargetState.getFilteredPositions();
                  } else {
                     obj = killAuraTargetState.positions;
                  }

                  Iterator iterator2 = ((List)obj).iterator();

                  while (true) {
                     int i;
                     Box box;
                     while (true) {
                        if (!iterator2.hasNext()) {
                           continue outerLoop;
                        }

                        BlockPos pos = (BlockPos)iterator2.next();
                        box = new Box(pos.getX(), pos.getY() + 1, pos.getZ(), pos.getX() + 1, pos.getY() + 1.05, pos.getZ() + 1);
                        if (Objects.equals("Fill".toUpperCase(), this.animationMode.getValue().toUpperCase())
                           || Objects.equals("Both".toUpperCase(), this.animationMode.getValue().toUpperCase())) {
                           i = (int)(
                              (float)killAuraTargetState.stopwatch.getElapsedMillis()
                                 * 1.0F
                                 / (100.0F * this.scanimationSpeed.getValue().floatValue())
                                 * this.animationFillColor.getColor().getAlpha()
                           );
                           obj = event.getMatrices();
                           int i2 = this.animationFillColor.getColor().getRed();
                           int i3 = this.animationFillColor.getColor().getBlue();
                           int i4 = this.animationFillColor.getColor().getGreen();
                           int i5 = i2;
                           Box box2;
                           int i6;
                           if (i > 0) {
                              short s = 255;
                              if (i > s) {
                                 i6 = 255;
                                 box2 = box;
                              } else {
                                 i6 = i;
                                 box2 = box;
                              }
                           } else {
                              i6 = 0;
                              box2 = box;
                           }

                           RenderUtils.queueFilledBox((MatrixStack)obj, box2, new java.awt.Color(i5, i4, i3, i6));
                        }

                        if (Objects.equals("Outline".toUpperCase(), this.animationMode.getValue().toUpperCase())
                           || Objects.equals("Both".toUpperCase(), this.animationMode.getValue().toUpperCase())) {
                           i = 0;
                           int i7 = (int)(
                              (float)killAuraTargetState.stopwatch.getElapsedMillis()
                                 * 1.0F
                                 / (100.0F * this.scanimationSpeed.getValue().floatValue())
                                 * this.animationOutLineColor.getColor().getAlpha()
                           );
                           MatrixStack matrices = event.getMatrices();
                           int i8 = this.animationOutLineColor.getColor().getRed();
                           int i9 = this.animationOutLineColor.getColor().getBlue();
                           int i10 = this.animationOutLineColor.getColor().getGreen();
                           int i11 = i8;
                           obj = matrices;
                           if (i7 > 0) {
                              short s2 = 255;
                              if (i7 > s2) {
                                 short s3 = 255;
                                 RenderUtils.queueBoxOutline((MatrixStack)obj, box, new java.awt.Color(i11, i10, i9, s3));
                                 i++;
                                 break;
                              }

                              RenderUtils.queueBoxOutline((MatrixStack)obj, box, new java.awt.Color(i11, i10, i9, i7));
                              if (++i < 10) {
                                 break;
                              }
                           } else {
                              byte b = 0;
                              RenderUtils.queueBoxOutline((MatrixStack)obj, box, new java.awt.Color(i11, i10, i9, b));
                              if (++i < 10) {
                                 break;
                              }
                           }
                        }
                     }

                     do {
                        int i12 = (int)(
                           (float)killAuraTargetState.stopwatch.getElapsedMillis()
                              * 1.0F
                              / (100.0F * this.scanimationSpeed.getValue().floatValue())
                              * this.animationOutLineColor.getColor().getAlpha()
                        );
                        MatrixStack matrices2 = event.getMatrices();
                        int i13 = this.animationOutLineColor.getColor().getRed();
                        int i14 = this.animationOutLineColor.getColor().getBlue();
                        int i15 = this.animationOutLineColor.getColor().getGreen();
                        int i16 = i13;
                        obj = matrices2;
                        Box box3;
                        int i17;
                        if (i12 > 0) {
                           short s4 = 255;
                           if (i12 > s4) {
                              i17 = 255;
                              box3 = box;
                           } else {
                              i17 = i12;
                              box3 = box;
                           }
                        } else {
                           i17 = 0;
                           box3 = box;
                        }

                        RenderUtils.queueBoxOutline((MatrixStack)obj, box3, new java.awt.Color(i16, i15, i14, i17));
                     } while (++i < 10);
                  }
               }
            } else if (Objects.equals(AnimationType.SCROLL.name().toUpperCase(), this.animationType.getValue().toUpperCase())) {
               this.killAuraTargetStates
                  .removeIf(
                     arg -> arg.lastHitTimer.hasElapsedMillis(250.0F * this.scanimationSpeed.getValue().floatValue())
                        || arg.player == null
                        || arg.player.isDead()
                  );
               java.awt.Color color2 = new java.awt.Color(252, 252, 252, 0);
               Iterator iterator3 = this.killAuraTargetStates.iterator();

               outerLoop2:
               while (true) {
                  Box box4;
                  do {
                     if (!iterator3.hasNext()) {
                        break outerLoop2;
                     }

                     KillAuraTargetState killAuraTargetState2 = (KillAuraTargetState)iterator3.next();
                     float f = (float)killAuraTargetState2.lastHitTimer.getElapsedMillis() * 1.0F / (250.0F * this.scanimationSpeed.getValue().floatValue());
                     box4 = new Box(
                        killAuraTargetState2.player.getBoundingBox().minX,
                        killAuraTargetState2.player.getBoundingBox().minY,
                        killAuraTargetState2.player.getBoundingBox().minZ,
                        killAuraTargetState2.player.getBoundingBox().maxX,
                        killAuraTargetState2.player.getBoundingBox().maxY
                           - (killAuraTargetState2.player.getBoundingBox().maxY - killAuraTargetState2.player.getBoundingBox().minY) * f * f * f,
                        killAuraTargetState2.player.getBoundingBox().maxZ
                     );
                     if (Objects.equals("Fill".toUpperCase(), this.animationMode.getValue().toUpperCase())
                        || Objects.equals("Both".toUpperCase(), this.animationMode.getValue().toUpperCase())) {
                        RenderUtils.queueFilledBox(event.getMatrices(), box4, this.animationFillColor.getColor(), color2);
                     }

                     if (Objects.equals("Outline".toUpperCase(), this.animationMode.getValue().toUpperCase())) {
                        break;
                     }

                  } while (!Objects.equals("Both".toUpperCase(), this.animationMode.getValue().toUpperCase()));

                  int i18 = 0;
                  RenderUtils.queueBoxOutline(event.getMatrices(), box4, this.animationFillColor.getColor(), color2);
                  i18++;

                  while (true) {
                     RenderUtils.queueBoxOutline(event.getMatrices(), box4, this.animationFillColor.getColor(), color2);
                     if (++i18 < 10) {
                        continue;
                     }
                  }
               }
            }
         }

         if (entity != null && !Objects.equals("None".toUpperCase(), this.mode.getValue().toUpperCase())) {
            Vec3d vec = EntityInfoUtils.getInterpolatedPos(entity, event.getTickDelta());
            Box box5 = new Box(
               vec.x - entity.getBoundingBox().getLengthX() / 2.0,
               vec.y,
               vec.z - entity.getBoundingBox().getLengthZ() / 2.0,
               vec.x + entity.getBoundingBox().getLengthX() / 2.0,
               vec.y + entity.getBoundingBox().getLengthY(),
               vec.z + entity.getBoundingBox().getLengthZ() / 2.0
            );
            String value = this.mode.getValue();
            if (Objects.equals("Fill".toUpperCase(), value.toUpperCase()) || Objects.equals("Both".toUpperCase(), this.mode.getValue().toUpperCase())) {
               if (!this.gradient2.getValue()) {
                  RenderUtils.queueFilledBox(event.getMatrices(), box5, this.fillColor.getColor());
               } else {
                  RenderUtils.queueFilledBox(event.getMatrices(), box5, this.fillColor.getColor(), this.fillColorEnd.getColor());
               }
            }

            label122:
            if (Objects.equals("Outline".toUpperCase(), this.mode.getValue().toUpperCase())
               || Objects.equals("Both".toUpperCase(), this.mode.getValue().toUpperCase())) {
               int i19 = 0;
               if (!this.dashedLine.getValue()) {
                  if (!this.gradient2.getValue()) {
                     RenderUtils.queueBoxOutline(event.getMatrices(), box5, this.outlineColor.getColor());
                     i19++;
                  } else {
                     RenderUtils.queueBoxOutline(event.getMatrices(), box5, this.outlineColor.getColor(), this.outlineColorEnd.getColor());
                     if (++i19 >= 10) {
                        break label122;
                     }
                  }
               } else {
                  if (!this.gradient2.getValue()) {
                     RenderUtils.drawBoxOutline(event.getMatrices(), box5, this.outlineColor.getColor());
                  } else {
                     RenderUtils.drawBoxOutline(event.getMatrices(), box5, this.outlineColor.getColor(), this.outlineColorEnd.getColor());
                  }

                  if (++i19 >= 10) {
                     break label122;
                  }
               }

               do {
                  if (!this.dashedLine.getValue()) {
                     if (!this.gradient2.getValue()) {
                        RenderUtils.queueBoxOutline(event.getMatrices(), box5, this.outlineColor.getColor());
                     } else {
                        RenderUtils.queueBoxOutline(event.getMatrices(), box5, this.outlineColor.getColor(), this.outlineColorEnd.getColor());
                     }
                  } else if (!this.gradient2.getValue()) {
                     RenderUtils.drawBoxOutline(event.getMatrices(), box5, this.outlineColor.getColor());
                  } else {
                     RenderUtils.drawBoxOutline(event.getMatrices(), box5, this.outlineColor.getColor(), this.outlineColorEnd.getColor());
                  }
               } while (++i19 < 10);
            }

            if (this.particleEnable.getValue()) {
               int i20 = this.particleSize.getValue().intValue();
               double d = (Math.PI * 2) / i20;
               float f2 = this.radius.getValue().floatValue();
               DustParticleEffect dustParticleEffect = new DustParticleEffect(this.particleColor.getColor().getRGB(), this.scale.getValue().floatValue());

               for (int i21 = 0; i21 < i20; i21++) {
                  double d2 = i21 * d;
                  double d3 = f2 * Math.cos(d2);
                  double d4 = f2 * Math.sin(d2);
                  double d5 = entity.getX() + d3;
                  double d6 = entity.getZ() + d4;
                  mc.world.addParticle(dustParticleEffect, true, false, d5, entity.getY() + 0.1, d6, 0.0, this.speedY.getValue().floatValue(), 0.0);
               }
            }
         }
      }
   }

   @Override
   public void onEnable() {
      this.shieldBreakPending = false;
      this.killAuraTargetStates.clear();
      this.list.clear();
   }

   public Vec3d calculateAimPoint(Entity entity2) {
      return WorldUtils.clampToBox(mc.player.getEyePos(), entity2.getBoundingBox());
   }

   public Entity findTarget(double d) {
      Entity entity2 = null;
      Iterator iterator = mc.world.getEntities().iterator();

      while (iterator.hasNext()) {
         Entity entity3 = (Entity)iterator.next();
         if (this.isValidEntity(entity3)) {
            Vec3d vec = this.calculateAimPoint(entity3);
            if (!(mc.player.getEyePos().distanceTo(vec) > (this.extraRange.getValue() && this.list.contains(entity3) ? 6.1 : d))
               && (
                  mc.player.canSee(entity3)
                     || !(
                        mc.player.getEyePos().distanceTo(vec)
                           > (this.extraRange.getValue() && this.list.contains(entity3) ? 6.1 : this.wallRange.getValue().floatValue())
                     )
               )
               && TargetEntityFilter.isValidTarget(entity3)) {
               outerLoop3:
               while (true) {
                  entity2 = entity3;
                  double d2 = mc.player.getEyePos().distanceTo(vec);
                  double d3 = PlayerUtils.getTotalHealth(entity3);

                  while (iterator.hasNext()) {
                     entity3 = (Entity)iterator.next();
                     if (this.isValidEntity(entity3)) {
                        vec = this.calculateAimPoint(entity3);
                        if (!(mc.player.getEyePos().distanceTo(vec) > (this.extraRange.getValue() && this.list.contains(entity3) ? 6.1 : d))
                           && (
                              mc.player.canSee(entity3)
                                 || !(
                                    mc.player.getEyePos().distanceTo(vec)
                                       > (this.extraRange.getValue() && this.list.contains(entity3) ? 6.1 : this.wallRange.getValue().floatValue())
                                 )
                           )
                           && TargetEntityFilter.isValidTarget(entity3)) {
                           if (entity2 == null) {
                              continue outerLoop3;
                           }

                           if (this.armorLow.getValue() && entity3 instanceof PlayerEntity && PlayerUtils.hasLowArmorDurability((PlayerEntity)entity3, 10)) {
                              return entity3;
                           }

                           if (this.filter.getValue() == TargetFilter.HEALTH.name() && PlayerUtils.getTotalHealth(entity3) < d3) {
                              entity2 = entity3;
                              d3 = PlayerUtils.getTotalHealth(entity3);
                           } else if (this.filter.getValue() == TargetFilter.DISTANCE.name() && mc.player.getEyePos().distanceTo(vec) < d2) {
                              entity2 = entity3;
                              d2 = mc.player.getEyePos().distanceTo(vec);
                           }
                        }
                     }
                  }

                  return entity2;
               }
            }
         }
      }

      return entity2;
   }

   @Override
   public String getSuffix() {
      return entity == null ? "none" : entity.getName().getString();
   }

   public KillAura() {
      super("KillAura", "Automatically attacks entities if they meet specified requirements.", ModuleCategory.COMBAT);
      this.setDescription("杀戮光环");
   }

   public float getAttackCooldownFloat() {
      if (this.shieldBreakPending) {
         return 0.0F;
      } else {
         if (((PacketMine)GGBoyClient.moduleManager.getModule(PacketMine.class)).isEnabled()) {
            PacketMine packetMine = (PacketMine)GGBoyClient.moduleManager.getModule(PacketMine.class);
            if (PacketMine.rebreakTask != null) {
               ClientWorld world = mc.world;
               Class<PacketMine> classValue = PacketMine.class;
               PacketMine packetMine2 = (PacketMine)GGBoyClient.moduleManager.getModule(classValue);
               if (world.getBlockState(PacketMine.rebreakTask.pos).getBlock().asItem() != Items.AIR) {
                  return this.miningCooldown.getValue().floatValue();
               }
            }
         }

         return mc.player.getMainHandStack().getItem() == Items.TOTEM_OF_UNDYING
            ? this.miningCooldown.getValue().floatValue()
            : this.cooldown.getValue().floatValue();
      }
   }

   private boolean isValidEntity(Object obj) {
      if (this.ignorNamed.getValue() && ((Entity)obj).hasCustomName() && ((Entity)obj).getType() != EntityType.PLAYER) {
         return false;
      } else if (this.players.getValue() && ((Entity)obj).getType() == EntityType.PLAYER) {
         return true;
      } else if (this.hostiles.getValue() && ((Entity)obj).getType().getSpawnGroup() == SpawnGroup.MONSTER) {
         return !this.passives.getValue() && (Entity)obj instanceof EndermanEntity arg && !arg.isAngry()
            ? false
            : !(!this.passives.getValue() && (Entity)obj instanceof ZombifiedPiglinEntity zombifiedPiglinEntity) || zombifiedPiglinEntity.isAttacking();
      } else if (!this.animals.getValue()
         || ((Entity)obj).getType().getSpawnGroup() != SpawnGroup.CREATURE
            && ((Entity)obj).getType().getSpawnGroup() != SpawnGroup.WATER_CREATURE
            && ((Entity)obj).getType().getSpawnGroup() != SpawnGroup.WATER_AMBIENT
            && ((Entity)obj).getType().getSpawnGroup() != SpawnGroup.UNDERGROUND_WATER_CREATURE
            && ((Entity)obj).getType().getSpawnGroup() != SpawnGroup.AXOLOTLS) {
         if (this.ambient.getValue() && ((Entity)obj).getType().getSpawnGroup() == SpawnGroup.AMBIENT) {
            return true;
         } else if (this.invisibles.getValue() && ((Entity)obj).isInvisible()) {
            return true;
         } else if (this.boats.getValue() && (Entity)obj instanceof BoatEntity) {
            return true;
         } else if (this.armorStand.getValue() && (Entity)obj instanceof ArmorStandEntity) {
            return true;
         } else {
            return this.fireball.getValue() && (Entity)obj instanceof FireballEntity
               ? true
               : this.shulkerBullets.getValue() && ((Entity)obj).getType() == EntityType.SHULKER_BULLET;
         }
      } else {
         return true;
      }
   }

   @EventHandler(priority = 2)
   public void onClientTick(ClientTickEvent event) {
      if (this.isInWorld()) {
         if (!this.pauseOnUse.getValue()
            || this.onlyMainHand.getValue()
            || InventoryUtils.isHighHashSword(mc.player.getMainHandStack())
            || !mc.player.isUsingItem()
               && (
                  !mc.options.useKey.isPressed()
                     || mc.player.getMainHandStack().getItem().getComponents().get(DataComponentTypes.FOOD) == null
                        && mc.player.getOffHandStack().getItem().getComponents().get(DataComponentTypes.FOOD) == null
               )) {
            if (!this.pauseOnUse.getValue()
               || InventoryUtils.isHighHashSword(mc.player.getMainHandStack())
               || !this.onlyMainHand.getValue()
               || !mc.player.isUsingItem()
               || !mc.player.getActiveHand().equals(Hand.MAIN_HAND)) {
               if (this.weaponOnly.getValue() && !PlayerUtils.isHoldingWeapon(mc.player)) {
                  entity = null;
               } else {
                  if (PlayerUtils.isMoving()
                     || mc.player.isGliding()
                     || ((FlyOnFirstTime)GGBoyClient.moduleManager.getModule(FlyOnFirstTime.class)).isEnabled()
                        && ((FlyOnFirstTime)GGBoyClient.moduleManager.getModule(FlyOnFirstTime.class)).armorFly.getValue()) {
                     this.list.clear();
                  }

                  this.postAttackPending = false;
                  if (((AutoDrink)GGBoyClient.moduleManager.getModule(AutoDrink.class)).isEnabled()) {
                     if (((AutoDrink)GGBoyClient.moduleManager.getModule(AutoDrink.class)).shouldDrink()) {
                        return;
                     }

                     if (((AutoDrink)GGBoyClient.moduleManager.getModule(AutoDrink.class)).withKillAura.getValue()) {
                        boolean flag = true;

                        for (Entity entity2 : mc.world.getEntities()) {
                           if (entity2 instanceof RavagerEntity
                              || entity2 instanceof WitchEntity
                              || entity2 instanceof EvokerEntity
                              || entity2 instanceof VexEntity
                              || entity2 instanceof IllagerEntity) {
                              flag = false;
                              break;
                           }
                        }

                        for (StatusEffectInstance statusEffectInstance : mc.player.getStatusEffects()) {
                           if (statusEffectInstance.getEffectType() == StatusEffects.BAD_OMEN && mc.inGameHud.getBossBarHud().bossBars.isEmpty()) {
                              flag = false;
                              break;
                           }
                        }

                        if (flag) {
                           return;
                        }
                     }
                  }

                  entity = this.findTarget(this.range.getValue().floatValue());
                  if (entity == null) {
                     entity = this.findTarget(this.targetRange.getValue().floatValue());
                  } else if (this.shieldBreakPending && this.breakArmorDelayTicks < this.bADelay.getValue().intValue()) {
                     this.breakArmorDelayTicks++;
                  } else {
                     this.breakArmorDelayTicks = 0;

                     for (int i = 0; i < this.getAttackCooldownTicks(); i++) {
                        this.performAttack();
                     }
                  }
               }
            }
         }
      }
   }

   @Override
   public void onDisable() {
      this.killAuraTargetStates.clear();
   }
}
