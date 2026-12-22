package me.ggboy.utils.player;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import me.ggboy.GGBoyClient;
import me.ggboy.api.MinecraftAccess;
import me.ggboy.api.ducks.MutableVec3d;
import me.ggboy.modules.modes.SwingMode;
import me.ggboy.modules.movement.HoleSnap;
import me.ggboy.modules.movement.NoFall;
import me.ggboy.utils.world.DamageUtils;
import me.ggboy.utils.world.DimensionKind;
import me.ggboy.utils.world.MiningUtils;
import me.ggboy.utils.world.PlacementUtils;
import me.ggboy.utils.world.WorldEntityChecks;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BedBlockEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.AttributeModifiersComponent.Entry;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.component.type.EquippableComponent;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.AxeItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.MaceItem;
import net.minecraft.item.PickaxeItem;
import net.minecraft.item.ShovelItem;
import net.minecraft.item.SwordItem;
import net.minecraft.item.TridentItem;
import net.minecraft.network.packet.c2s.play.HandSwingC2SPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
public class PlayerUtils implements MinecraftAccess {
   private static final Object2IntMap map = new Object2IntOpenHashMap();

   public static List getSurroundPositions(PlayerEntity player) {
      ArrayList list = new ArrayList();
      ArrayList list2 = new ArrayList();
      BlockPos blockPos = player.getBlockPos();
      list2.add(blockPos);

      for (Direction direction : Direction.values()) {
         if (direction != Direction.UP && direction != Direction.DOWN) {
            BlockPos pos = blockPos.offset(direction);
            if (player.getBoundingBox().intersects(new Box(pos)) && !list2.contains(pos)) {
               list2.add(pos);

               for (Direction direction2 : Direction.values()) {
                  if (direction2 != Direction.UP
                     && direction2 != Direction.DOWN
                     && player.getBoundingBox().intersects(new Box(pos.offset(direction2)))
                     && !list2.contains(pos.offset(direction2))) {
                     list2.add(pos.offset(direction2));
                  }
               }
            }
         }
      }

      for (int i = 0; i < list2.size(); i++) {
         for (Direction direction3 : Direction.values()) {
            if (direction3 != Direction.UP && direction3 != Direction.DOWN) {
               BlockPos pos2 = ((BlockPos)list2.get(i)).offset(direction3);
               if (!player.getBoundingBox().intersects(new Box(pos2)) && !list.contains(pos2)) {
                  list.add(pos2);
               }
            }
         }
      }

      return list;
   }

   public static boolean hasLowArmorDurability(PlayerEntity player, int i) {
      for (ItemStack stack : player.getArmorItems()) {
         if (stack == null || stack.isEmpty()) {
            return true;
         }

         if (getDurabilityPercent(stack) < i) {
            return true;
         }
      }

      return false;
   }

   public static float getTotalHealth(Entity entity) {
      if (entity.isLiving()) {
         LivingEntity entity2 = (LivingEntity)entity;
         return entity2.getHealth() + entity2.getAbsorptionAmount();
      } else {
         return 0.0F;
      }
   }

   public static boolean isBlockWithinRange(BlockPos pos, double d) {
      return squaredDistanceTo(pos.getX(), pos.getY(), pos.getZ()) <= d * d;
   }

   public static void setMotionY(double d) {
      ((MutableVec3d)mc.player.getVelocity()).setY(d);
   }

   public static double getPlayerSpeedBps(PlayerEntity player) {
      double d = player.getX() - player.prevX;
      double d2 = player.getY() - player.prevY;
      double d3 = player.getZ() - player.prevZ;
      double d4 = Math.sqrt(d * d + d3 * d3 + d2 * d2) / 1000.0;
      return d4 / 1.388888888888889E-5;
   }

   public static double distanceTo(Vec3d vec) {
      double d = vec.getX();
      double d2 = vec.getZ();
      double d3 = vec.getY();
      double d4 = d;
      return Math.sqrt(squaredDistanceTo(d4, d3, d2));
   }

   public static double getMotionY() {
      return mc.player.getVelocity().y;
   }

   public static int getDurabilityPercent(ItemStack stack) {
      return stack.getDamage() == stack.getMaxDamage() ? 100 : (int)((stack.getMaxDamage() - stack.getDamage()) / Math.max(0.1, stack.getMaxDamage()) * 100.0);
   }

   public static boolean isSurrounded(PlayerEntity player) {
      if (mc.world.getBlockState(player.getBlockPos()).isSolid()) {
         return true;
      } else {
         for (BlockPos pos : (Iterable<BlockPos>) (getSurroundPositions(player))) {
            if (mc.world.getBlockState(pos).getBlock().asItem() == Items.AIR) {
               return false;
            }
         }

         return true;
      }
   }

   public static double squaredDistanceToBlock(BlockPos pos) {
      return squaredDistanceTo(pos.getX(), pos.getY(), pos.getZ());
   }

   public static List getOccupiedPositions(PlayerEntity player) {
      ArrayList list = new ArrayList();
      if (player == null) {
         return list;
      } else {
         BlockPos blockPos = player.getBlockPos();
         list.add(blockPos);

         for (Direction direction : Direction.values()) {
            if (direction != Direction.UP && direction != Direction.DOWN) {
               BlockPos pos = blockPos.offset(direction);
               if (player.getBoundingBox().intersects(new Box(pos)) && !list.contains(pos)) {
                  list.add(pos);

                  for (Direction direction2 : Direction.values()) {
                     if (direction2 != Direction.UP
                        && direction2 != Direction.DOWN
                        && player.getBoundingBox().intersects(new Box(pos.offset(direction2)))
                        && !list.contains(pos.offset(direction2))) {
                        list.add(pos.offset(direction2));
                     }
                  }
               }
            }
         }

         return list;
      }
   }

   public static boolean isVecWithinRange(Vec3d vec, double d) {
      return squaredDistanceTo(vec.getX(), vec.getY(), vec.getZ()) <= d * d;
   }

   public static int findFastestToolSlot(BlockState state) {
      int i;
      label30: {
         double d = -1.0;
         i = -1;
         int i2 = 0;
         double d2 = mc.player.getInventory().getStack(i2).getMiningSpeedMultiplier(state);
         if (d2 > d) {
            d = d2;
            i = i2++;
         } else if (++i2 >= 9) {
            break label30;
         }

         do {
            d2 = mc.player.getInventory().getStack(i2).getMiningSpeedMultiplier(state);
            if (d2 > d) {
               d = d2;
               i = i2;
            }
         } while (++i2 < 9);
      }

      Item item = mc.player.getInventory().getStack(i).getItem();
      return !(item instanceof PickaxeItem) && !(item instanceof AxeItem) && !(item instanceof ShovelItem) && !(item instanceof SwordItem) ? -1 : i;
   }

   public static DimensionKind getDimensionKind() {
      if (mc.world == null) {
         return DimensionKind.Overworld;
      } else {
         String path = mc.world.getRegistryKey().getValue().getPath();
         switch (path) {
            case "the_end":
                  return DimensionKind.End;
               
            case "the_nether":
                  return DimensionKind.Nether;
               
         }

         return DimensionKind.Overworld;
      }
   }

   public static boolean isSwimming(PlayerEntity player) {
      return player.getPose() == EntityPose.SWIMMING;
   }

   public static double distanceTo(BlockPos pos) {
      double d = pos.getX();
      double d2 = pos.getZ();
      double d3 = pos.getY();
      double d4 = d;
      return Math.sqrt(squaredDistanceTo(d4, d3, d2));
   }

   public static boolean isHoldingWeapon(PlayerEntity player) {
      return player.getMainHandStack().getItem() instanceof SwordItem
         || player.getMainHandStack().getItem() instanceof AxeItem
         || player.getMainHandStack().getItem() instanceof MaceItem
         || player.getMainHandStack().getItem() instanceof TridentItem;
   }

   public static int getArmorProtectionScore(ItemStack stack) {
      if (!(stack.getItem() instanceof ArmorItem)) {
         return -1;
      } else {
         NameUtils.readEnchantments(stack, map);
         int i = 0 + NameUtils.getLevel(map, Enchantments.PROTECTION);
         i += NameUtils.getLevel(map, Enchantments.BLAST_PROTECTION);
         i += NameUtils.getLevel(map, Enchantments.FIRE_PROTECTION);
         i += NameUtils.getLevel(map, Enchantments.PROJECTILE_PROTECTION);
         i += NameUtils.getLevel(map, Enchantments.UNBREAKING);
         i += 2 * NameUtils.getLevel(map, Enchantments.MENDING);
         if (stack.contains(DataComponentTypes.ATTRIBUTE_MODIFIERS)) {
            AttributeModifiersComponent attributeModifiersComponent = stack.get(DataComponentTypes.ATTRIBUTE_MODIFIERS);

            for (Entry entry : attributeModifiersComponent.modifiers()) {
               if (entry.attribute() == EntityAttributes.ARMOR || entry.attribute() == EntityAttributes.ARMOR_TOUGHNESS) {
                  double d = entry.modifier().value();

                  i += switch (entry.modifier().operation()) {
                     case ADD_VALUE -> (int)d;
                     case ADD_MULTIPLIED_BASE -> (int)(d * mc.player.getAttributeBaseValue(entry.attribute()));
                     case ADD_MULTIPLIED_TOTAL -> (int)(d * i);
                     default -> throw new MatchException(null, null);
                  };
               }
            }
         }

         return i;
      }
   }

   public static double distance(double d, double d2, double d3, double d4, double d5, double d6) {
      double d7 = d - d4;
      double d8 = d2 - d5;
      double d9 = d3 - d6;
      return org.joml.Math.fma(d7, d7, org.joml.Math.fma(d8, d8, d9 * d9));
   }

   public static Direction getClosestFacing(BlockPos pos) {
      Direction direction = null;
      Vec3d eyePos = mc.player.getEyePos();
      Direction[] values = Direction.values();
      int i = values.length;
      int i2 = 0;
      if (i2 < i) {
         Direction direction2 = values[i2];
         Vec3d toCenterPos = pos.offset(direction2).toCenterPos();
         double d = distance(eyePos.x, eyePos.y, eyePos.z, toCenterPos.x, toCenterPos.y, toCenterPos.z);

         outerLoop:
         while (true) {
            Double doubleValue = d;
            direction = direction2;

            while (++i2 < i) {
               direction2 = values[i2];
               toCenterPos = pos.offset(direction2).toCenterPos();
               d = distance(eyePos.x, eyePos.y, eyePos.z, toCenterPos.x, toCenterPos.y, toCenterPos.z);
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

   public static double eyeDistanceTo(BlockPos pos) {
      return Math.sqrt(
         distance(
            mc.player.getEyePos().x,
            mc.player.getEyePos().y,
            mc.player.getEyePos().z,
            pos.toCenterPos().x,
            pos.toCenterPos().y,
            pos.toCenterPos().z
         )
      );
   }

   public static String encodePlayerName(PlayerEntity player) {
      List list = Arrays.asList(
         "A", "B", "C", "D", "E", "F", "G", "H", "I", "J", "K", "L", "M", "N", "O", "P", "Q", "R", "S", "T", "U", "V", "W", "X", "Y", "Z"
      );
      String string = player.getName().getString();
      StringBuilder sb = new StringBuilder();

      for (int i = 0; i < string.length(); i++) {
         if (list.contains(String.valueOf(string.charAt(i)).toUpperCase())) {
            sb.append((String)list.get(25 - list.indexOf(String.valueOf(string.charAt(i)).toUpperCase())));
         } else if (Character.isDigit(string.charAt(i))) {
            sb.append(((String)list.get(25 - Integer.parseInt(String.valueOf(string.charAt(i))))).toUpperCase());
         } else {
            sb.append(string.charAt(i));
         }
      }

      return sb.toString();
   }

   public static boolean isInSolidBlock(PlayerEntity player) {
      return player == null ? true : mc.world.getBlockState(player.getBlockPos()).isSolid();
   }

   public static boolean isEntityWithinRange(Entity entity, double d) {
      return squaredDistanceTo(entity.getX(), entity.getY(), entity.getZ()) <= d * d;
   }

   public static double getCurrentSpeed() {
      double d = mc.player.getX() - GGBoyClient.playerTracker.lastX;
      double d2 = mc.player.getY() - GGBoyClient.playerTracker.lastY;
      double d3 = mc.player.getZ() - GGBoyClient.playerTracker.lastZ;
      double d4 = Math.sqrt(d * d + d3 * d3 + d2 * d2) / 1000.0;
      return d4 / 1.388888888888889E-5;
   }

   public static void swingHand(Hand hand, SwingMode swingMode) {
      switch (swingMode) {
         case All:
            mc.player.swingHand(hand);
            break;
         case Client:
            mc.player.swingHand(hand, false);
            break;
         case Server:
            mc.getNetworkHandler().sendPacket(new HandSwingC2SPacket(hand));
      }
   }

   public static boolean isMoving() {
      return mc.player.input.movementForward != 0.0
         || mc.player.input.movementSideways != 0.0
         || ((HoleSnap)GGBoyClient.moduleManager.getModule(HoleSnap.class)).isEnabled();
   }

   public static boolean isPlayerColliding(PlayerEntity player) {
      return PlacementUtils.hasBlockCollision(player, player.getBoundingBox());
   }

   public static double distanceTo(Entity entity) {
      double d = entity.getX();
      double d2 = entity.getZ();
      double d3 = entity.getY();
      double d4 = d;
      return Math.sqrt(squaredDistanceTo(d4, d3, d2));
   }

   public static double squaredDistanceTo(Entity entity) {
      return squaredDistanceTo(entity.getX(), entity.getY(), entity.getZ());
   }

   public static double distanceTo(double d, double d2, double d3) {
      return Math.sqrt(squaredDistanceTo(d, d2, d3));
   }

   public static int getArmorSlotPriority(ItemStack stack) {
      return stack.contains(DataComponentTypes.GLIDER) ? 2 : stack.<EquippableComponent>get(DataComponentTypes.EQUIPPABLE).slot().getEntitySlotId();
   }

   public static int findBestArmorSlot() {
      List list = HotbarUtils.findSlotsByClass(ArmorItem.class);
      if (list.size() == 0) {
         return -1;
      } else {
         ArrayList list2 = new ArrayList();

         for (int i = 0; i < list.size(); i++) {
            if (mc.player.getInventory().getStack((Integer)list.get(i)).getItem() instanceof ArmorItem
               && getArmorSlotPriority(mc.player.getInventory().getStack((Integer)list.get(i))) == 2) {
               list2.add((Integer)list.get(i));
            }
         }

         if (list2.size() == 0) {
            return -1;
         } else {
            int i2 = -1;
            int i3 = 0;

            for (int j = 0; j < list2.size(); j++) {
               int i4 = getArmorProtectionScore(mc.player.getInventory().getStack((Integer)list2.get(j)));
               if (i4 > i3) {
                  i3 = i4;
                  i2 = (Integer)list2.get(j);
               }
            }

            return i2;
         }
      }
   }

   public static double squaredDistanceTo(double d, double d2, double d3) {
      return distance(mc.player.getX(), mc.player.getY(), mc.player.getZ(), d, d2, d3);
   }

   public static List getIntersectingBlockPositions(PlayerEntity player, float f) {
      ArrayList list = new ArrayList();
      if (player == null) {
         return list;
      } else {
         Box boundingBox = player.getBoundingBox();
         BlockPos blockPos = player.getBlockPos();
         if (boundingBox.minZ == blockPos.getZ() || Math.abs(boundingBox.minZ - blockPos.getZ()) < f) {
            list.add(Direction.NORTH);
         }

         if (boundingBox.maxZ == blockPos.getZ() + 1 || Math.abs(boundingBox.maxZ - (blockPos.getZ() + 1)) < f) {
            list.add(Direction.SOUTH);
         }

         if (boundingBox.minX == blockPos.getX() || Math.abs(boundingBox.minX - blockPos.getX()) < f) {
            list.add(Direction.WEST);
         }

         if (boundingBox.maxX == blockPos.getX() + 1 || Math.abs(boundingBox.maxX - (blockPos.getX() + 1)) < f) {
            list.add(Direction.EAST);
         }

         return list;
      }
   }

   public static boolean isSelfColliding() {
      ClientPlayerEntity player = mc.player;
      return PlacementUtils.hasBlockCollision(player, player.getBoundingBox());
   }

   public static boolean isUsingConsumable() {
      return mc.options.useKey.isPressed() && mc.player.getMainHandStack().getItem().getComponents().contains(DataComponentTypes.FOOD);
   }

   public static boolean isCoordsWithinRange(double d, double d2, double d3, double d4) {
      return squaredDistanceTo(d, d2, d3) <= d4 * d4;
   }

   public static void setMotionXZ(double d, double d2) {
      ((MutableVec3d)mc.player.getVelocity()).setXZ(d, d2);
   }

   public static double distanceBetween(double d, double d2, double d3, double d4, double d5, double d6) {
      return Math.sqrt(distance(d, d2, d3, d4, d5, d6));
   }

   public static boolean isStationary() {
      return mc.player.getVelocity().getX() == 0.0 && mc.player.isOnGround() && mc.player.getVelocity().getZ() == 0.0;
   }

   public static double getMotionZ() {
      return mc.player.getVelocity().z;
   }

   public static double distanceBetweenBlocks(BlockPos pos, BlockPos pos2) {
      Vec3d toCenterPos = pos.toCenterPos();
      Vec3d toCenterPos2 = pos2.toCenterPos();
      return Math.sqrt(distance(toCenterPos.x, toCenterPos.y, toCenterPos.z, toCenterPos2.x, toCenterPos2.y, toCenterPos2.z));
   }

   public static float getMaxIncomingCrystalDamage(boolean flag, boolean flag2) {
      float f = 0.0F;
      if (flag) {
         for (Entity entity : mc.world.getEntities()) {
            if (entity instanceof EndCrystalEntity) {
               float f2 = DamageUtils.getCrystalDamage(mc.player, entity.getPos());
               if (f2 > f) {
                  f = f2;
               }
            } else if (entity instanceof PlayerEntity arg && !GGBoyClient.friendManager.isFriend(arg.getName().getString()) && isEntityWithinRange(entity, 5.0)) {
               float f3 = DamageUtils.getAttackDamage(arg, mc.player);
               if (f3 > f) {
                  f = f3;
               }
            }
         }

         if (getDimensionKind() != DimensionKind.Overworld) {
            for (BlockEntity blockEntity : (Iterable<BlockEntity>) (NameUtils.getBlockEntities())) {
               BlockPos pos = blockEntity.getPos();
               Vec3d vec = new Vec3d(pos.getX(), pos.getY(), pos.getZ());
               if (blockEntity instanceof BedBlockEntity) {
                  float f4 = DamageUtils.getBedDamage(mc.player, vec);
                  if (f4 > f) {
                     f = f4;
                  }
               }
            }
         }
      }

      if (flag2 && !((NoFall)GGBoyClient.moduleManager.getModule(NoFall.class)).isEnabled() && mc.player.fallDistance > 3.0F) {
         float f5 = DamageUtils.getVoidFallDamage(mc.player);
         if (f5 > f && !WorldEntityChecks.isAboveSolidBlock(mc.player)) {
            f = f5;
         }
      }

      return f;
   }

   public static double getMotionX() {
      return mc.player.getVelocity().x;
   }

   public static boolean isUsingInventoryItem(PlayerEntity player) {
      return player != null && player.isUsingItem() && InventoryUtils.isHighHashSword(player.getActiveItem());
   }

   public static boolean isEntityBurrowedOrBoxed(Entity entity) {
      for (Direction direction : Direction.values()) {
         if (direction != Direction.DOWN && direction != Direction.UP && !MiningUtils.isFullBlock(entity.getBlockPos().offset(direction))) {
            return false;
         }
      }

      return true;
   }
}
