package me.ggboy.modules.movement;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEndEvent;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.events.impl.EntityAddEvent;
import me.ggboy.events.impl.KeyEvent;
import me.ggboy.events.impl.Render3DEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.modules.combat.GrimSelfTrap;
import me.ggboy.modules.combat.GrimSurround;
import me.ggboy.modules.modes.HoleSnapMode;
import me.ggboy.render.RenderUtils;
import me.ggboy.render.color.ColorUtil;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.BooleanVisibility;
import me.ggboy.settings.ColorSetting;
import me.ggboy.settings.KeyAction;
import me.ggboy.settings.KeyBind;
import me.ggboy.settings.ModeSetting;
import me.ggboy.settings.ModeVisibility;
import me.ggboy.settings.NumberSetting;
import me.ggboy.utils.math.Stopwatch;
import me.ggboy.utils.player.AngleUtils;
import me.ggboy.utils.player.InventoryUtils;
import me.ggboy.utils.player.Rotation;
import me.ggboy.utils.world.Hole;
import me.ggboy.utils.world.HoleUtils;
import net.minecraft.block.Blocks;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.projectile.thrown.EnderPearlEntity;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
public class HoleSnap extends Module {
   public NumberSetting range = new NumberSetting("Range", "Range for the holes.", 5, 1, 40);
   public BooleanSetting moveStop = new BooleanSetting("MoveStop", "移动时停止拉坑", true);
   public ModeSetting mode = new ModeSetting(
      "Mode", "坑模式", HoleSnapMode.Normal.name(), (String[])Arrays.stream(HoleSnapMode.values()).map(Enum::name).toArray(String[]::new)
   );
   public BooleanSetting doubleHoles = new BooleanSetting(
      "DoubleHoles", "Whether or not to snap you to double holes.", new ModeVisibility(this.mode, HoleSnapMode.Normal.name()), true
   );
   public BooleanSetting quadHoles = new BooleanSetting("QuadHoles", "Whether or not to snap you to quad holes.", new ModeVisibility(this.mode, HoleSnapMode.Normal.name()), true);
   public BooleanSetting step = new BooleanSetting("Step", "Automatically steps when trying to holesnap.", new ModeVisibility(this.mode, HoleSnapMode.Normal.name()), false);
   public NumberSetting closeDelay = new NumberSetting("CloseDelay", "关闭延时", 1.0F, 0.5F, 5.0F);
   public NumberSetting phaseDistance = new NumberSetting("PhaseDistance", "穿墙距离", 0.25F, 0.0F, 0.45);
   public BooleanSetting withPhase = new BooleanSetting("WithPhase", "到达位置后使用珍珠穿墙", new ModeVisibility(this.mode, HoleSnapMode.PhaseHole.name()), false);
   public BooleanSetting groundCheck = new BooleanSetting("GroundCheck", "到达位置后使用珍珠穿墙", new BooleanVisibility(this.withPhase, true), true);
   public BooleanSetting moveCenter = new BooleanSetting("MoveCenter", "穿墙后移动到中心点", new BooleanVisibility(this.withPhase, true), false);
   public BooleanSetting allInBlockCheck = new BooleanSetting("AllInBlockCheck", "到达位置中心点后使用珍珠穿墙", new BooleanVisibility(this.withPhase, true), false);
   public BooleanSetting poseCheck = new BooleanSetting("PoseCheck", "站立时才放珍珠", new BooleanVisibility(this.withPhase, true), false);
   public BooleanSetting pealCheck = new BooleanSetting("PealCheck", "确保珍珠已经丢出再关闭", new BooleanVisibility(this.withPhase, true), false);
   public BooleanSetting toggleOnRelease = new BooleanSetting("ToggleOnRelease", "松开关闭功能", true);
   public BooleanSetting render = new BooleanSetting("Render", "开启渲染", true);
   public ColorSetting fillColor = new ColorSetting("FillColor", "面渲染", ColorUtil.getLightBlue40());
   public ColorSetting outlineColor = new ColorSetting("OutlineColor", "线条渲染", ColorUtil.getLightBlue120());
   public Box box = null;
   public Stopwatch stopwatch = new Stopwatch();
   public boolean snapActive = false;
   public boolean centerMoved = false;
   private float savedYaw = -999.0F;
   private float savedPitch = -999.0F;
   private BlockPos pos;
   private boolean needInitialSnap = true;

   public boolean isInsideBlock(BlockPos pos) {
      Box boundingBox = mc.player.getBoundingBox();
      Box box = new Box(pos);
      return boundingBox.minX >= box.minX && boundingBox.maxX <= box.maxX && boundingBox.minZ >= box.minZ && boundingBox.maxZ <= box.maxZ;
   }

   @EventHandler
   public void onKey(KeyEvent event) {
      if (this.toggleOnRelease.getValue()) {
         if (this.getBindKey() == KeyBind.createDefault().getValue()) {
            return;
         }

         if (event.getKey() == this.getBindKey() && KeyAction.fromId(event.getAction()) == KeyAction.Release) {
            this.setEnabled(false);
         }
      }

      if (this.moveStop.getValue()
         && (
            event.getKey() == mc.options.forwardKey.getDefaultKey().getCode()
               || event.getKey() == mc.options.backKey.getDefaultKey().getCode()
               || event.getKey() == mc.options.leftKey.getDefaultKey().getCode()
               || event.getKey() == mc.options.rightKey.getDefaultKey().getCode()
               || event.getKey() == mc.options.jumpKey.getDefaultKey().getCode()
               || event.getKey() == mc.options.sneakKey.getDefaultKey().getCode()
         )) {
         boolean flag = false;
         this.setEnabled(flag);
      }
   }

   @EventHandler
   public void onEntityAdd(EntityAddEvent event) {
      if (this.pealCheck.getValue()) {
         if (event.getEntity() instanceof EnderPearlEntity arg && arg.getOwner() == mc.player) {
            this.snapActive = true;
            this.stopwatch.reset();
         }
      }
   }

   @EventHandler
   public void onClientTickEnd(ClientTickEndEvent event) {
      if (this.isInWorld()) {
         if (this.savedYaw != -999.0F) {
            float f = this.savedYaw;
            mc.player.setYaw(f);
            this.savedYaw = -999.0F;
         }

         if (this.savedPitch != -999.0F) {
            mc.player.setPitch(this.savedPitch);
            this.savedPitch = -999.0F;
         }

         if (this.snapActive) {
            if (this.stopwatch.hasElapsedMillis(this.closeDelay.getValue().floatValue() * 1000.0F)) {
               this.setEnabled(false);
            }
         } else if (!mc.world.getBlockState(mc.player.getBlockPos()).isSolidBlock(mc.world, mc.player.getBlockPos())) {
            if (this.box != null) {
               Box boundingBox = mc.player.getBoundingBox();
               Box box = new Box(
                  this.box.minX + this.phaseDistance.getValue().floatValue(),
                  this.box.minY + this.phaseDistance.getValue().floatValue(),
                  this.box.minZ + this.phaseDistance.getValue().floatValue(),
                  this.box.maxX - this.phaseDistance.getValue().floatValue(),
                  this.box.maxY - this.phaseDistance.getValue().floatValue(),
                  this.box.maxZ - this.phaseDistance.getValue().floatValue()
               );
               if (boundingBox.intersects(box)
                  && (mc.player.isOnGround() || !this.groundCheck.getValue())
                  && (!this.poseCheck.getValue() || mc.player.getPose() == EntityPose.STANDING || !this.poseCheck.getValue())
                  && (
                     !this.allInBlockCheck.getValue()
                        || this.isInsideBlock(new BlockPos((int)this.box.minX, (int)this.box.minY, (int)this.box.minZ))
                  )) {
                  if (((FlyOnFirstTime)GGBoyClient.moduleManager.getModule(FlyOnFirstTime.class)).isEnabled()
                     && ((FlyOnFirstTime)GGBoyClient.moduleManager.getModule(FlyOnFirstTime.class)).armorFly.getValue()) {
                     mc.player.getAbilities().setFlySpeed(0.0F);
                     ((FlyOnFirstTime)GGBoyClient.moduleManager.getModule(FlyOnFirstTime.class)).armorFly.setValue(false);
                     mc.player.stopGliding();
                     mc.options.forwardKey.setPressed(false);
                     this.needInitialSnap = false;
                     mc.player.setVelocity(0.0, 0.0, 0.0);
                  } else if (mc.player.isGliding()) {
                     Class<FlyOnFirstTime> classValue = FlyOnFirstTime.class;
                     if (!((FlyOnFirstTime)GGBoyClient.moduleManager.getModule(classValue)).armorFly.getValue()) {
                        mc.player.stopGliding();
                        mc.options.forwardKey.setPressed(false);
                        mc.player.setVelocity(0.0, 0.0, 0.0);
                     }
                  }

                  if (this.needInitialSnap) {
                     this.needInitialSnap = false;
                     mc.player.setVelocity(0.0, 0.0, 0.0);
                  }

                  if (!this.pealCheck.getValue()) {
                     this.snapActive = true;
                     this.stopwatch.reset();
                  }

                  mc.options.forwardKey.setPressed(false);
                  if (this.mode.getValue().equals(HoleSnapMode.PhaseHole.name()) && this.withPhase.getValue()) {
                     for (Direction direction : Direction.values()) {
                        if (direction != Direction.DOWN && direction != Direction.UP) {
                           BlockPos pos = new BlockPos((int)this.box.minX, (int)this.box.minY, (int)this.box.minZ);
                           BlockPos pos2 = pos.offset(direction);
                           if (mc.world.getBlockState(pos2).getBlock().equals(Blocks.BEDROCK)
                              && mc.world.getBlockState(pos2.up()).getBlock().equals(Blocks.BEDROCK)
                              && mc.world.getBlockState(pos2.down()).getBlock().equals(Blocks.BEDROCK)) {
                              float f2 = mc.player.getYaw();
                              float f3 = mc.player.getPitch();
                              float f4 = mc.player.getYaw();
                              float f5 = mc.player.getPitch();
                              BlockPos blockPos = mc.player.getBlockPos();
                              if (blockPos.offset(Direction.NORTH).equals(pos2)) {
                                 f2 = (float)AngleUtils.getYawTo(new Vec3d(blockPos.getX() + 0.5, blockPos.getY(), blockPos.getZ()));
                                 f3 = (float)AngleUtils.getPitchTo(new Vec3d(blockPos.getX() + 0.5, blockPos.getY(), blockPos.getZ()));
                              } else {
                                 Direction SOUTH = Direction.SOUTH;
                                 if (blockPos.offset(SOUTH).equals(pos2)) {
                                    f2 = (float)AngleUtils.getYawTo(new Vec3d(blockPos.getX() + 0.5, blockPos.getY(), blockPos.getZ() + 1));
                                    f3 = (float)AngleUtils.getPitchTo(new Vec3d(blockPos.getX() + 0.5, blockPos.getY(), blockPos.getZ() + 1));
                                 } else if (blockPos.offset(Direction.WEST).equals(pos2)) {
                                    f2 = (float)AngleUtils.getYawTo(new Vec3d(blockPos.getX(), blockPos.getY(), blockPos.getZ() + 0.5));
                                    f3 = (float)AngleUtils.getPitchTo(new Vec3d(blockPos.getX(), blockPos.getY(), blockPos.getZ() + 0.5));
                                 } else {
                                    if (!blockPos.offset(Direction.EAST).equals(pos2)) {
                                       return;
                                    }

                                    f2 = (float)AngleUtils.getYawTo(new Vec3d(blockPos.getX() + 1, blockPos.getY(), blockPos.getZ() + 0.5));
                                    f3 = (float)AngleUtils.getPitchTo(new Vec3d(blockPos.getX() + 1, blockPos.getY(), blockPos.getZ() + 0.5));
                                 }
                              }

                              int i = InventoryUtils.indexOfItem(Items.ENDER_PEARL);
                              int i2 = mc.player.getInventory().selectedSlot;
                              if (i == -1) {
                                 this.sendInfoMessage("Pearl not found");
                              } else {
                                 GGBoyClient.rotationPacketSender.sendRotation(new Rotation(f2, f3).setPriority(15));
                                 if (i > 35 && i2 != i) {
                                    InventoryUtils.selectHotbarSlot(i - 36);
                                 } else {
                                    InventoryUtils.swapWithSelectedSlot(i);
                                 }

                                 float f6 = f2;
                                 float f7 = f3;
                                 sendSequencedPacket(arg -> new PlayerInteractItemC2SPacket(Hand.MAIN_HAND, arg, f6, f7));
                                 if (i > 35 && i2 != i) {
                                    InventoryUtils.selectHotbarSlot(i2);
                                 } else {
                                    InventoryUtils.swapWithSelectedSlot(i);
                                 }

                                 GGBoyClient.rotationPacketSender.syncRotation();
                                 mc.player.setYaw(f4);
                                 mc.player.setPitch(f5);
                                 this.centerMoved = true;
                                 this.pos = pos2;
                              }
                              break;
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private List findCandidateHoles() {
      ArrayList list = new ArrayList();

      for (int i = 0; i < GGBoyClient.playerTracker.lookupReach(this.range.getValue().doubleValue()); i++) {
         BlockPos pos = mc.player.getBlockPos().add(GGBoyClient.playerTracker.getOffsetVector(i));
         if (!(pos.getY() > mc.player.getY())) {
            String value = this.mode.getValue();
            if (Objects.equals(HoleSnapMode.Normal.name(), value)) {
               Hole hole2 = HoleUtils.checkSafeHole(pos, 1.0);
               if (hole2 != null) {
                  list.add(hole2);
               } else {
                  if (this.doubleHoles.getValue()) {
                     Hole hole3 = HoleUtils.checkDoubleHole(pos, 1.0);
                     if (hole3 != null) {
                        list.add(hole3);
                        continue;
                     }
                  }

                  if (this.quadHoles.getValue()) {
                     Hole hole4 = HoleUtils.checkQuadHole(pos, 1.0);
                     if (hole4 != null) {
                        list.add(hole4);
                     }
                  }
               }
            } else {
               value = this.mode.getValue();
               if (Objects.equals(HoleSnapMode.PhaseHole.name(), value)) {
                  Hole hole5 = HoleUtils.checkSingleHole(pos, true);
                  if (hole5 != null) {
                     list.add(hole5);
                  }
               }
            }
         }
      }

      return list.stream().sorted(Comparator.comparing(arg -> {
         ClientPlayerEntity player = mc.player;
         double d = ((Hole) arg).box().getCenter().x;
         double d2 = ((Hole) arg).box().getCenter().y;
         double d3 = ((Hole) arg).box().getCenter().z;
         double d4 = d2;
         double d5 = d;
         return player.squaredDistanceTo(d5, d4, d3);
      })).toList();
   }

   @Override
   public void onDisable() {
      mc.options.forwardKey.setPressed(false);
      this.snapActive = false;
      this.box = null;
      this.needInitialSnap = true;
   }

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      if (this.isInWorld()) {
         if (((GrimSurround)GGBoyClient.moduleManager.getModule(GrimSurround.class)).isEnabled()) {
            this.setEnabled(false);
         } else if (((GrimSelfTrap)GGBoyClient.moduleManager.getModule(GrimSelfTrap.class)).isEnabled()) {
            this.setEnabled(false);
         } else if (this.snapActive) {
            if (this.moveCenter.getValue() && this.centerMoved && this.pos != null && mc.player.getBoundingBox().intersects(new Box(this.pos))
               )
             {
               if (!this.isInsideBlock(this.pos)) {
                  this.savedYaw = mc.player.getYaw();
                  this.savedPitch = mc.player.getPitch();
                  mc.player
                     .setYaw((float)AngleUtils.getYawTo(new Vec3d(this.pos.getX() + 0.5, this.pos.getY(), this.pos.getZ() + 0.5)));
                  ClientPlayerEntity player = mc.player;
                  float f = (float)AngleUtils.getPitchTo(new Vec3d(this.pos.getX() + 0.5, this.pos.getY(), this.pos.getZ() + 0.5));
                  player.setPitch(f);
                  mc.options.forwardKey.setPressed(true);
               } else {
                  mc.options.forwardKey.setPressed(false);
               }
            }
         } else if (!mc.world.getBlockState(mc.player.getBlockPos()).isSolidBlock(mc.world, mc.player.getBlockPos())) {
            this.savedYaw = mc.player.getYaw();
            this.savedPitch = mc.player.getPitch();
            List findCandidateHoles2 = this.findCandidateHoles();
            if (!findCandidateHoles2.isEmpty()) {
               this.box = ((Hole)findCandidateHoles2.get(0)).box();
               if (mc.player.getX() == this.box.getCenter().x
                  && mc.player.getY() == this.box.minY
                  && mc.player.getZ() == this.box.getCenter().z) {
                  if (((Step)GGBoyClient.moduleManager.getModule(Step.class)).isEnabled()) {
                     ((Step)GGBoyClient.moduleManager.getModule(Step.class)).setEnabled(false);
                  }

                  if (((Speed)GGBoyClient.moduleManager.getModule(Speed.class)).isEnabled()) {
                     ((Speed)GGBoyClient.moduleManager.getModule(Speed.class)).setEnabled(false);
                  }

                  this.setEnabled(false);
               } else {
                  float f2 = (float)AngleUtils.getYawTo(new Vec3d(this.box.getCenter().x, this.box.minY, this.box.getCenter().z));
                  float f3 = (float)AngleUtils.getPitchTo(new Vec3d(this.box.getCenter().x, this.box.minY, this.box.getCenter().z));
                  mc.player.setYaw(f2);
                  mc.player.setPitch(f3);
                  mc.options.forwardKey.setPressed(true);
               }
            }
         }
      }
   }

   public HoleSnap() {
      super("HoleSnap", "Pulls you toward your nearest hole.", ModuleCategory.MOVEMENT);
      this.setDescription("拉坑");
   }

   @EventHandler
   public void onRender3D(Render3DEvent event) {
      if (this.render.getValue() && this.box != null) {
         RenderUtils.queueFilledBox(event.getMatrices(), this.box, this.fillColor.getColor());
         RenderUtils.queueBoxOutline(event.getMatrices(), this.box, this.outlineColor.getColor());
         if (this.mode.getValue().equals(HoleSnapMode.PhaseHole.name())) {
            for (Direction direction : Direction.values()) {
               if (direction != Direction.DOWN && direction != Direction.UP) {
                  BlockPos pos = new BlockPos((int)this.box.minX, (int)this.box.minY, (int)this.box.minZ);
                  BlockPos pos2 = pos.offset(direction);
                  if (mc.world.getBlockState(pos2).getBlock().equals(Blocks.BEDROCK)) {
                     ClientWorld world = mc.world;
                     BlockPos pos3 = pos2.up();
                     if (world.getBlockState(pos3).getBlock().equals(Blocks.BEDROCK)) {
                        world = mc.world;
                        BlockPos down = pos2.down();
                        if (world.getBlockState(down).getBlock().equals(Blocks.BEDROCK)) {
                           RenderUtils.queueFilledBox(event.getMatrices(), new Box(pos2), this.fillColor.getColor());
                           RenderUtils.queueBoxOutline(event.getMatrices(), new Box(pos2), this.outlineColor.getColor());
                           RenderUtils.queueFilledBox(event.getMatrices(), new Box(pos2.down()), this.fillColor.getColor());
                           RenderUtils.queueBoxOutline(event.getMatrices(), new Box(pos2.down()), this.outlineColor.getColor());
                           RenderUtils.queueFilledBox(event.getMatrices(), new Box(pos2.up()), this.fillColor.getColor());
                           RenderUtils.queueBoxOutline(event.getMatrices(), new Box(pos2.up()), this.outlineColor.getColor());
                        }
                     }
                  }
               }
            }
         }
      }
   }

   @Override
   public void onEnable() {
      this.box = null;
      this.snapActive = false;
      this.centerMoved = false;
      this.pos = null;
      this.needInitialSnap = true;
      this.savedYaw = -999.0F;
      this.savedPitch = -999.0F;
   }
}
