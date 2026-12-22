package me.ggboy.modules.combat;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.BlockBreakingInfoEvent;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.events.impl.PacketReceiveEvent;
import me.ggboy.events.impl.PacketSendEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.modules.modes.SwingMode;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.NumberSetting;
import me.ggboy.utils.player.InventoryUtils;
import me.ggboy.utils.player.PlayerUtils;
import me.ggboy.utils.world.MiningUtils;
import me.ggboy.utils.world.PlacementUtils;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.TrapdoorBlock;
import net.minecraft.block.enums.BlockHalf;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.data.DataTracker.SerializedEntry;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.s2c.play.EntityTrackerUpdateS2CPacket;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
public class TrapDoorAura extends Module {
   public NumberSetting range = new NumberSetting("Range", "放置距离", 4.0F, 0.1F, 7.0F);
   public NumberSetting targetRange = new NumberSetting("targetRange", "玩家检测距离", 8.0F, 0.1F, 14.0F);
   public NumberSetting slipDistance = new NumberSetting("slipDistance", "贴墙距离", 0.05F, 0.0F, 0.2F);
   public NumberSetting delay = new NumberSetting("Delay", "放置延迟", 0, 0, 20);
   public NumberSetting crawlingWait = new NumberSetting("CrawlingWait", "趴下等待tick", 0, 0, 20);
   public NumberSetting times = new NumberSetting("Times", "放置次数", 10, 1, 20);
   public BooleanSetting mineIgnore = new BooleanSetting("MineIgnore", "", false);
   public BooleanSetting safe = new BooleanSetting("Safe", "", true);
   public BooleanSetting antiWaste = new BooleanSetting("AntiWaste", "防止浪费", false);
   public BooleanSetting obsdian = new BooleanSetting("Obsdian", "黑曜石防起身", false);
   public BooleanSetting checkCrystal = new BooleanSetting("checkCrystal", "", false);
   public BooleanSetting suitPC = new BooleanSetting("suitPC", "适配活塞水晶", false);
   public ConcurrentHashMap<PlayerEntity, Integer> map = new ConcurrentHashMap<>();
   public HashMap<PlayerEntity, Object> map2 = new HashMap<>();
   public List<PlayerEntity> players = new ArrayList<>();
   public int delayTicks = 0;

   @EventHandler
   public void onPacketSend(PacketSendEvent event) {
      if (this.mineIgnore.getValue()
         && event.getPacket() instanceof PlayerActionC2SPacket arg
         && (arg.getAction() == Action.START_DESTROY_BLOCK || arg.getAction() == Action.ABORT_DESTROY_BLOCK || arg.getAction() == Action.STOP_DESTROY_BLOCK)
         )
       {
         for (PlayerEntity player : this.players) {
            if (arg.getPos().equals(player.getBlockPos()) && mc.world.getBlockState(arg.getPos()).getBlock() instanceof TrapdoorBlock) {
               ClientWorld world = mc.world;
               BlockPos pos = arg.getPos();
               if (world.getBlockState(pos).getBlock() != Blocks.IRON_TRAPDOOR) {
                  event.setCancelled(true);
               }
            }
         }
      }
   }

   @EventHandler
   public void onPacketReceive(PacketReceiveEvent event) {
      if (this.isInWorld()) {
         if (event.getPacket() instanceof EntityTrackerUpdateS2CPacket entityTrackerUpdateS2CPacket) {
            Entity entity = mc.world.getEntityById(entityTrackerUpdateS2CPacket.id());
            if (entity != null && entity instanceof PlayerEntity && entity != mc.player) {
               List trackedValues = entityTrackerUpdateS2CPacket.trackedValues();
               Iterator iterator = trackedValues.iterator();

               while (iterator.hasNext()) {
                  SerializedEntry serializedEntry = (SerializedEntry)iterator.next();
                  if (serializedEntry.value() == EntityPose.SWIMMING) {
                     ConcurrentHashMap map = this.map;
                     PlayerEntity player = (PlayerEntity)entity;
                     Integer integer = 0;
                     PlayerEntity player2 = player;
                     map.put(player2, integer);
                     break;
                  }
               }
            }
         }
      }
   }

   @Override
   public void onDisable() {
      this.players.clear();
      this.map.clear();
   }

   public TrapDoorAura() {
      super("TrapDoorAura", "活版门光环", ModuleCategory.COMBAT);
      this.setDescription("活版门光环");
   }

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      if (this.isInWorld()) {
         if (!this.map.isEmpty()) {
            this.map2.clear();
            this.map2.putAll(this.map);

            for (PlayerEntity player : this.map2.keySet()) {
               if ((Integer)this.map.get(player) >= this.crawlingWait.getValue().intValue()) {
                  this.map.remove(player);
               } else {
                  this.map.put(player, (Integer)this.map.get(player) + 1);
               }
            }
         }

         if (this.delayTicks < this.delay.getValue().intValue()) {
            this.delayTicks++;
         } else {
            this.delayTicks = 0;
            this.collectTargetPlayers();
            if (this.players.size() != 0) {
               int i = 0;

               for (PlayerEntity player2 : this.players) {
                  if (i > this.times.getValue().intValue()) {
                     return;
                  }

                  List list = PlayerUtils.getIntersectingBlockPositions(player2, this.slipDistance.getValue().floatValue());
                  if (player2.isCrawling() && PlayerUtils.eyeDistanceTo(player2.getBlockPos()) <= this.range.getValue().floatValue()) {
                     BlockState state = mc.world.getBlockState(player2.getBlockPos());
                     BlockState state2 = mc.world.getBlockState(player2.getBlockPos().down());
                     if (state2.getBlock() instanceof TrapdoorBlock
                        && state2.getBlock() != Blocks.IRON_TRAPDOOR
                        && PlayerUtils.eyeDistanceTo(player2.getBlockPos().down()) <= this.range.getValue().floatValue()) {
                        boolean flag = (Boolean)state2.get(Properties.OPEN);
                        BlockHalf blockHalf = state2.get(Properties.BLOCK_HALF);
                        if (!flag && blockHalf == BlockHalf.TOP) {
                           PlacementUtils.interactBlock(
                              player2.getBlockPos().down(), PlayerUtils.getClosestFacing(player2.getBlockPos().down()), true, Hand.MAIN_HAND, SwingMode.All
                           );
                        }
                     }

                     if (state.getBlock() instanceof TrapdoorBlock && state.getBlock() != Blocks.IRON_TRAPDOOR) {
                        Direction direction = state.get(Properties.HORIZONTAL_FACING);
                        BlockHalf blockHalf2 = state.get(Properties.BLOCK_HALF);
                        boolean flag2 = (Boolean)state.get(Properties.OPEN);
                        if (blockHalf2 == BlockHalf.BOTTOM) {
                           break;
                        }

                        if (flag2) {
                           PlacementUtils.interactBlock(player2.getBlockPos(), PlayerUtils.getClosestFacing(player2.getBlockPos()), true, Hand.MAIN_HAND, SwingMode.All);
                        }
                     } else if (state.isReplaceable()
                        && PlacementUtils.hasPlaceDirection(player2.getBlockPos(), true)
                        && this.hasActiveCrystal(player2.getBlockPos())
                        && this.isAboveCrystal(player2.getBlockPos())
                        && !this.map.containsKey(player2)) {
                        if (this.antiWaste.getValue()) {
                           BlockPos blockPos = player2.getBlockPos();
                           if (!this.isTrapdoorPlaceable(blockPos)) {
                              continue;
                           }
                        }

                        int i2 = InventoryUtils.findBlockSlotByClass(TrapdoorBlock.class);
                        if (i2 == -1) {
                           return;
                        }

                        int i3 = mc.player.getInventory().selectedSlot;
                        if (i2 == i3) {
                           if (PlacementUtils.placeExcludingUp(player2.getBlockPos(), true, true)) {
                              i++;
                           }
                        } else if (i2 < 9) {
                           InventoryUtils.selectHotbarSlot(i2);
                           if (PlacementUtils.placeExcludingUp(player2.getBlockPos(), true, true)) {
                              i++;
                           }

                           InventoryUtils.selectHotbarSlot(i3);
                        } else {
                           InventoryUtils.swapWithSelectedSlot(i2);
                           if (PlacementUtils.placeExcludingUp(player2.getBlockPos(), true, true)) {
                              i++;
                           }

                           InventoryUtils.swapWithSelectedSlot(i2);
                        }
                     }
                  } else if (player2.getPose() == EntityPose.STANDING) {
                     BlockState state3 = mc.world.getBlockState(player2.getBlockPos());
                     BlockState state4 = mc.world.getBlockState(player2.getBlockPos().up());
                     BlockState state5 = mc.world.getBlockState(player2.getBlockPos().down());
                     if (state5.getBlock() instanceof TrapdoorBlock
                        && state5.getBlock() != Blocks.IRON_TRAPDOOR
                        && PlayerUtils.eyeDistanceTo(player2.getBlockPos().down()) <= this.range.getValue().floatValue()) {
                        boolean flag3 = (Boolean)state5.get(Properties.OPEN);
                        BlockHalf blockHalf3 = state5.get(Properties.BLOCK_HALF);
                        if (!flag3 && blockHalf3 == BlockHalf.TOP) {
                           PlacementUtils.interactBlock(
                              player2.getBlockPos().down(), PlayerUtils.getClosestFacing(player2.getBlockPos().down()), true, Hand.MAIN_HAND, SwingMode.All
                           );
                        }
                     }

                     if (state3.getBlock() instanceof TrapdoorBlock
                        && state3.getBlock() != Blocks.IRON_TRAPDOOR
                        && PlayerUtils.eyeDistanceTo(player2.getBlockPos()) <= this.range.getValue().floatValue()) {
                        EnumProperty<BlockHalf> BLOCK_HALF = Properties.BLOCK_HALF;
                        BlockHalf blockHalf4 = state3.get(BLOCK_HALF);
                        boolean flag4 = (Boolean)state3.get(Properties.OPEN);
                        if (blockHalf4 == BlockHalf.BOTTOM) {
                           break;
                        }

                        if (flag4) {
                           PlacementUtils.interactBlock(player2.getBlockPos(), PlayerUtils.getClosestFacing(player2.getBlockPos()), true, Hand.MAIN_HAND, SwingMode.All);
                        }
                     } else if (state4.getBlock() instanceof TrapdoorBlock
                        && state4.getBlock() != Blocks.IRON_TRAPDOOR
                        && PlayerUtils.eyeDistanceTo(player2.getBlockPos().up()) <= this.range.getValue().floatValue()) {
                        Direction direction2 = state4.get(Properties.HORIZONTAL_FACING);
                        BlockHalf blockHalf5 = state4.get(Properties.BLOCK_HALF);
                        boolean flag5 = (Boolean)state4.get(Properties.OPEN);
                        if (state3.isFullCube(mc.world, player2.getBlockPos()) || blockHalf5 == BlockHalf.BOTTOM) {
                           break;
                        }

                        if (list.contains(direction2.getOpposite())) {
                           if (!flag5) {
                              PlacementUtils.interactBlock(player2.getBlockPos().up(), PlayerUtils.getClosestFacing(player2.getBlockPos().up()), true, Hand.MAIN_HAND, SwingMode.All);
                           }
                        } else if (flag5) {
                           PlacementUtils.interactBlock(player2.getBlockPos().up(), PlayerUtils.getClosestFacing(player2.getBlockPos().up()), true, Hand.MAIN_HAND, SwingMode.All);
                        }
                     } else if (state4.isReplaceable()
                        && PlacementUtils.hasPlaceDirection(player2.getBlockPos().up(), true)
                        && !state3.isFullCube(mc.world, player2.getBlockPos())
                        && PlayerUtils.eyeDistanceTo(player2.getBlockPos().up()) <= this.range.getValue().floatValue()
                        && this.hasActiveCrystal(player2.getBlockPos().up())
                        && this.isAboveCrystal(player2.getBlockPos().up())
                        && list.size() != 0) {
                        for (Direction direction3 : (Iterable<Direction>) (list)) {
                           int i4 = InventoryUtils.findBlockSlotByClass(TrapdoorBlock.class);
                           if (i4 == -1) {
                              return;
                           }

                           if (PlacementUtils.findSupportSideExcept(player2.getBlockPos().up(), true, direction3) != null) {
                              int i5 = mc.player.getInventory().selectedSlot;
                              if (i4 == i5) {
                                 if (PlacementUtils.placeDirectionalHalf(player2.getBlockPos().up(), true, true, direction3, BlockHalf.TOP)) {
                                    PlacementUtils.interactBlock(
                                       player2.getBlockPos().up(), PlayerUtils.getClosestFacing(player2.getBlockPos().up()), true, Hand.MAIN_HAND, SwingMode.All
                                    );
                                    i++;
                                    break;
                                 }
                              } else if (i4 < 9) {
                                 InventoryUtils.selectHotbarSlot(i4);
                                 if (PlacementUtils.placeDirectionalHalf(player2.getBlockPos().up(), true, true, direction3, BlockHalf.TOP)) {
                                    PlacementUtils.interactBlock(
                                       player2.getBlockPos().up(), PlayerUtils.getClosestFacing(player2.getBlockPos().up()), true, Hand.MAIN_HAND, SwingMode.All
                                    );
                                    i++;
                                    InventoryUtils.selectHotbarSlot(i5);
                                    break;
                                 }

                                 InventoryUtils.selectHotbarSlot(i5);
                              } else {
                                 InventoryUtils.swapWithSelectedSlot(i4);
                                 if (PlacementUtils.placeDirectionalHalf(player2.getBlockPos().up(), true, true, direction3, BlockHalf.TOP)) {
                                    PlacementUtils.interactBlock(
                                       player2.getBlockPos().up(), PlayerUtils.getClosestFacing(player2.getBlockPos().up()), true, Hand.MAIN_HAND, SwingMode.All
                                    );
                                    i++;
                                    InventoryUtils.swapWithSelectedSlot(i4);
                                    break;
                                 }

                                 InventoryUtils.swapWithSelectedSlot(i4);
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

   public void collectTargetPlayers() {
      this.players.clear();

      for (PlayerEntity player : mc.world.getPlayers()) {
         if (player != mc.player
            && PlayerUtils.distanceTo(player) < this.targetRange.getValue().floatValue()
            && !GGBoyClient.friendManager.isFriend(player.getName().getString())
            && !mc.player.equals(player)
            && (!this.safe.getValue() || !player.getBlockPos().equals(mc.player.getBlockPos()))
            && (
               !((PistonCrystal)GGBoyClient.moduleManager.getModule(PistonCrystal.class)).isEnabled()
                  || !((PistonCrystal)GGBoyClient.moduleManager.getModule(PistonCrystal.class)).checkMaterialAndPrepare(player)
                  || !this.suitPC.getValue()
            )) {
            this.players.add(player);
         }
      }
   }

   public boolean hasActiveCrystal(BlockPos pos) {
      if (!this.checkCrystal.getValue()) {
         return true;
      } else {
         Iterator iterator = mc.world.getEntities().iterator();

         while (iterator.hasNext()) {
            Entity entity = (Entity)iterator.next();
            if (entity instanceof EndCrystalEntity
               && PlayerUtils.distanceTo(entity) < this.targetRange.getValue().floatValue()
               && entity.getBoundingBox().intersects(new Box(pos))) {
               return false;
            }
         }

         return true;
      }
   }

   @Override
   public void onEnable() {
      this.players.clear();
      this.map.clear();
   }

   @EventHandler
   public void onBlockBreakingInfo(BlockBreakingInfoEvent event) {
      if (!this.isOutOfWorld() && event.getActorId() != mc.player.getId()) {
         PlayerEntity player = (PlayerEntity)mc.world.getEntityById(event.getActorId());
         if (player != null
            && !GGBoyClient.friendManager.isFriend(player.getName().getString())
            && !(PlayerUtils.distanceTo(player) > this.targetRange.getValue().floatValue())) {
            if (player.isCrawling()
               && !event.getPos().equals(player.getBlockPos().up())
               && mc.world.getBlockState(player.getBlockPos()).getBlock() instanceof TrapdoorBlock
               && this.obsdian.getValue()) {
               int i = InventoryUtils.findItemsInHandOrHotbar(Items.OBSIDIAN).slot();
               if (i == -1) {
                  i = InventoryUtils.findInMainInventory(Items.OBSIDIAN).slot();
                  if (i == -1) {
                     return;
                  }
               }

               int i2 = mc.player.getInventory().selectedSlot;
               if (mc.world.getBlockState(player.getBlockPos().up()).isReplaceable()
                  && PlacementUtils.hasPlaceDirection(player.getBlockPos().up(), true)
                  && MiningUtils.canPlaceObsidian(player.getBlockPos().up())
                  && PlayerUtils.distanceTo(player.getBlockPos().up()) < this.range.getValue().floatValue()) {
                  if (i < 9) {
                     InventoryUtils.selectHotbarSlot(i);
                     PlacementUtils.canPlaceAt(player.getBlockPos().up(), true, true);
                     InventoryUtils.selectHotbarSlot(i2);
                  } else {
                     InventoryUtils.swapWithSelectedSlot(i);
                     PlacementUtils.canPlaceAt(player.getBlockPos().up(), true, true);
                     InventoryUtils.swapWithSelectedSlot(i);
                  }
               }
            }

            if (player.isCrawling() && event.getPos().equals(player.getBlockPos().up()) && this.antiWaste.getValue()) {
               BlockState state = mc.world.getBlockState(player.getBlockPos());
               if (state.isReplaceable()
                  && PlacementUtils.hasPlaceDirection(player.getBlockPos(), true)
                  && this.hasActiveCrystal(player.getBlockPos())
                  && this.isAboveCrystal(player.getBlockPos())) {
                  int i3 = InventoryUtils.findBlockSlotByClass(TrapdoorBlock.class);
                  if (i3 == -1) {
                     return;
                  }

                  int i4 = mc.player.getInventory().selectedSlot;
                  if (i3 == i4) {
                     PlacementUtils.placeExcludingUp(player.getBlockPos(), true, true);
                  } else if (i3 < 9) {
                     InventoryUtils.selectHotbarSlot(i3);
                     PlacementUtils.placeExcludingUp(player.getBlockPos(), true, true);
                     InventoryUtils.selectHotbarSlot(i4);
                  } else {
                     InventoryUtils.swapWithSelectedSlot(i3);
                     PlacementUtils.placeExcludingUp(player.getBlockPos(), true, true);
                     InventoryUtils.swapWithSelectedSlot(i3);
                  }
               }
            }
         }
      }
   }

   public boolean isAboveCrystal(BlockPos pos) {
      Box box = new Box(pos.getX(), pos.getY() + 0.8125, pos.getZ(), pos.getX() + 1, pos.getY() + 1, pos.getZ() + 1);

      for (Entity entity : mc.world.getEntities()) {
         if ((entity instanceof PlayerEntity || entity instanceof EndCrystalEntity)
            && PlayerUtils.distanceTo(entity) < this.targetRange.getValue().floatValue()
            && entity.getBoundingBox().intersects(box)) {
            return false;
         }
      }

      return true;
   }

   public boolean isTrapdoorPlaceable(BlockPos pos) {
      return mc.world.getBlockState(pos.up()).getBlock() != Blocks.BEDROCK && mc.world.getBlockState(pos.up()).getBlock() != Blocks.OBSIDIAN;
   }
}
