package me.ggboy.utils.world;

import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.Objects;
import me.ggboy.api.MinecraftAccess;
import me.ggboy.api.RaycastFunction;
import me.ggboy.utils.player.NameUtils;
import me.ggboy.utils.player.PlayerUtils;
import net.fabricmc.fabric.api.entity.FakePlayer;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.DamageUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.AxeItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.MaceItem;
import net.minecraft.item.SwordItem;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.registry.tag.EntityTypeTags;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockView;
import net.minecraft.world.GameMode;
import net.minecraft.world.Heightmap.Type;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import net.minecraft.world.RaycastContext;
import org.jetbrains.annotations.NotNull;
public class DamageUtils implements MinecraftAccess {
   public static final RaycastFunction RAYCAST_BLOCK_FILTER = (obj, obj2) -> {
      BlockState state = mc.world.getBlockState(((BlockPos) obj2));
      return state.getBlock().getBlastResistance() < 600.0F ? null : state.getCollisionShape(mc.world, ((BlockPos) obj2)).raycast(obj.start(), obj.end(), obj2);
   };

   private static float getExplosionDamage(Object obj, Object obj2, float state, boolean flag, Object obj3) {
      if ((LivingEntity)obj == null) {
         return 0.0F;
      } else if ((LivingEntity)obj instanceof PlayerEntity arg && WorldEntityChecks.getGameMode(arg) == GameMode.CREATIVE && !(arg instanceof FakePlayer)) {
         return 0.0F;
      } else {
         Vec3d vec = new Vec3d(
            (((LivingEntity)obj).getX() - ((LivingEntity)obj).prevX) * 4.0,
            (((LivingEntity)obj).getY() - ((LivingEntity)obj).prevY) * 6.0,
            (((LivingEntity)obj).getZ() - ((LivingEntity)obj).prevZ) * 4.0
         );
         Vec3d pos = flag && !((LivingEntity)obj).equals(mc.player) ? ((LivingEntity)obj).getPos().add(vec) : ((LivingEntity)obj).getPos();
         Box boundingBox = ((LivingEntity)obj).getBoundingBox();
         if (flag && !((LivingEntity)obj).equals(mc.player)) {
            boundingBox = boundingBox.offset(vec);
         }

         return getExplosionDamageAtBox((LivingEntity)obj, pos, boundingBox, (Vec3d)obj2, state, (RaycastFunction)obj3);
      }
   }

   private static float getExposure(Object obj, Object obj2, Object obj3) {
      double d = ((Box)obj2).maxX - ((Box)obj2).minX;
      double d2 = ((Box)obj2).maxY - ((Box)obj2).minY;
      double d3 = ((Box)obj2).maxZ - ((Box)obj2).minZ;
      double d4 = 1.0 / (d * 2.0 + 1.0);
      double d5 = 1.0 / (d2 * 2.0 + 1.0);
      double d6 = 1.0 / (d3 * 2.0 + 1.0);
      if (d4 > 0.0 && d5 > 0.0 && d6 > 0.0) {
         int i = 0;
         int i2 = 0;
         double d7 = (1.0 - Math.floor(1.0 / d4) * d4) * 0.5;
         double d8 = (1.0 - Math.floor(1.0 / d6) * d6) * 0.5;
         d4 *= d;
         d5 *= d2;
         d6 *= d3;
         double d9 = ((Box)obj2).minX + d7;
         double d10 = ((Box)obj2).minY;
         double d11 = ((Box)obj2).minZ + d8;
         double d12 = ((Box)obj2).maxX + d7;
         double d13 = ((Box)obj2).maxY;
         double d14 = ((Box)obj2).maxZ + d8;

         for (double d15 = d9; d15 <= d12; d15 += d4) {
            for (double d16 = d10; d16 <= d13; d16 += d5) {
               for (double d17 = d11; d17 <= d14; d17 += d6) {
                  Vec3d vec = new Vec3d(d15, d16, d17);
                  Ray ray = new Ray(vec, (Vec3d)obj);
                  RaycastFunction raycastFunction = (RaycastFunction)obj3;
                  Ray ray2 = ray;
                  if ((BlockHitResult)BlockView.raycast(ray2.start(), ray2.end(), ray2, raycastFunction, arg -> null) == null) {
                     i++;
                  }

                  i2++;
               }
            }
         }

         return (float)i / i2;
      } else {
         return 0.0F;
      }
   }

   private static float getSharpnessBonus(LivingEntity entity, Entity entity2, ItemStack stack, DamageSource damageSource, float f) {
      Object2IntOpenHashMap object2IntOpenHashMap = new Object2IntOpenHashMap();
      NameUtils.readEnchantments(stack, object2IntOpenHashMap);
      float f2 = 0.0F;
      int i = NameUtils.getLevel(object2IntOpenHashMap, Enchantments.SHARPNESS);
      if (i > 0) {
         f2 = 0.0F + (1.0F + 0.5F * (i - 1));
      }

      int i2 = NameUtils.getLevel(object2IntOpenHashMap, Enchantments.BANE_OF_ARTHROPODS);
      if (i2 > 0 && entity2.getType().isIn(EntityTypeTags.SENSITIVE_TO_BANE_OF_ARTHROPODS)) {
         f2 += 2.5F * i2;
      }

      int i3 = NameUtils.getLevel(object2IntOpenHashMap, Enchantments.IMPALING);
      if (i3 > 0 && entity2.getType().isIn(EntityTypeTags.SENSITIVE_TO_IMPALING)) {
         f2 += 2.5F * i3;
      }

      int i4 = NameUtils.getLevel(object2IntOpenHashMap, Enchantments.SMITE);
      if (i4 > 0 && entity2.getType().isIn(EntityTypeTags.SENSITIVE_TO_SMITE)) {
         f2 += 2.5F * i4;
      }

      if (entity instanceof PlayerEntity player) {
         float f3 = player.getAttackCooldownProgress(0.5F);
         f *= 0.2F + f3 * f3 * 0.8F;
         f2 *= f3;
         if (stack.getItem() instanceof MaceItem maceItem) {
            float f4 = maceItem.getBonusAttackDamage(entity2, f, damageSource);
            if (f4 > 0.0F) {
               int i5 = NameUtils.getEnchantmentLevel(stack, Enchantments.DENSITY);
               if (i5 > 0) {
                  f4 += 0.5F * entity.fallDistance;
               }

               f += f4;
            }
         }

         if (f3 > 0.9F
            && entity.fallDistance > 0.0F
            && !entity.isOnGround()
            && !entity.isClimbing()
            && !entity.isTouchingWater()
            && !entity.hasStatusEffect(StatusEffects.BLINDNESS)
            && !entity.hasVehicle()) {
            f *= 1.5F;
         }
      }

      return f + f2;
   }

   public static float getAttackDamage(LivingEntity entity, LivingEntity entity2) {
      float f = (float)entity.getAttributeValue(EntityAttributes.ATTACK_DAMAGE);
      DamageSource damageSource = entity instanceof PlayerEntity arg
         ? mc.world.getDamageSources().playerAttack(arg)
         : mc.world.getDamageSources().mobAttack(entity);
      float f2 = getWeaponDamage(entity, entity2, entity.getWeaponStack(), damageSource, f);
      return applyDifficultyAndReduction(f2, entity2, damageSource);
   }

   public static float getCrystalDamage(LivingEntity entity, Vec3d vec) {
      return getExplosionDamage(entity, vec, 12.0F, false, RAYCAST_BLOCK_FILTER);
   }

   public static float getAnchorDamageIgnoreSelf(LivingEntity entity, Vec3d vec) {
      BlockPos pos = BlockPos.ofFloored(vec);
      BlockState defaultState = Blocks.AIR.getDefaultState();
      BlockPos pos2 = pos;
      return getExplosionDamage(entity, vec, 10.0F, false, withOverrideBlock(pos2, defaultState));
   }

   public static boolean matchesDamageType(RegistryKey registryKey, String s) {
      return registryKey != null && Objects.equals(registryKey.getValue().getPath(), s);
   }

   public static float getBedDamage(LivingEntity entity, Vec3d vec) {
      return getExplosionDamage(entity, vec, 10.0F, false, RAYCAST_BLOCK_FILTER);
   }

   public static float getPredictedCrystalDamage(LivingEntity entity, Vec3d vec, boolean flag, int i, BlockPos pos) {
      BlockState defaultState = Blocks.OBSIDIAN.getDefaultState();
      return getPredictedExplosionDamage(entity, vec, 12.0F, flag, i, withOverrideBlock(pos, defaultState));
   }

   private static BlockHitResult raycast(Ray ray, RaycastFunction raycastFunction) {
      return BlockView.raycast(ray.start(), ray.end(), ray, raycastFunction, arg -> null);
   }

   private static float getPredictedExplosionDamageWithBlock(LivingEntity entity, Vec3d vec, float f, boolean flag, int i, BlockPos pos, BlockState state) {
      return getPredictedExplosionDamage(entity, vec, f, flag, i, (arg, arg2) -> {
         BlockState state2;
         if (arg2.equals(pos)) {
            state2 = state;
         } else {
            state2 = mc.world.getBlockState(((BlockPos) arg2));
            if (state2.getBlock().getBlastResistance() < 600.0F) {
               return null;
            }
         }

         return state2.getCollisionShape(mc.world, ((BlockPos) arg2)).raycast(((Ray) arg).start(), ((Ray) arg).end(), ((BlockPos) arg2));
      });
   }

   private static float getWeaponDamage(LivingEntity entity, LivingEntity entity2, ItemStack stack, DamageSource damageSource, float f) {
      Object2IntOpenHashMap object2IntOpenHashMap = new Object2IntOpenHashMap();
      NameUtils.readEnchantments(stack, object2IntOpenHashMap);
      float f2 = 0.0F;
      int i = NameUtils.getLevel(object2IntOpenHashMap, Enchantments.SHARPNESS);
      if (i > 0) {
         f2 = 0.0F + (1.0F + 0.5F * (i - 1));
      }

      int i2 = NameUtils.getLevel(object2IntOpenHashMap, Enchantments.BANE_OF_ARTHROPODS);
      if (i2 > 0 && entity2.getType().isIn(EntityTypeTags.SENSITIVE_TO_BANE_OF_ARTHROPODS)) {
         f2 += 2.5F * i2;
      }

      int i3 = NameUtils.getLevel(object2IntOpenHashMap, Enchantments.IMPALING);
      if (i3 > 0 && entity2.getType().isIn(EntityTypeTags.SENSITIVE_TO_IMPALING)) {
         f2 += 2.5F * i3;
      }

      int i4 = NameUtils.getLevel(object2IntOpenHashMap, Enchantments.SMITE);
      if (i4 > 0 && entity2.getType().isIn(EntityTypeTags.SENSITIVE_TO_SMITE)) {
         f2 += 2.5F * i4;
      }

      if (entity instanceof PlayerEntity player) {
         float f3 = player.getAttackCooldownProgress(0.5F);
         f *= 0.2F + f3 * f3 * 0.8F;
         f2 *= f3;
         if (stack.getItem() instanceof MaceItem maceItem) {
            float f4 = maceItem.getBonusAttackDamage(entity2, f, damageSource);
            if (f4 > 0.0F) {
               int i5 = NameUtils.getEnchantmentLevel(stack, Enchantments.DENSITY);
               if (i5 > 0) {
                  f4 += 0.5F * entity.fallDistance;
               }

               f += f4;
            }
         }

         if (f3 > 0.9F
            && entity.fallDistance > 0.0F
            && !entity.isOnGround()
            && !entity.isClimbing()
            && !entity.isTouchingWater()
            && !entity.hasStatusEffect(StatusEffects.BLINDNESS)
            && !entity.hasVehicle()) {
            f *= 1.5F;
         }
      }

      return f + f2;
   }

   private static float applyArmorAndProtection(Object obj, float f, Object obj2) {
      if (((DamageSource)obj2).isIn(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
         return f;
      } else {
         int i = 0;

         for (ItemStack stack : ((LivingEntity)obj).getAllArmorItems()) {
            Object2IntOpenHashMap object2IntOpenHashMap = new Object2IntOpenHashMap();
            NameUtils.readEnchantments(stack, object2IntOpenHashMap);
            int i2 = NameUtils.getLevel(object2IntOpenHashMap, Enchantments.PROTECTION);
            if (i2 > 0) {
               i += i2;
            }

            int i3 = NameUtils.getLevel(object2IntOpenHashMap, Enchantments.FIRE_PROTECTION);
            if (i3 > 0 && ((DamageSource)obj2).isIn(DamageTypeTags.IS_FIRE)) {
               i += 2 * i3;
            }

            int i4 = NameUtils.getLevel(object2IntOpenHashMap, Enchantments.BLAST_PROTECTION);
            if (i4 > 0 && ((DamageSource)obj2).isIn(DamageTypeTags.IS_EXPLOSION)) {
               i += 2 * i4;
            }

            int i5 = NameUtils.getLevel(object2IntOpenHashMap, Enchantments.PROJECTILE_PROTECTION);
            if (i5 > 0 && ((DamageSource)obj2).isIn(DamageTypeTags.IS_PROJECTILE)) {
               i += 2 * i5;
            }

            int i6 = NameUtils.getLevel(object2IntOpenHashMap, Enchantments.FEATHER_FALLING);
            if (i6 > 0 && ((DamageSource)obj2).isIn(DamageTypeTags.IS_FALL)) {
               i += 3 * i6;
            }
         }

         return DamageUtil.getInflictedDamage(f, i);
      }
   }

   public static float getExplosionDamageAtBox(LivingEntity entity, Vec3d vec, Box box, Vec3d vec2, float f, RaycastFunction raycastFunction) {
      double d = PlayerUtils.distanceBetween(vec.x, vec.y, vec.z, vec2.x, vec2.y, vec2.z);
      if (d > f) {
         return 0.0F;
      } else {
         double d2 = getExposure(vec2, box, raycastFunction);
         double d3 = (1.0 - d / f) * d2;
         float f2 = (int)((d3 * d3 + d3) / 2.0 * 7.0 * 12.0 + 1.0);
         return applyDifficultyAndReduction(f2, entity, mc.world.getDamageSources().explosion(null));
      }
   }

   public static float getBaseItemDamage(@NotNull ItemStack stack, PlayerEntity player) {
      if (mc.player == null) {
         return 0.0F;
      } else {
         float f = 1.0F;
         if (stack.getItem() instanceof SwordItem swordItem) {
            f = 7.0F;
         }

         if (stack.getItem() instanceof AxeItem axeItem) {
            f = 9.0F;
         }

         if (mc.player.prevY - mc.player.getY() > 0.0) {
            f += f / 2.0F;
         }

         if (mc.player.hasStatusEffect(StatusEffects.STRENGTH)) {
            int i = ((StatusEffectInstance)Objects.requireNonNull(mc.player.getStatusEffect(StatusEffects.STRENGTH))).getAmplifier() + 1;
            f += 3 * i;
         }

         return DamageUtil.getDamageLeft(
            player,
            f,
            mc.world.getDamageSources().generic(),
            player.getArmor(),
            (float)player.getAttributeInstance(EntityAttributes.ARMOR_TOUGHNESS).getValue()
         );
      }
   }

   private static float getExplosionDamageWithBlock(LivingEntity entity, Vec3d vec, float f, boolean flag, BlockPos pos, BlockState state) {
      return getExplosionDamage(entity, vec, f, flag, (RaycastFunction)(arg, arg2) -> {
         BlockState state2;
         if (arg2.equals(pos)) {
            state2 = state;
         } else {
            state2 = mc.world.getBlockState(((BlockPos) arg2));
            if (state2.getBlock().getBlastResistance() < 600.0F) {
               return null;
            }
         }

         return state2.getCollisionShape(mc.world, ((BlockPos) arg2)).raycast(((Ray) arg).start(), ((Ray) arg).end(), ((BlockPos) arg2));
      });
   }

   private static float getPredictedExplosionDamage(LivingEntity entity, Vec3d vec, float f, boolean flag, int i, RaycastFunction raycastFunction) {
      if (entity == null) {
         return 0.0F;
      } else if (entity instanceof PlayerEntity arg && WorldEntityChecks.getGameMode(arg) == GameMode.CREATIVE && !(arg instanceof FakePlayer)) {
         return 0.0F;
      } else {
         Vec3d vec2 = new Vec3d((entity.getX() - entity.prevX) * i, (entity.getY() - entity.prevY) * (i + 2), (entity.getZ() - entity.prevZ) * i);
         Vec3d pos = flag && !entity.equals(mc.player) ? entity.getPos().add(vec2) : entity.getPos();
         Box boundingBox = entity.getBoundingBox();
         if (flag && !entity.equals(mc.player)) {
            boundingBox = boundingBox.offset(vec2);
         }

         return getExplosionDamageAtBox(entity, pos, boundingBox, vec, f, raycastFunction);
      }
   }

   public static float getAttackDamage(LivingEntity entity, Entity entity2, ItemStack stack) {
      EntityAttributeInstance entityAttributeInstance = entity.getAttributeInstance(EntityAttributes.ATTACK_DAMAGE);
      EntityAttributeInstance entityAttributeInstance2 = new EntityAttributeInstance(EntityAttributes.ATTACK_DAMAGE, arg -> {});
      entityAttributeInstance2.setBaseValue(entityAttributeInstance.getBaseValue());

      for (EntityAttributeModifier entityAttributeModifier : entityAttributeInstance.getModifiers()) {
         entityAttributeInstance2.addTemporaryModifier(entityAttributeModifier);
      }

      entityAttributeInstance2.removeModifier(Item.BASE_ATTACK_DAMAGE_MODIFIER_ID);
      AttributeModifiersComponent attributeModifiersComponent = stack.get(DataComponentTypes.ATTRIBUTE_MODIFIERS);
      if (attributeModifiersComponent != null) {
         attributeModifiersComponent.applyModifiers(EquipmentSlot.MAINHAND, (arg2, arg3) -> {
            if (arg2 == EntityAttributes.ATTACK_DAMAGE) {
               entityAttributeInstance2.updateModifier(arg3);
            }
         });
      }

      float f = (float)entityAttributeInstance2.getValue();
      DamageSource damageSource = entity instanceof PlayerEntity arg4
         ? mc.world.getDamageSources().playerAttack(arg4)
         : mc.world.getDamageSources().mobAttack(entity);
      float f2 = getSharpnessBonus(entity, entity2, stack, damageSource, f);
      return scaleByDifficultyEntity(f2, entity2, damageSource);
   }

   public static float scaleByDifficultyEntity(float f, Entity entity, DamageSource damageSource) {
      if (damageSource.isScaledWithDifficulty()) {
         switch (mc.world.getDifficulty()) {
            case EASY:
               f = Math.min(f / 2.0F + 1.0F, f);
               break;
            case HARD:
               f *= 1.5F;
         }
      }

      if (entity instanceof LivingEntity entity2) {
         f = DamageUtil.getDamageLeft(
            entity2,
            f,
            damageSource,
            (float)Math.floor(entity2.getAttributeValue(EntityAttributes.ARMOR)),
            (float)entity2.getAttributeValue(EntityAttributes.ARMOR_TOUGHNESS)
         );
         f = applyResistance(entity2, f);
         f = applyArmorAndProtection(entity2, f, damageSource);
      }

      return Math.max(f, 0.0F);
   }

   public static float scaleByDifficultyFlag(float f, LivingEntity entity, DamageSource damageSource, boolean flag) {
      if (damageSource.isScaledWithDifficulty()) {
         switch (mc.world.getDifficulty()) {
            case EASY:
               f = Math.min(f / 2.0F + 1.0F, f);
               break;
            case HARD:
               f *= 1.5F;
         }
      }

      f = DamageUtil.getDamageLeft(
         entity, f, damageSource, (float)Math.floor(entity.getAttributeValue(EntityAttributes.ARMOR)), (float)entity.getAttributeValue(EntityAttributes.ARMOR_TOUGHNESS)
      );
      if (!flag) {
         f = applyResistance(entity, f);
      }

      f = applyArmorAndProtection(entity, f, damageSource);
      return Math.max(f, 0.0F);
   }

   private static float getArmorValue(LivingEntity entity) {
      return (float)Math.floor(entity.getAttributeValue(EntityAttributes.ARMOR));
   }

   private static float getPredictedExplosionDamageAtBlock(LivingEntity entity, Vec3d vec, float f, boolean flag, BlockPos pos, BlockState state, boolean flag2) {
      return getPredictedExplosionDamageFixed(entity, vec, f, flag, (arg, arg2) -> {
         BlockState state2;
         if (arg2.equals(pos)) {
            state2 = state;
         } else {
            state2 = mc.world.getBlockState(((BlockPos) arg2));
            if (state2.getBlock().getBlastResistance() < 600.0F) {
               return null;
            }
         }

         return state2.getCollisionShape(mc.world, ((BlockPos) arg2)).raycast(((Ray) arg).start(), ((Ray) arg).end(), ((BlockPos) arg2));
      }, flag2);
   }

   public static RaycastFunction withOverrideBlock(BlockPos pos, BlockState state) {
      return (arg, arg2) -> {
         BlockState state2;
         if (arg2.equals(pos)) {
            state2 = state;
         } else {
            state2 = mc.world.getBlockState(((BlockPos) arg2));
            if (state2.getBlock().getBlastResistance() < 600.0F) {
               return null;
            }
         }

         return state2.getCollisionShape(mc.world, ((BlockPos) arg2)).raycast(((Ray) arg).start(), ((Ray) arg).end(), ((BlockPos) arg2));
      };
   }

   private static float getFallDamageForHeight(Object obj, int i) {
      int i2 = (int)(((LivingEntity)obj).getY() - i + ((LivingEntity)obj).fallDistance - 3.0);
      StatusEffectInstance statusEffectInstance = ((LivingEntity)obj).getStatusEffect(StatusEffects.JUMP_BOOST);
      if (statusEffectInstance != null) {
         i2 -= statusEffectInstance.getAmplifier() + 1;
      }

      return applyDifficultyAndReduction(i2, (LivingEntity)obj, mc.world.getDamageSources().fall());
   }

   private static float getExplosionDamageScaled(LivingEntity entity, Vec3d vec, float f, boolean flag) {
      return getExplosionDamage(entity, vec, f, flag, RAYCAST_BLOCK_FILTER);
   }

   public static float applyDifficultyAndReduction(float f, LivingEntity entity, DamageSource damageSource) {
      if (damageSource.isScaledWithDifficulty()) {
         switch (mc.world.getDifficulty()) {
            case EASY:
               f = Math.min(f / 2.0F + 1.0F, f);
               break;
            case HARD:
               f *= 1.5F;
         }
      }

      f = DamageUtil.getDamageLeft(
         entity, f, damageSource, (float)Math.floor(entity.getAttributeValue(EntityAttributes.ARMOR)), (float)entity.getAttributeValue(EntityAttributes.ARMOR_TOUGHNESS)
      );
      f = applyResistance(entity, f);
      f = applyArmorAndProtection(entity, f, damageSource);
      return Math.max(f, 0.0F);
   }

   private static float getPredictedExplosionDamageFixed(LivingEntity entity, Vec3d vec, float f, boolean flag, RaycastFunction raycastFunction, boolean flag2) {
      if (entity == null) {
         return 0.0F;
      } else if (entity instanceof PlayerEntity arg && WorldEntityChecks.getGameMode(arg) == GameMode.CREATIVE && !(arg instanceof FakePlayer)) {
         return 0.0F;
      } else {
         Vec3d vec2 = new Vec3d((entity.getX() - entity.prevX) * 4.0, (entity.getY() - entity.prevY) * 6.0, (entity.getZ() - entity.prevZ) * 4.0);
         Vec3d pos = flag && !entity.equals(mc.player) ? entity.getPos().add(vec2) : entity.getPos();
         Box boundingBox = entity.getBoundingBox();
         if (flag && !entity.equals(mc.player)) {
            boundingBox = boundingBox.offset(vec2);
         }

         return getExplosionDamageBoxCustom(entity, pos, boundingBox, vec, f, raycastFunction, flag2);
      }
   }

   public static float getCrystalDamageTerrain(LivingEntity entity, Vec3d vec, boolean flag) {
      return getExplosionDamage(entity, vec, 12.0F, flag, RAYCAST_BLOCK_FILTER);
   }

   private static float applyResistance(Object obj, float f) {
      StatusEffectInstance statusEffectInstance = ((LivingEntity)obj).getStatusEffect(StatusEffects.RESISTANCE);
      if (statusEffectInstance != null) {
         int i = statusEffectInstance.getAmplifier() + 1;
         f *= 1.0F - i * 0.2F;
      }

      return Math.max(f, 0.0F);
   }

   public static float getCrystalDamage(LivingEntity entity, Vec3d vec, boolean flag) {
      BlockPos pos = BlockPos.ofFloored(vec);
      BlockState defaultState = Blocks.AIR.getDefaultState();
      BlockPos pos2 = pos;
      return getPredictedExplosionDamageFixed(entity, vec, 10.0F, false, withOverrideBlock(pos2, defaultState), flag);
   }

   public static float getVoidFallDamage(LivingEntity entity) {
      if (entity instanceof PlayerEntity arg && arg.getAbilities().flying) {
         return 0.0F;
      } else if (!entity.hasStatusEffect(StatusEffects.SLOW_FALLING) && !entity.hasStatusEffect(StatusEffects.LEVITATION)) {
         int i = mc.world.getWorldChunk(entity.getBlockPos()).getHeightmap(Type.MOTION_BLOCKING).get(entity.getBlockX() & 15, entity.getBlockZ() & 15);
         if (entity.getBlockY() >= i) {
            return getFallDamageForHeight(entity, i);
         } else {
            BlockHitResult hitResult = mc.world
               .raycast(
                  new RaycastContext(
                     entity.getPos(), new Vec3d(entity.getX(), mc.world.getBottomY(), entity.getZ()), ShapeType.COLLIDER, FluidHandling.WATER, entity
                  )
               );
            return hitResult.getType() == net.minecraft.util.hit.HitResult.Type.MISS ? 0.0F : getFallDamageForHeight(entity, hitResult.getBlockPos().getY());
         }
      } else {
         return 0.0F;
      }
   }

   public static float getExplosionDamageBoxCustom(LivingEntity entity, Vec3d vec, Box box, Vec3d vec2, float f, RaycastFunction raycastFunction, boolean flag) {
      double d = PlayerUtils.distanceBetween(vec.x, vec.y, vec.z, vec2.x, vec2.y, vec2.z);
      if (d > f) {
         return 0.0F;
      } else {
         double d2 = getExposure(vec2, box, raycastFunction);
         double d3 = (1.0 - d / f) * d2;
         float f2 = (int)((d3 * d3 + d3) / 2.0 * 7.0 * 12.0 + 1.0);
         return scaleByDifficultyFlag(f2, entity, mc.world.getDamageSources().explosion(null), flag);
      }
   }
}
