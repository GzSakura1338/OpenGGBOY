package me.ggboy.modules.combat;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.events.impl.EntityAddEvent;
import me.ggboy.events.impl.PacketSendEvent;
import me.ggboy.events.impl.Render3DEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.modules.modes.SwingMode;
import me.ggboy.modules.movement.Blink;
import me.ggboy.render.RenderUtils;
import me.ggboy.render.color.ColorUtil;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.BooleanVisibility;
import me.ggboy.settings.ColorSetting;
import me.ggboy.settings.NumberSetting;
import me.ggboy.utils.math.Stopwatch;
import me.ggboy.utils.player.InventoryUtils;
import me.ggboy.utils.player.PlayerUtils;
import me.ggboy.utils.world.MiningUtils;
import me.ggboy.utils.world.PlacementUtils;
import me.ggboy.utils.world.WorldUtils;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.RespawnAnchorBlock;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
public class AnchorHelper extends Module {
   public NumberSetting range = new NumberSetting("range", "放置距离", 4.0F, 0.0F, 8.0F);
   public NumberSetting targetRange = new NumberSetting("targetRange", "目标距离", 5.0F, 1.0F, 8.0F);
   public NumberSetting placeDelay = new NumberSetting("placeDelay", "放置延迟", 0, 0, 30000);
   public BooleanSetting invSwap = new BooleanSetting("invSwap", "背包鬼手", false);
   public NumberSetting extraTimes = new NumberSetting("extraTimes", "", 0, 0, 6);
   public NumberSetting interactDelay = new NumberSetting("interactDelay", "荧石交互延迟", 0, 0, 1000);
   public BooleanSetting rotate = new BooleanSetting("rotate", "转头", true);
   public BooleanSetting instant = new BooleanSetting("instant", "无脑", true);
   public NumberSetting times = new NumberSetting("times", "", new BooleanVisibility(this.instant, true), 1, 1, 6);
   public BooleanSetting onlyFoot = new BooleanSetting("OnlyFoot", "只放脚", true);
   public BooleanSetting iECheck = new BooleanSetting("IECheck", "", false);
   public BooleanSetting burrowCheck = new BooleanSetting("burrowCheck", "如果对面burrow就不炸脚边的锚", true);
   public BooleanSetting advancePlace = new BooleanSetting("advancePlace", "如果关了，就会等能炸的锚炸完再放置。如果为开就会提前放置", true);
   public NumberSetting placeNums = new NumberSetting("placeNums", "提前的放置数量", new BooleanVisibility(this.advancePlace, true), 1, 1, 8);
   public BooleanSetting mineIngnore = new BooleanSetting("mineIngnore", "当快捷栏有锚时和荧石时 不挖锚", true);
   public BooleanSetting pauseOnUse = new BooleanSetting("PauseOnUse", "吃东西时停止", false);
   public BooleanSetting onlyMainHand = new BooleanSetting("OnlyMainHand", "只有主手吃东西时才暂停", new BooleanVisibility(this.pauseOnUse, true), true);
   public BooleanSetting render = new BooleanSetting("render", "开启渲染", true);
   public NumberSetting renderSpeed = new NumberSetting("renderSpeed", "渲染速度", new BooleanVisibility(this.render, true), 3.0F, 1.0F, 8.0F);
   public NumberSetting renderHeight = new NumberSetting("renderHeight", "渲染高度", new BooleanVisibility(this.render, true), 10, 0, 100);
   public ColorSetting outLineColor = new ColorSetting("outLineColor", "边框颜色", new BooleanVisibility(this.render, true), ColorUtil.getLightBlue40());
   public ColorSetting bottomColor = new ColorSetting("bottomColor", "渐变底部颜色", new BooleanVisibility(this.render, true), ColorUtil.getLightBlue40());
   public ColorSetting topColor = new ColorSetting("topColor", "渐变顶部颜色", new BooleanVisibility(this.render, true), ColorUtil.getLightBlue40());
   public ColorSetting dynamicSideColor1 = new ColorSetting("dynamicSideColor1", "动态颜色1", new BooleanVisibility(this.render, true), ColorUtil.getLightBlue40());
   public ColorSetting dynamicSideColor2 = new ColorSetting("dynamicSideColor2", "动态颜色2", new BooleanVisibility(this.render, true), ColorUtil.getLightBlue40());
   public boolean placementLocked = false;
   public Block block = null;
   private BlockPos pos = null;
   private PlayerEntity player = null;
   private Stopwatch stopwatch = new Stopwatch();
   private Stopwatch explodeTimer = new Stopwatch();
   private ConcurrentHashMap<BlockPos, Long> map = new ConcurrentHashMap<>();

   public Direction getClosestFace(BlockPos pos) {
      Direction direction = null;
      Vec3d eyePos = mc.player.getEyePos();
      Direction[] values = Direction.values();
      int i = values.length;
      int i2 = 0;
      if (i2 < i) {
         Direction direction2 = values[i2];
         Vec3d toCenterPos = pos.offset(direction2).toCenterPos();
         double d = PlayerUtils.distance(eyePos.x, eyePos.y, eyePos.z, toCenterPos.x, toCenterPos.y, toCenterPos.z);

         outerLoop:
         while (true) {
            Double doubleValue = d;
            direction = direction2;

            while (++i2 < i) {
               direction2 = values[i2];
               toCenterPos = pos.offset(direction2).toCenterPos();
               d = PlayerUtils.distance(eyePos.x, eyePos.y, eyePos.z, toCenterPos.x, toCenterPos.y, toCenterPos.z);
               if (doubleValue == null) {
                  continue outerLoop;
               }

               if (d < doubleValue) {
                  doubleValue = d;
                  direction = direction2;
               }
            }

            return direction;
         }
      } else {
         return direction;
      }
   }

   @EventHandler
   public void onPacketSend(PacketSendEvent event) {
      if (event.getPacket() instanceof PlayerActionC2SPacket arg
         && (arg.getAction() == Action.START_DESTROY_BLOCK || arg.getAction() == Action.ABORT_DESTROY_BLOCK || arg.getAction() == Action.STOP_DESTROY_BLOCK)
         )
       {
         if (WorldUtils.isInNether()) {
            return;
         }

         BlockPos pos = arg.getPos();
         this.findPlayerNearAnchor(pos);
         if (this.mineIngnore.getValue()
            && mc.world.getBlockState(pos).getBlock() == Blocks.RESPAWN_ANCHOR
            && (this.invSwap.getValue() ? InventoryUtils.findItems(Items.RESPAWN_ANCHOR).isFound() : InventoryUtils.findItemsInHandOrHotbar(Items.RESPAWN_ANCHOR).isFound())
            && (this.invSwap.getValue() ? InventoryUtils.findItems(Items.GLOWSTONE).isFound() : InventoryUtils.findItemsInHandOrHotbar(Items.GLOWSTONE).isFound())
            && !this.isPlayerInAnchorRange(pos, mc.player)) {
            event.setCancelled(true);
         }
      }
   }

   public PlayerEntity findTargetPlayer() {
      for (Entity entity : mc.world.getEntities()) {
         if (entity instanceof PlayerEntity
            && !entity.equals(mc.player)
            && !GGBoyClient.friendManager.isFriend(entity.getName().getString())
            && PlayerUtils.distanceTo(entity) <= this.targetRange.getValue().floatValue()) {
            return (PlayerEntity)entity;
         }
      }

      return null;
   }

   @EventHandler
   public void onEntityAdd(EntityAddEvent event) {
      if (this.iECheck.getValue()) {
         if (!((Blink)GGBoyClient.moduleManager.getModule(Blink.class)).isEnabled()) {
            if (this.player != null) {
               if (!WorldUtils.isInNether()) {
                  if (event.getEntity() instanceof ItemEntity arg && PlayerUtils.distanceTo(arg) < this.range.getValue().floatValue()) {
                     int i = mc.player.getInventory().selectedSlot;
                     List list = PlayerUtils.getSurroundPositions(this.player);
                     list.add(this.player.getBlockPos().down());

                     for (BlockPos pos : (Iterable<BlockPos>) (list)) {
                        if (arg.getBoundingBox().intersects(new Box(pos))) {
                           int i2 = InventoryUtils.findItemsInHandOrHotbar(Items.RESPAWN_ANCHOR).slot();
                           if (i2 == -1 && this.invSwap.getValue()) {
                              i2 = InventoryUtils.findInMainInventory(Items.RESPAWN_ANCHOR).slot();
                           }

                           if (i2 == -1) {
                              return;
                           }

                           if (i2 < 9) {
                              InventoryUtils.selectHotbarSlot(i2);
                           } else {
                              InventoryUtils.swapWithSelectedSlot(i2);
                           }

                           PlacementUtils.canPlaceAt(pos, true, this.rotate.getValue());
                           if (i2 < 9) {
                              InventoryUtils.selectHotbarSlot(i);
                           } else {
                              InventoryUtils.swapWithSelectedSlot(i2);
                           }

                           return;
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public PlayerEntity findPlayerNearAnchor(BlockPos pos) {
      Box box = new Box(pos);
      Box box2 = new Box(pos.north());
      Box box3 = new Box(pos.south());
      Box box4 = new Box(pos.west());
      Box box5 = new Box(pos.east());
      Box box6 = new Box(pos.up());
      Box box7 = new Box(pos.down());

      for (Entity entity : mc.world.getEntities()) {
         if (entity instanceof PlayerEntity
            && (
               entity.getBoundingBox().intersects(box2)
                  || entity.getBoundingBox().intersects(box3)
                  || entity.getBoundingBox().intersects(box4)
                  || entity.getBoundingBox().intersects(box5)
                  || entity.getBoundingBox().intersects(box6)
                  || entity.getBoundingBox().intersects(box7)
                  || entity.getBoundingBox().intersects(box)
            )
            && !entity.equals(mc.player)
            && !GGBoyClient.friendManager.isFriend(entity.getName().getString())) {
            this.player = (PlayerEntity)entity;
            this.block = mc.world.getBlockState(pos).getBlock();
            return this.player;
         }
      }

      this.player = null;
      return null;
   }

   public boolean isPlayerInAnchorRange(BlockPos pos, PlayerEntity player) {
      if (player != null && pos != null) {
         BlockPos blockPos = player.getBlockPos();

         for (Entity entity : mc.world.getEntities()) {
            if (player.equals(entity)
               && (
                  blockPos.equals(pos)
                     || blockPos.equals(pos.up())
                     || blockPos.equals(pos.down())
                     || blockPos.equals(pos.down().down())
                     || blockPos.equals(pos.north())
                     || blockPos.equals(pos.south())
                     || blockPos.equals(pos.west())
                     || blockPos.equals(pos.east())
                     || blockPos.equals(pos.north().down())
                     || blockPos.equals(pos.south().down())
                     || blockPos.equals(pos.west().down())
                     || blockPos.equals(pos.east().down())
                     || player.getBoundingBox().intersects(new Box(pos))
               )) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   @Override
   public void onDisable() {
   }

   public void chargeAnchor(BlockPos pos) {
      if (this.isAnchorCharged(pos)) {
         this.pos = pos;
      } else if (!pos.equals(this.pos)) {
         if (mc.world.getBlockState(pos).getBlock() == Blocks.RESPAWN_ANCHOR) {
            int i = InventoryUtils.findItemsInHandOrHotbar(Items.GLOWSTONE).slot();
            if (i == -1 && this.invSwap.getValue()) {
               i = InventoryUtils.findInMainInventory(Items.GLOWSTONE).slot();
            }

            if (i != -1) {
               Direction direction = this.getClosestFace(pos);
               int i2 = mc.player.getInventory().selectedSlot;
               if (i < 9) {
                  InventoryUtils.selectHotbarSlot(i);
               } else {
                  InventoryUtils.swapWithSelectedSlot(i);
               }

               PlacementUtils.interactBlock(pos, direction, this.rotate.getValue(), Hand.MAIN_HAND, SwingMode.All);
               if (i < 9) {
                  InventoryUtils.selectHotbarSlot(i2);
               } else {
                  InventoryUtils.swapWithSelectedSlot(i);
               }

               this.pos = pos;
            }
         }
      }
   }

   public List getCandidatePositions(PlayerEntity player) {
      ArrayList list = new ArrayList();
      if (!player.isDead() && !player.isRemoved()) {
         BlockPos blockPos = player.getBlockPos();
         ArrayList list2 = new ArrayList();
         list2.addAll(
            Arrays.asList(
               blockPos.down(),
               blockPos.offset(Direction.NORTH),
               blockPos.offset(Direction.SOUTH),
               blockPos.offset(Direction.WEST),
               blockPos.offset(Direction.EAST),
               blockPos.up().up(),
               blockPos.up(),
               blockPos.offset(Direction.NORTH).up(),
               blockPos.offset(Direction.SOUTH).up(),
               blockPos.offset(Direction.WEST).up(),
               blockPos.offset(Direction.EAST).up()
            )
         );
         if (player.getPose() == EntityPose.SWIMMING) {
            list2.remove(blockPos.up().up());
            list2.remove(blockPos.north().up());
            list2.remove(blockPos.south().up());
            list2.remove(blockPos.west().up());
            list2.remove(blockPos.east().up());
         }

         for (BlockPos pos : (Iterable<BlockPos>) (list2)) {
            if ((!pos.equals(blockPos.up()) || player.getPose() == EntityPose.SWIMMING)
               && PlayerUtils.distanceTo(pos) <= this.range.getValue().floatValue()
               && mc.world.getBlockState(pos).getBlock() == Blocks.AIR
               && PlacementUtils.getPlaceDirection(pos, true) != null
               && MiningUtils.canPlaceObsidianStrict(pos, false)
               && (
                  !this.onlyFoot.getValue()
                     || pos.getY() <= player.getY()
                     || pos.getY() == (player.getPose() == EntityPose.SWIMMING ? blockPos.up().getY() : blockPos.up().up().getY())
               )) {
               list.add(pos);
            }
         }

         return list;
      } else {
         return list;
      }
   }

   public AnchorHelper() {
      super("AnchorHelper", "锚助手", ModuleCategory.COMBAT);
      this.setDescription("锚助手");
   }

   public BlockPos selectBestAnchorPos(PlayerEntity player, boolean flag) {
      if (player != null && !player.isRemoved() && !player.isDead()) {
         ArrayList list = new ArrayList();
         BlockPos blockPos = player.getBlockPos();
         list.addAll(
            Arrays.asList(
               blockPos,
               blockPos.up(),
               blockPos.up().up(),
               blockPos.down(),
               blockPos.offset(Direction.NORTH),
               blockPos.offset(Direction.SOUTH),
               blockPos.offset(Direction.WEST),
               blockPos.offset(Direction.EAST),
               blockPos.offset(Direction.NORTH).up(),
               blockPos.offset(Direction.SOUTH).up(),
               blockPos.offset(Direction.WEST).up(),
               blockPos.offset(Direction.EAST).up()
            )
         );
         if (this.burrowCheck.getValue()) {
            List list2 = PlayerUtils.getOccupiedPositions(player);
            Iterator iterator = list2.iterator();

            outerLoop2:
            while (iterator.hasNext()) {
               BlockPos pos = (BlockPos)iterator.next();
               if (mc.world.getBlockState(pos).isFullCube(mc.world, pos)) {
                  if (mc.world.getBlockState(pos).getBlock() == Blocks.OBSIDIAN || mc.world.getBlockState(pos).getBlock() == Blocks.BEDROCK) {
                     while (!this.isAnchorCharged(pos) || !(PlayerUtils.distanceTo(pos) <= this.range.getValue().floatValue()) || !flag) {
                        if (PlayerUtils.distanceTo(pos) <= this.range.getValue().floatValue()
                           && mc.world.getBlockState(pos).getBlock() == Blocks.RESPAWN_ANCHOR
                           && (Integer)mc.world.getBlockState(pos).get(RespawnAnchorBlock.CHARGES) == 0
                           && !flag) {
                           return pos;
                        }

                        do {
                           if (!iterator.hasNext()) {
                              list.removeAll(
                                 Arrays.asList(
                                    blockPos.offset(Direction.NORTH),
                                    blockPos.offset(Direction.SOUTH),
                                    blockPos.offset(Direction.WEST),
                                    blockPos.offset(Direction.EAST),
                                    blockPos.down()
                                 )
                              );
                              break outerLoop2;
                           }

                           pos = (BlockPos)iterator.next();
                        } while (!mc.world.getBlockState(pos).isFullCube(mc.world, pos));

                        if (mc.world.getBlockState(pos).getBlock() != Blocks.OBSIDIAN && mc.world.getBlockState(pos).getBlock() == Blocks.BEDROCK
                           )
                         {
                        }
                     }

                     return pos;
                  }

                  if (this.isAnchorCharged(pos) && PlayerUtils.distanceTo(pos) <= this.range.getValue().floatValue() && flag) {
                     return pos;
                  }

                  if (PlayerUtils.distanceTo(pos) <= this.range.getValue().floatValue()
                     && mc.world.getBlockState(pos).getBlock() == Blocks.RESPAWN_ANCHOR
                     && (Integer)mc.world.getBlockState(pos).get(RespawnAnchorBlock.CHARGES) == 0
                     && !flag) {
                     return pos;
                  }
               }
            }
         }

         if (player.getPose() == EntityPose.SWIMMING) {
            list.remove(blockPos.up().up());
            list.remove(blockPos.north().up());
            list.remove(blockPos.south().up());
            list.remove(blockPos.west().up());
            list.remove(blockPos.east().up());
         }

         for (BlockPos pos2 : (Iterable<BlockPos>) (list)) {
            if (this.isAnchorCharged(pos2) && PlayerUtils.distanceTo(pos2) <= this.range.getValue().floatValue() && flag) {
               return pos2;
            }

            if (PlayerUtils.distanceTo(pos2) <= this.range.getValue().floatValue()
               && mc.world.getBlockState(pos2).getBlock() == Blocks.RESPAWN_ANCHOR
               && mc.world.getBlockState(pos2).contains(RespawnAnchorBlock.CHARGES)
               && (Integer)mc.world.getBlockState(pos2).get(RespawnAnchorBlock.CHARGES) == 0
               && !flag) {
               return pos2;
            }
         }

         return null;
      } else {
         return null;
      }
   }

   public boolean isAnchorCharged(BlockPos pos) {
      Block block = mc.world.getBlockState(pos).getBlock();
      if (block != Blocks.RESPAWN_ANCHOR) {
         return false;
      } else {
         RespawnAnchorBlock respawnAnchorBlock = (RespawnAnchorBlock)block;
         return (Integer)mc.world.getBlockState(pos).get(RespawnAnchorBlock.CHARGES) > 0;
      }
   }

   @EventHandler
   public void onRender3D(Render3DEvent event) {
      if (this.isInWorld()) {
         if (this.render.getValue() && this.map.size() > 0) {
            for (BlockPos pos : this.map.keySet()) {
               long l = System.currentTimeMillis() - (Long)this.map.get(pos);
               if (l <= 300L) {
                  double d = pos.getX() + (double)l / (100.0F * this.renderSpeed.getValue().floatValue());
                  double d2 = pos.getY()
                     + (double)l / (100.0F * this.renderSpeed.getValue().floatValue())
                     - 0.01 * this.renderHeight.getValue().intValue();
                  double d3 = pos.getZ() + (double)l / (100.0F * this.renderSpeed.getValue().floatValue());
                  double d4 = pos.getX() + 1 - (double)l / (100.0F * this.renderSpeed.getValue().floatValue());
                  double d5 = pos.getY() + (double)l / (100.0F * this.renderSpeed.getValue().floatValue());
                  double d6 = pos.getZ() + 1 - (double)l / (100.0F * this.renderSpeed.getValue().floatValue());
                  RenderUtils.queueFilledBox(event.getMatrices(), new Box(d, d2, d3, d4, d5, d6), this.dynamicSideColor1.getColor());
                  double d7 = pos.getX();
                  double d8 = pos.getY() + (1.0 - 0.01 * this.renderHeight.getValue().intValue() - l / 300.0);
                  double d9 = pos.getZ();
                  double d10 = pos.getX() + 1;
                  double d11 = pos.getY() + (1.0 - l / 300.0);
                  double d12 = pos.getZ() + 1;
                  RenderUtils.queueFilledBox(event.getMatrices(), new Box(d7, d8, d9, d10, d11, d12), this.dynamicSideColor2.getColor());
                  double d13 = pos.getX();
                  double d14 = pos.getY();
                  double d15 = pos.getZ();
                  double d16 = pos.getX() + 1;
                  double d17 = pos.getY() + 1;
                  double d18 = pos.getZ() + 1;
                  RenderUtils.queueFilledBox(
                     event.getMatrices(), new Box(d13, d14, d15, d16, d17, d18), this.topColor.getColor(), this.bottomColor.getColor()
                  );
                  RenderUtils.queueBoxOutline(event.getMatrices(), new Box(d13, d14, d15, d16, d17, d18), this.outLineColor.getColor());
               } else {
                  this.map.remove(pos);
               }
            }
         }
      }
   }

   @EventHandler(priority = 999)
   public void onClientTick(ClientTickEvent event) {
      if (this.isInWorld()) {
         if (WorldUtils.isInNether()) {
            if (!this.placementLocked) {
               this.sendInfoMessage("当前维度不能使用重生锚!");
               this.placementLocked = true;
            }
         } else {
            this.placementLocked = false;
            if (!this.pauseOnUse.getValue()
               || this.onlyMainHand.getValue()
               || !mc.player.isUsingItem()
                  && (!mc.options.useKey.isPressed() || mc.player.getMainHandStack().getItem().getComponents().get(DataComponentTypes.FOOD) == null)
                  && mc.player.getOffHandStack().getItem().getComponents().get(DataComponentTypes.FOOD) == null) {
               if (!this.pauseOnUse.getValue()
                  || !this.onlyMainHand.getValue()
                  || !mc.player.isUsingItem()
                  || !mc.player.getActiveHand().equals(Hand.MAIN_HAND)) {
                  if (this.pos != null && this.isAnchorCharged(this.pos) && this.player != null) {
                     this.processAnchor(this.pos);
                  } else {
                     this.pos = null;
                     if (this.player == null) {
                        this.player = this.findTargetPlayer();
                     } else {
                        if (PlayerUtils.distanceTo(this.player) > this.targetRange.getValue().floatValue() || this.player.isDead()) {
                           this.player = null;
                           return;
                        }

                        BlockPos pos = this.selectBestAnchorPos(this.player, true);
                        if (pos != null && this.isPlayerInAnchorRange(pos, this.player)) {
                           this.processAnchor(pos);
                           return;
                        }

                        pos = this.selectBestAnchorPos(this.player, false);
                        if (pos != null && this.isPlayerInAnchorRange(pos, this.player) && this.explodeTimer.hasPassed(this.interactDelay.getValue().intValue())) {
                           this.chargeAnchor(pos);
                           this.explodeTimer.reset();
                        }

                        if (!this.advancePlace.getValue() && pos != null) {
                           return;
                        }

                        List list = this.getCandidatePositions(this.player);
                        if (list.size() == 0) {
                           return;
                        }

                        if (!this.stopwatch.hasPassed(this.placeDelay.getValue().intValue())) {
                           return;
                        }

                        int i = Math.min(list.size(), this.placeNums.getValue().intValue());
                        int i2 = mc.player.getInventory().selectedSlot;

                        for (int i3 = 0; i3 < i; i3++) {
                           if (this.isPlayerInAnchorRange((BlockPos)list.get(i3), this.player)) {
                              int i4 = InventoryUtils.findItemsInHandOrHotbar(Items.RESPAWN_ANCHOR).slot();
                              if (i4 == -1 && this.invSwap.getValue()) {
                                 i4 = InventoryUtils.findInMainInventory(Items.RESPAWN_ANCHOR).slot();
                              }

                              if (i4 == -1) {
                                 return;
                              }

                              if (i4 < 9) {
                                 InventoryUtils.selectHotbarSlot(i4);
                              } else {
                                 InventoryUtils.swapWithSelectedSlot(i4);
                              }

                              PlacementUtils.canPlaceAt((BlockPos)list.get(i3), true, this.rotate.getValue());
                              if (Blocks.RESPAWN_ANCHOR != this.block) {
                                 for (int j = 0; j < this.extraTimes.getValue().intValue(); j++) {
                                    PlacementUtils.canPlaceAt((BlockPos)list.get(i3), true, this.rotate.getValue());
                                 }
                              }

                              if (i4 < 9) {
                                 InventoryUtils.selectHotbarSlot(i2);
                              } else {
                                 InventoryUtils.swapWithSelectedSlot(i4);
                              }
                           }
                        }

                        this.stopwatch.reset();
                     }
                  }
               }
            }
         }
      }
   }

   @Override
   public void onEnable() {
      this.pos = null;
      this.player = null;
      this.stopwatch.reset();
      this.explodeTimer.reset();
      this.block = null;
      this.placementLocked = false;
   }

   public Direction getOppositeHorizontal(Direction direction) {
      switch (direction) {
         case NORTH:
            return Direction.SOUTH;
         case SOUTH:
            return Direction.NORTH;
         case EAST:
            return Direction.WEST;
         case WEST:
            return Direction.EAST;
         default:
            return direction;
      }
   }

   public void processAnchor(BlockPos pos) {
      if (!this.map.containsKey(pos)) {
         this.map.put(pos, System.currentTimeMillis());
      }

      if (!this.isPlayerInAnchorRange(pos, mc.player) || PlayerUtils.isInSolidBlock(mc.player)) {
         if (mc.world.getBlockState(pos).getBlock() == Blocks.RESPAWN_ANCHOR) {
            if (this.player != null && !this.player.isDead()) {
               if (this.burrowCheck.getValue()
                  && (
                     mc.world.getBlockState(this.player.getBlockPos()).getBlock() == Blocks.BEDROCK
                        || mc.world.getBlockState(this.player.getBlockPos()).getBlock() == Blocks.OBSIDIAN
                  )
                  && pos.getY() <= this.player.getBlockPos().getY()) {
                  if (pos.equals(this.pos)) {
                     this.pos = null;
                     this.map.remove(pos);
                  }
               } else {
                  int i = InventoryUtils.findItemsInHandOrHotbar(Items.RESPAWN_ANCHOR).slot();
                  if (i == -1 && this.invSwap.getValue()) {
                     i = InventoryUtils.findInMainInventory(Items.RESPAWN_ANCHOR).slot();
                  }

                  int i2;
                  if (i == -1) {
                     i = InventoryUtils.findNonMatchingHotbarSlot(Items.GLOWSTONE).slot();
                     if (i == -1) {
                        return;
                     }

                     Direction direction = this.getClosestFace(pos);
                     i2 = mc.player.getInventory().selectedSlot;
                     if (i < 9) {
                        InventoryUtils.selectHotbarSlot(i);
                     } else {
                        InventoryUtils.swapWithSelectedSlot(i);
                     }

                     PlacementUtils.interactBlock(pos, direction, this.rotate.getValue(), Hand.MAIN_HAND, SwingMode.All);
                  } else {
                     Direction direction2 = this.getClosestFace(pos);
                     i2 = mc.player.getInventory().selectedSlot;
                     if (i < 9) {
                        InventoryUtils.selectHotbarSlot(i);
                     } else {
                        InventoryUtils.swapWithSelectedSlot(i);
                     }

                     PlacementUtils.interactBlock(pos, direction2, this.rotate.getValue(), Hand.MAIN_HAND, SwingMode.All);
                     if (this.instant.getValue()
                        && (
                           !this.onlyFoot.getValue()
                              || pos.getY() <= this.player.getY()
                              || pos.getY()
                                 == (
                                    this.player.getPose() == EntityPose.SWIMMING
                                       ? this.player.getBlockPos().up().getY()
                                       : this.player.getBlockPos().up().up().getY()
                                 )
                        )) {
                        for (int i3 = 0; i3 < this.times.getValue().intValue(); i3++) {
                           PlacementUtils.canPlaceAt(pos);
                        }
                     }
                  }

                  if (i < 9) {
                     InventoryUtils.selectHotbarSlot(i2);
                  } else {
                     InventoryUtils.swapWithSelectedSlot(i);
                  }
               }
            } else {
               this.player = null;
            }
         }
      }
   }
}
