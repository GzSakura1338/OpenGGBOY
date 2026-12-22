package me.ggboy.modules.combat;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.AttackBlockEvent;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.modules.movement.Blink;
import me.ggboy.modules.movement.FlyOnFirstTime;
import me.ggboy.modules.player.PacketMine;
import me.ggboy.render.RenderUtils;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.BooleanVisibility;
import me.ggboy.settings.NumberSetting;
import me.ggboy.utils.math.Stopwatch;
import me.ggboy.utils.player.PlayerUtils;
import net.minecraft.block.Blocks;
import net.minecraft.block.TrapdoorBlock;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
public class AutoMine extends Module {
   public NumberSetting range = new NumberSetting("Range", "挖掘距离.", 6.0F, 1.0F, 6.0F);
   public BooleanSetting frustumVisible = new BooleanSetting("FrustumVisible", "目标在视野范围内才进行挖掘，否则按照距离选择目标", false);
   public BooleanSetting pauseOnUse = new BooleanSetting("PauseOnUse", "吃东西时停止", false);
   public BooleanSetting onlyMainHand = new BooleanSetting("OnlyMainHand", "只有主手吃东西时才暂停", new BooleanVisibility(this.pauseOnUse, true), true);
   public NumberSetting remine = new NumberSetting("Remine", "重新计算时间间隔.", 6, 1, 50);
   public NumberSetting dbDelay = new NumberSetting("DbDelay", "方块之间的间隔.", 6, 1, 20);
   public BooleanSetting burrow = new BooleanSetting("Burrow", "挖掘目标burrow", true);
   public BooleanSetting feet = new BooleanSetting("Feet", "挖掘目标围脚", true);
   public BooleanSetting down = new BooleanSetting("Down", "挖掘目标脚下坐标", false);
   public BooleanSetting self = new BooleanSetting("Self", "挖掘自己反扒下", true);
   public BooleanSetting safe = new BooleanSetting("Safe", "不挖掘自己的围脚方块", false);
   public BooleanSetting antiBlocker = new BooleanSetting("AntiBlocker", "挖掘blocker", true);
   public BooleanSetting bestDamage = new BooleanSetting("BestDamage", "挖掘能造成最大伤害的blocker", new BooleanVisibility(this.antiBlocker, true), true);
   public BooleanSetting burrowCheck = new BooleanSetting("BurrowCheck", "检测对面是否在基岩里面，", true);
   public BooleanSetting debug = new BooleanSetting("Debug", "用于测试 开启则挖掘自己", false);
   public static final List unmineableBlocks = Arrays.asList(
      Blocks.COMMAND_BLOCK,
      Blocks.LAVA,
      Blocks.WATER,
      Blocks.BEDROCK,
      Blocks.BARRIER,
      Blocks.END_PORTAL,
      Blocks.NETHER_PORTAL,
      Blocks.END_PORTAL_FRAME,
      Blocks.FIRE,
      Blocks.AIR,
      Blocks.LIGHT,
      Blocks.REPEATING_COMMAND_BLOCK,
      Blocks.CHAIN_COMMAND_BLOCK
   );
   public static BlockPos pos = null;
   public static boolean miningPaused = false;
   public static boolean hasActiveTarget = false;
   public BlockPos secondaryTargetPos = null;
   public List<BlockPos> positions = new ArrayList<>();
   public List<BlockPos> blockerPositions = new ArrayList<>();
   public BlockPos primaryTargetPos = null;
   public PlayerEntity player = null;
   public Stopwatch stopwatch = new Stopwatch();
   public static Stopwatch switchTimer = new Stopwatch();
   public boolean forceSwitch = false;
   public int mineCooldownTicks = 0;

   @Override
   public void onEnable() {
      pos = null;
      miningPaused = false;
      hasActiveTarget = false;
      this.stopwatch.setElapsedMillis(20000L);
      this.secondaryTargetPos = null;
      switchTimer.setElapsedMillis(20000L);
      this.forceSwitch = false;
      this.positions = new ArrayList();
      this.blockerPositions = new ArrayList();
      this.player = null;
   }

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      if (this.isInWorld()) {
         if (this.canRunAutoMine()) {
            if (!this.pauseOnUse.getValue()
               || this.onlyMainHand.getValue()
               || !mc.player.isUsingItem()
                  && (!mc.options.useKey.isPressed() || mc.player.getMainHandStack().getItem().getComponents().get(DataComponentTypes.FOOD) == null)
                  && mc.player.getOffHandStack().getItem().getComponents().get(DataComponentTypes.FOOD) == null) {
               if (!this.pauseOnUse.getValue()
                  || !this.onlyMainHand.getValue()
                  || !mc.player.isUsingItem()
                  || !mc.player.getActiveHand().equals(Hand.MAIN_HAND)) {
                  PacketMine packetMine = (PacketMine)GGBoyClient.moduleManager.getModule(PacketMine.class);
                  if (switchTimer.hasPassed(1380L)) {
                     Stopwatch stopwatch = this.stopwatch;
                     double d = this.remine.getValue().intValue() * 1000 + 690.0;
                     if (stopwatch.hasElapsedMillis(d) || this.forceSwitch) {
                        this.clearTarget();
                     }

                     miningPaused = false;
                     this.player = null;
                     List findTargets2 = this.findTargets();
                     if (findTargets2.size() > 0) {
                        if (miningPaused) {
                           hasActiveTarget = false;
                        }

                        if (this.self.getValue()
                           && mc.player.getPose() == EntityPose.SWIMMING
                           && this.isValidMineBlock(mc.player.getBlockPos().up())
                           && !this.isOpenTrapdoor(mc.player.getBlockPos().up())) {
                           if (packetMine.secondaryTask == null && packetMine.packetMineTask == null && packetMine.isEnabled()) {
                              this.clearTarget();
                           }

                           if (packetMine.secondaryTask != null
                              && packetMine.packetMineTask != null
                              && !mc.player.getBlockPos().up().equals(packetMine.secondaryTask.pos)
                              && !mc.player.getBlockPos().up().equals(packetMine.packetMineTask.pos)) {
                              BlockPos blockPos = mc.player.getBlockPos();
                              BlockPos pos2 = packetMine.secondaryTask.pos;
                              if (!blockPos.equals(pos2)) {
                                 BlockPos blockPos2 = mc.player.getBlockPos();
                                 BlockPos pos3 = packetMine.packetMineTask.pos;
                                 if (!blockPos2.equals(pos3) && packetMine.isEnabled()) {
                                    this.clearTarget();
                                 }
                              }
                           }

                           if (packetMine.secondaryTask != null
                              && packetMine.packetMineTask == null
                              && !mc.player.getBlockPos().up().equals(packetMine.secondaryTask.pos)
                              && !mc.player.getBlockPos().equals(packetMine.secondaryTask.pos)
                              && packetMine.isEnabled()) {
                              this.clearTarget();
                           }

                           if (packetMine.secondaryTask == null
                              && packetMine.packetMineTask != null
                              && !mc.player.getBlockPos().up().equals(packetMine.packetMineTask.pos)
                              && !mc.player.getBlockPos().equals(packetMine.packetMineTask.pos)) {
                              this.clearTarget();
                           }
                        }

                        label298:
                        if (packetMine.packetMineTask == null) {
                           if (PacketMine.rebreakTask != null) {
                              if (this.player == null) {
                                 break label298;
                              }

                              List list = PlayerUtils.getSurroundPositions(this.player);
                              BlockPos pos4 = PacketMine.rebreakTask.pos;
                              if (list.contains(pos4) || this.down.getValue() && this.player.getBlockPos().down().equals(PacketMine.rebreakTask.pos)) {
                                 break label298;
                              }
                           }

                           hasActiveTarget = false;
                        }

                        if (hasActiveTarget) {
                           return;
                        }

                        for (BlockPos pos5 : (Iterable<BlockPos>) (findTargets2)) {
                           if (!pos5.equals(pos)
                              && (!this.safe.getValue() || !this.isSelfBlocking(pos5))
                              && (
                                 mc.world.getBlockState(pos5).getBlock() != Blocks.COBWEB
                                    || !((WebAura)GGBoyClient.moduleManager.getModule(WebAura.class)).isEnabled()
                                    || this.player == null
                                    || !this.player.getBoundingBox().intersects(new Box(pos5))
                              )) {
                              Direction direction = this.getBestMineFace(pos5);
                              if (packetMine.isEnabled() && packetMine.secondaryTask == null && packetMine.packetMineTask == null) {
                                 if (this.antiBlocker.getValue() && this.blockerPositions.contains(pos5)) {
                                    for (Direction direction2 : Direction.values()) {
                                       if (direction2 != Direction.UP
                                          && direction2 != Direction.DOWN
                                          && !this.positions.contains(pos5.offset(direction2))
                                          && !this.blockerPositions.contains(pos5.offset(direction2))
                                          && this.isValidMineBlock(pos5.offset(direction2))
                                          && (
                                             !this.bestDamage.getValue()
                                                || this.secondaryTargetPos == null
                                                || pos5.offset(direction2).getX() == this.secondaryTargetPos.getX()
                                                || pos5.offset(direction2).getZ() == this.secondaryTargetPos.getZ()
                                          )
                                          && (!this.safe.getValue() || !this.isSelfBlocking(pos5.offset(direction2)))) {
                                          BlockPos pos6 = pos5.offset(direction2);
                                          direction = this.getBestMineFace(pos6);
                                          if (packetMine.isEnabled()) {
                                             Direction direction3 = this.getBestMineFace(pos5.offset(direction2));
                                             BlockPos pos7 = pos5.offset(direction2);
                                             packetMine.handleMineDown(pos7, direction3);
                                          }

                                          this.mineCooldownTicks = 0;
                                          this.stopwatch.reset();
                                          pos = pos5.offset(direction);
                                          this.primaryTargetPos = pos5;
                                          return;
                                       }
                                    }

                                    packetMine.handleMineDown(pos5, direction);
                                    if (!miningPaused && !packetMine.doubleBreak.getValue()) {
                                       hasActiveTarget = true;
                                    }

                                    this.mineCooldownTicks = 0;
                                    this.stopwatch.reset();
                                    pos = pos5;
                                    this.primaryTargetPos = null;
                                    return;
                                 }

                                 if (packetMine.isEnabled()) {
                                    if (packetMine.packetMineTask == null) {
                                       Direction direction4 = PlayerUtils.getClosestFacing(pos5);
                                       packetMine.handleMineDown(pos5, direction4);
                                    } else if (miningPaused && !this.getTargetPositions(this.player).contains(packetMine.packetMineTask.pos)) {
                                       packetMine.handleMineDown(pos5, PlayerUtils.getClosestFacing(pos5));
                                    }

                                    this.mineCooldownTicks = 0;
                                 }

                                 if (!miningPaused && !packetMine.doubleBreak.getValue() && packetMine.isEnabled()) {
                                    hasActiveTarget = true;
                                 }

                                 this.stopwatch.reset();
                                 pos = pos5;
                                 return;
                              }

                              if (packetMine.doubleBreak.getValue() && (packetMine.secondaryTask == null || !pos5.equals(packetMine.secondaryTask.pos))) {
                                 if (this.mineCooldownTicks < this.dbDelay.getValue().intValue()) {
                                    this.mineCooldownTicks++;
                                    return;
                                 }

                                 if (!this.self.getValue()
                                    || mc.player.getPose() != EntityPose.SWIMMING
                                    || !this.isValidMineBlock(mc.player.getBlockPos().up())
                                    || this.isOpenTrapdoor(mc.player.getBlockPos().up())
                                    || packetMine.secondaryTask != null && mc.player.getBlockPos().up().equals(packetMine.secondaryTask.pos)
                                    || packetMine.packetMineTask != null && mc.player.getBlockPos().up().equals(packetMine.packetMineTask.pos)) {
                                    if (packetMine.secondaryTask != null && packetMine.packetMineTask != null && findTargets2.contains(packetMine.packetMineTask.pos)) {
                                       hasActiveTarget = true;
                                       this.stopwatch.reset();
                                       return;
                                    }

                                    if (this.antiBlocker.getValue() && this.primaryTargetPos != null) {
                                       direction = this.getBestMineFace(this.primaryTargetPos);
                                       packetMine.handleMineDown(this.primaryTargetPos, direction);
                                       if (!miningPaused) {
                                          hasActiveTarget = true;
                                          this.stopwatch.reset();
                                       }

                                       this.mineCooldownTicks = 0;
                                       pos = this.primaryTargetPos;
                                       this.primaryTargetPos = null;
                                       return;
                                    }

                                    packetMine.handleMineDown(pos5, direction);
                                    this.mineCooldownTicks = 0;
                                    if (!miningPaused) {
                                       hasActiveTarget = true;
                                       this.stopwatch.reset();
                                    }

                                    pos = pos5;
                                    return;
                                 }

                                 packetMine.handleMineDown(mc.player.getBlockPos().up(), this.getBestMineFace(mc.player.getBlockPos().up()));
                                 hasActiveTarget = true;
                                 this.stopwatch.reset();
                                 this.mineCooldownTicks = 0;
                                 return;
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

   public boolean isSelfBlocking(BlockPos pos2) {
      if (mc.player.getBoundingBox().intersects(new Box(pos2)) && !this.self.getValue()) {
         return true;
      } else {
         for (Direction direction : Direction.values()) {
            if (direction != Direction.UP
               && direction != Direction.DOWN
               && mc.player.getBoundingBox().intersects(new Box(pos2.offset(direction)))
               && !this.self.getValue()) {
               return true;
            }
         }

         return false;
      }
   }

   public AutoMine() {
      super("AutoMine", "自动挖脚", ModuleCategory.COMBAT);
      this.setDescription("自动挖脚");
   }

   public boolean isFlying() {
      return mc.player.isGliding()
         ? true
         : ((FlyOnFirstTime)GGBoyClient.moduleManager.getModule(FlyOnFirstTime.class)).isEnabled()
            && ((FlyOnFirstTime)GGBoyClient.moduleManager.getModule(FlyOnFirstTime.class)).armorFly.getValue();
   }

   public boolean isValidMineBlock(BlockPos pos2) {
      return !unmineableBlocks.contains(mc.world.getBlockState(pos2).getBlock())
         && mc.world.getBlockState(pos2).getBlock().asItem() != Items.AIR
         && PlayerUtils.distanceTo(pos2) <= this.range.getValue().floatValue();
   }

   public List getTargetPositions(PlayerEntity player) {
      ArrayList list = new ArrayList();
      list.add(player.getBlockPos());
      this.getNeighborPositions(player, player.getBlockPos()).stream().forEach(arg -> {
         if (!list.contains(arg)) {
            list.add(arg);
         }
      });
      return list;
   }

   public boolean isOpenTrapdoor(BlockPos pos2) {
      return mc.world.getBlockState(pos2).getBlock() instanceof TrapdoorBlock && mc.world.getBlockState(pos2).getBlock() != Blocks.IRON_TRAPDOOR;
   }

   public void clearTarget() {
      pos = null;
      hasActiveTarget = false;
   }

   public List findTargets() {
      ArrayList list = new ArrayList();
      this.positions = new ArrayList();
      this.blockerPositions = new ArrayList();

      for (Entity entity : mc.world.getEntities()) {
         if (entity instanceof PlayerEntity arg
            && arg.distanceTo(mc.player) < this.range.getValue().floatValue()
            && !mc.player.equals(arg)
            && !GGBoyClient.friendManager.isFriend(arg.getName().getString())) {
            if (this.frustumVisible.getValue() && RenderUtils.isInFrustum(arg.getBoundingBox())) {
               list.add(arg);
            } else if (!this.frustumVisible.getValue()) {
               ((List)list).add(arg);
            }
         }
      }

      list.sort((arg2, arg3) -> (int)(((PlayerEntity) arg2).distanceTo(mc.player) - ((PlayerEntity) arg3).distanceTo(mc.player)));
      ArrayList list2 = new ArrayList();
      if (this.self.getValue() && !this.isFlying() && !mc.player.isSwimming()) {
         EntityPose pose = mc.player.getPose();
         EntityPose SWIMMING = EntityPose.SWIMMING;
         if (pose.equals(SWIMMING) && this.isValidMineBlock(mc.player.getBlockPos().up()) && !this.isOpenTrapdoor(mc.player.getBlockPos().up())) {
            list2.add(mc.player.getBlockPos().up());
         }
      }

      if (this.debug.getValue()) {
         list.clear();
         list.add(mc.player);
      }

      if (list.size() > 0) {
         this.player = (PlayerEntity)list.get(0);
         byte b = 0;
         this.positions = this.getTargetPositions((PlayerEntity)((List)list).get(b));
         if (this.secondaryTargetPos == null) {
            this.secondaryTargetPos = ((PlayerEntity)list.get(0)).getBlockPos();
         }

         BlockPos blockPos = ((PlayerEntity)list.get(0)).getBlockPos();
         BlockPos secondaryTargetPos = this.secondaryTargetPos;
         if (!blockPos.equals(secondaryTargetPos)) {
            byte b2 = 0;
            this.secondaryTargetPos = ((PlayerEntity)((List)list).get(b2)).getBlockPos();
            this.forceSwitch = true;
         } else {
            this.forceSwitch = false;
         }

         if (this.burrow.getValue()) {
            for (BlockPos pos2 : this.positions) {
               if (this.isValidMineBlock(pos2)
                  && (
                     !((TrapDoorAura)GGBoyClient.moduleManager.getModule(TrapDoorAura.class)).isEnabled()
                        || !(mc.world.getBlockState(pos2).getBlock() instanceof TrapdoorBlock)
                        || mc.world.getBlockState(pos2).getBlock() == Blocks.IRON_TRAPDOOR
                  )
                  && (!((WebAura)GGBoyClient.moduleManager.getModule(WebAura.class)).isEnabled() || mc.world.getBlockState(pos2).getBlock() != Blocks.COBWEB)
                  && (!this.safe.getValue() || !this.isSelfBlocking(pos2))) {
                  list2.add(pos2);
                  miningPaused = true;
               }
            }
         }

         if (this.down.getValue() && this.isValidMineBlock(this.player.getBlockPos().down())) {
            list2.add(this.player.getBlockPos().down());
         }

         if (this.burrowCheck.getValue()
            && this.player.getPose() == EntityPose.STANDING
            && (
               mc.world.getBlockState(this.player.getBlockPos()).getBlock() == Blocks.BEDROCK
                  || mc.world.getBlockState(this.player.getBlockPos().up()).getBlock() == Blocks.BEDROCK
            )) {
            BlockPos pos3 = this.player.getBlockPos().up();
            if (this.isValidMineBlock(pos3) && !list2.contains(this.player.getBlockPos().up())) {
               list2.add(this.player.getBlockPos().up());
            }

            if (this.isValidMineBlock(this.player.getBlockPos().down()) && !list2.contains(this.player.getBlockPos().down())) {
               list2.add(this.player.getBlockPos().down());
            }

            if (this.isValidMineBlock(this.player.getBlockPos().up().up())) {
               BlockPos pos4 = this.player.getBlockPos().up().up();
               if (!((List)list2).contains(pos4)) {
                  list2.add(this.player.getBlockPos().up().up());
               }
            }
         }

         if (this.feet.getValue()) {
            this.blockerPositions = new ArrayList();

            for (BlockPos pos5 : this.positions) {
               for (Direction direction : Direction.values()) {
                  if (direction != Direction.UP && direction != Direction.DOWN && !list2.contains(pos5.offset(direction)) && this.isValidMineBlock(pos5.offset(direction))) {
                     List blockerPositions = this.blockerPositions;
                     BlockPos pos6 = pos5.offset(direction);
                     if (!blockerPositions.contains(pos6)) {
                        this.blockerPositions.add(pos5.offset(direction));
                     }
                  }
               }
            }

            this.blockerPositions.sort((arg2, arg3) -> (int)(arg2.getSquaredDistance(mc.player.getPos()) - arg3.getSquaredDistance(mc.player.getPos())));
            if (this.blockerPositions.size() > 0) {
               list2.addAll(this.blockerPositions);
            }
         }
      }

      return list2;
   }

   public boolean canRunAutoMine() {
      PacketMine packetMine = (PacketMine)GGBoyClient.moduleManager.getModule(PacketMine.class);
      if (!packetMine.isEnabled()) {
         return false;
      } else if (((Blink)GGBoyClient.moduleManager.getModule(Blink.class)).isEnabled()) {
         return false;
      } else if (((HeadFucker)GGBoyClient.moduleManager.getModule(HeadFucker.class)).isEnabled()) {
         return false;
      } else if (((Blink)GGBoyClient.moduleManager.getModule(Blink.class)).isEnabled()) {
         return false;
      } else if (((ShulkerSupply)GGBoyClient.moduleManager.getModule(ShulkerSupply.class)).isEnabled()) {
         return false;
      } else if (((AntiSupply)GGBoyClient.moduleManager.getModule(AntiSupply.class)).isEnabled()
         && ((AntiSupply)GGBoyClient.moduleManager.getModule(AntiSupply.class)).pos != null) {
         return false;
      } else {
         Class<PistonCrystal> classValue = PistonCrystal.class;
         return !((PistonCrystal)GGBoyClient.moduleManager.getModule(classValue)).isEnabled()
            || ((PistonCrystal)GGBoyClient.moduleManager.getModule(PistonCrystal.class)).pos2 == null;
      }
   }

   public Set getNeighborPositions(PlayerEntity player, BlockPos pos2) {
      HashSet set = new HashSet();

      for (Direction direction : Direction.values()) {
         if (direction != Direction.DOWN && direction != Direction.UP && player.getBoundingBox().intersects(new Box(pos2.offset(direction)))) {
            set.add(pos2.offset(direction));

            for (Direction direction2 : Direction.values()) {
               if (direction2 != Direction.DOWN && direction2 != Direction.UP && player.getBoundingBox().intersects(new Box(pos2.offset(direction).offset(direction2)))) {
                  set.add(pos2.offset(direction).offset(direction2));
               }
            }
         }
      }

      return set;
   }

   public Direction getBestMineFace(BlockPos pos2) {
      Vec3d eyePos = mc.player.getEyePos();
      Direction[] values = Direction.values();
      int i = values.length;
      int i2 = 0;
      if (0 < i) {
         Direction direction = values[0];
         Vec3d toCenterPos = pos2.offset(direction).toCenterPos();
         double d = PlayerUtils.distance(eyePos.x, eyePos.y, eyePos.z, toCenterPos.x, toCenterPos.y, toCenterPos.z);

         outerLoop:
         while (true) {
            Double doubleValue = d;
            Direction direction2 = direction;

            while (++i2 < i) {
               direction = values[i2];
               toCenterPos = pos2.offset(direction).toCenterPos();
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

   @EventHandler
   public void onAttackBlock(AttackBlockEvent event) {
      pos = event.getPos();
   }
}
