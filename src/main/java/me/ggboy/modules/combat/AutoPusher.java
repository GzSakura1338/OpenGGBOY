package me.ggboy.modules.combat;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.events.impl.Render3DEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.modules.movement.Blink;
import me.ggboy.modules.movement.FlyOnFirstTime;
import me.ggboy.modules.movement.HoleSnap;
import me.ggboy.render.RenderUtils;
import me.ggboy.render.color.ColorUtil;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.BooleanVisibility;
import me.ggboy.settings.ColorSetting;
import me.ggboy.settings.NumberSetting;
import me.ggboy.utils.player.InventoryUtils;
import me.ggboy.utils.player.PlayerUtils;
import me.ggboy.utils.world.MiningUtils;
import me.ggboy.utils.world.PlaceMsg;
import me.ggboy.utils.world.PlacementUtils;
import net.minecraft.block.PistonBlock;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.component.ComponentMap;
import net.minecraft.component.ComponentType;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
public class AutoPusher extends Module {
   public NumberSetting targetRange = new NumberSetting("TargetRange", "目标选择距离.", 6.0F, 1.0F, 8.0F);
   public NumberSetting placeRange = new NumberSetting("PlaceRange", "方块的放置距离.", 6.0F, 1.0F, 8.0F);
   public BooleanSetting pushDown = new BooleanSetting("PushDown", "推趴下.", false);
   public BooleanSetting pushOut = new BooleanSetting("PushOut", "推出方块.", true);
   public BooleanSetting pushIn = new BooleanSetting("PushIn", "推进方块.", false);
   public NumberSetting intersect = new NumberSetting("Intersect", "交互距离.", 0.2F, 0, 0.49F);
   public NumberSetting delay = new NumberSetting("Delay", "延迟.", 0, 0, 20);
   public BooleanSetting pauseOnUse = new BooleanSetting("pauseOnUse", "使用时暂停", true);
   public BooleanSetting onlyMainHand = new BooleanSetting("onlyMainHand", "只有主手使用时暂停", new BooleanVisibility(this.pauseOnUse, true), true);
   public BooleanSetting invSwap = new BooleanSetting("InvSwap", "背包鬼手", false);
   public BooleanSetting pauseOnFly = new BooleanSetting("PauseOnFly", "飞行时停止", true);
   public BooleanSetting render = new BooleanSetting("Render", "渲染", true);
   public ColorSetting pistonSideColor = new ColorSetting("PistonSideColor", "活塞面颜色", new BooleanVisibility(this.render, true), ColorUtil.getLightBlue());
   public ColorSetting pistonlineColor = new ColorSetting("PistonlineColor", "活塞边框颜色", new BooleanVisibility(this.render, true), ColorUtil.getLightBlue());
   public ColorSetting redStoneSideColor = new ColorSetting("RedStoneSideColor", "红石面颜色", new BooleanVisibility(this.render, true), ColorUtil.getLightBlue());
   public ColorSetting redStoneLineColor = new ColorSetting("RedStoneLineColor", "红石边框颜色", new BooleanVisibility(this.render, true), ColorUtil.getLightBlue());
   private List<PlayerEntity> players = new ArrayList<>();
   private PlaceMsg placeMsg = null;
   private int delayTicks = 0;

   public boolean hasHeadClearance(PlayerEntity player) {
      List list = PlayerUtils.getOccupiedPositions(player);

      for (BlockPos pos : (Iterable<BlockPos>) (list)) {
         BlockPos pos2 = player.getPose() == EntityPose.SWIMMING ? pos.up() : pos.up().up();
         if (mc.world.getBlockState(pos2).getBlock().asItem() != Items.AIR && mc.world.getBlockState(pos2).getBlock().asItem() != Items.COBWEB) {
            return false;
         }
      }

      return true;
   }

   @EventHandler
   public void onRender3D(Render3DEvent event) {
      if (this.render.getValue()) {
         if (this.placeMsg != null) {
            BlockPos pistonPos = this.placeMsg.getPistonPos();
            BlockPos redStonePos = this.placeMsg.getRedStonePos();
            if (pistonPos != null) {
               double d = pistonPos.getX();
               double d2 = pistonPos.getY();
               double d3 = pistonPos.getZ();
               double d4 = pistonPos.getX() + 1;
               double d5 = pistonPos.getY() + 1;
               double d6 = pistonPos.getZ() + 1;
               RenderUtils.queueBoxOutline(event.getMatrices(), new Box(d, d2, d3, d4, d5, d6), this.pistonlineColor.getColor());
               RenderUtils.queueFilledBox(event.getMatrices(), new Box(d, d2, d3, d4, d5, d6), this.pistonSideColor.getColor());
            }

            if (redStonePos != null) {
               double d7 = redStonePos.getX();
               double d8 = redStonePos.getY();
               double d9 = redStonePos.getZ();
               double d10 = redStonePos.getX() + 1;
               double d11 = redStonePos.getY() + 1;
               double d12 = redStonePos.getZ() + 1;
               RenderUtils.queueBoxOutline(event.getMatrices(), new Box(d7, d8, d9, d10, d11, d12), this.redStoneLineColor.getColor());
               RenderUtils.queueFilledBox(event.getMatrices(), new Box(d7, d8, d9, d10, d11, d12), this.redStoneSideColor.getColor());
            }
         }
      }
   }

   public boolean canPlacePistonAt(Direction direction, BlockPos pos, BlockPos pos2) {
      if (mc.world.getBlockState(pos).getBlock().asItem() == Items.AIR
            && PlayerUtils.eyeDistanceTo(pos) < this.placeRange.getValue().floatValue()
            && MiningUtils.canPlaceObsidianStrict(pos, true)
         || mc.world.getBlockState(pos).getBlock().asItem() == Items.PISTON
            && !(Boolean)mc.world.getBlockState(pos).get(PistonBlock.EXTENDED)
            && mc.world.getBlockState(pos).get(PistonBlock.FACING) == direction) {
         if (!PlacementUtils.hasPlaceDirection(pos, true) && mc.world.getBlockState(pos).getBlock().asItem() != Items.PISTON) {
            for (Direction direction2 : Direction.values()) {
               BlockPos pos3 = pos.offset(direction2);
               if (!pos3.equals(pos2)
                  && !pos3.equals(pos2.up())
                  && (MiningUtils.canPlaceObsidianStrict(pos3, true) || mc.world.getBlockState(pos3).getBlock().asItem() == Items.REDSTONE_BLOCK)
                  && (
                     PlayerUtils.eyeDistanceTo(pos3) <= this.placeRange.getValue().floatValue()
                           && mc.world.getBlockState(pos3).isReplaceable()
                           && PlacementUtils.hasPlaceDirection(pos3, true)
                        || mc.world.getBlockState(pos3).getBlock().asItem() == Items.REDSTONE_BLOCK
                  )
                  && PlacementUtils.hasSupportSideIncluding(pos, true, direction2)) {
                  if (mc.world.getBlockState(pos3).getBlock().asItem() == Items.REDSTONE_BLOCK) {
                     this.placeMsg = new PlaceMsg(this, pos, null, direction, false);
                  } else {
                     this.placeMsg = new PlaceMsg(this, pos, pos3, direction, false);
                  }

                  return true;
               }
            }
         } else {
            for (Direction direction3 : Direction.values()) {
               BlockPos pos4 = pos.offset(direction3);
               if (!pos4.equals(pos2)
                  && !pos4.equals(pos2.up())
                  && (MiningUtils.canPlaceObsidianStrict(pos4, true) || mc.world.getBlockState(pos4).getBlock().asItem() == Items.REDSTONE_BLOCK)
                  && (
                     PlayerUtils.eyeDistanceTo(pos4) <= this.placeRange.getValue().floatValue()
                           && mc.world.getBlockState(pos4).isReplaceable()
                           && PlacementUtils.hasSupportSideIncluding(pos4, true, direction3.getOpposite())
                        || mc.world.getBlockState(pos4).getBlock().asItem() == Items.REDSTONE_BLOCK
                  )) {
                  if (mc.world.getBlockState(pos4).getBlock().asItem() == Items.REDSTONE_BLOCK) {
                     this.placeMsg = new PlaceMsg(this, pos, null, direction, true);
                  } else {
                     this.placeMsg = new PlaceMsg(this, pos, pos4, direction, true);
                  }

                  if (mc.world.getBlockState(pos).getBlock().asItem() == Items.PISTON) {
                     this.placeMsg.setPistonPos(null);
                  }

                  return true;
               }
            }
         }
      }

      return false;
   }

   public List getIntersectingBlocks(PlayerEntity player) {
      ArrayList list = new ArrayList();
      List list2 = PlayerUtils.getOccupiedPositions(player);
      float f = this.intersect.getValue().floatValue();

      for (BlockPos pos : (Iterable<BlockPos>) (list2)) {
         if (mc.world.getBlockState(pos).isFullCube(mc.world, pos)
            && (
               player.getBoundingBox().minX >= pos.getX() + f && player.getBoundingBox().minX <= pos.getX() + (1.0F - f)
                  || player.getBoundingBox().maxX >= pos.getX() + f && player.getBoundingBox().maxX <= pos.getX() + (1.0F - f)
            )
            && (
               player.getBoundingBox().minZ >= pos.getZ() + f && player.getBoundingBox().minZ <= pos.getZ() + (1.0F - f)
                  || player.getBoundingBox().maxZ >= pos.getZ() + f && player.getBoundingBox().maxZ <= pos.getZ() + (1.0F - f)
            )) {
            list.add(pos);
         }
      }

      return list;
   }

   @Override
   public void onDisable() {
      this.delayTicks = 500;
   }

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      if (this.isInWorld()) {
         if (!this.pauseOnFly.getValue()
            || !mc.player.isGliding()
               && (
                  !((FlyOnFirstTime)GGBoyClient.moduleManager.getModule(FlyOnFirstTime.class)).isEnabled()
                     || !((FlyOnFirstTime)GGBoyClient.moduleManager.getModule(FlyOnFirstTime.class)).armorFly.getValue()
               )) {
            if (this.pauseOnUse.getValue() && !this.onlyMainHand.getValue()) {
               if (mc.player.isUsingItem()
                  || mc.options.useKey.isPressed() && mc.player.getMainHandStack().getItem().getComponents().get(DataComponentTypes.FOOD) != null) {
                  return;
               }

               ComponentMap components = mc.player.getOffHandStack().getItem().getComponents();
               ComponentType FOOD = DataComponentTypes.FOOD;
               if (components.get(FOOD) != null) {
                  return;
               }
            }

            if (this.pauseOnUse.getValue() && this.onlyMainHand.getValue() && mc.player.isUsingItem()) {
               Hand activeHand = mc.player.getActiveHand();
               Hand MAIN_HAND = Hand.MAIN_HAND;
               if (activeHand.equals(MAIN_HAND)) {
                  return;
               }
            }

            if (this.delayTicks < this.delay.getValue().intValue()) {
               this.delayTicks++;
            } else {
               PistonCrystal pistonCrystal = (PistonCrystal)GGBoyClient.moduleManager.getModule(PistonCrystal.class);
               if (!pistonCrystal.isEnabled() || pistonCrystal.pos == null && pistonCrystal.pistonBasePos == null && pistonCrystal.pistonPos == null) {
                  if (!((Blink)GGBoyClient.moduleManager.getModule(Blink.class)).isEnabled()) {
                     if (!((HoleSnap)GGBoyClient.moduleManager.getModule(HoleSnap.class)).isEnabled() || PlayerUtils.isSurrounded(mc.player)) {
                        if (!((FlyOnFirstTime)GGBoyClient.moduleManager.getModule(FlyOnFirstTime.class)).isEnabled()
                           || !((FlyOnFirstTime)GGBoyClient.moduleManager.getModule(FlyOnFirstTime.class)).armorFly.getValue()
                           || !PlayerUtils.isInSolidBlock(mc.player)) {
                           int i = InventoryUtils.findItemsInHandOrHotbar(Items.PISTON).slot();
                           if (i == -1 && this.invSwap.getValue()) {
                              i = InventoryUtils.findInMainInventory(Items.PISTON).slot();
                           }

                           int i2 = InventoryUtils.findItemsInHandOrHotbar(Items.REDSTONE_BLOCK).slot();
                           if (i2 == -1 && this.invSwap.getValue()) {
                              i2 = InventoryUtils.findInMainInventory(Items.REDSTONE_BLOCK).slot();
                           }

                           if (i != -1 && i2 != -1) {
                              this.players.clear();
                              this.placeMsg = null;

                              for (Entity entity : mc.world.getEntities()) {
                                 if (entity instanceof PlayerEntity
                                    && entity != mc.player
                                    && PlayerUtils.distanceTo(entity) < this.targetRange.getValue().floatValue()
                                    && !GGBoyClient.friendManager.isFriend(entity.getName().getString())) {
                                    this.players.add((PlayerEntity)entity);
                                 }
                              }

                              if (!this.players.isEmpty()) {
                                 this.players.sort((arg, arg2) -> {
                                    ClientPlayerEntity player = mc.player;
                                    return (int)(arg.distanceTo(player) - arg2.distanceTo(mc.player));
                                 });
                                 Iterator iterator = this.players.iterator();

                                 while (iterator.hasNext()) {
                                    PlayerEntity player2 = (PlayerEntity)iterator.next();
                                    if (this.findPushPlan(player2)) {
                                       break;
                                    }
                                 }

                                 if (this.placeMsg != null) {
                                    this.delayTicks = 0;
                                    int i3 = mc.player.getInventory().selectedSlot;
                                    if (this.placeMsg.pistonFirst) {
                                       if (this.placeMsg.getPistonPos() != null) {
                                          if (i < 9) {
                                             InventoryUtils.selectHotbarSlot(i);
                                             PlacementUtils.placeWithFacing(this.placeMsg.getPistonPos(), true, true, this.placeMsg.getDirection().getOpposite());
                                             InventoryUtils.selectHotbarSlot(i3);
                                          } else {
                                             InventoryUtils.swapWithSelectedSlot(i);
                                             PlacementUtils.placeWithFacing(this.placeMsg.getPistonPos(), true, true, this.placeMsg.getDirection().getOpposite());
                                             InventoryUtils.swapWithSelectedSlot(i);
                                          }
                                       }

                                       if (this.placeMsg.getRedStonePos() != null) {
                                          if (i2 < 9) {
                                             InventoryUtils.selectHotbarSlot(i2);
                                             PlacementUtils.canPlaceAt(this.placeMsg.getRedStonePos());
                                             InventoryUtils.selectHotbarSlot(i3);
                                          } else {
                                             InventoryUtils.swapWithSelectedSlot(i2);
                                             PlacementUtils.canPlaceAt(this.placeMsg.getRedStonePos());
                                             InventoryUtils.swapWithSelectedSlot(i2);
                                          }
                                       }
                                    } else {
                                       if (this.placeMsg.getRedStonePos() != null) {
                                          if (i2 < 9) {
                                             InventoryUtils.selectHotbarSlot(i2);
                                             PlacementUtils.canPlaceAt(this.placeMsg.getRedStonePos());
                                             InventoryUtils.selectHotbarSlot(i3);
                                          } else {
                                             InventoryUtils.swapWithSelectedSlot(i2);
                                             PlacementUtils.canPlaceAt(this.placeMsg.getRedStonePos());
                                             InventoryUtils.swapWithSelectedSlot(i2);
                                          }
                                       }

                                       if (i < 9) {
                                          InventoryUtils.selectHotbarSlot(i);
                                          PlacementUtils.placeWithFacing(this.placeMsg.getPistonPos(), true, true, this.placeMsg.getDirection().getOpposite());
                                          InventoryUtils.selectHotbarSlot(i3);
                                       } else {
                                          InventoryUtils.swapWithSelectedSlot(i);
                                          PlacementUtils.placeWithFacing(this.placeMsg.getPistonPos(), true, true, this.placeMsg.getDirection().getOpposite());
                                          InventoryUtils.swapWithSelectedSlot(i);
                                       }
                                    }
                                 }
                              }
                           } else {
                              this.placeMsg = null;
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public AutoPusher() {
      super("AutoPusher", "活塞推人", ModuleCategory.COMBAT);
      this.setDescription("活塞推人");
   }

   @Override
   public void onEnable() {
      this.delayTicks = 500;
   }

   public boolean findPushPlan(PlayerEntity player) {
      if (player == null) {
         this.placeMsg = null;
         return false;
      } else {
         List list = this.getIntersectingBlocks(player);
         List list2 = PlayerUtils.getOccupiedPositions(player);
         if (this.pushOut.getValue()) {
            outerLoop:
            for (BlockPos pos : (Iterable<BlockPos>) (list)) {
               if (mc.world.getBlockState(pos).isSolid()
                  && player.getPose() != EntityPose.SWIMMING
                  && mc.world.getBlockState(pos.up()).getBlock().asItem() == Items.AIR) {
                  ClientWorld world = mc.world;
                  BlockPos pos2 = pos.up();
                  if (!world.getBlockState(pos2).isSolid()) {
                     ArrayList list3 = new ArrayList();

                     for (Direction direction : Direction.values()) {
                        if (direction != Direction.UP
                           && direction != Direction.DOWN
                           && !mc.world.getBlockState(pos.offset(direction)).isSolid()
                           && mc.world.getBlockState(pos.offset(direction)).getBlock().asItem() == Items.AIR) {
                           list3.add(direction);
                        }
                     }

                     if (!list3.isEmpty()) {
                        Iterator iterator = ((List)list3).iterator();

                        while (iterator.hasNext()) {
                           Direction direction2;
                           label239: {
                              direction2 = (Direction)iterator.next();
                              if (mc.world.getBlockState(pos.offset(direction2).up()).getBlock().asItem() != Items.AIR) {
                                 Box boundingBox = player.getBoundingBox();
                                 Box box = new Box(pos.offset(direction2));
                                 if (!boundingBox.intersects(box)) {
                                    break label239;
                                 }
                              }

                              Direction opposite = direction2.getOpposite();
                              BlockPos pos3 = pos.offset(opposite).up();
                              if (this.canPlacePistonAt(direction2, pos3, pos)) {
                                 return true;
                              }
                           }

                           for (Direction direction3 : Direction.values()) {
                              if (direction3 != Direction.DOWN
                                 && direction3 != Direction.UP
                                 && direction3 != direction2
                                 && direction3 != direction2.getOpposite()
                                 && player.getBoundingBox().intersects(new Box(pos.offset(direction3)))
                                 && mc.world.getBlockState(pos.offset(direction3)).getBlock().asItem() == Items.AIR) {
                                 Direction opposite2 = direction2.getOpposite();
                                 BlockPos pos4 = pos.offset(opposite2).offset(direction3);
                                 if (this.canPlacePistonAt(direction2, pos4, pos)) {
                                    return true;
                                 }
                              }
                           }
                        }
                     }
                     continue;
                  }
               }

               if (mc.world.getBlockState(pos).isSolid() && mc.world.getBlockState(pos.up()).isSolid() && player.getPose() != EntityPose.SWIMMING) {
                  ArrayList list4 = new ArrayList();

                  for (Direction direction4 : Direction.values()) {
                     if (direction4 != Direction.UP
                        && direction4 != Direction.DOWN
                        && !mc.world.getBlockState(pos.offset(direction4)).isSolid()
                        && mc.world.getBlockState(pos.offset(direction4)).getBlock().asItem() == Items.AIR) {
                        list4.add(direction4);
                     }
                  }

                  if (!((List)list4).isEmpty()) {
                     Iterator iterator2 = list4.iterator();

                     while (true) {
                        Box box2;
                        Direction direction5;
                        Box box3;
                        do {
                           if (!iterator2.hasNext()) {
                              continue outerLoop;
                           }

                           direction5 = (Direction)iterator2.next();
                           if (mc.world.getBlockState(pos.offset(direction5).up()).getBlock().asItem() == Items.AIR) {
                              break;
                           }

                           box3 = player.getBoundingBox();
                           box2 = new Box(pos.offset(direction5));
                        } while (!box3.intersects(box2));

                        for (Direction direction6 : Direction.values()) {
                           if (direction6 != Direction.DOWN && direction6 != Direction.UP && direction6 != direction5 && direction6 != direction5.getOpposite()) {
                              if (player.getBoundingBox().intersects(new Box(pos.offset(direction6)))) {
                                 ClientWorld world2 = mc.world;
                                 BlockPos pos5 = pos.offset(direction6);
                                 if (world2.getBlockState(pos5).getBlock().asItem() == Items.AIR) {
                                    BlockPos pos6 = pos.offset(direction5.getOpposite()).offset(direction6);
                                    if (this.canPlacePistonAt(direction5, pos6, pos)) {
                                       return true;
                                    }
                                 }
                              }

                              if (player.getBoundingBox().intersects(new Box(pos.offset(direction6)))) {
                                 ClientWorld world3 = mc.world;
                                 BlockPos pos7 = pos.offset(direction6).up();
                                 if (world3.getBlockState(pos7).getBlock().asItem() == Items.AIR) {
                                    BlockPos pos8 = pos.offset(direction5.getOpposite()).offset(direction6).up();
                                    if (this.canPlacePistonAt(direction5, pos8, pos)) {
                                       return true;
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

         if (this.pushIn.getValue() && player.getPose() != EntityPose.SWIMMING) {
            for (BlockPos pos9 : (Iterable<BlockPos>) (list)) {
               for (Direction direction7 : Direction.values()) {
                  if (direction7 != Direction.UP
                     && direction7 != Direction.DOWN
                     && player.getBoundingBox().intersects(new Box(pos9.offset(direction7)))
                     && mc.world.getBlockState(pos9.offset(direction7)).getBlock().asItem() == Items.AIR) {
                     BlockPos pos10 = pos9.offset(direction7).offset(direction7);
                     if (this.canPlacePistonAt(direction7.getOpposite(), pos10, player.getBlockPos())) {
                        return true;
                     }

                     if (this.canPlacePistonAt(direction7.getOpposite(), pos10, player.getBlockPos())) {
                        return true;
                     }
                  }
               }
            }
         }

         if (this.pushDown.getValue()) {
            BlockPos blockPos = player.getBlockPos();
            if (!mc.world.getBlockState(blockPos).isSolid()
               && player.getPose() != EntityPose.SWIMMING
               && mc.world.getBlockState(blockPos.up()).getBlock().asItem() == Items.AIR
               && !mc.world.getBlockState(blockPos.up()).isSolid()) {
               ArrayList list5 = new ArrayList();

               for (Direction direction8 : Direction.values()) {
                  if (direction8 != Direction.UP
                     && direction8 != Direction.DOWN
                     && (mc.world.getBlockState(blockPos.offset(direction8)).isSolid() || mc.world.getBlockState(blockPos.offset(direction8).up()).isSolid())) {
                     list5.add(direction8);
                  }
               }

               if (!list5.isEmpty()) {
                  for (Direction direction9 : (Iterable<Direction>) (list5)) {
                     BlockPos pos11 = blockPos.offset(direction9.getOpposite()).up();
                     if (this.canPlacePistonAt(direction9, pos11, blockPos)) {
                        return true;
                     }
                  }
               }
            }
         }

         this.placeMsg = null;
         return false;
      }
   }
}
