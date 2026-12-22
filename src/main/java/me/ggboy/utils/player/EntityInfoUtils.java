package me.ggboy.utils.player;

import java.awt.Color;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import me.ggboy.GGBoyClient;
import me.ggboy.api.MinecraftAccess;
import me.ggboy.modules.misc.FakePlayer;
import me.ggboy.utils.world.DistanceUnit;
import net.minecraft.block.Blocks;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.thrown.EnderPearlEntity;
import net.minecraft.item.EggItem;
import net.minecraft.item.EnderPearlItem;
import net.minecraft.item.ExperienceBottleItem;
import net.minecraft.item.Item;
import net.minecraft.item.LingeringPotionItem;
import net.minecraft.item.SnowballItem;
import net.minecraft.item.SplashPotionItem;
import net.minecraft.item.TridentItem;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;
public class EntityInfoUtils implements MinecraftAccess {
   public static Map<Object, Color> colors = new HashMap<>();

   public static double getSpeed(Entity entity, DistanceUnit distanceUnit) {
      double d = Math.sqrt(MathHelper.square(Math.abs(entity.getX() - entity.lastRenderX)) + MathHelper.square(Math.abs(entity.getZ() - entity.lastRenderZ)));
      return distanceUnit == DistanceUnit.KILOMETERS ? d * 3.6 * GGBoyClient.playerTracker.getTimerSpeed() * 20.0 : d / 0.05 * GGBoyClient.playerTracker.getTimerSpeed();
   }

   public static int getLatency(PlayerEntity player) {
      PlayerListEntry playerListEntry = mc.getNetworkHandler().getPlayerListEntry(player.getUuid());
      return playerListEntry == null ? 0 : playerListEntry.getLatency();
   }

   public static String getGameModeLabel(GameMode gameMode) {
      return switch (gameMode) {
         case CREATIVE -> "C";
         case ADVENTURE -> "A";
         case SPECTATOR -> "SP";
         default -> "S";
      };
   }

   static {
      colors.put(StatusEffects.SPEED.value(), new Color(124, 175, 198));
      colors.put(StatusEffects.SLOWNESS.value(), new Color(90, 108, 129));
      colors.put(StatusEffects.HASTE.value(), new Color(217, 192, 67));
      colors.put(StatusEffects.MINING_FATIGUE.value(), new Color(74, 66, 23));
      colors.put(StatusEffects.STRENGTH.value(), new Color(147, 36, 35));
      colors.put(StatusEffects.INSTANT_HEALTH.value(), new Color(67, 10, 9));
      colors.put(StatusEffects.INSTANT_DAMAGE.value(), new Color(67, 10, 9));
      colors.put(StatusEffects.JUMP_BOOST.value(), new Color(34, 255, 76));
      colors.put(StatusEffects.NAUSEA.value(), new Color(85, 29, 74));
      colors.put(StatusEffects.REGENERATION.value(), new Color(205, 92, 171));
      colors.put(StatusEffects.RESISTANCE.value(), new Color(153, 69, 58));
      colors.put(StatusEffects.FIRE_RESISTANCE.value(), new Color(228, 154, 58));
      colors.put(StatusEffects.WATER_BREATHING.value(), new Color(46, 82, 153));
      colors.put(StatusEffects.INVISIBILITY.value(), new Color(127, 131, 146));
      colors.put(StatusEffects.BLINDNESS.value(), new Color(31, 31, 35));
      colors.put(StatusEffects.NIGHT_VISION.value(), new Color(31, 31, 161));
      colors.put(StatusEffects.HUNGER.value(), new Color(88, 118, 83));
      colors.put(StatusEffects.WEAKNESS.value(), new Color(72, 77, 72));
      colors.put(StatusEffects.POISON.value(), new Color(78, 147, 49));
      colors.put(StatusEffects.WITHER.value(), new Color(53, 42, 39));
      colors.put(StatusEffects.HEALTH_BOOST.value(), new Color(248, 125, 35));
      colors.put(StatusEffects.ABSORPTION.value(), new Color(37, 82, 165));
      colors.put(StatusEffects.SATURATION.value(), new Color(248, 36, 35));
      colors.put(StatusEffects.GLOWING.value(), new Color(148, 160, 97));
      colors.put(StatusEffects.LEVITATION.value(), new Color(206, 255, 255));
      colors.put(StatusEffects.LUCK.value(), new Color(51, 153, 0));
      colors.put(StatusEffects.UNLUCK.value(), new Color(192, 164, 77));
   }

   public static LivingEntity findNearestLivingTarget(Entity entity) {
      LivingEntity entity2 = null;
      Iterator iterator = mc.world.getEntities().iterator();

      while (iterator.hasNext()) {
         Entity entity3 = (Entity)iterator.next();
         if (entity3 instanceof LivingEntity arg && entity.distanceTo(arg) <= 10.0F && !(arg.getHealth() <= 0.0F) && arg.isAlive() && entity != arg) {
            outerLoop:
            while (true) {
               entity2 = arg;

               while (iterator.hasNext()) {
                  entity3 = (Entity)iterator.next();
                  if (entity3 instanceof LivingEntity arg2
                     && entity.distanceTo(arg2) <= 10.0F
                     && !(arg2.getHealth() <= 0.0F)
                     && arg2.isAlive()
                     && entity != arg2) {
                     if (entity2 == null) {
                        continue outerLoop;
                     }

                     if (entity.distanceTo(arg2) < entity.distanceTo(entity2)) {
                        entity2 = arg2;
                     }
                  }
               }

               return entity2;
            }
         }
      }

      return entity2;
   }

   public static boolean isRealPlayer(PlayerEntity player) {
      if (((FakePlayer)GGBoyClient.moduleManager.getModule(FakePlayer.class)).isEnabled()
         && player == ((FakePlayer)GGBoyClient.moduleManager.getModule(FakePlayer.class)).getFakePlayer()) {
         return false;
      } else {
         PlayerListEntry playerListEntry = mc.getNetworkHandler().getPlayerListEntry(player.getUuid());
         return playerListEntry == null
            || playerListEntry.getProfile() == null
            || player.getUuid().toString().startsWith(player.getName().getString())
            || !player.getGameProfile().getName().equals(player.getName().getString());
      }
   }

   public static Vec3d getInterpolatedPos(Entity entity, float f) {
      double d = MathHelper.lerp((double)f, entity.lastRenderX, entity.getX());
      double d2 = MathHelper.lerp((double)f, entity.lastRenderY, entity.getY());
      double d3 = MathHelper.lerp((double)f, entity.lastRenderZ, entity.getZ());
      return new Vec3d(d, d2, d3);
   }

   public static boolean isInCobweb(Entity entity) {
      for (float f : new float[]{0.0F, 0.3F, -0.3F}) {
         for (float f2 : new float[]{0.0F, 0.3F, -0.3F}) {
            for (int i : new int[]{-1, 0, 1, 2}) {
               BlockPos pos = BlockPos.ofFloored(entity.getX() + f, entity.getY(), entity.getZ() + f2).up(i);
               if (new Box(pos).intersects(entity.getBoundingBox()) && mc.world.getBlockState(pos).getBlock() == Blocks.COBWEB) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   public static Direction getCorrectedPearlDirection(EnderPearlEntity enderPearlEntity) {
      Direction horizontalFacing = enderPearlEntity.getHorizontalFacing();
      if (horizontalFacing.equals(Direction.WEST)) {
         return Direction.EAST;
      } else {
         return horizontalFacing.equals(Direction.EAST) ? Direction.WEST : horizontalFacing;
      }
   }

   public static boolean hasNegativeEffect(PlayerEntity player) {
      for (StatusEffectInstance statusEffectInstance : (Iterable<StatusEffectInstance>) (new ArrayList(player.getStatusEffects()))) {
         if (!statusEffectInstance.getEffectType().value().isBeneficial()) {
            return true;
         }
      }

      return false;
   }

   public static GameMode getGameMode(PlayerEntity player) {
      PlayerListEntry playerListEntry = mc.getNetworkHandler().getPlayerListEntry(player.getUuid());
      return playerListEntry == null ? GameMode.CREATIVE : playerListEntry.getGameMode();
   }

   public static boolean isThrowableItem(Item item) {
      return item instanceof EnderPearlItem
         || item instanceof TridentItem
         || item instanceof ExperienceBottleItem
         || item instanceof SnowballItem
         || item instanceof EggItem
         || item instanceof SplashPotionItem
         || item instanceof LingeringPotionItem;
   }
}
