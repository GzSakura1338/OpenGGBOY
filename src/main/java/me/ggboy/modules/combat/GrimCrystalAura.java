package me.ggboy.modules.combat;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import me.ggboy.GGBoyClient;
import me.ggboy.api.ducks.MutableVec3d;
import me.ggboy.api.ducks.RaycastContextAccess;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.events.impl.Render3DEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.modules.modes.SwingMode;
import me.ggboy.modules.movement.Blink;
import me.ggboy.modules.movement.FlyOnFirstTime;
import me.ggboy.modules.movement.FlyTrack;
import me.ggboy.modules.movement.HoleSnap;
import me.ggboy.render.RenderUtils;
import me.ggboy.render.color.ColorUtil;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.BooleanVisibility;
import me.ggboy.settings.ColorSetting;
import me.ggboy.settings.ModeSetting;
import me.ggboy.settings.NumberSetting;
import me.ggboy.utils.math.Stopwatch;
import me.ggboy.utils.player.AngleUtils;
import me.ggboy.utils.player.HotbarUtils;
import me.ggboy.utils.player.InventoryUtils;
import me.ggboy.utils.player.PlayerUtils;
import me.ggboy.utils.player.Rotation;
import me.ggboy.utils.world.DamageUtils;
import me.ggboy.utils.world.ExplosionDamage;
import me.ggboy.utils.world.MiningUtils;
import me.ggboy.utils.world.PendingCrystalPlacement;
import me.ggboy.utils.world.PlacementUtils;
import me.ggboy.utils.world.PreciseBlockPos;
import net.minecraft.block.Blocks;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos.Mutable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import net.minecraft.world.RaycastContext;
public class GrimCrystalAura extends Module {
   public NumberSetting targetRange = new NumberSetting("TargetRange", "目标距离.", 16.0F, 0.1F, 20.0F);
   public NumberSetting placeRange = new NumberSetting("PlaceRange", "放置距离.", 4.0F, 0.1F, 6.0F);
   public NumberSetting placeDelay = new NumberSetting("PlaceDelay", "放置延迟.", 0, 0, 1000);
   public ModeSetting placeSwing = new ModeSetting(
      "PlaceSwing", "放置挥手", SwingMode.All.name(), (String[])Arrays.stream(SwingMode.values()).map(Enum::name).toArray(String[]::new)
   );
   public NumberSetting breakRange = new NumberSetting("BreakRange", "敲击距离.", 4.0F, 0.0F, 6.0F);
   public NumberSetting breakWallsRange = new NumberSetting("BreakWallsRange", "敲击墙壁距离.", 4.5F, 0.0F, 6.0F);
   public NumberSetting minDamage = new NumberSetting("MinDamage", "对目标最小伤害.", 2.0F, 0.1F, 20.0F);
   public NumberSetting pCDamage = new NumberSetting("PCDamage", "地于此伤害优先使用活塞水晶.", 5.0F, 0.1F, 20.0F);
   public NumberSetting maxSelfDamage = new NumberSetting("MaxSelfDamage", "对自己最大伤害.", 5.0F, 0.1F, 20.0F);
   public BooleanSetting damageSync = new BooleanSetting("DamageSync", "伤害同步,确保每个激活的水晶都能造成伤害", false);
   public NumberSetting minSyncDamage = new NumberSetting("MinSyncDamage", "当伤害低于此数值时进行伤害同步计算", new BooleanVisibility(this.damageSync, true), 2.0F, 0.1F, 20.0F);
   public BooleanSetting faceFucker = new BooleanSetting("FaceFucker", "炸脸", false);
   public BooleanSetting faceDamageSync = new BooleanSetting("FaceDamageSync", "炸脸伤害同步", new BooleanVisibility(this.faceFucker, true), false);
   public NumberSetting syncTime = new NumberSetting("SyncTime", "炸脸伤害同步", new BooleanVisibility(this.faceDamageSync, true), 0, 0, 10);
   public NumberSetting faceFuckerHealth = new NumberSetting("FaceFuckerHealth", "目标低于这个血量开始炸脸.", new BooleanVisibility(this.faceFucker, true), 36.0F, 0.1F, 36.0F);
   public NumberSetting crystalAge = new NumberSetting("CrystalAge", "水晶过了tick数才会敲击.", 4, 0, 10);
   public BooleanSetting hitBoxFix = new BooleanSetting("HitBoxFix", "敲击最近点", false);
   public BooleanSetting predict = new BooleanSetting("Predict", "移动预测", false);
   public NumberSetting predictTick = new NumberSetting("PredictTick", "预测tick", new BooleanVisibility(this.predict, true), 4, 1, 20);
   public BooleanSetting pauseOnUse = new BooleanSetting("PauseOnUse", "吃东西时暂停", true);
   public BooleanSetting onlyMainHand = new BooleanSetting("OnlyMainHand", "只有主手吃东西时才暂停", new BooleanVisibility(this.pauseOnUse, true), true);
   public BooleanSetting antiSuicide = new BooleanSetting("AntiSuicide", "防自杀", true);
   public NumberSetting health = new NumberSetting("Health", "如果敲击/放置水晶造成的伤害会使你血量低于设定值 就不会敲击/放置.", new BooleanVisibility(this.antiSuicide, true), 5, 0.0F, 20);
   public BooleanSetting placeAfterBreak = new BooleanSetting("PlaceAfterBreak", "敲击后放置", true);
   public BooleanSetting searchBest = new BooleanSetting("SearchBest", "敲击后坐标搜索再放置", new BooleanVisibility(this.placeAfterBreak, true), false);
   public NumberSetting limitRange = new NumberSetting("LimitRange", "水晶与目标在这个距离内就会进行敲击后放置.", new BooleanVisibility(this.placeAfterBreak, true), 3.0F, 1.0F, 6.0F);
   public BooleanSetting render = new BooleanSetting("Render", "渲染", true);
   public NumberSetting sliderSpeed = new NumberSetting("SliderSpeed", "平移速度", new BooleanVisibility(this.render, true), 0.2, 0.01, 1);
   public ColorSetting fillColor = new ColorSetting("FillColor", "面颜色", new BooleanVisibility(this.render, true), ColorUtil.getLightBlue40());
   public ColorSetting outlineColor = new ColorSetting("OutlineColor", "方框颜色", new BooleanVisibility(this.render, true), ColorUtil.getLightBlue120());
   public List<EndCrystalEntity> crystals = new ArrayList<>();
   public List<PlayerEntity> players = new ArrayList<>();
   private Stopwatch stopwatch = new Stopwatch();
   private RaycastContext raycastContext;
   private final Mutable pos = new Mutable();
   private final Vec3d vec = new Vec3d(0.0, 0.0, 0.0);
   public HashMap<PlayerEntity, Long> map = new HashMap<>();
   public PendingCrystalPlacement pendingCrystalPlacement = null;
   public Vec3d lastAimVec = null;
   public Stopwatch attackTimer = new Stopwatch();

   public Direction getClosestFace(BlockPos pos) {
      Vec3d eyePos = mc.player.getEyePos();
      Direction[] values = Direction.values();
      int i = values.length;
      int i2 = 0;
      if (i2 < i) {
         Direction direction = values[i2];
         Vec3d toCenterPos = pos.offset(direction).toCenterPos();
         double d = PlayerUtils.distance(eyePos.x, eyePos.y, eyePos.z, toCenterPos.x, toCenterPos.y, toCenterPos.z);

         outerLoop:
         while (true) {
            Double doubleValue = d;
            Direction direction2 = direction;

            while (++i2 < i) {
               direction = values[i2];
               toCenterPos = pos.offset(direction).toCenterPos();
               d = PlayerUtils.distance(eyePos.x, eyePos.y, eyePos.z, toCenterPos.x, toCenterPos.y, toCenterPos.z);
               if (doubleValue == null) {
                  continue outerLoop;
               }

               if (d < doubleValue) {
                  doubleValue = d;
                  direction2 = direction;
               }
            }

            if (direction2 != null) {
               return direction2;
            }
            break;
         }
      }

      return mc.player.getHorizontalFacing().getOpposite();
   }

   public boolean isCrystalBase(BlockPos pos) {
      return mc.world.getBlockState(pos).getBlock() == Blocks.BEDROCK || mc.world.getBlockState(pos).getBlock() == Blocks.OBSIDIAN;
   }

   public float calculatePlaceDamage(PlayerEntity player, BlockPos pos, BlockPos pos2) {
      return DamageUtils.getPredictedCrystalDamage(
         player,
         new Vec3d(pos.toCenterPos().getX(), pos.getY(), pos.toCenterPos().getZ()),
         this.predict.getValue(),
         this.predictTick.getValue().intValue(),
         pos2
      );
   }

   @EventHandler
   public void onRender3D(Render3DEvent event) {
      if (this.isInWorld()) {
         if (this.pendingCrystalPlacement != null
            && mc.world.getBlockState(this.pendingCrystalPlacement.pos).getBlock() != Blocks.BEDROCK
            && mc.world.getBlockState(this.pendingCrystalPlacement.pos).getBlock() != Blocks.OBSIDIAN) {
            this.pendingCrystalPlacement = null;
         } else {
            if (this.render.getValue() && this.pendingCrystalPlacement != null) {
               if (this.pendingCrystalPlacement.stopwatch.hasPassed(800L)) {
                  this.pendingCrystalPlacement = null;
                  this.lastAimVec = null;
                  this.attackTimer.reset();
                  return;
               }

               if (this.lastAimVec == null) {
                  this.lastAimVec = new Vec3d(this.pendingCrystalPlacement.pos.getX(), this.pendingCrystalPlacement.pos.getY(), this.pendingCrystalPlacement.pos.getZ());
                  this.attackTimer.reset();
                  RenderUtils.queueFilledBox(
                     event.getMatrices(),
                     new Box(this.lastAimVec.x, this.lastAimVec.y, this.lastAimVec.z, this.lastAimVec.x + 1.0, this.lastAimVec.y + 1.0, this.lastAimVec.z + 1.0),
                     this.fillColor.getColor()
                  );
                  int i = 0;

                  do {
                     RenderUtils.queueBoxOutline(
                        event.getMatrices(),
                        new Box(this.lastAimVec.x, this.lastAimVec.y, this.lastAimVec.z, this.lastAimVec.x + 1.0, this.lastAimVec.y + 1.0, this.lastAimVec.z + 1.0),
                        this.outlineColor.getColor()
                     );
                  } while (++i < 20);

                  return;
               }

               if (this.lastAimVec != null
                  && this.lastAimVec.x == this.pendingCrystalPlacement.pos.getX()
                  && this.lastAimVec.y == this.pendingCrystalPlacement.pos.getY()
                  && this.lastAimVec.z == this.pendingCrystalPlacement.pos.getZ()) {
                  double d = this.pendingCrystalPlacement.stopwatch.getElapsedMillis() / 800.0;
                  if (d > 1.0) {
                     d = 1.0;
                  }

                  this.attackTimer.reset();
                  RenderUtils.queueFilledBox(
                     event.getMatrices(),
                     new Box(this.lastAimVec.x, this.lastAimVec.y, this.lastAimVec.z, this.lastAimVec.x + 1.0, this.lastAimVec.y + 1.0, this.lastAimVec.z + 1.0),
                     new java.awt.Color(
                        this.fillColor.getColor().getRed(),
                        this.fillColor.getColor().getGreen(),
                        this.fillColor.getColor().getBlue(),
                        (int)(this.fillColor.getColor().getAlpha() * (1.0 - d))
                     )
                  );
                  int i2 = 0;

                  do {
                     RenderUtils.queueBoxOutline(
                        event.getMatrices(),
                        new Box(this.lastAimVec.x, this.lastAimVec.y, this.lastAimVec.z, this.lastAimVec.x + 1.0, this.lastAimVec.y + 1.0, this.lastAimVec.z + 1.0),
                        new java.awt.Color(
                           this.outlineColor.getColor().getRed(),
                           this.outlineColor.getColor().getGreen(),
                           this.outlineColor.getColor().getBlue(),
                           (int)(this.outlineColor.getColor().getAlpha() * (1.0 - d))
                        )
                     );
                  } while (++i2 < 20);

                  return;
               }

               if (this.lastAimVec != null && !this.lastAimVec.equals(this.pendingCrystalPlacement.pos)) {
                  long l = this.attackTimer.getElapsedMillis();
                  if (l >= 150L) {
                     l = 150L;
                  }

                  double d2 = stepTowards(
                     this.lastAimVec.x,
                     this.pendingCrystalPlacement.basePos.getX() + (this.pendingCrystalPlacement.pos.getX() - this.pendingCrystalPlacement.basePos.getX()) * l / 150L,
                     this.sliderSpeed.getValue().doubleValue()
                  );
                  double d3 = stepTowards(
                     this.lastAimVec.y,
                     this.pendingCrystalPlacement.basePos.getY() + (this.pendingCrystalPlacement.pos.getY() - this.pendingCrystalPlacement.basePos.getY()) * l / 150L,
                     this.sliderSpeed.getValue().doubleValue()
                  );
                  double d4 = stepTowards(
                     this.lastAimVec.z,
                     this.pendingCrystalPlacement.basePos.getZ() + (this.pendingCrystalPlacement.pos.getZ() - this.pendingCrystalPlacement.basePos.getZ()) * l / 150L,
                     this.sliderSpeed.getValue().doubleValue()
                  );
                  Box box = new Box(d2, d3, d4, d2 + 1.0, d3 + 1.0, d4 + 1.0);
                  RenderUtils.queueFilledBox(event.getMatrices(), box, this.fillColor.getColor());
                  int i3 = 0;

                  do {
                     RenderUtils.queueBoxOutline(event.getMatrices(), box, this.outlineColor.getColor());
                  } while (++i3 < 20);

                  this.lastAimVec = new Vec3d(d2, d3, d4);
                  return;
               }
            }
         }
      }
   }

   public GrimCrystalAura() {
      super("GrimCrystalAura", "Grim水晶光环", ModuleCategory.COMBAT);
      this.setDescription("Grim水晶光环");
   }

   public void trackPendingPlacement(BlockPos pos, int i) {
      if (pos != null && i != -1) {
         if (this.pendingCrystalPlacement == null) {
            this.pendingCrystalPlacement = new PendingCrystalPlacement(this, pos, pos, new Stopwatch());
         } else if (this.pendingCrystalPlacement.pos.equals(pos)) {
            this.pendingCrystalPlacement.stopwatch.reset();
         } else {
            this.pendingCrystalPlacement = new PendingCrystalPlacement(this, pos, this.pendingCrystalPlacement.pos, new Stopwatch());
         }

         Direction direction = this.getClosestFace(pos);
         int i2 = mc.player.getInventory().selectedSlot;
         if (i2 != i) {
            InventoryUtils.selectHotbarSlot(i);
            PlacementUtils.interactBlock(pos, direction, true, Hand.MAIN_HAND, SwingMode.valueOf(this.placeSwing.getValue()));
            InventoryUtils.selectHotbarSlot(i2);
         } else {
            PlacementUtils.interactBlock(pos, direction, true, Hand.MAIN_HAND, SwingMode.valueOf(this.placeSwing.getValue()));
         }
      }
   }

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      if (this.isInWorld()) {
         if (!mc.player.isDead()) {
            if (!((Blink)GGBoyClient.moduleManager.getModule(Blink.class)).isEnabled()) {
               if (!((HeadFucker)GGBoyClient.moduleManager.getModule(HeadFucker.class)).isEnabled()) {
                  if (!((HoleSnap)GGBoyClient.moduleManager.getModule(HoleSnap.class)).isEnabled() || PlayerUtils.isSurrounded(mc.player)) {
                     if (!((FlyTrack)GGBoyClient.moduleManager.getModule(FlyTrack.class)).isEnabled()
                        || !mc.options.backKey.isPressed()
                        || !mc.player.isGliding()) {
                        if (!((FlyOnFirstTime)GGBoyClient.moduleManager.getModule(FlyOnFirstTime.class)).isEnabled()
                           || !((FlyOnFirstTime)GGBoyClient.moduleManager.getModule(FlyOnFirstTime.class)).armorFly.getValue()
                           || !PlayerUtils.isInSolidBlock(mc.player)) {
                           if (!this.pauseOnUse.getValue()
                              || this.onlyMainHand.getValue()
                              || !mc.player.isUsingItem()
                                 && (
                                    !mc.options.useKey.isPressed()
                                       || mc.player.getMainHandStack().getItem().getComponents().get(DataComponentTypes.FOOD) == null
                                 )
                                 && mc.player.getOffHandStack().getItem().getComponents().get(DataComponentTypes.FOOD) == null) {
                              if (!this.pauseOnUse.getValue()
                                 || !this.onlyMainHand.getValue()
                                 || !mc.player.isUsingItem()
                                 || !mc.player.getActiveHand().equals(Hand.MAIN_HAND)) {
                                 this.crystals.clear();
                                 this.players.clear();

                                 for (Entity entity : mc.world.getEntities()) {
                                    if (entity instanceof EndCrystalEntity && !this.isOutOfBreakRange(entity.getPos(), entity.getBlockPos())) {
                                       this.crystals.add((EndCrystalEntity)entity);
                                    }

                                    if (entity instanceof PlayerEntity
                                       && !GGBoyClient.friendManager.isFriend(entity.getName().getString())
                                       && !mc.player.equals(entity)
                                       && PlayerUtils.distanceTo(entity.getBlockPos()) <= this.targetRange.getValue().doubleValue()
                                       && !((PlayerEntity)entity).isDead()) {
                                       this.players.add((PlayerEntity)entity);
                                    }
                                 }

                                 this.players.sort(Comparator.comparingDouble(arg -> PlayerUtils.distanceTo(arg)));
                                 if (this.players.size() != 0) {
                                    if (this.crystals.size() > 0) {
                                       for (EndCrystalEntity endCrystalEntity : this.crystals) {
                                          for (PlayerEntity player : this.players) {
                                             float f = this.calculateCrystalDamage(player, endCrystalEntity);
                                             float f2 = this.calculateCrystalDamage(mc.player, endCrystalEntity);
                                             if (f >= this.minDamage.getValue().floatValue()
                                                && f2 <= this.maxSelfDamage.getValue().floatValue()
                                                && f > 0.5) {
                                                if ((
                                                      !this.antiSuicide.getValue()
                                                         || !(f2 > 0.5)
                                                         || !(f2 >= mc.player.getHealth())
                                                            && !(mc.player.getHealth() - f2 <= this.health.getValue().floatValue())
                                                   )
                                                   && (
                                                      !this.damageSync.getValue()
                                                         || !(f <= this.minSyncDamage.getValue().floatValue())
                                                         || player.hurtTime < 1
                                                   )
                                                   && (
                                                      !(f < this.pCDamage.getValue().floatValue())
                                                         || !((PistonCrystal)GGBoyClient.moduleManager.getModule(PistonCrystal.class)).isEnabled()
                                                         || !((PistonCrystal)GGBoyClient.moduleManager.getModule(PistonCrystal.class)).checkMaterialAndPrepare(player)
                                                   )) {
                                                   if (endCrystalEntity.age >= this.crystalAge.getValue().intValue()) {
                                                      this.attackCrystal(endCrystalEntity, player);
                                                      if (!this.map.containsKey(player)) {
                                                         this.map.clear();
                                                      }

                                                      this.map.put(player, System.currentTimeMillis());
                                                      if (this.pendingCrystalPlacement == null) {
                                                         this.pendingCrystalPlacement = new PendingCrystalPlacement(
                                                            this, endCrystalEntity.getBlockPos().down(), endCrystalEntity.getBlockPos().down(), new Stopwatch()
                                                         );
                                                      } else if (this.pendingCrystalPlacement.pos.equals(endCrystalEntity.getBlockPos().down())) {
                                                         this.pendingCrystalPlacement.stopwatch.reset();
                                                      } else {
                                                         this.pendingCrystalPlacement = new PendingCrystalPlacement(
                                                            this, endCrystalEntity.getBlockPos().down(), this.pendingCrystalPlacement.pos, new Stopwatch()
                                                         );
                                                      }
                                                   }

                                                   return;
                                                }
                                             } else {
                                                if (((PistonCrystal)GGBoyClient.moduleManager.getModule(PistonCrystal.class)).isEnabled()
                                                   && ((PistonCrystal)GGBoyClient.moduleManager.getModule(PistonCrystal.class)).checkMaterialAndPrepare(player)) {
                                                   return;
                                                }

                                                if (this.faceFucker.getValue()
                                                   && player.getHealth() <= this.faceFuckerHealth.getValue().floatValue()
                                                   && endCrystalEntity.getBlockPos().getY()
                                                      == (player.getPose() == EntityPose.SWIMMING ? player.getBlockPos().getY() : player.getBlockPos().up().getY())
                                                   && PlayerUtils.distanceBetweenBlocks(endCrystalEntity.getBlockPos(), player.getBlockPos()) <= 3.0
                                                   && f2 <= this.maxSelfDamage.getValue().floatValue()
                                                   && f > 0.5) {
                                                   if (this.faceDamageSync.getValue() && player.hurtTime > this.syncTime.getValue().intValue()) {
                                                      return;
                                                   }

                                                   if (!this.antiSuicide.getValue()
                                                      || !(f2 > 0.5)
                                                      || !(f2 >= mc.player.getHealth())
                                                         && !(mc.player.getHealth() - f2 <= this.health.getValue().floatValue())) {
                                                      if (endCrystalEntity.age >= this.crystalAge.getValue().intValue()) {
                                                         this.attackCrystal(endCrystalEntity, player);
                                                         if (!this.map.containsKey(player)) {
                                                            this.map.clear();
                                                         }

                                                         this.map.put(player, System.currentTimeMillis());
                                                         if (this.pendingCrystalPlacement == null) {
                                                            this.pendingCrystalPlacement = new PendingCrystalPlacement(
                                                               this, endCrystalEntity.getBlockPos().down(), endCrystalEntity.getBlockPos().down(), new Stopwatch()
                                                            );
                                                         } else if (this.pendingCrystalPlacement.pos.equals(endCrystalEntity.getBlockPos().down())) {
                                                            this.pendingCrystalPlacement.stopwatch.reset();
                                                         } else {
                                                            this.pendingCrystalPlacement = new PendingCrystalPlacement(
                                                               this, endCrystalEntity.getBlockPos().down(), this.pendingCrystalPlacement.pos, new Stopwatch()
                                                            );
                                                         }
                                                      }

                                                      return;
                                                   }
                                                }
                                             }
                                          }
                                       }
                                    }

                                    int i = HotbarUtils.findLastHotbarItemSlot(Items.END_CRYSTAL);
                                    if (i != -1) {
                                       if (this.stopwatch.hasElapsed(this.placeDelay.getValue().intValue())) {
                                          int i2 = HotbarUtils.findLastHotbarItemSlot(Items.OBSIDIAN);
                                          if (i2 == -1) {
                                             List findCrystalPositionsInRange2 = this.findCrystalPositionsInRange();
                                             label415:
                                             if (findCrystalPositionsInRange2.size() > 0) {
                                                BlockPos pos = (BlockPos)findCrystalPositionsInRange2.get(0);
                                                float f3 = 0.0F;
                                                PlayerEntity player2 = null;
                                                Iterator iterator = findCrystalPositionsInRange2.iterator();

                                                outerLoop2:
                                                while (true) {
                                                   if (!iterator.hasNext()) {
                                                      if (!(0.0F >= this.minDamage.getValue().floatValue())) {
                                                         break label415;
                                                      }
                                                      break;
                                                   }

                                                   BlockPos pos2 = (BlockPos)iterator.next();
                                                   Iterator iterator2 = this.players.iterator();

                                                   while (iterator2.hasNext()) {
                                                      PlayerEntity player3 = (PlayerEntity)iterator2.next();
                                                      this.pos.set(pos2.up()).move(0, -1, 0);
                                                      float f4 = this.calculatePlaceDamage(player3, pos2.up(), this.pos);
                                                      float f5 = this.calculatePlaceDamage(mc.player, pos2.up(), this.pos);
                                                      if ((
                                                            !this.antiSuicide.getValue()
                                                               || !(f5 > 0.5)
                                                               || !(f5 >= mc.player.getHealth())
                                                                  && !(mc.player.getHealth() - f5 <= this.health.getValue().floatValue())
                                                         )
                                                         && (
                                                            !this.damageSync.getValue()
                                                               || !(f4 <= this.minSyncDamage.getValue().floatValue())
                                                               || player3.hurtTime < 1
                                                         )
                                                         && f4 >= 0.0F
                                                         && f5 <= this.maxSelfDamage.getValue().floatValue()) {
                                                         while (true) {
                                                            f3 = f4;
                                                            pos = pos2;
                                                            player2 = player3;

                                                            do {
                                                               while (!iterator2.hasNext()) {
                                                                  if (!iterator.hasNext()) {
                                                                     if (!(f3 >= this.minDamage.getValue().floatValue())) {
                                                                        if (player3 != null
                                                                           && this.faceFucker.getValue()
                                                                           && player3.getHealth() <= this.faceFuckerHealth.getValue().floatValue()
                                                                           && pos.getY()
                                                                              == (
                                                                                 player3.getPose() == EntityPose.SWIMMING
                                                                                    ? player3.getBlockPos().getY() - 1
                                                                                    : player3.getBlockPos().getY()
                                                                              )
                                                                           && PlayerUtils.distanceBetweenBlocks(pos, player3.getBlockPos()) <= 3.0
                                                                           && f3 > 0.5
                                                                           && (
                                                                              !((PistonCrystal)GGBoyClient.moduleManager.getModule(PistonCrystal.class))
                                                                                    .isEnabled()
                                                                                 || !((PistonCrystal)GGBoyClient.moduleManager.getModule(PistonCrystal.class))
                                                                                    .checkMaterialAndPrepare(player3)
                                                                           )) {
                                                                           this.trackPendingPlacement(pos, i);
                                                                        }
                                                                        break label415;
                                                                     }
                                                                     break outerLoop2;
                                                                  }

                                                                  pos2 = (BlockPos)iterator.next();
                                                                  iterator2 = this.players.iterator();
                                                               }

                                                               player3 = (PlayerEntity)iterator2.next();
                                                               this.pos.set(pos2.up()).move(0, -1, 0);
                                                               f4 = this.calculatePlaceDamage(player3, pos2.up(), this.pos);
                                                               f5 = this.calculatePlaceDamage(mc.player, pos2.up(), this.pos);
                                                            } while (
                                                               this.antiSuicide.getValue()
                                                                     && f5 > 0.5
                                                                     && (
                                                                        f5 >= mc.player.getHealth()
                                                                           || mc.player.getHealth() - f5 <= this.health.getValue().floatValue()
                                                                     )
                                                                  || this.damageSync.getValue()
                                                                     && f4 <= this.minSyncDamage.getValue().floatValue()
                                                                     && player3.hurtTime >= 1
                                                                  || !(f4 >= f3)
                                                                  || !(f5 <= this.maxSelfDamage.getValue().floatValue())
                                                            );
                                                         }
                                                      }
                                                   }
                                                }

                                                if (f3 < this.pCDamage.getValue().floatValue()
                                                   && ((PistonCrystal)GGBoyClient.moduleManager.getModule(PistonCrystal.class)).isEnabled()
                                                   && ((PistonCrystal)GGBoyClient.moduleManager.getModule(PistonCrystal.class)).checkMaterialAndPrepare(player2)) {
                                                   return;
                                                }

                                                this.trackPendingPlacement(pos, i);
                                                this.stopwatch.reset();
                                             }
                                          }

                                          if (i2 != -1) {
                                             List findPlaceablePositions2 = this.findPlaceablePositions();
                                             if (findPlaceablePositions2.size() > 0) {
                                                BlockPos pos3 = (BlockPos)findPlaceablePositions2.get(0);
                                                float f6 = 0.0F;
                                                PlayerEntity player4 = null;
                                                Iterator iterator3 = findPlaceablePositions2.iterator();

                                                outerLoop3:
                                                while (true) {
                                                   if (!iterator3.hasNext()) {
                                                      if (!(0.0F >= this.minDamage.getValue().floatValue())) {
                                                         return;
                                                      }
                                                      break;
                                                   }

                                                   BlockPos pos4 = (BlockPos)iterator3.next();
                                                   Iterator iterator4 = this.players.iterator();

                                                   while (iterator4.hasNext()) {
                                                      PlayerEntity player5 = (PlayerEntity)iterator4.next();
                                                      this.pos.set(pos4).move(0, -1, 0);
                                                      float f7 = this.calculatePlaceDamage(player5, pos4, this.pos);
                                                      float f8 = this.calculatePlaceDamage(mc.player, pos4, this.pos);
                                                      if ((
                                                            !this.antiSuicide.getValue()
                                                               || !(f8 > 0.5)
                                                               || !(f8 >= mc.player.getHealth())
                                                                  && !(mc.player.getHealth() - f8 <= this.health.getValue().floatValue())
                                                         )
                                                         && (
                                                            !this.damageSync.getValue()
                                                               || !(f7 <= this.minSyncDamage.getValue().floatValue())
                                                               || player5.hurtTime < 1
                                                         )
                                                         && f7 >= 0.0F
                                                         && f8 <= this.maxSelfDamage.getValue().floatValue()
                                                         && !PlacementUtils.hasAnyEntityAt(pos4)
                                                         && pos4.getY() <= player5.getBlockPos().up().getY()) {
                                                         while (true) {
                                                            f6 = f7;
                                                            pos3 = pos4;
                                                            player4 = player5;

                                                            do {
                                                               while (!iterator4.hasNext()) {
                                                                  if (!iterator3.hasNext()) {
                                                                     if (!(f6 >= this.minDamage.getValue().floatValue())) {
                                                                        if (player5 != null
                                                                           && this.faceFucker.getValue()
                                                                           && player5.getHealth() <= this.faceFuckerHealth.getValue().floatValue()
                                                                           && pos3.getY()
                                                                              == (
                                                                                 player5.getPose() == EntityPose.SWIMMING
                                                                                    ? player5.getBlockPos().getY()
                                                                                    : player5.getBlockPos().up().getY()
                                                                              )
                                                                           && PlayerUtils.distanceBetweenBlocks(pos3, player5.getBlockPos()) <= 3.0
                                                                           && f6 > 0.5
                                                                           && (
                                                                              !((PistonCrystal)GGBoyClient.moduleManager.getModule(PistonCrystal.class))
                                                                                    .isEnabled()
                                                                                 || !((PistonCrystal)GGBoyClient.moduleManager.getModule(PistonCrystal.class))
                                                                                    .checkMaterialAndPrepare(player5)
                                                                           )) {
                                                                           if (mc.world.getBlockState(pos3.down()).getBlock().asItem() == Items.AIR) {
                                                                              int i3 = mc.player.getInventory().selectedSlot;
                                                                              if (i3 != i2) {
                                                                                 InventoryUtils.selectHotbarSlot(i2);
                                                                                 PlacementUtils.canPlaceAt(pos3.down());
                                                                                 InventoryUtils.selectHotbarSlot(i3);
                                                                              } else {
                                                                                 PlacementUtils.canPlaceAt(pos3.down());
                                                                              }
                                                                           }

                                                                           this.trackPendingPlacement(pos3.down(), i);
                                                                           this.stopwatch.reset();
                                                                        }

                                                                        return;
                                                                     }
                                                                     break outerLoop3;
                                                                  }

                                                                  pos4 = (BlockPos)iterator3.next();
                                                                  iterator4 = this.players.iterator();
                                                               }

                                                               player5 = (PlayerEntity)iterator4.next();
                                                               this.pos.set(pos4).move(0, -1, 0);
                                                               f7 = this.calculatePlaceDamage(player5, pos4, this.pos);
                                                               f8 = this.calculatePlaceDamage(mc.player, pos4, this.pos);
                                                            } while (
                                                               this.antiSuicide.getValue()
                                                                     && f8 > 0.5
                                                                     && (
                                                                        f8 >= mc.player.getHealth()
                                                                           || mc.player.getHealth() - f8 <= this.health.getValue().floatValue()
                                                                     )
                                                                  || this.damageSync.getValue()
                                                                     && f7 <= this.minSyncDamage.getValue().floatValue()
                                                                     && player5.hurtTime >= 1
                                                                  || !(f7 >= f6)
                                                                  || !(f8 <= this.maxSelfDamage.getValue().floatValue())
                                                                  || PlacementUtils.hasAnyEntityAt(pos4)
                                                                  || pos4.getY() > player5.getBlockPos().up().getY()
                                                            );
                                                         }
                                                      }
                                                   }
                                                }

                                                if (f6 < this.pCDamage.getValue().floatValue()
                                                   && ((PistonCrystal)GGBoyClient.moduleManager.getModule(PistonCrystal.class)).isEnabled()
                                                   && ((PistonCrystal)GGBoyClient.moduleManager.getModule(PistonCrystal.class)).checkMaterialAndPrepare(player4)) {
                                                   return;
                                                }

                                                if (mc.world.getBlockState(pos3.down()).getBlock().asItem() == Items.AIR) {
                                                   int i4 = mc.player.getInventory().selectedSlot;
                                                   int i5 = mc.player.getInventory().selectedSlot;
                                                   if (i5 != i2) {
                                                      InventoryUtils.selectHotbarSlot(i2);
                                                      PlacementUtils.canPlaceAt(pos3.down());
                                                      InventoryUtils.selectHotbarSlot(i5);
                                                   } else {
                                                      PlacementUtils.canPlaceAt(pos3.down());
                                                   }
                                                }

                                                this.trackPendingPlacement(pos3.down(), i);
                                                this.stopwatch.reset();
                                             }
                                          }
                                       }
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public float calculateCrystalDamage(PlayerEntity player, EndCrystalEntity endCrystalEntity) {
      return ExplosionDamage.getCrystalDamage(player, null, endCrystalEntity, true);
   }

   @Override
   public void onEnable() {
      if (mc.world != null && mc.player != null) {
         this.raycastContext = new RaycastContext(new Vec3d(0.0, 0.0, 0.0), new Vec3d(0.0, 0.0, 0.0), ShapeType.COLLIDER, FluidHandling.NONE, mc.player);
         this.stopwatch.reset();
         this.pendingCrystalPlacement = null;
         this.lastAimVec = null;
         this.map.clear();
      } else {
         this.setEnabled(false);
      }
   }

   private boolean isOutOfBreakRange(Object obj, Object obj2) {
      ((MutableVec3d)this.vec)
         .set(mc.player.getPos().x, mc.player.getPos().y + mc.player.getEyeHeight(mc.player.getPose()), mc.player.getPos().z);
      ((RaycastContextAccess)this.raycastContext).set(this.vec, (Vec3d)obj, ShapeType.COLLIDER, FluidHandling.NONE, mc.player);
      BlockHitResult hitResult = mc.world.raycast(this.raycastContext);
      return hitResult != null && hitResult.getBlockPos().equals((BlockPos)obj2)
         ? !PlayerUtils.isVecWithinRange((Vec3d)obj, this.breakRange.getValue().doubleValue())
         : !PlayerUtils.isVecWithinRange((Vec3d)obj, this.breakWallsRange.getValue().doubleValue());
   }

   public List findPlaceablePositions() {
      float f = this.placeRange.getValue().floatValue();
      ArrayList list = new ArrayList();
      Vec3d eyePos = mc.player.getEyePos();

      for (double d = eyePos.getX() - f; d < eyePos.getX() + f; d++) {
         for (double d2 = eyePos.getZ() - f; d2 < eyePos.getZ() + f; d2++) {
            for (double d3 = eyePos.getY() - f; d3 < eyePos.getY() + f; d3++) {
               PreciseBlockPos preciseBlockPos = new PreciseBlockPos(d, d3, d2);
               if (!(preciseBlockPos.toCenterPos().distanceTo(eyePos) > f)
                  && !list.contains(preciseBlockPos)
                  && (mc.world.getBlockState(preciseBlockPos).getBlock() == Blocks.AIR || mc.world.getBlockState(preciseBlockPos).getBlock() == Blocks.VOID_AIR)
                  && (
                     mc.world.getBlockState(preciseBlockPos.down()).getBlock().asItem() == Items.AIR
                           && PlacementUtils.hasPlaceDirection(preciseBlockPos.down(), true)
                           && MiningUtils.canPlaceObsidian(preciseBlockPos.down())
                        || this.isCrystalBase(preciseBlockPos.down())
                  )
                  && !this.isOutOfBreakRange(new Vec3d(preciseBlockPos.toCenterPos().getX(), preciseBlockPos.getY(), preciseBlockPos.toCenterPos().getZ()), preciseBlockPos)) {
                  list.add(preciseBlockPos);
               }
            }
         }
      }

      return list;
   }

   @Override
   public String getSuffix() {
      HashMap map = this.map;
      if (map.size() > 0 && System.currentTimeMillis() - (Long)map.get(map.keySet().stream().findFirst().get()) > 2000L) {
         this.map.clear();
         return "";
      } else {
         Set keySet = map.keySet();
         return keySet.size() <= 0 ? "" : ((PlayerEntity)keySet.iterator().next()).getName().getString();
      }
   }

   public void attackCrystal(EndCrystalEntity endCrystalEntity, PlayerEntity player) {
      if (endCrystalEntity != null) {
         BlockPos blockPos = endCrystalEntity.getBlockPos();
         if (this.hitBoxFix.getValue()) {
            Vec3d vec = PlacementUtils.clampToBox(mc.player.getEyePos(), endCrystalEntity.getBoundingBox());
            GGBoyClient.rotationPacketSender.sendRotation(new Rotation((float)AngleUtils.getYawTo(vec), (float)AngleUtils.getPitchTo(vec)).setPriority(10));
         } else {
            GGBoyClient.rotationPacketSender.sendRotation(new Rotation((float)AngleUtils.getYawTo(blockPos), (float)AngleUtils.getPitchTo(blockPos)).setPriority(10));
         }

         mc.player.networkHandler.sendPacket(PlayerInteractEntityC2SPacket.attack(endCrystalEntity, mc.player.isSneaking()));
         PlayerUtils.swingHand(Hand.MAIN_HAND, SwingMode.All);
         GGBoyClient.rotationPacketSender.syncRotation();
         int i = HotbarUtils.findLastHotbarItemSlot(Items.END_CRYSTAL);
         if (player != null
            && this.placeAfterBreak.getValue()
            && PlayerUtils.distanceBetweenBlocks(endCrystalEntity.getBlockPos(), player.getBlockPos()) <= this.limitRange.getValue().doubleValue()
            && blockPos.getY() <= player.getBlockPos().up().getY()) {
            if (blockPos.getY() > player.getBlockPos().getY() && !PlayerUtils.isSurrounded(player)) {
               List findCrystalPositionsInRange2 = this.findCrystalPositionsInRange();
               if (!findCrystalPositionsInRange2.contains(endCrystalEntity.getBlockPos().down()) && this.isCrystalBase(endCrystalEntity.getBlockPos().down())) {
                  findCrystalPositionsInRange2.add(endCrystalEntity.getBlockPos().down());
               }

               if (findCrystalPositionsInRange2.size() > 0) {
                  BlockPos pos = (BlockPos)findCrystalPositionsInRange2.get(0);
                  float f = 0.0F;

                  for (BlockPos pos2 : (Iterable<BlockPos>) (findCrystalPositionsInRange2)) {
                     this.pos.set(pos2.up()).move(0, -1, 0);
                     float f2 = this.calculatePlaceDamage(player, pos2.up(), this.pos);
                     float f3 = this.calculatePlaceDamage(mc.player, pos2.up(), this.pos);
                     if ((
                           !this.antiSuicide.getValue()
                              || !(f3 > 0.5)
                              || !(f3 >= mc.player.getHealth()) && !(mc.player.getHealth() - f3 <= this.health.getValue().floatValue())
                        )
                        && f2 >= f
                        && f3 <= this.maxSelfDamage.getValue().doubleValue()) {
                        f = f2;
                        pos = pos2;
                     }
                  }

                  if (f >= this.minDamage.getValue().doubleValue()) {
                     if (f < this.pCDamage.getValue().floatValue()
                        && ((PistonCrystal)GGBoyClient.moduleManager.getModule(PistonCrystal.class)).isEnabled()
                        && ((PistonCrystal)GGBoyClient.moduleManager.getModule(PistonCrystal.class)).checkMaterialAndPrepare(null)) {
                        return;
                     }

                     this.trackPendingPlacement(pos, i);
                     this.stopwatch.reset();
                  }
               }
            } else {
               if (blockPos.getZ() != player.getBlockPos().getZ()
                  && blockPos.getX() != player.getBlockPos().getX()
                  && blockPos.getY() == player.getBlockPos().getY()
                  && this.searchBest.getValue()) {
                  for (Direction direction : Direction.values()) {
                     if (direction != Direction.DOWN
                        && direction != Direction.UP
                        && (blockPos.offset(direction).getX() == player.getBlockPos().getX() || blockPos.offset(direction).getZ() == player.getBlockPos().getZ())) {
                        blockPos = blockPos.offset(direction);
                     }
                  }
               }

               this.trackPendingPlacement(blockPos.down(), i);
            }
         }
      }
   }

   public List findCrystalPositionsInRange() {
      float f = this.placeRange.getValue().floatValue();
      ArrayList list = new ArrayList();
      Vec3d eyePos = mc.player.getEyePos();
      Vec3d toCenterPos = mc.player.getBlockPos().toCenterPos();

      for (double d = eyePos.getX() - f; d < eyePos.getX() + f; d++) {
         for (double d2 = eyePos.getZ() - f; d2 < eyePos.getZ() + f; d2++) {
            for (double d3 = eyePos.getY() - f; d3 < eyePos.getY() + f; d3++) {
               PreciseBlockPos preciseBlockPos = new PreciseBlockPos(d, d3, d2);
               if (this.isCrystalBase(preciseBlockPos)
                  && (!(preciseBlockPos.getY() < toCenterPos.y) || !(preciseBlockPos.toCenterPos().distanceTo(toCenterPos) > f))
                  && !(preciseBlockPos.toCenterPos().distanceTo(eyePos) > f)
                  && !list.contains(preciseBlockPos)
                  && mc.world.getBlockState(preciseBlockPos.up()).getBlock() == Blocks.AIR
                  && !PlacementUtils.hasAnyEntityAt(preciseBlockPos.up())
                  && !this.isOutOfBreakRange(new Vec3d(preciseBlockPos.up().toCenterPos().getX(), preciseBlockPos.up().getY(), preciseBlockPos.up().toCenterPos().getZ()), preciseBlockPos.up())) {
                  list.add(preciseBlockPos);
               }
            }
         }
      }

      return list;
   }

   public static double stepTowards(double d, double d2, double d3) {
      if (Math.max(d2, d) - Math.min(d2, d) < 0.001) {
         return d2;
      } else {
         byte b;
         if (d3 < 0.0) {
            b = -1;
            d3 *= -1.0;
         } else {
            b = 1;
         }

         double d4 = d2 - d;
         double d5 = d4 * getTickDelta() / (1.0 / d3);
         if (d4 < 0.0 && d5 < d4) {
            d5 = d4;
         } else if (d4 > 0.0 && d5 >= d4) {
            d5 = d4;
         }

         return d + d5 * b;
      }
   }
}
