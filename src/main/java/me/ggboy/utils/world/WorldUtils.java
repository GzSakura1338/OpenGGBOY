package me.ggboy.utils.world;

import com.google.common.collect.Sets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import me.ggboy.GGBoyClient;
import me.ggboy.api.MinecraftAccess;
import me.ggboy.modules.core.Rotations;
import me.ggboy.render.FadingBox;
import me.ggboy.utils.network.PacketUtils;
import me.ggboy.utils.player.RotationCalculator;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.effect.StatusEffectUtil;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.HandSwingC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;
import net.minecraft.world.dimension.DimensionTypes;
public class WorldUtils implements MinecraftAccess {
   public static Set SHIFT_INTERACT_BLOCKS = Sets.newHashSet(
      new Block[]{
         Blocks.CHEST,
         Blocks.TRAPPED_CHEST,
         Blocks.ENDER_CHEST,
         Blocks.WHITE_SHULKER_BOX,
         Blocks.ORANGE_SHULKER_BOX,
         Blocks.MAGENTA_SHULKER_BOX,
         Blocks.LIGHT_BLUE_SHULKER_BOX,
         Blocks.YELLOW_SHULKER_BOX,
         Blocks.LIME_SHULKER_BOX,
         Blocks.PINK_SHULKER_BOX,
         Blocks.GRAY_SHULKER_BOX,
         Blocks.LIGHT_GRAY_SHULKER_BOX,
         Blocks.CYAN_SHULKER_BOX,
         Blocks.PURPLE_SHULKER_BOX,
         Blocks.BLUE_SHULKER_BOX,
         Blocks.BROWN_SHULKER_BOX,
         Blocks.GREEN_SHULKER_BOX,
         Blocks.RED_SHULKER_BOX,
         Blocks.BLACK_SHULKER_BOX,
         Blocks.ANVIL,
         Blocks.BELL,
         Blocks.OAK_BUTTON,
         Blocks.ACACIA_BUTTON,
         Blocks.BIRCH_BUTTON,
         Blocks.DARK_OAK_BUTTON,
         Blocks.JUNGLE_BUTTON,
         Blocks.SPRUCE_BUTTON,
         Blocks.STONE_BUTTON,
         Blocks.COMPARATOR,
         Blocks.REPEATER,
         Blocks.OAK_FENCE_GATE,
         Blocks.SPRUCE_FENCE_GATE,
         Blocks.BIRCH_FENCE_GATE,
         Blocks.JUNGLE_FENCE_GATE,
         Blocks.DARK_OAK_FENCE_GATE,
         Blocks.ACACIA_FENCE_GATE,
         Blocks.BREWING_STAND,
         Blocks.DISPENSER,
         Blocks.DROPPER,
         Blocks.LEVER,
         Blocks.NOTE_BLOCK,
         Blocks.JUKEBOX,
         Blocks.BEACON,
         Blocks.BLACK_BED,
         Blocks.BLUE_BED,
         Blocks.BROWN_BED,
         Blocks.CYAN_BED,
         Blocks.GRAY_BED,
         Blocks.GREEN_BED,
         Blocks.LIGHT_BLUE_BED,
         Blocks.LIGHT_GRAY_BED,
         Blocks.LIME_BED,
         Blocks.MAGENTA_BED,
         Blocks.ORANGE_BED,
         Blocks.PINK_BED,
         Blocks.PURPLE_BED,
         Blocks.RED_BED,
         Blocks.WHITE_BED,
         Blocks.YELLOW_BED,
         Blocks.FURNACE,
         Blocks.OAK_DOOR,
         Blocks.SPRUCE_DOOR,
         Blocks.BIRCH_DOOR,
         Blocks.JUNGLE_DOOR,
         Blocks.ACACIA_DOOR,
         Blocks.DARK_OAK_DOOR,
         Blocks.CAKE,
         Blocks.ENCHANTING_TABLE,
         Blocks.DRAGON_EGG,
         Blocks.HOPPER,
         Blocks.REPEATING_COMMAND_BLOCK,
         Blocks.COMMAND_BLOCK,
         Blocks.CHAIN_COMMAND_BLOCK,
         Blocks.CRAFTING_TABLE,
         Blocks.ACACIA_TRAPDOOR,
         Blocks.BIRCH_TRAPDOOR,
         Blocks.DARK_OAK_TRAPDOOR,
         Blocks.JUNGLE_TRAPDOOR,
         Blocks.OAK_TRAPDOOR,
         Blocks.SPRUCE_TRAPDOOR,
         Blocks.CAKE,
         Blocks.ACACIA_SIGN,
         Blocks.ACACIA_WALL_SIGN,
         Blocks.BIRCH_SIGN,
         Blocks.BIRCH_WALL_SIGN,
         Blocks.DARK_OAK_SIGN,
         Blocks.DARK_OAK_WALL_SIGN,
         Blocks.JUNGLE_SIGN,
         Blocks.JUNGLE_WALL_SIGN,
         Blocks.OAK_SIGN,
         Blocks.OAK_WALL_SIGN,
         Blocks.SPRUCE_SIGN,
         Blocks.SPRUCE_WALL_SIGN,
         Blocks.CRIMSON_SIGN,
         Blocks.CRIMSON_WALL_SIGN,
         Blocks.WARPED_SIGN,
         Blocks.WARPED_WALL_SIGN,
         Blocks.BLAST_FURNACE,
         Blocks.SMOKER,
         Blocks.CARTOGRAPHY_TABLE,
         Blocks.GRINDSTONE,
         Blocks.LECTERN,
         Blocks.LOOM,
         Blocks.STONECUTTER,
         Blocks.SMITHING_TABLE
      }
   );
   private static final ItemStack stack = new ItemStack(Items.NETHERITE_PICKAXE);

   public static boolean isPosVisible(Vec3d vec) {
      return isCoordsVisible(vec.getX(), vec.getY(), vec.getZ());
   }

   public static boolean isInNether() {
      return DimensionTypes.THE_NETHER.equals(mc.world.getDimensionEntry().getKey().get());
   }

   public static String getAxisSign(Direction direction2) {
      if (Objects.equals("North".toUpperCase(), direction2.getName().toUpperCase())) {
         return "-Z";
      } else if (Objects.equals("East".toUpperCase(), direction2.getName().toUpperCase())) {
         return "+X";
      } else if (Objects.equals("South".toUpperCase(), direction2.getName().toUpperCase())) {
         return "+Z";
      } else {
         return Objects.equals("West".toUpperCase(), direction2.getName().toUpperCase()) ? "-X" : "N/A";
      }
   }

   public static boolean isCoordsVisible(double d, double d2, double d3) {
      return mc.world
            .raycast(
               new RaycastContext(
                  new Vec3d(mc.player.getX(), mc.player.getEyeY(), mc.player.getZ()),
                  new Vec3d(d, d2, d3),
                  ShapeType.COLLIDER,
                  FluidHandling.NONE,
                  mc.player
               )
            )
            .getType()
         == Type.MISS;
   }

   public static void interactBlockWithHand(BlockPos pos, Direction direction2, Hand hand2, boolean flag, boolean flag2, boolean flag3) {
      interactBlock(pos, direction2, hand2, null, flag, flag2, flag3);
   }

   public static void interactBlockNoSwing(BlockPos pos, Direction direction2, Hand hand2, boolean flag, boolean flag2) {
      interactBlock(pos, direction2, hand2, null, flag, flag2, false);
   }

   public static boolean canPlaceBlock(BlockPos pos, boolean flag) {
      return !mc.world.getBlockState(pos).isReplaceable()
         ? false
         : mc.world
            .getOtherEntities(null, new Box(pos))
            .stream()
            .noneMatch(
               arg -> !(arg instanceof EndCrystalEntity)
                  && !(arg instanceof ExperienceOrbEntity)
                  && !(arg instanceof ItemEntity)
                  && (!arg.equals(mc.player) || !flag)
            );
   }

   public static Block getBlock(BlockPos pos) {
      return mc.world.getBlockState(pos).getBlock();
   }

   public static boolean canPlaceAt(BlockPos pos) {
      return canPlaceBlock(pos, false);
   }

   public static Vec3d clampCoords(Vec3d vec, double d, double d2, double d3, double d4, double d5, double d6) {
      double d7 = Math.max(d, Math.min(vec.x, d4));
      double d8 = Math.max(d2, Math.min(vec.y, d5));
      double d9 = Math.max(d3, Math.min(vec.z, d6));
      return new Vec3d(d7, d8, d9);
   }

   public static Direction findPlaceDirection(BlockPos pos, List list, boolean flag) {
      List list2 = new ArrayList();
      if (flag) {
         list2 = getVisibleDirections(mc.player.getEyePos(), Vec3d.ofCenter(pos));
      }

      for (Direction direction2 : Direction.values()) {
         BlockPos pos2 = pos.offset(direction2);
         if ((!flag || list2.contains(direction2.getOpposite())) && (!mc.world.getBlockState(pos2).isReplaceable() || list != null && list.contains(pos2))) {
            return direction2;
         }
      }

      return null;
   }

   public static boolean isBlockPosVisible(BlockPos pos) {
      return isCoordsVisible(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
   }

   public static boolean canPlaceIgnoringCrystals(BlockPos pos) {
      return !mc.world.getBlockState(pos).isReplaceable()
         ? false
         : mc.world
            .getOtherEntities(null, new Box(pos))
            .stream()
            .noneMatch(arg -> !(arg instanceof EndCrystalEntity) && !(arg instanceof ExperienceOrbEntity));
   }

   public static float getMiningSpeed(BlockState state, int i) {
      if (mc.player == null) {
         return 0.0F;
      } else {
         float f3 = mc.player.getInventory().main.get(i).getMiningSpeedMultiplier(state);
         if (f3 > 1.0F) {
            ItemStack stack2 = mc.player.getInventory().getStack(i);
            int i2 = EnchantmentHelper.getLevel(
               mc.world.getRegistryManager().getOrThrow(RegistryKeys.ENCHANTMENT).getOrThrow(Enchantments.EFFICIENCY), stack2
            );
            if (i2 > 0 && !stack2.isEmpty()) {
               f3 += (float)(StrictMath.pow(i2, 2.0) + 1.0);
            }
         }

         if (mc.player.hasStatusEffect(StatusEffects.HASTE)) {
            f3 *= 1.0F + (mc.player.getStatusEffect(StatusEffects.HASTE).getAmplifier() + 1) * 0.2F;
         }

         if (mc.player.hasStatusEffect(StatusEffects.MINING_FATIGUE)) {
            f3 *= (float)Math.pow(0.3F, mc.player.getStatusEffect(StatusEffects.MINING_FATIGUE).getAmplifier() + 1);
         }

         if (mc.player.isSubmergedIn(FluidTags.WATER)) {
            f3 *= (float)mc.player.getAttributeInstance(EntityAttributes.SUBMERGED_MINING_SPEED).getValue();
         }

         if (!mc.player.isOnGround()) {
            f3 /= 5.0F;
         }

         f3 = f3 < 0.0F ? 0.0F : f3;
         return f3 / state.getBlock().getHardness() / (state.isToolRequired() && !mc.player.getInventory().main.get(i).isSuitableFor(state) ? 100 : 30);
      }
   }

   public static String getDimensionName() {
      return mc.player.getWorld().getRegistryKey().getValue().toString().replace("minecraft:", "");
   }

   public static boolean isSameBlockPos(BlockPos pos, BlockPos pos2) {
      if (pos == null && pos2 == null) {
         return true;
      } else {
         return pos != null && pos2 != null ? pos.equals(pos2) : false;
      }
   }

   public static void attackCrystalAt(BlockPos pos) {
      List list = mc.world.getOtherEntities(null, new Box(pos)).stream().filter(arg -> arg instanceof EndCrystalEntity).toList();
      if (!list.isEmpty()) {
         Iterator iterator = list.iterator();
         if (iterator.hasNext()) {
            Entity entity = (Entity)iterator.next();
            mc.player.networkHandler.sendPacket(PlayerInteractEntityC2SPacket.attack(entity, mc.player.isSneaking()));
            mc.player.networkHandler.sendPacket(new HandSwingC2SPacket(Hand.MAIN_HAND));
         }
      }
   }

   public static boolean isSolidBlock(BlockState state) {
      return state.getBlock() != Blocks.COBWEB && state.getBlock() != Blocks.BAMBOO_SAPLING && !state.isReplaceable();
   }

   public static List getVisibleDirections(Vec3d vec, Vec3d vec2) {
      ArrayList list = new ArrayList();
      double d = vec.getX() - vec2.getX();
      double d2 = vec.getY() - vec2.getY();
      double d3 = vec.getZ() - vec2.getZ();
      if (d2 > 0.5) {
         list.add(Direction.UP);
      } else if (d2 < -0.5) {
         list.add(Direction.DOWN);
      } else {
         list.add(Direction.UP);
         list.add(Direction.DOWN);
      }

      if (d > 0.5) {
         list.add(Direction.EAST);
      } else if (d < -0.5) {
         list.add(Direction.WEST);
      } else {
         list.add(Direction.EAST);
         list.add(Direction.WEST);
      }

      if (d3 > 0.5) {
         list.add(Direction.SOUTH);
      } else if (d3 < -0.5) {
         list.add(Direction.NORTH);
      } else {
         list.add(Direction.SOUTH);
         list.add(Direction.NORTH);
      }

      return list;
   }

   private static Direction getClosestDirection(Object obj) {
      Direction direction2 = null;
      Direction[] values = Direction.values();
      int i = values.length;
      int i2 = 0;
      if (i2 < i) {
         Direction direction3 = values[i2];
         Vec3d vec = getFaceCenter((BlockPos)obj, direction3);

         outerLoop:
         while (true) {
            direction2 = direction3;
            Vec3d vec2 = vec;

            while (++i2 < i) {
               direction3 = values[i2];
               vec = getFaceCenter((BlockPos)obj, direction3);
               if (direction2 == null) {
                  continue outerLoop;
               }

               if (mc.player.squaredDistanceTo(vec) < mc.player.squaredDistanceTo(vec2)) {
                  direction2 = direction3;
                  vec2 = vec;
               }
            }

            return direction2;
         }
      } else {
         return direction2;
      }
   }

   public static boolean areAllReplaceable(BlockPos... value) {
      return Arrays.stream(value).allMatch(arg -> mc.world.getBlockState(arg).isReplaceable());
   }

   public static Direction getMineDirection(BlockPos pos, boolean flag) {
      if (flag) {
         if (mc.player.getY() >= pos.getY()) {
            return Direction.UP;
         } else {
            BlockHitResult hitResult = mc.world
               .raycast(new RaycastContext(mc.player.getEyePos(), Vec3d.ofCenter(pos), ShapeType.OUTLINE, FluidHandling.NONE, mc.player));
            return hitResult != null && hitResult.getType() == Type.BLOCK && hitResult.getSide() != null ? hitResult.getSide() : getClosestDirection(pos);
         }
      } else {
         return getClosestDirection(pos);
      }
   }

   public static Vec3d clampToBox(Vec3d vec, Box box) {
      return clampCoords(vec, box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ);
   }

   public static float estimateBreakTimeMs(PlayerEntity player, BlockState state) {
      if (player == null) {
         return 0.0F;
      } else {
         float f3 = stack.getMiningSpeedMultiplier(state) + 26.0F;
         return 1.0F / (f3 / state.getBlock().getHardness() / 30.0F) * 50.0F;
      }
   }

    public static void interactBlock(BlockPos blockPos, Direction direction, Hand hand, Runnable runnable, boolean bl, boolean bl2, boolean bl3) {
        FadingBox fadingBox;
        BlockPos blockPos2;
        Vec3d vec3d = blockPos.toCenterPos();
        if (direction == null) {
            direction = Direction.UP;
            blockPos2 = blockPos;
        } else {
            blockPos2 = blockPos.offset(direction);
            vec3d = vec3d.add((double)direction.getOffsetX() / 2.0, (double)direction.getOffsetY() / 2.0, (double)direction.getOffsetZ() / 2.0);
        }
        float f = GGBoyClient.rotationManager.getServerYaw();
        float f2 = GGBoyClient.rotationManager.getServerPitch();
        if (bl) {
            GGBoyClient.rotationManager.sendRotationPacket(RotationCalculator.rotationTo(vec3d.getX(), vec3d.getY(), vec3d.getZ()));
        }
        if (bl2) {
            WorldUtils.attackCrystalAt(blockPos);
        }
        if (runnable != null) {
            runnable.run();
        }
        boolean bl4 = WorldUtils.mc.player.isSprinting();
        if (SHIFT_INTERACT_BLOCKS.contains(WorldUtils.mc.world.getBlockState(blockPos2).getBlock()) && !WorldUtils.mc.player.isSneaking()) {
            if (bl4) {
                WorldUtils.mc.player.networkHandler.sendPacket(new ClientCommandC2SPacket(WorldUtils.mc.player, ClientCommandC2SPacket.Mode.STOP_SPRINTING));
            }
            WorldUtils.mc.player.networkHandler.sendPacket(new ClientCommandC2SPacket(WorldUtils.mc.player, ClientCommandC2SPacket.Mode.PRESS_SHIFT_KEY));
            BlockHitResult blockHitResult = new BlockHitResult(vec3d, direction.getOpposite(), blockPos2, false);
            PacketUtils.sendSequencedPacket(n -> new PlayerInteractBlockC2SPacket(hand, blockHitResult, n));
            mc.getNetworkHandler().sendPacket(new HandSwingC2SPacket(hand));
            if (bl && ((Rotations)GGBoyClient.moduleManager.getModule(Rotations.class)).snapBack.getValue()) {
                GGBoyClient.rotationManager.sendAnglesIfChanged(f, f2);
            }
            GGBoyClient.playerTracker.getStopwatch().reset();
            WorldUtils.mc.player.networkHandler.sendPacket(new ClientCommandC2SPacket(WorldUtils.mc.player, ClientCommandC2SPacket.Mode.RELEASE_SHIFT_KEY));
        } else {
            if (bl4) {
                WorldUtils.mc.player.networkHandler.sendPacket(new ClientCommandC2SPacket(WorldUtils.mc.player, ClientCommandC2SPacket.Mode.STOP_SPRINTING));
            }
            BlockHitResult blockHitResult = new BlockHitResult(vec3d, direction.getOpposite(), blockPos2, false);
            PacketUtils.sendSequencedPacket(n -> new PlayerInteractBlockC2SPacket(hand, blockHitResult, n));
            mc.getNetworkHandler().sendPacket(new HandSwingC2SPacket(hand));
            if (bl && ((Rotations)GGBoyClient.moduleManager.getModule(Rotations.class)).snapBack.getValue()) {
                GGBoyClient.rotationManager.sendAnglesIfChanged(f, f2);
            }
            GGBoyClient.playerTracker.getStopwatch().reset();
        }
        if (bl4) {
            WorldUtils.mc.player.networkHandler.sendPacket(new ClientCommandC2SPacket(WorldUtils.mc.player, ClientCommandC2SPacket.Mode.START_SPRINTING));
        }
        if (bl3 && !GGBoyClient.fadingBoxRenderer.fadingBoxes.contains(fadingBox = new FadingBox(blockPos))) {
            GGBoyClient.fadingBoxRenderer.fadingBoxes.add(fadingBox);
        }
    }

   public static List getPlayersInBlock(BlockPos pos) {
      ArrayList list = new ArrayList();

      for (PlayerEntity player : mc.world.getPlayers()) {
         if (player != null && !player.isDead() && player.getBoundingBox().intersects(new Box(pos))) {
            list.add(player);
         }
      }

      return list;
   }

   public static boolean isEntityVisible(Entity entity) {
      return isCoordsVisible(entity.getX(), entity.getY(), entity.getZ());
   }

   public static int getCoordinateScale(int i) {
      return mc.player.getWorld().getRegistryKey() == World.NETHER ? i * 8 : i / 8;
   }

   public static boolean areAllBreakable(BlockPos... value) {
      return Arrays.stream(value).allMatch(arg -> mc.world.getBlockState(arg).getBlock().getHardness() != -1.0F);
   }

   public static Vec3d getFaceCenter(BlockPos pos, Direction direction2) {
      return pos.toCenterPos().add(direction2.getOffsetX() / 2.0, direction2.getOffsetY() / 2.0, direction2.getOffsetZ() / 2.0);
   }

   public static double getMiningSpeedDouble(BlockState state, int i) {
      if (i == -1) {
         return 0.0;
      } else {
         float f3 = mc.player.getInventory().main.get(i).getMiningSpeedMultiplier(state);
         if (f3 > 1.0F) {
            ItemStack stack2 = mc.player.getInventory().getStack(i);
            int i2 = EnchantmentHelper.getLevel(
               mc.world.getRegistryManager().getOrThrow(RegistryKeys.ENCHANTMENT).getOrThrow(Enchantments.EFFICIENCY), stack2
            );
            if (i2 > 0 && !stack2.isEmpty()) {
               f3 += i2 * i2 + 1;
            }
         }

         if (StatusEffectUtil.hasHaste(mc.player)) {
            f3 *= 1.0F + (StatusEffectUtil.getHasteAmplifier(mc.player) + 1) * 0.2F;
         }

         if (mc.player.hasStatusEffect(StatusEffects.MINING_FATIGUE)) {
            f3 *= switch (mc.player.getStatusEffect(StatusEffects.MINING_FATIGUE).getAmplifier()) {
               case 0 -> 0.3F;
               case 1 -> 0.09F;
               case 2 -> 0.0027F;
               default -> 8.1E-4F;
            };
         }

         if (mc.player.isSubmergedIn(FluidTags.WATER)
            && EnchantmentHelper.getEquipmentLevel(
                  mc.world.getRegistryManager().getOrThrow(RegistryKeys.ENCHANTMENT).getOrThrow(Enchantments.AQUA_AFFINITY), mc.player
               )
               <= 0) {
            f3 /= 5.0F;
         }

         if (!mc.player.isOnGround()) {
            f3 /= 5.0F;
         }

         return f3 / state.getBlock().getHardness() / (state.isToolRequired() && !mc.player.getInventory().main.get(i).isSuitableFor(state) ? 100 : 30);
      }
   }

   public static Direction findPlaceDirectionVisible(BlockPos pos, boolean flag) {
      return findPlaceDirection(pos, null, flag);
   }

   public static HitResult raycastFromAngles(float f3, float f4, double d, double d2, double d3) {
      Vec3d vec = new Vec3d(
         MathHelper.sin(-f3 * (float) (Math.PI / 180.0)) * MathHelper.cos(f4 * (float) (Math.PI / 180.0)),
         -MathHelper.sin(f4 * (float) (Math.PI / 180.0)),
         MathHelper.cos(-f3 * (float) (Math.PI / 180.0)) * MathHelper.cos(f4 * (float) (Math.PI / 180.0))
      );
      BlockHitResult hitResult = mc.world
         .raycast(
            new RaycastContext(
               new Vec3d(d, d2, d3),
               new Vec3d(d + vec.x * 5.0, d2 + vec.y * 5.0, d3 + vec.z * 5.0),
               ShapeType.OUTLINE,
               FluidHandling.NONE,
               mc.player
            )
         );
      Vec3d vec2 = new Vec3d(d, d2 + mc.player.getEyeHeight(mc.player.getPose()), d3);
      double d4 = 25.0;
      if (hitResult != null) {
         d4 = hitResult.getPos().squaredDistanceTo(vec2);
      }

      Vec3d vec3 = vec2.add(vec.x * 5.0, vec.y * 5.0, vec.z * 5.0);
      Box box = new Box(d - 0.3, d2, d3 - 0.3, d + 0.3, d2 + 1.8, d3 + 0.3).stretch(vec.multiply(5.0)).expand(1.0, 1.0, 1.0);
      EntityHitResult hitResult2 = ProjectileUtil.raycast(mc.player, vec2, vec3, box, arg -> !arg.isSpectator() && arg.canHit(), d4);
      return (HitResult)(hitResult2 != null && (vec2.squaredDistanceTo(hitResult2.getPos()) < d4 || hitResult == null) && hitResult2.getEntity() instanceof LivingEntity
         ? hitResult2
         : hitResult);
   }
}
