package me.ggboy.modules.combat;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Objects;
import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.managers.FriendManager;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.modules.modes.AntiPhaseBlockType;
import me.ggboy.modules.modes.SwingMode;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.ModeSetting;
import me.ggboy.settings.ModeVisibility;
import me.ggboy.settings.NumberSetting;
import me.ggboy.utils.math.Stopwatch;
import me.ggboy.utils.player.InventoryUtils;
import me.ggboy.utils.player.PlayerUtils;
import me.ggboy.utils.world.MiningUtils;
import me.ggboy.utils.world.PlacementUtils;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.entity.decoration.painting.PaintingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.item.SignItem;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction.Axis;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
public class AntiPhase extends Module {
   public ModeSetting placeMode = new ModeSetting(
      "placeMode", "放置模式", AntiPhaseBlockType.DisplayBox.displayName, (String[])Arrays.stream(AntiPhaseBlockType.values()).map(AntiPhaseBlockType::getDisplayName).toArray(String[]::new)
   );
   public NumberSetting placeDelay = new NumberSetting("placeDelay", "放置延迟", 50, 0, 500);
   public NumberSetting range = new NumberSetting("range", "放置距离", 4.0F, 0.0F, 8.0F);
   public BooleanSetting doublePlace = new BooleanSetting(
      "doublePlace", "doublePlace", new ModeVisibility(this.placeMode, AntiPhaseBlockType.DisplayBox.displayName, AntiPhaseBlockType.SURROUNDBOX.displayName), false
   );
   public BooleanSetting onlyHole = new BooleanSetting(
      "onlyHole",
      "目标在洞中才放置",
      new ModeVisibility(this.placeMode, AntiPhaseBlockType.DisplayBox.displayName, AntiPhaseBlockType.SURROUNDBOX.displayName, AntiPhaseBlockType.SCAFFOLDING.displayName),
      false
   );
   public BooleanSetting lieStop = new BooleanSetting("lieStop", "目标趴下时停止放置", new ModeVisibility(this.placeMode, AntiPhaseBlockType.SCAFFOLDING.displayName), false);
   private Direction direction = Direction.NORTH;
   private Stopwatch stopwatch = new Stopwatch();
   private boolean rotationPending = false;
   private Map map = new HashMap();

   public Boolean hasBlockingItemFrame(BlockPos pos) {
      Iterator iterator = mc.world.getEntities().iterator();
      Direction direction = PlacementUtils.getPlaceDirection(pos, true);
      if (direction != Direction.DOWN && direction != null) {
         while (iterator.hasNext()) {
            Entity entity = (Entity)iterator.next();
            if ((entity instanceof PaintingEntity || entity instanceof ItemFrameEntity)
               && entity.getBoundingBox().intersects(new Box(pos))
               && entity.getFacing() == direction) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   public boolean fillItemFrameAtFace(BlockPos pos, Direction direction) {
      for (Entity entity : mc.world.getEntities()) {
         if (entity instanceof ItemFrameEntity arg && arg.getBlockPos().equals(pos) && arg.getMovementDirection() == this.getOppositeDirection(direction)) {
            if (arg.getHeldItemStack().isEmpty() && this.doublePlace.getValue()) {
               int i = InventoryUtils.indexOfItem(Items.ITEM_FRAME);
               if (i != -1) {
                  InventoryUtils.swapWithSelectedSlot(i);
                  mc.getNetworkHandler().sendPacket(PlayerInteractEntityC2SPacket.interact(arg, mc.player.isSneaking(), Hand.MAIN_HAND));
                  InventoryUtils.swapWithSelectedSlot(i);
               }
            }

            return false;
         }
      }

      return MiningUtils.isFullBlock(pos.down());
   }

   public Direction rotateClockwise(Direction direction) {
      switch (direction) {
         case NORTH:
            return Direction.EAST;
         case EAST:
            return Direction.SOUTH;
         case SOUTH:
            return Direction.WEST;
         case WEST:
            return Direction.NORTH;
         default:
            return direction;
      }
   }

   public boolean fillAnyItemFrame(BlockPos pos) {
      for (Entity entity : mc.world.getEntities()) {
         if (entity instanceof ItemFrameEntity arg && entity.getBlockPos().equals(pos)) {
            if (arg.getHeldItemStack().isEmpty() && this.doublePlace.getValue()) {
               int i = InventoryUtils.indexOfItem(Items.ITEM_FRAME);
               if (i != -1) {
                  InventoryUtils.swapWithSelectedSlot(i);
                  PlayerUtils.swingHand(Hand.MAIN_HAND, SwingMode.All);
                  Hand MAIN_HAND = Hand.MAIN_HAND;
                  ClientPlayerEntity player = mc.player;
                  mc.interactionManager.interactEntity(player, arg, MAIN_HAND);
                  mc.getNetworkHandler().sendPacket(PlayerInteractEntityC2SPacket.interact(arg, mc.player.isSneaking(), Hand.MAIN_HAND));
                  InventoryUtils.swapWithSelectedSlot(i);
               }
            }

            return false;
         }
      }

      return MiningUtils.isFullBlock(pos.down());
   }

   public Direction findPlacementDirection(BlockPos pos) {
      for (Entity entity : mc.world.getEntities()) {
         if (entity instanceof PaintingEntity arg && arg.getBoundingBox().intersects(new Box(pos))) {
            return null;
         }
      }

      Direction direction = PlacementUtils.findSupportSide(pos, true);
      return direction == null ? null : direction;
   }

   public AntiPhase() {
      super("AntiPhase", "反珍珠穿墙", ModuleCategory.COMBAT);
      this.setDescription("反珍珠穿墙");
   }

   public void onResetNoop() {
   }

   public boolean canPlaceAntiPhase(BlockPos pos) {
      if (mc.world.getBlockState(pos.down()).getBlock() == Blocks.AIR) {
         return false;
      } else if (!mc.world.getBlockState(pos).isReplaceable()) {
         return false;
      } else {
         for (Entity entity : mc.world.getEntities()) {
            if (entity instanceof ItemFrameEntity && entity.getBlockPos().equals(pos)) {
               return false;
            }
         }

         return MiningUtils.isFullBlock(pos.down());
      }
   }

   public boolean hasHighNorthNeighbor(BlockPos pos) {
      if (mc.world.getBlockState(pos).getBlock() == Blocks.AIR && mc.world.getBlockState(pos).getBlock().asItem() == Items.AIR) {
         Direction NORTH2 = Direction.NORTH;
         if (1.0 >= mc.world.getBlockState(pos.offset(NORTH2)).getCollisionShape(mc.world, pos.offset(Direction.NORTH)).getMax(Axis.Y)) {
            BlockState state = mc.world.getBlockState(pos.offset(Direction.NORTH));
            Direction NORTH3 = Direction.NORTH;
            if (state.getCollisionShape(mc.world, pos.offset(NORTH3)).getMax(Axis.Y) >= 0.8) {
               VoxelShape voxelShape = mc.world.getBlockState(pos.offset(Direction.SOUTH)).getCollisionShape(mc.world, pos.offset(Direction.SOUTH));
               Axis axis = Axis.Y;
               if (1.0 >= voxelShape.getMax(axis)
                  && mc.world.getBlockState(pos.offset(Direction.SOUTH)).getCollisionShape(mc.world, pos.offset(Direction.SOUTH)).getMax(Axis.Y)
                     >= 0.8) {
                  voxelShape = mc.world.getBlockState(pos.offset(Direction.WEST)).getCollisionShape(mc.world, pos.offset(Direction.WEST));
                  Axis axis2 = Axis.Y;
                  if (1.0 >= voxelShape.getMax(axis2)) {
                     Direction WEST2 = Direction.WEST;
                     if (mc.world.getBlockState(pos.offset(WEST2)).getCollisionShape(mc.world, pos.offset(Direction.WEST)).getMax(Axis.Y) >= 0.8
                        && 1.0
                           >= mc.world
                              .getBlockState(pos.offset(Direction.EAST))
                              .getCollisionShape(mc.world, pos.offset(Direction.EAST))
                              .getMax(Axis.Y)
                        && mc.world
                              .getBlockState(pos.offset(Direction.EAST))
                              .getCollisionShape(mc.world, pos.offset(Direction.EAST))
                              .getMax(Axis.Y)
                           >= 0.8) {
                        return true;
                     }
                  }
               }
            }
         }

         return false;
      } else {
         return false;
      }
   }

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      if (this.rotationPending) {
         mc.player.networkHandler.sendPacket(new ClientCommandC2SPacket(mc.player, Mode.RELEASE_SHIFT_KEY));
      }

      if (this.isInWorld()) {
         Stopwatch stopwatch = this.stopwatch;
         long l = this.placeDelay.getValue().intValue();
         if (stopwatch.hasPassed(l)) {
            for (Entity entity : mc.world.getEntities()) {
               if (entity instanceof PlayerEntity && !entity.equals(mc.player)) {
                  FriendManager friendManager = GGBoyClient.friendManager;
                  String string = ((PlayerEntity)entity).getName().getString();
                  if (!friendManager.isFriend(string)) {
                     Vec3d toCenterPos = entity.getBlockPos().toCenterPos();
                     Vec3d pos = mc.player.getPos();
                     if (!(toCenterPos.distanceTo(pos) > this.range.getValue().floatValue()) && !entity.getBlockPos().equals(mc.player.getBlockPos())) {
                        if (this.placeMode.getValue().equals(AntiPhaseBlockType.DisplayBox.displayName)
                           || Objects.equals(AntiPhaseBlockType.All.displayName, this.placeMode.getValue())) {
                           if (!mc.world.getBlockState(entity.getBlockPos()).isReplaceable()
                              || mc.world.getBlockState(entity.getBlockPos().down()).isAir()) {
                              return;
                           }

                           int i = InventoryUtils.indexOfItem(Items.ITEM_FRAME);
                           if (i != -1 && this.fillAnyItemFrame(entity.getBlockPos()) && (!this.onlyHole.getValue() || PlayerUtils.isEntityBurrowedOrBoxed(entity))) {
                              InventoryUtils.swapWithSelectedSlot(i);
                              BlockPos down = entity.getBlockPos().down();
                              PlacementUtils.interactBlock(down, Direction.UP, true, Hand.MAIN_HAND, SwingMode.All);
                              this.map.put(entity.getBlockPos(), Direction.UP);
                              InventoryUtils.swapWithSelectedSlot(i);
                              this.stopwatch.reset();
                           }
                        }

                        if (Objects.equals(AntiPhaseBlockType.All.displayName, this.placeMode.getValue())
                           || this.placeMode.getValue().equals(AntiPhaseBlockType.Ladder.displayName)) {
                           int i2 = InventoryUtils.indexOfItem(Items.LADDER);
                           if (i2 != -1 && this.hasHighNorthNeighbor(entity.getBlockPos())) {
                              BlockPos blockPos = entity.getBlockPos();
                              if (this.fillAnyItemFrame(blockPos)) {
                                 InventoryUtils.swapWithSelectedSlot(i2);
                                 BlockPos blockPos2 = entity.getBlockPos();
                                 if (!mc.world.getBlockState(entity.getBlockPos()).isReplaceable()) {
                                    break;
                                 }

                                 PlacementUtils.interactBlock(blockPos2.offset(this.direction), this.getOppositeDirection(this.direction), true, Hand.MAIN_HAND, SwingMode.All);
                                 this.direction = this.rotateClockwise(this.direction);
                                 InventoryUtils.swapWithSelectedSlot(i2);
                                 this.stopwatch.reset();
                              }
                           }
                        }

                        if (this.placeMode.getValue().equals(AntiPhaseBlockType.SURROUNDBOX.displayName)) {
                           if (!mc.world.getBlockState(entity.getBlockPos()).isReplaceable()
                              || mc.world.getBlockState(entity.getBlockPos().down()).isAir()) {
                              return;
                           }

                           int i3 = InventoryUtils.indexOfItem(Items.ITEM_FRAME);
                           Direction direction = this.getPlayerFacing((PlayerEntity)entity);
                           if (i3 != -1 && this.fillItemFrameAtFace(entity.getBlockPos(), direction) && (!this.onlyHole.getValue() || PlayerUtils.isEntityBurrowedOrBoxed(entity))) {
                              BlockPos blockPos3 = entity.getBlockPos();
                              if (!this.onlyHole.getValue() && !MiningUtils.isFullBlock(blockPos3.offset(direction))) {
                                 return;
                              }

                              InventoryUtils.swapWithSelectedSlot(i3);
                              PlacementUtils.interactBlock(blockPos3.offset(direction), this.getOppositeDirection(direction), true, Hand.MAIN_HAND, SwingMode.All);
                              this.map.put(entity.getBlockPos(), this.getOppositeDirection(direction));
                              InventoryUtils.swapWithSelectedSlot(i3);
                              this.stopwatch.reset();
                           }
                        }

                        String value = this.placeMode.getValue();
                        if (Objects.equals(AntiPhaseBlockType.SCAFFOLDING.displayName, value)) {
                           if (this.onlyHole.getValue() && !PlayerUtils.isEntityBurrowedOrBoxed(entity)) {
                              return;
                           }

                           if (this.lieStop.getValue() && PlayerUtils.isSwimming((PlayerEntity)entity)) {
                              return;
                           }

                           int i4 = InventoryUtils.indexOfItem(Items.SCAFFOLDING);
                           if (i4 != -1 && this.canPlaceAntiPhase(entity.getBlockPos())) {
                              InventoryUtils.swapWithSelectedSlot(i4);
                              BlockPos down2 = entity.getBlockPos().down();
                              mc.player.networkHandler.sendPacket(new ClientCommandC2SPacket(mc.player, Mode.PRESS_SHIFT_KEY));
                              this.rotationPending = true;
                              PlacementUtils.canPlaceAt(entity.getBlockPos(), false, true);
                              InventoryUtils.swapWithSelectedSlot(i4);
                              this.stopwatch.reset();
                           }
                        }

                        if (this.placeMode.getValue().equals(AntiPhaseBlockType.PAINTING.getDisplayName())) {
                           ClientWorld world = mc.world;
                           BlockPos blockPos4 = entity.getBlockPos();
                           if (world.getBlockState(blockPos4).isReplaceable()) {
                              int i5 = InventoryUtils.indexOfItem(Items.PAINTING);
                              if (i5 == -1) {
                                 return;
                              }

                              Direction direction2 = this.findPlacementDirection(entity.getBlockPos());
                              if (i5 != -1 && direction2 != null) {
                                 InventoryUtils.swapWithSelectedSlot(i5);
                                 BlockPos blockPos5 = entity.getBlockPos();
                                 if (!mc.world.getBlockState(entity.getBlockPos()).isReplaceable()) {
                                    break;
                                 }

                                 PlacementUtils.interactBlock(blockPos5.offset(direction2.getOpposite()), direction2, true, Hand.MAIN_HAND, SwingMode.All);
                                 InventoryUtils.swapWithSelectedSlot(i5);
                                 this.stopwatch.reset();
                              }
                           }
                        }

                        if (this.placeMode.getValue().equals(AntiPhaseBlockType.BillBOARD)) {
                           ClientWorld world2 = mc.world;
                           BlockPos blockPos6 = entity.getBlockPos();
                           if (world2.getBlockState(blockPos6).isReplaceable() && this.hasBlockingItemFrame(entity.getBlockPos())) {
                              int i6 = InventoryUtils.findContainerSlotByClass(SignItem.class);
                              if (i6 != -1) {
                                 InventoryUtils.swapWithSelectedSlot(i6);
                                 BlockPos blockPos7 = entity.getBlockPos();
                                 PlacementUtils.canPlaceAt(blockPos7);
                                 InventoryUtils.swapWithSelectedSlot(i6);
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

   @Override
   public void onEnable() {
      this.direction = Direction.NORTH;
      this.stopwatch.reset();
      this.rotationPending = false;
   }

   public Direction getPlayerFacing(PlayerEntity player) {
      return player.getMovementDirection();
   }

   public Direction getOppositeDirection(Direction direction) {
      switch (direction) {
         case NORTH:
            return Direction.SOUTH;
         case EAST:
            return Direction.WEST;
         case SOUTH:
            return Direction.NORTH;
         case WEST:
            return Direction.EAST;
         default:
            return direction;
      }
   }
}
