package me.ggboy.utils.world;

import java.util.Map;
import me.ggboy.api.MinecraftAccess;
import me.ggboy.utils.player.ArmorProtectionWeights;
import me.ggboy.utils.player.EntityInfoUtils;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.component.type.ItemEnchantmentsComponent;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.DamageUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockView;
import net.minecraft.world.Difficulty;
import net.minecraft.world.GameMode;
public class ExplosionDamage implements MinecraftAccess {
   private static final Map<Object, Integer> map = new ArmorProtectionWeights();

   public static float getExplosionDamage(Entity entity, Box box, Vec3d vec, float f, BlockPos pos, boolean flag) {
      if (mc.world.getDifficulty() == Difficulty.PEACEFUL) {
         return 0.0F;
      } else if (!(entity instanceof OtherClientPlayerEntity) && entity instanceof PlayerEntity arg && EntityInfoUtils.getGameMode(arg) == GameMode.CREATIVE) {
         return 0.0F;
      } else {
         float f2 = f * 2.0F;
         double d = Math.sqrt(box != null ? box.getCenter().add(0.0, -0.9, 0.0).squaredDistanceTo(vec) : entity.squaredDistanceTo(vec)) / f2;
         if (d > 1.0) {
            return 0.0F;
         } else {
            double d2 = (1.0 - d) * getExplosionDamageWithOffset(vec, entity.getBoundingBox(), pos, flag);
            float f3 = (int)((d2 * d2 + d2) / 2.0 * 7.0 * f2 + 1.0);
            if (f3 <= 0.0F) {
               return 0.0F;
            } else {
               if (entity instanceof LivingEntity entity2) {
                  f3 = mc.world.getDifficulty() == Difficulty.EASY
                     ? Math.min(f3 / 2.0F + 1.0F, f3)
                     : (mc.world.getDifficulty() == Difficulty.HARD ? f3 * 3.0F / 2.0F : f3);
                  f3 = DamageUtil.getDamageLeft(
                     entity2,
                     f3,
                     mc.world.getDamageSources().explosion(null),
                     entity2.getArmor(),
                     (float)entity2.getAttributeInstance(EntityAttributes.ARMOR_TOUGHNESS).getValue()
                  );
                  f3 = (float)(
                     f3
                        * (
                           entity2.hasStatusEffect(StatusEffects.RESISTANCE)
                              ? 1.0 - (entity2.getStatusEffect(StatusEffects.RESISTANCE).getAmplifier() + 1) * 0.2
                              : 1.0
                        )
                  );
                  f3 = DamageUtil.getInflictedDamage(f3, getTotalProtectionPoints(entity2.getArmorItems()));
               }

               return Math.max(f3, 0.0F);
            }
         }
      }
   }

   public static float getCrystalDamage(Entity entity, Box box, EndCrystalEntity endCrystalEntity, boolean flag) {
      return getExplosionDamage(entity, box, Vec3d.ofCenter(endCrystalEntity.getBlockPos(), 0.0), 6.0F, null, flag);
   }

   public static int getProtectionPoints(ItemStack stack) {
      int i = 0;
      ItemEnchantmentsComponent itemEnchantmentsComponent = EnchantmentHelper.getEnchantments(stack);

      for (RegistryEntry registryEntry : itemEnchantmentsComponent.getEnchantments()) {
         String s = registryEntry.getIdAsString().replace("minecraft:", "");
         if (map.containsKey(s)) {
            i = 0 + itemEnchantmentsComponent.getLevel(registryEntry) * (Integer)map.get(s);
            break;
         }
      }

      return i;
   }

   public static int getTotalProtectionPoints(Iterable items) {
      int i = 0;

      for (ItemStack stack : (Iterable<ItemStack>) (items)) {
         i += getProtectionPoints(stack);
      }

      return i;
   }

   public static float getCrystalDamage(Entity entity, Box box, BlockPos pos, BlockPos pos2, boolean flag) {
      return getExplosionDamage(entity, box, Vec3d.ofCenter(pos, 1.0), 6.0F, pos2, flag);
   }

   private static float getExplosionDamageWithOffset(Object obj, Object obj2, Object obj3, boolean flag) {
      int i = 0;
      int i2 = 0;
      double d = 0.0;
      double d2 = 0.0;
      double d3 = 0.0;

      while (true) {
         Vec3d vec = new Vec3d(
            MathHelper.lerp(d, ((Box)obj2).minX, ((Box)obj2).maxX) + 0.045454555306552624,
            MathHelper.lerp(d2, ((Box)obj2).minY, ((Box)obj2).maxY),
            MathHelper.lerp(d3, ((Box)obj2).minZ, ((Box)obj2).maxZ) + 0.045454555306552624
         );
         if (raycastBlockHit(vec, (Vec3d)obj, (BlockPos)obj3, flag) == Type.MISS) {
            i++;
         }

         i2++;

         for (d3 += 0.4545454446934474; !(d3 <= 1.0); d3 = 0.0) {
            for (d2 += 0.21739130885479366; !(d2 <= 1.0); d2 = 0.0) {
               d += 0.4545454446934474;
               if (!(d <= 1.0)) {
                  return (float)i / i2;
               }
            }
         }
      }
   }

    private static HitResult.Type raycastBlockHit(Object object2, Object object3, Object object4, boolean bl) {
        return BlockView.raycast((Vec3d)object2, (Vec3d)object3, null, (arg_0, arg_1) -> ExplosionDamage.raycastBlockPredicate((BlockPos)object4, bl, (Vec3d)object2, (Vec3d)object3, arg_0, arg_1), object -> HitResult.Type.MISS);
    }

        private static /* synthetic */ HitResult.Type raycastBlockPredicate(BlockPos blockPos, boolean bl, Vec3d vec3d, Vec3d vec3d2, Object object, BlockPos blockPos2) {
        BlockHitResult blockHitResult;
        BlockState blockState;
        if (blockPos2.equals(blockPos)) {
            blockState = Blocks.AIR.getDefaultState();
        } else {
            blockState = ExplosionDamage.mc.world.getBlockState(blockPos2);
            if (blockState.getBlock().getBlastResistance() < 600.0f && bl) {
                blockState = Blocks.AIR.getDefaultState();
            }
        }
        if ((blockHitResult = blockState.getCollisionShape(ExplosionDamage.mc.world, blockPos2).raycast(vec3d, vec3d2, blockPos2)) == null) {
            return null;
        }
        HitResult.Type type = blockHitResult.getType();
        return type;
    }
}
