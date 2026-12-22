package me.ggboy.utils.world;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import me.ggboy.GGBoyClient;
import me.ggboy.api.MinecraftAccess;
import me.ggboy.managers.PlayerTracker;
import me.ggboy.modules.Module;
import me.ggboy.modules.core.AntiCheat;
import me.ggboy.modules.modes.PlacementOriginMode;
import me.ggboy.modules.modes.SwingMode;
import me.ggboy.utils.math.Stopwatch;
import me.ggboy.utils.player.PlayerUtils;
import me.ggboy.utils.player.Rotation;
import net.minecraft.block.BarrelBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.FenceGateBlock;
import net.minecraft.block.HangingSignBlock;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.block.SignBlock;
import net.minecraft.block.TrapdoorBlock;
import net.minecraft.block.WallSignBlock;
import net.minecraft.block.enums.BlockHalf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.item.Items;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockCollisionSpliterator;
import org.jetbrains.annotations.Nullable;
public class PlacementUtils implements MinecraftAccess {
   public static final List INTERACTABLE_BLOCKS = Arrays.asList(
      Blocks.ENDER_CHEST,
      Blocks.CHEST,
      Blocks.TRAPPED_CHEST,
      Blocks.CRAFTING_TABLE,
      Blocks.BIRCH_TRAPDOOR,
      Blocks.BAMBOO_TRAPDOOR,
      Blocks.DARK_OAK_TRAPDOOR,
      Blocks.CHERRY_TRAPDOOR,
      Blocks.OAK_TRAPDOOR,
      Blocks.ANVIL,
      Blocks.BREWING_STAND,
      Blocks.HOPPER,
      Blocks.DROPPER,
      Blocks.DISPENSER,
      Blocks.ACACIA_TRAPDOOR,
      Blocks.ENCHANTING_TABLE,
      Blocks.WHITE_SHULKER_BOX,
      Blocks.ORANGE_SHULKER_BOX,
      Blocks.MAGENTA_SHULKER_BOX,
      Blocks.LIGHT_BLUE_SHULKER_BOX,
      Blocks.YELLOW_SHULKER_BOX,
      Blocks.LIME_SHULKER_BOX,
      Blocks.PINK_SHULKER_BOX,
      Blocks.GRAY_SHULKER_BOX,
      Blocks.CYAN_SHULKER_BOX,
      Blocks.PURPLE_SHULKER_BOX,
      Blocks.BLUE_SHULKER_BOX,
      Blocks.BROWN_SHULKER_BOX,
      Blocks.GREEN_SHULKER_BOX,
      Blocks.RED_SHULKER_BOX,
      Blocks.BLACK_SHULKER_BOX,
      Blocks.SHULKER_BOX,
      Blocks.LIGHT_GRAY_SHULKER_BOX,
      Blocks.SCAFFOLDING,
      Blocks.REPEATER,
      Blocks.COMPARATOR,
      Blocks.REDSTONE_WIRE,
      Blocks.JUNGLE_TRAPDOOR,
      Blocks.SPRUCE_TRAPDOOR,
      Blocks.FURNACE,
      Blocks.DECORATED_POT
   );
   public static boolean sneakActive = false;
   public static int sneakTicks = 0;
   public static final List<Class> INTERACTABLE_BLOCK_CLASSES = Arrays.asList(
      SignBlock.class,
      HangingSignBlock.class,
      WallSignBlock.class,
      FenceGateBlock.class,
      DoorBlock.class,
      TrapdoorBlock.class,
      ShulkerBoxBlock.class,
      BarrelBlock.class
   );

   public static boolean placeDirectionalHalf(BlockPos pos, boolean flag, boolean flag2, Direction direction, BlockHalf blockHalf) {
      Direction direction2;
      if (blockHalf == BlockHalf.TOP) {
         direction2 = findSupportSideExcept(pos, flag, direction);
      } else {
         direction2 = getPlaceDirection(pos, flag);
         if (direction2 != Direction.UP) {
            direction2 = findSupportSideExcept(pos, flag, direction);
         }
      }

      if (direction2 == null) {
         return false;
      } else {
         BlockPos pos2 = pos.offset(direction2.getOpposite());
         return interactFaceWithHalf(pos2, direction2, flag2, direction, blockHalf);
      }
   }

   public static boolean placeWithDualFacing(BlockPos pos, boolean flag, boolean flag2, Direction direction, Direction direction2) {
      Direction direction3 = getPlaceDirection(pos, flag);
      if (direction3 == null) {
         return false;
      } else {
         BlockPos pos2 = pos.offset(direction3.getOpposite());
         return interactFaceWithDualFacing(pos2, direction3, flag2, direction, direction2);
      }
   }

   public static boolean placeAtPos(BlockPos pos, boolean flag, boolean flag2) {
      Direction direction = getPlaceDirection(pos, flag);
      if (direction == null) {
         return false;
      } else {
         BlockPos pos2 = pos.offset(direction.getOpposite());
         return interactFaceCentered(pos2, direction, flag2);
      }
   }

   public static boolean canInteractWith(BlockPos pos, Direction direction, boolean flag) {
      Vec3d vec = new Vec3d(
         pos.getX() + 0.5 + direction.getVector().getX() * 0.5,
         pos.getY() + 0.5 + direction.getVector().getY() * 0.5,
         pos.getZ() + 0.5 + direction.getVector().getZ() * 0.5
      );
      if (((AntiCheat)GGBoyClient.moduleManager.getModule(AntiCheat.class)).placePoint.getValue().equals(PlacementOriginMode.NEARBY.name())) {
         vec = getNearestPointOnFace(pos, direction);
      }

      if (flag) {
         boolean flag2 = GGBoyClient.rotationPacketSender.sendRotation(new Rotation(vec).setPriority(10));
         if (!flag2) {
            return false;
         }
      }

      boolean flag3 = recordAndInteract(new BlockHitResult(vec, direction, pos, false));
      GGBoyClient.rotationPacketSender.syncRotation();
      return flag3;
   }

   public static boolean interactFaceLower(BlockPos pos, Direction direction, boolean flag) {
      Vec3d vec = pos.toCenterPos().add(0.0, -0.2, 0.0);
      if (flag) {
         boolean flag2 = GGBoyClient.rotationPacketSender.sendRotation(new Rotation(vec).setPriority(10));
         if (!flag2) {
            return false;
         }
      }

      boolean flag3 = recordAndInteract(new BlockHitResult(vec, direction, pos, false));
      GGBoyClient.rotationPacketSender.syncRotation();
      return flag3;
   }

   public static boolean canPlaceFacing(BlockPos pos, boolean flag, boolean flag2, Direction direction) {
      Direction direction2 = findSupportSideExcept(pos, flag, direction);
      if (direction2 == null) {
         return false;
      } else {
         BlockPos pos2 = pos.offset(direction2.getOpposite());
         return canInteractWith(pos2, direction2, flag2);
      }
   }

   public static Set getVisibleSidesFromCoords(double d, double d2, double d3, double d4, double d5, double d6) {
      double d7 = d - d4;
      double d8 = d2 - d5;
      double d9 = d3 - d6;
      HashSet set = new HashSet(6);
      if (d8 > 0.5) {
         set.add(Direction.UP);
      } else if (d8 < -0.5) {
         set.add(Direction.DOWN);
      } else {
         set.add(Direction.UP);
         set.add(Direction.DOWN);
      }

      if (d7 > 0.5) {
         set.add(Direction.EAST);
      } else if (d7 < -0.5) {
         set.add(Direction.WEST);
      } else {
         set.add(Direction.EAST);
         set.add(Direction.WEST);
      }

      if (d9 > 0.5) {
         set.add(Direction.SOUTH);
      } else if (d9 < -0.5) {
         set.add(Direction.NORTH);
      } else {
         set.add(Direction.SOUTH);
         set.add(Direction.NORTH);
      }

      return set;
   }

   public static boolean placeExcludingUp(BlockPos pos, boolean flag, boolean flag2) {
      Direction direction = findSupportSideAvoiding(pos, flag, Direction.UP);
      if (direction == null) {
         return false;
      } else {
         BlockPos pos2 = pos.offset(direction.getOpposite());
         return interactFaceUpper(pos2, direction, flag2);
      }
   }

   public static Direction findSupportSide(BlockPos pos, boolean flag) {
      Set set = getVisibleSides(mc.player.getEyePos(), pos.toCenterPos());

      for (Direction direction : Direction.values()) {
         BlockState state = mc.world.getBlockState(pos.offset(direction));
         if (!state.isAir() && state.getFluidState().isEmpty() && (!flag || set.contains(direction.getOpposite())) && direction != Direction.UP && direction != Direction.DOWN) {
            if (direction != null) {
               return direction.getOpposite();
            }
            break;
         }
      }

      return null;
   }

   public static float getPitchForDirection(Direction direction) {
      if (direction == null) {
         return 0.0F;
      } else {
         switch (direction) {
            case UP:
               return -90.0F;
            case DOWN:
               return 90.0F;
            default:
               return 5.0F;
         }
      }
   }

   public static boolean hasAnyEntityAt(BlockPos pos) {
      if (pos == null) {
         return true;
      } else {
         for (Entity entity : mc.world.getEntities()) {
            if (entity.getBoundingBox().intersects(new Box(pos))) {
               return true;
            }
         }

         return false;
      }
   }

   public static boolean canPlaceAt(BlockPos pos, boolean flag, boolean flag2) {
      Direction direction = getPlaceDirection(pos, flag);
      if (direction == null) {
         return false;
      } else {
         BlockPos pos2 = pos.offset(direction.getOpposite());
         return canInteractWith(pos2, direction, flag2);
      }
   }

   public static Direction findSupportSideExcept(BlockPos pos, boolean flag, Direction direction) {
      Set set = getVisibleSides(mc.player.getEyePos(), pos.toCenterPos());

      for (Direction direction2 : Direction.values()) {
         BlockState state = mc.world.getBlockState(pos.offset(direction2));
         if (!state.isAir() && state.getFluidState().isEmpty() && (!flag || set.contains(direction2.getOpposite())) && direction2 == direction) {
            if (direction2 != null) {
               return direction2.getOpposite();
            }
            break;
         }
      }

      return null;
   }

   public static boolean interactFaceWithFacing(BlockPos pos, Direction direction, boolean flag, Direction direction2) {
      Vec3d vec = new Vec3d(
         pos.getX() + 0.5 + direction.getVector().getX() * 0.5,
         pos.getY() + 0.5 + direction.getVector().getY() * 0.5,
         pos.getZ() + 0.5 + direction.getVector().getZ() * 0.5
      );
      if (((AntiCheat)GGBoyClient.moduleManager.getModule(AntiCheat.class)).placePoint.getValue().equals(PlacementOriginMode.NEARBY.name())) {
         vec = getNearestPointOnFace(pos, direction);
      }

      if (flag) {
         Rotation rotation = new Rotation(vec).setPriority(15);
         GGBoyClient.rotationPacketSender.sendRotation(rotation);
         rotation.setYaw(getYawForDirection(direction2));
         rotation.setPitch(getPitchForDirection(direction2));
         boolean flag2 = GGBoyClient.rotationPacketSender.sendRotation(rotation);
         if (!flag2) {
            return false;
         }
      }

      boolean flag3 = recordAndInteract(new BlockHitResult(vec, direction, pos, false));
      GGBoyClient.rotationPacketSender.syncRotation();
      return flag3;
   }

   public static Vec3d clampToBox(Vec3d vec, Box box) {
      double d = box.minX;
      double d2 = box.minY;
      double d3 = box.minZ;
      double d4 = box.maxX;
      double d5 = box.maxY;
      double d6 = box.maxZ;
      if (vec.x >= d && vec.x <= d4 && vec.y >= d2 && vec.y <= d5 && vec.z >= d3 && vec.z <= d6) {
         return vec;
      } else {
         double d7 = Math.max(d, Math.min(vec.x, d4));
         double d8 = Math.max(d2, Math.min(vec.y, d5));
         double d9 = Math.max(d3, Math.min(vec.z, d6));
         return new Vec3d(d7, d8, d9);
      }
   }

   public static boolean placeAvoidingSideWithFacing(BlockPos pos, boolean flag, boolean flag2, Direction direction, Direction direction2) {
      Direction direction3 = findSupportSideExcept(pos, flag, direction);
      if (direction3 == null) {
         return false;
      } else {
         BlockPos pos2 = pos.offset(direction3.getOpposite());
         return interactFaceWithFacing(pos2, direction3, flag2, direction2);
      }
   }

   public static boolean interactFaceCentered(BlockPos pos, Direction direction, boolean flag) {
      Vec3d vec = new Vec3d(
         pos.getX() + 0.5 + direction.getVector().getX() * 0.5,
         pos.getY() + 0.5 + direction.getVector().getY() * 0.5,
         pos.getZ() + 0.5 + direction.getVector().getZ() * 0.5
      );
      if (flag) {
         boolean flag2 = GGBoyClient.rotationPacketSender.sendRotation(new Rotation(vec).setPriority(10));
         if (!flag2) {
            return false;
         }
      }

      boolean flag3 = recordAndInteract(new BlockHitResult(vec, direction, pos, false));
      GGBoyClient.rotationPacketSender.syncRotation();
      return flag3;
   }

   public static Direction findSupportSideAvoiding(BlockPos pos, boolean flag, Direction direction) {
      Set set = getVisibleSides(mc.player.getEyePos(), pos.toCenterPos());

      for (Direction direction2 : Direction.values()) {
         if ((direction2 != Direction.DOWN || direction != Direction.UP) && (direction2 != Direction.UP || direction != Direction.DOWN)) {
            BlockState state = mc.world.getBlockState(pos.offset(direction2));
            if (!state.isAir() && state.getFluidState().isEmpty() && (!flag || set.contains(direction2.getOpposite()))) {
               if (direction2 != null) {
                  return direction2.getOpposite();
               }
               break;
            }
         }
      }

      return null;
   }

   public static boolean interactFaceUpper(BlockPos pos, Direction direction, boolean flag) {
      Block block = mc.world.getBlockState(pos).getBlock();
      Vec3d vec = pos.toCenterPos().add(0.0, 0.3, 0.0);

      vec = switch (direction) {
         case NORTH -> {
            Box box = new Box(
               pos.getX(),
               pos.getY() + ((AntiCheat)GGBoyClient.moduleManager.getModule(AntiCheat.class)).upPoint.getValue().floatValue(),
               pos.getZ(),
               pos.getX() + 1,
               pos.getY() + 1,
               pos.getZ() + 0.1
            );
            yield box.getCenter();
         }
         case SOUTH -> {
            Box box2 = new Box(
               pos.getX(),
               pos.getY() + ((AntiCheat)GGBoyClient.moduleManager.getModule(AntiCheat.class)).upPoint.getValue().floatValue(),
               pos.getZ() + 0.9,
               pos.getX() + 1,
               pos.getY() + 1,
               pos.getZ() + 1
            );
            yield box2.getCenter();
         }
         case WEST -> {
            Box box3 = new Box(
               pos.getX(),
               pos.getY() + ((AntiCheat)GGBoyClient.moduleManager.getModule(AntiCheat.class)).upPoint.getValue().floatValue(),
               pos.getZ(),
               pos.getX() + 0.1,
               pos.getY() + 1,
               pos.getZ() + 1
            );
            yield box3.getCenter();
         }
         case EAST -> {
            Box box4 = new Box(
               pos.getX() + 0.9,
               pos.getY() + ((AntiCheat)GGBoyClient.moduleManager.getModule(AntiCheat.class)).upPoint.getValue().floatValue(),
               pos.getZ(),
               pos.getX() + 1,
               pos.getY() + 1,
               pos.getZ() + 1
            );
            yield box4.getCenter();
         }
         default -> pos.toCenterPos().add(0.0, 0.3, 0.0);
      };
      if (flag) {
         boolean flag2 = GGBoyClient.rotationPacketSender.sendRotation(new Rotation(vec).setPriority(10));
         if (!flag2) {
            return false;
         }
      }

      boolean flag3 = recordAndInteract(new BlockHitResult(vec, direction, pos, false));
      GGBoyClient.rotationPacketSender.syncRotation();
      return flag3;
   }

   public static Direction getPlaceDirection(BlockPos pos, boolean flag) {
      Set set = getVisibleSides(mc.player.getEyePos(), pos.toCenterPos());

      for (Direction direction : Direction.values()) {
         BlockState state = mc.world.getBlockState(pos.offset(direction));
         if (!state.isAir() && state.getFluidState().isEmpty() && (!flag || set.contains(direction.getOpposite()))) {
            if (direction != null) {
               return direction.getOpposite();
            }
            break;
         }
      }

      return null;
   }

   public static boolean canPlaceAt(BlockPos pos) {
      return canPlaceAt(pos, true, true);
   }

   public static boolean placeWithFacing(BlockPos pos, boolean flag, boolean flag2, Direction direction) {
      Direction direction2 = getPlaceDirection(pos, flag);
      if (direction2 == null) {
         return false;
      } else {
         BlockPos pos2 = pos.offset(direction2.getOpposite());
         return interactFaceWithFacing(pos2, direction2, flag2, direction);
      }
   }

   public static float getYawForDirection(Direction direction) {
      if (direction == null) {
         return 0.0F;
      } else {
         switch (direction) {
            case NORTH:
               return 180.0F;
            case SOUTH:
               return 0.0F;
            case WEST:
               return 90.0F;
            case EAST:
               return -90.0F;
            default:
               return 0.0F;
         }
      }
   }

   public static boolean interactFaceWithDualFacing(BlockPos pos, Direction direction, boolean flag, Direction direction2, Direction direction3) {
      Vec3d vec = new Vec3d(
         pos.getX() + 0.5 + direction.getVector().getX() * 0.5,
         pos.getY() + 0.5 + direction.getVector().getY() * 0.5,
         pos.getZ() + 0.5 + direction.getVector().getZ() * 0.5
      );
      if (((AntiCheat)GGBoyClient.moduleManager.getModule(AntiCheat.class)).placePoint.getValue().equals(PlacementOriginMode.NEARBY.name())) {
         vec = getNearestPointOnFace(pos, direction);
      }

      if (flag) {
         Rotation rotation = new Rotation(vec).setPriority(15);
         GGBoyClient.rotationPacketSender.sendRotation(rotation);
         if (direction2 != Direction.UP && direction2 != Direction.DOWN) {
            rotation.setYaw(getYawForDirection(direction2));
            rotation.setPitch(getPitchForDirection(direction2));
         } else {
            rotation.setYaw(getYawForDirection(direction3));
            rotation.setPitch(getPitchForDirection(direction2));
         }

         boolean flag2 = GGBoyClient.rotationPacketSender.sendRotation(rotation);
         if (!flag2) {
            return false;
         }
      }

      boolean flag3 = recordAndInteract(new BlockHitResult(vec, direction, pos, false));
      GGBoyClient.rotationPacketSender.syncRotation();
      return flag3;
   }

   public static boolean performBlockInteract(BlockHitResult hitResult) {
      BlockState state = mc.world.getBlockState(hitResult.getBlockPos());
      ActionResult actionResult;
      if (!INTERACTABLE_BLOCKS.contains(state.getBlock()) && !isInteractableBlockClass(mc.world.getBlockState(hitResult.getBlockPos()).getBlock())) {
         actionResult = sendInteractBlock(hitResult);
         if (actionResult.isAccepted() && actionResult.isAccepted()) {
            PlayerUtils.swingHand(Hand.MAIN_HAND, SwingMode.valueOf(((AntiCheat)GGBoyClient.moduleManager.getModule(AntiCheat.class)).placeSwing.getValue()));
         }
      } else {
         if (((AntiCheat)GGBoyClient.moduleManager.getModule(AntiCheat.class)).grimV3.getValue()) {
            if (mc.player.isSneaking()) {
               if (!PlayerTracker.sneakPacketSent) {
                  PlayerTracker.sneakPacketSent = true;
               }

               PlayerTracker.sneakHoldTicks = 0;
            } else {
               if (!PlayerTracker.sneakPacketSent) {
                  GGBoyClient.playerTracker.setSneakPacketState(true);
                  return false;
               }

               if (PlayerTracker.sneakPacketSent && PlayerTracker.sneakStartTick == GGBoyClient.playerTracker.tickCounter) {
                  PlayerTracker.sneakHoldTicks = 0;
                  return false;
               }

               PlayerTracker.sneakHoldTicks = 0;
            }
         } else if (!mc.player.isSneaking()) {
            mc.player.networkHandler.sendPacket(new ClientCommandC2SPacket(mc.player, Mode.PRESS_SHIFT_KEY));
            actionResult = sendInteractBlock(hitResult);
            if (actionResult.isAccepted() && actionResult.isAccepted()) {
               PlayerUtils.swingHand(Hand.MAIN_HAND, SwingMode.valueOf(((AntiCheat)GGBoyClient.moduleManager.getModule(AntiCheat.class)).placeSwing.getValue()));
            }

            if (!((AntiCheat)GGBoyClient.moduleManager.getModule(AntiCheat.class)).grimV3.getValue()) {
               mc.player.networkHandler.sendPacket(new ClientCommandC2SPacket(mc.player, Mode.RELEASE_SHIFT_KEY));
            }

            return actionResult.isAccepted();
         }

         actionResult = sendInteractBlock(hitResult);
         if (actionResult.isAccepted() && actionResult.isAccepted()) {
            PlayerUtils.swingHand(Hand.MAIN_HAND, SwingMode.valueOf(((AntiCheat)GGBoyClient.moduleManager.getModule(AntiCheat.class)).placeSwing.getValue()));
         }

         if (!((AntiCheat)GGBoyClient.moduleManager.getModule(AntiCheat.class)).grimV3.getValue()) {
         }
      }

      return actionResult.isAccepted();
   }

   public static boolean isInteractableBlockClass(Block block) {
      if (block == null) {
         return false;
      } else {
         for (Class clazz : INTERACTABLE_BLOCK_CLASSES) {
            if (clazz.isInstance(block)) {
               return true;
            }
         }

         return false;
      }
   }

   public static boolean hasSupportSideIncluding(BlockPos pos, boolean flag, Direction direction) {
      return findSupportSideIncluding(pos, flag, direction) != null;
   }

   public static Set getVisibleSides(Vec3d vec, Vec3d vec2) {
      return getVisibleSidesFromCoords(vec.x, vec.y, vec.z, vec2.x, vec2.y, vec2.z);
   }

    private static ActionResult sendInteractBlock(Object object) {
        if (((AntiCheat)GGBoyClient.moduleManager.getModule(AntiCheat.class)).placeForceFullEnable.getValue()) {
            sneakActive = true;
            sneakTicks = 0;
        }
        GGBoyClient.playerTracker.sneakTimer.reset();
        if (((AntiCheat)GGBoyClient.moduleManager.getModule(AntiCheat.class)).packetPlace.getValue()) {
            Module.sendSequencedPacket(arg_0 -> PlacementUtils.buildBlockInteractPacket((BlockHitResult)object, arg_0));
            return ActionResult.SUCCESS;
        }
        return PlacementUtils.mc.interactionManager.interactBlock(PlacementUtils.mc.player, Hand.MAIN_HAND, (BlockHitResult)object);
    }

   public static Direction findSupportSideIncluding(BlockPos pos, boolean flag, Direction direction) {
      Set set = getVisibleSides(mc.player.getEyePos(), pos.toCenterPos());

      for (Direction direction2 : Direction.values()) {
         BlockState state = mc.world.getBlockState(pos.offset(direction2));
         if ((!state.isAir() && state.getFluidState().isEmpty() || direction2 == direction) && (!flag || set.contains(direction2.getOpposite()))) {
            if (direction2 != null) {
               return direction2.getOpposite();
            }
            break;
         }
      }

      return null;
   }

   public static boolean placeExcludingDown(BlockPos pos, boolean flag, boolean flag2) {
      Direction direction = findSupportSideAvoiding(pos, flag, Direction.DOWN);
      if (direction == null) {
         return false;
      } else if (!MiningUtils.hasLineOfSight(pos, direction)) {
         return false;
      } else {
         BlockPos pos2 = pos.offset(direction.getOpposite());
         return interactFaceLower(pos2, direction, flag2);
      }
   }

   public static boolean recordAndInteract(BlockHitResult hitResult) {
      if (((AntiCheat)GGBoyClient.moduleManager.getModule(AntiCheat.class)).showClickPoint.getValue()) {
         GGBoyClient.playerTracker.stopwatches.put(hitResult.getPos(), new Stopwatch());
      }

      return performBlockInteract(hitResult);
   }

   public static boolean hasBlockCollision(@Nullable Entity entity, Box box) {
      BlockCollisionSpliterator blockCollisionSpliterator = new BlockCollisionSpliterator(mc.world, entity, box, false, (arg, arg2) -> arg2);

      while (blockCollisionSpliterator.hasNext()) {
         if (!((VoxelShape)blockCollisionSpliterator.next()).isEmpty()) {
            return true;
         }
      }

      return false;
   }

   public static Vec3d getNearestPointOnFace(BlockPos pos, Direction direction) {
      Vec3d eyePos = mc.player.getEyePos();
      double d = pos.getX();
      double d2 = pos.getX() + 1.0;
      double d3 = pos.getY();
      double d4 = pos.getY() + 1.0;
      double d5 = pos.getZ();
      double d6 = pos.getZ() + 1.0;
      double d7 = eyePos.x;
      double d8 = eyePos.y;
      double d9 = eyePos.z;
      switch (direction) {
         case NORTH:
            d9 = d5;
            d7 = Math.clamp(d7, d, d2);
            d8 = Math.clamp(d8, d3, d4);
            break;
         case SOUTH:
            d9 = d6;
            d7 = Math.clamp(d7, d, d2);
            d8 = Math.clamp(d8, d3, d4);
            break;
         case WEST:
            d7 = d;
            d8 = Math.clamp(d8, d3, d4);
            d9 = Math.clamp(d9, d5, d6);
            break;
         case EAST:
            d7 = d2;
            d8 = Math.clamp(d8, d3, d4);
            d9 = Math.clamp(d9, d5, d6);
            break;
         case UP:
            d8 = d4;
            d7 = Math.clamp(d7, d, d2);
            d9 = Math.clamp(d9, d5, d6);
            break;
         case DOWN:
            d8 = d3;
            d7 = Math.clamp(d7, d, d2);
            d9 = Math.clamp(d9, d5, d6);
      }

      return new Vec3d(d7, d8, d9);
   }

   public static boolean hasBlockingEntity(BlockPos pos) {
      if (pos == null) {
         return true;
      } else {
         for (Entity entity : mc.world.getEntities()) {
            if (!(entity instanceof EndCrystalEntity)
               && (
                  entity.getBoundingBox().intersects(new Box(pos)) && entity.isOnGround()
                     || entity instanceof ItemEntity && entity.getBoundingBox().intersects(new Box(pos.up()))
               )) {
               return true;
            }
         }

         return false;
      }
   }

   public static void interactBlock(BlockPos pos, Direction direction, boolean flag, Hand hand, SwingMode swingMode) {
      Vec3d vec = new Vec3d(
         pos.getX() + 0.5 + direction.getVector().getX() * 0.5,
         pos.getY() + 0.5 + direction.getVector().getY() * 0.5,
         pos.getZ() + 0.5 + direction.getVector().getZ() * 0.5
      );
      if (((AntiCheat)GGBoyClient.moduleManager.getModule(AntiCheat.class)).interactPoint.getValue().equals(PlacementOriginMode.NEARBY.name())) {
         vec = getNearestPointOnFace(pos, direction);
      }

      PlayerUtils.swingHand(hand, SwingMode.valueOf(((AntiCheat)GGBoyClient.moduleManager.getModule(AntiCheat.class)).interactBlockSwing.getValue()));
      BlockHitResult hitResult = new BlockHitResult(vec, direction, pos, false);
      if (flag) {
         boolean flag2 = GGBoyClient.rotationPacketSender.sendRotation(new Rotation(vec).setPriority(10));
         if (!flag2) {
            return;
         }
      }

      Module.sendSequencedPacket(arg -> new PlayerInteractBlockC2SPacket(hand, hitResult, arg));
      GGBoyClient.rotationPacketSender.syncRotation();
   }

   public static boolean canPlaceOnSolid(BlockPos pos, boolean flag, boolean flag2) {
      Direction direction = findSolidSupportSide(pos, flag);
      if (direction == null) {
         return false;
      } else {
         BlockPos pos2 = pos.offset(direction.getOpposite());
         return canInteractWith(pos2, direction, flag2);
      }
   }

   public static Direction findSolidSupportSide(BlockPos pos, boolean flag) {
      Set set = getVisibleSides(mc.player.getEyePos(), pos.toCenterPos());

      for (Direction direction : Direction.values()) {
         BlockState state = mc.world.getBlockState(pos.offset(direction));
         if (!state.isAir()
            && state.getFluidState().isEmpty()
            && !state.isReplaceable()
            && (!flag || set.contains(direction.getOpposite()))
            && mc.world.getBlockState(pos.offset(direction.getOpposite())).getBlock().asItem() == Items.AIR) {
            if (direction != null) {
               return direction.getOpposite();
            }
            break;
         }
      }

      return null;
   }

   public static boolean interactFaceWithHalf(BlockPos pos, Direction direction, boolean flag, Direction direction2, BlockHalf blockHalf) {
      Vec3d vec = pos.toCenterPos().add(new Vec3d(direction.getUnitVector()).multiply(0.5));
      if (blockHalf == BlockHalf.TOP) {
         switch (direction) {
            case NORTH:
               Box box = new Box(
                  pos.getX(),
                  pos.getY() + ((AntiCheat)GGBoyClient.moduleManager.getModule(AntiCheat.class)).upPoint.getValue().floatValue(),
                  pos.getZ(),
                  pos.getX() + 1,
                  pos.getY() + 1,
                  pos.getZ() + 0.1
               );
               vec = box.getCenter();
               break;
            case SOUTH:
               Box box2 = new Box(
                  pos.getX(),
                  pos.getY() + ((AntiCheat)GGBoyClient.moduleManager.getModule(AntiCheat.class)).upPoint.getValue().floatValue(),
                  pos.getZ() + 0.9,
                  pos.getX() + 1,
                  pos.getY() + 1,
                  pos.getZ() + 1
               );
               vec = box2.getCenter();
               break;
            case WEST:
               Box box3 = new Box(
                  pos.getX(),
                  pos.getY() + ((AntiCheat)GGBoyClient.moduleManager.getModule(AntiCheat.class)).upPoint.getValue().floatValue(),
                  pos.getZ(),
                  pos.getX() + 0.1,
                  pos.getY() + 1,
                  pos.getZ() + 1
               );
               vec = box3.getCenter();
               break;
            case EAST:
               Box box4 = new Box(
                  pos.getX() + 0.9,
                  pos.getY() + ((AntiCheat)GGBoyClient.moduleManager.getModule(AntiCheat.class)).upPoint.getValue().floatValue(),
                  pos.getZ(),
                  pos.getX() + 1,
                  pos.getY() + 1,
                  pos.getZ() + 1
               );
               vec = box4.getCenter();
               break;
            default:
               vec = pos.toCenterPos().add(0.0, 0.3, 0.0);
         }
      } else {
         vec = pos.toCenterPos().add(0.0, -0.2, 0.0);
      }

      if (flag) {
         Rotation rotation = new Rotation(vec).setPriority(15);
         GGBoyClient.rotationPacketSender.sendRotation(rotation);
         rotation.setYaw(getYawForDirection(direction2));
         rotation.setPitch(getPitchForDirection(direction2));
         boolean flag2 = GGBoyClient.rotationPacketSender.sendRotation(rotation);
         if (!flag2) {
            return false;
         }
      }

      boolean flag3 = recordAndInteract(new BlockHitResult(vec, direction, pos, false));
      GGBoyClient.rotationPacketSender.syncRotation();
      return flag3;
   }

   public static boolean hasPlaceDirection(BlockPos pos, boolean flag) {
      return getPlaceDirection(pos, flag) != null;
   }

        private static /* synthetic */ Packet buildBlockInteractPacket(BlockHitResult blockHitResult, int n) {
        return new PlayerInteractBlockC2SPacket(Hand.MAIN_HAND, blockHitResult, n);
    }
}
