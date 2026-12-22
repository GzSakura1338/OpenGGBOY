package me.ggboy.utils.world;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import me.ggboy.GGBoyClient;
import me.ggboy.api.MinecraftAccess;
import me.ggboy.modules.combat.Criticals;
import me.ggboy.modules.core.AntiCheat;
import me.ggboy.utils.player.NameUtils;
import me.ggboy.utils.player.PlayerUtils;
import net.minecraft.block.BedBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.ShapeContext;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.effect.StatusEffectUtil;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.entity.projectile.thrown.ExperienceBottleEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.HandSwingC2SPacket;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.BlockPos.Mutable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction.Axis;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;
public class MiningUtils implements MinecraftAccess {
   public static final List CONTAINER_BLOCKS = Arrays.asList(
      Blocks.ENDER_CHEST,
      Blocks.CHEST,
      Blocks.TRAPPED_CHEST,
      Blocks.CRAFTING_TABLE,
      Blocks.FURNACE,
      Blocks.BIRCH_TRAPDOOR,
      Blocks.BAMBOO_TRAPDOOR,
      Blocks.DARK_OAK_TRAPDOOR,
      Blocks.CHERRY_TRAPDOOR,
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
      Blocks.SHULKER_BOX
   );

   public static double getDestroyDelta(int i, BlockState state) {
      float f = state.getHardness(null, null);
      return f == -1.0F
         ? 0.0
         : getToolMiningSpeed(i, state) / f / (state.isToolRequired() && !mc.player.getInventory().main.get(i).isSuitableFor(state) ? 100 : 30);
   }

   public static boolean canPlaceBlock(BlockPos pos, boolean flag, Block block) {
      if (pos == null) {
         return false;
      } else if (!World.isValid(pos)) {
         return false;
      } else {
         return !mc.world.getBlockState(pos).isReplaceable()
            ? false
            : !flag || mc.world.canPlace(block.getDefaultState(), pos, ShapeContext.absent());
      }
   }

   public static Vec3d getEyePos() {
      return mc.player.getEyePos();
   }

   public static float getBreakProgress(BlockPos pos, float f) {
      BlockState state = mc.world.getBlockState(pos);
      float f2 = state.getHardness(mc.world, pos);
      if (f2 == -1.0F) {
         return 0.0F;
      } else {
         int i = mc.player.canHarvest(state) ? 30 : 100;
         return f / f2 / i;
      }
   }

   public static Direction findClosestPlaceSide(BlockPos pos) {
      double d = 100.0;
      Direction[] values = Direction.values();
      int i = values.length;

      outerLoop:
      for (int i2 = 0; i2 < i; i2++) {
         Direction direction = values[i2];
         if (hasLineOfSight(pos, direction) && !(MathHelper.sqrt((float)mc.player.getEyePos().squaredDistanceTo(pos.offset(direction).toCenterPos())) > d)) {
            outerLoop2:
            while (true) {
               Direction direction2 = direction;
               d = MathHelper.sqrt((float)mc.player.getEyePos().squaredDistanceTo(pos.offset(direction).toCenterPos()));

               while (++i2 < i) {
                  direction = values[i2];
                  if (hasLineOfSight(pos, direction) && !(MathHelper.sqrt((float)mc.player.getEyePos().squaredDistanceTo(pos.offset(direction).toCenterPos())) > d)
                     )
                   {
                     continue outerLoop2;
                  }
               }

               if (direction2 != null) {
                  return direction2;
               }
               break outerLoop;
            }
         }
      }

      Direction direction3 = Direction.UP;

      for (Direction direction4 : Direction.values()) {
         if (isValidClickSide(pos, direction4)
            && mc.world.isAir(pos.offset(direction4))
            && !(MathHelper.sqrt((float)mc.player.getEyePos().squaredDistanceTo(pos.offset(direction4).toCenterPos())) > d)) {
            direction3 = direction4;
            d = MathHelper.sqrt((float)mc.player.getEyePos().squaredDistanceTo(pos.offset(direction4).toCenterPos()));
         }
      }

      return direction3;
   }

   public static boolean isBlockedByEntity(BlockPos pos, boolean flag) {
      for (Entity entity : (Iterable<Entity>) (getEntitiesInBox(new Box(pos)))) {
         if (entity.isAlive()
            && !(entity instanceof ItemEntity)
            && !(entity instanceof ExperienceOrbEntity)
            && !(entity instanceof ExperienceBottleEntity)
            && !(entity instanceof ArrowEntity)
            && (!flag || !(entity instanceof EndCrystalEntity))) {
            if (entity instanceof ArmorStandEntity) {
            }

            return true;
         }
      }

      return false;
   }

   public static boolean canInstantBreak(BlockPos pos) {
      BlockState state = mc.world.getBlockState(pos);
      return canInstantBreakWithSpeed(pos, mc.player.getBlockBreakingSpeed(state));
   }

   public static List getEntitiesInBox(Box box) {
      ArrayList list = new ArrayList();

      for (Entity entity : mc.world.getEntities()) {
         if (entity != null && entity.getBoundingBox().intersects(box)) {
            list.add(entity);
         }
      }

      return list;
   }

   public static boolean canPlaceObsidian(BlockPos pos) {
      return canPlaceBlock(pos, true, Blocks.OBSIDIAN);
   }

   public static boolean isBlockBreakable(BlockPos pos, BlockState state) {
      return !mc.player.isCreative() && state.getHardness(mc.world, pos) < 0.0F
         ? false
         : state.getOutlineShape(mc.world, pos) != VoxelShapes.empty();
   }

   public static Block getBlock(BlockPos pos) {
      return mc.world.getBlockState(pos).getBlock();
   }

   public static boolean canPlaceObsidianStrict(BlockPos pos, boolean flag) {
      return canPlaceBlock(pos, flag, Blocks.OBSIDIAN);
   }

   public static boolean isValidClickSide(BlockPos pos, Direction direction) {
      if (mc.player.getBlockY() - pos.getY() >= 0 && direction == Direction.DOWN) {
         return false;
      } else if (direction == Direction.UP && pos.getY() + 1 > mc.player.getEyePos().getY()) {
         return false;
      } else {
         BlockPos pos2 = pos.offset(direction);
         if (mc.world.getBlockState(pos2).getBlock() != Blocks.OBSIDIAN) {
            BlockPos pos3 = pos.offset(direction);
            if (mc.world.getBlockState(pos3).getBlock() != Blocks.BEDROCK) {
               BlockPos pos4 = pos.offset(direction);
               if (mc.world.getBlockState(pos4).getBlock() != Blocks.RESPAWN_ANCHOR) {
                  Vec3d eyePos = mc.player.getEyePos();
                  Vec3d toCenterPos = pos.toCenterPos();
                  ArrayList list = new ArrayList();
                  list.addAll(getDirectionsByOffset(eyePos.x - toCenterPos.x, Direction.WEST, Direction.EAST, false));
                  list.addAll(getDirectionsByOffset(eyePos.y - toCenterPos.y, Direction.DOWN, Direction.UP, true));
                  list.addAll(getDirectionsByOffset(eyePos.z - toCenterPos.z, Direction.NORTH, Direction.SOUTH, false));
                  return list.contains(direction);
               }
            }
         }

         return false;
      }
   }

   public static boolean tryBreakBlock(BlockPos pos, boolean flag) {
      if (!isBlockBreakable(pos, mc.world.getBlockState(pos))) {
         return false;
      } else {
         BlockPos pos2 = pos instanceof Mutable ? new BlockPos(pos) : pos;
         if (mc.interactionManager.isBreakingBlock()) {
            mc.interactionManager.updateBlockBreakingProgress(pos2, PlayerUtils.getClosestFacing(pos));
         } else {
            mc.interactionManager.attackBlock(pos2, PlayerUtils.getClosestFacing(pos));
         }

         if (flag) {
            mc.player.swingHand(Hand.MAIN_HAND);
         } else {
            mc.getNetworkHandler().sendPacket(new HandSwingC2SPacket(Hand.MAIN_HAND));
         }

         return true;
      }
   }

   private static double getToolMiningSpeed(int i, Object obj) {
      double d = mc.player.getInventory().main.get(i).getMiningSpeedMultiplier((BlockState)obj);
      if (d > 1.0) {
         ItemStack stack = mc.player.getInventory().getStack(i);
         int i2 = NameUtils.getEnchantmentLevel(stack, Enchantments.EFFICIENCY);
         if (i2 > 0 && !stack.isEmpty()) {
            d += i2 * i2 + 1;
         }
      }

      if (StatusEffectUtil.hasHaste(mc.player)) {
         d *= 1.0F + (StatusEffectUtil.getHasteAmplifier(mc.player) + 1) * 0.2F;
      }

      if (mc.player.hasStatusEffect(StatusEffects.MINING_FATIGUE)) {
         float f = switch (mc.player.getStatusEffect(StatusEffects.MINING_FATIGUE).getAmplifier()) {
            case 0 -> 0.3F;
            case 1 -> 0.09F;
            case 2 -> 0.0027F;
            default -> 8.1E-4F;
         };
         d *= f;
      }

      if (mc.player.isSubmergedIn(FluidTags.WATER)) {
         d *= mc.player.getAttributeValue(EntityAttributes.SUBMERGED_MINING_SPEED);
      }

      if (!mc.player.isOnGround()
         && (
            !((Criticals)GGBoyClient.moduleManager.getModule(Criticals.class)).isEnabled()
               || ((AntiCheat)GGBoyClient.moduleManager.getModule(AntiCheat.class)).noGMineSpeed.getValue()
         )) {
         d /= 6.0;
      }

      return d;
   }

   public static ArrayList getBlocksInRange(float f) {
      return getBlocksInRadius(f, mc.player.getEyePos());
   }

   public static boolean isFullBlock(BlockPos pos) {
      return 1.0 >= mc.world.getBlockState(pos).getCollisionShape(mc.world, pos).getMax(Axis.Y)
         && mc.world.getBlockState(pos).getCollisionShape(mc.world, pos).getMax(Axis.Y) >= 0.8
         && 1.0 >= mc.world.getBlockState(pos).getCollisionShape(mc.world, pos).getMax(Axis.X)
         && mc.world.getBlockState(pos).getCollisionShape(mc.world, pos).getMax(Axis.X) >= 0.8
         && 1.0 >= mc.world.getBlockState(pos).getCollisionShape(mc.world, pos).getMax(Axis.Z)
         && mc.world.getBlockState(pos).getCollisionShape(mc.world, pos).getMax(Axis.Z) >= 0.8;
   }

   public static boolean isReplaceable(BlockPos pos) {
      return pos.getY() >= 320 ? false : mc.world.getBlockState(pos).isReplaceable();
   }

   public static boolean canPlaceBlockHere(BlockPos pos, double d, boolean flag) {
      if (findPlacementSide(pos, d) == null) {
         return false;
      } else {
         return !isReplaceableAlt(pos) ? false : !isBlockedByEntity(pos, flag);
      }
   }

   public static boolean isSolidPlacementSupport(BlockPos pos) {
      return mc.world.getBlockState(pos).isSolid()
         && (
            !CONTAINER_BLOCKS.contains(mc.world.getBlockState(pos).getBlock()) && !(mc.world.getBlockState(pos).getBlock() instanceof BedBlock)
               || mc.player.isSneaking()
         );
   }

   public static ArrayList getBlocksInRadius(float f, Vec3d vec) {
      ArrayList list = new ArrayList();

      for (double d = vec.getX() - f; d < vec.getX() + f; d++) {
         for (double d2 = vec.getZ() - f; d2 < vec.getZ() + f; d2++) {
            for (double d3 = vec.getY() - f; d3 < vec.getY() + f; d3++) {
               PreciseBlockPos preciseBlockPos = new PreciseBlockPos(d, d3, d2);
               if (!(preciseBlockPos.toCenterPos().distanceTo(vec) > f) && !list.contains(preciseBlockPos)) {
                  list.add(preciseBlockPos);
               }
            }
         }
      }

      return list;
   }

   public static boolean isSurroundOrBedrock(BlockPos pos, boolean flag) {
      for (Direction direction : Direction.values()) {
         if (direction != Direction.UP && direction != Direction.DOWN) {
            if (flag
               && !mc.world.getBlockState(pos.offset(direction)).getBlock().equals(Blocks.BEDROCK)
               && !mc.world.getBlockState(pos.offset(direction)).getBlock().equals(Blocks.OBSIDIAN)) {
               return false;
            }

            if (mc.world.getBlockState(pos.offset(direction)).getBlock().equals(Blocks.AIR)
               || mc.world.getBlockState(pos.offset(direction)).getBlock().equals(Blocks.WATER)
               || mc.world.getBlockState(pos.offset(direction)).getBlock().equals(Blocks.LAVA)) {
               return false;
            }
         }
      }

      return mc.world.getBlockState(pos.offset(Direction.UP)).getBlock().asItem() == Items.AIR
         && mc.world.getBlockState(pos).getBlock().asItem() == Items.AIR;
   }

   public static boolean isReplaceableAlt(BlockPos pos) {
      return pos.getY() >= 320 ? false : mc.world.getBlockState(pos).isReplaceable();
   }

   public static Mutable offsetMutable(Mutable pos, BlockPos pos2, int i, int i2, int i3) {
      return pos.set(pos2.getX() + i, pos2.getY() + i2, pos2.getZ() + i3);
   }

   public static boolean hasLineOfSight(BlockPos pos, Direction direction) {
      if (direction == null) {
         return false;
      } else {
         Vec3d vec = pos.toCenterPos().add(direction.getVector().getX() * 0.5, direction.getVector().getY() * 0.5, direction.getVector().getZ() * 0.5);
         BlockHitResult hitResult = mc.world
            .raycast(new RaycastContext(mc.player.getEyePos(), vec, ShapeType.COLLIDER, FluidHandling.NONE, mc.player));
         return hitResult == null || hitResult.getType() == Type.MISS;
      }
   }

   public static boolean canInstantBreakWithSpeed(BlockPos pos, float f) {
      return mc.player.isCreative() || getBreakProgress(pos, f) >= 1.0F;
   }

   public static ArrayList getDirectionsByOffset(double d, Direction direction, Direction direction2, boolean flag) {
      ArrayList list = new ArrayList();
      if (d < -0.5) {
         list.add(direction);
      }

      if (d > 0.5) {
         list.add(direction2);
      }

      if (flag) {
         if (!list.contains(direction)) {
            list.add(direction);
         }

         if (!list.contains(direction2)) {
            list.add(direction2);
         }
      }

      return list;
   }

   public static Direction getClosestFacing(BlockPos pos) {
      return PlayerUtils.getClosestFacing(pos);
   }

   public static ArrayList findBlocksInRange(Block block, float f) {
      Vec3d eyePos = mc.player.getEyePos();
      ArrayList list = new ArrayList();

      for (double d = eyePos.getX() - f; d < eyePos.getX() + f; d++) {
         for (double d2 = eyePos.getZ() - f; d2 < eyePos.getZ() + f; d2++) {
            for (double d3 = eyePos.getY() - f; d3 < eyePos.getY() + f; d3++) {
               PreciseBlockPos preciseBlockPos = new PreciseBlockPos(d, d3, d2);
               if (!(preciseBlockPos.toCenterPos().distanceTo(eyePos) > f) && !list.contains(preciseBlockPos) && mc.world.getBlockState(preciseBlockPos).getBlock() == block) {
                  list.add(preciseBlockPos);
               }
            }
         }
      }

      return list;
   }

   public static Direction findPlacementSide(BlockPos pos, double d) {
      Direction direction = null;
      Direction[] values = Direction.values();
      int i = values.length;

      for (int i2 = 0; i2 < i; i2++) {
         Direction direction2 = values[i2];
         if (isSolidPlacementSupport(pos.offset(direction2)) && !isReplaceable(pos.offset(direction2)) && hasLineOfSight(pos.offset(direction2), direction2.getOpposite())) {
            double d2 = mc.player
               .getEyePos()
               .squaredDistanceTo(pos.toCenterPos().add(direction2.getVector().getX() * 0.5, direction2.getVector().getY() * 0.5, direction2.getVector().getZ() * 0.5));
            if (!(MathHelper.sqrt((float)d2) > d)) {
               outerLoop3:
               while (true) {
                  direction = direction2;
                  double d3 = d2;

                  while (++i2 < i) {
                     direction2 = values[i2];
                     if (isSolidPlacementSupport(pos.offset(direction2)) && !isReplaceable(pos.offset(direction2)) && hasLineOfSight(pos.offset(direction2), direction2.getOpposite())) {
                        d2 = mc.player
                           .getEyePos()
                           .squaredDistanceTo(
                              pos.toCenterPos().add(direction2.getVector().getX() * 0.5, direction2.getVector().getY() * 0.5, direction2.getVector().getZ() * 0.5)
                           );
                        if (!(MathHelper.sqrt((float)d2) > d) && (direction == null || d2 < d3)) {
                           continue outerLoop3;
                        }
                     }
                  }

                  return direction;
               }
            }
         }
      }

      return direction;
   }
}
