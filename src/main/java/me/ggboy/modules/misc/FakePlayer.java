package me.ggboy.modules.misc;

import com.mojang.authlib.GameProfile;
import java.util.Objects;
import java.util.UUID;
import lombok.Generated;
import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.PacketReceiveEvent;
import me.ggboy.events.impl.PacketSendEvent;
import me.ggboy.events.impl.PlayerTickPreEvent;
import me.ggboy.events.impl.TotemPopEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.modules.combat.Criticals;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.BooleanVisibility;
import me.ggboy.settings.GroupExpandedVisibility;
import me.ggboy.settings.GroupSetting;
import me.ggboy.settings.ModeSetting;
import me.ggboy.settings.NumberSetting;
import me.ggboy.settings.StringSetting;
import me.ggboy.utils.math.MathUtils;
import me.ggboy.utils.math.MillisTimer;
import me.ggboy.utils.player.RotationCalculator;
import me.ggboy.utils.world.DamageUtils;
import me.ggboy.utils.world.PreciseBlockPos;
import me.ggboy.utils.world.WorldUtils;
import net.minecraft.block.Blocks;
import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity.RemovalReason;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket.InteractType;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.entry.RegistryEntry.Reference;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.event.GameEvent;
public class FakePlayer extends Module {
   public StringSetting name = new StringSetting("Name", "The name that will be assigned to the fake player.", "Dummy");
   public NumberSetting health = new NumberSetting("Health", "The amount of health that will be assigned to the fake player.", 20.0F, 1.0F, 20.0F);
   public NumberSetting absorption = new NumberSetting("Absorption", "The amount of absorption that will be assigned to the fake player.", 16, 0, 16);
   public GroupSetting movement = new GroupSetting("Movement", "The category that contains settings related to movement.");
   public ModeSetting movement2 = new ModeSetting(
      "Movement", "Mode", "The mode that will be used for the fake player's movement.", new GroupExpandedVisibility(this.movement), "None", new String[]{"None", "Random"}
   );
   public NumberSetting velocity = new NumberSetting(
      "Velocity", "Velocity", "The velocity to apply on the fake player.", new GroupExpandedVisibility(this.movement), 0.3F, 0.01F, 0.4F
   );
   public BooleanSetting changeDirection = new BooleanSetting(
      "ChangeDirection", "Changes the player's direction when a specified amount of time has passed.", new GroupExpandedVisibility(this.movement), false
   );
   public NumberSetting timeout = new NumberSetting(
      "Timeout", "The amount of time that it takes for the player to change direction.", new BooleanVisibility(this.changeDirection, true), 5, 1, 15
   );
   private OtherClientPlayerEntity fakePlayer = null;
   private double[] moveVector = this.randomMoveVector();
   private final MillisTimer millisTimer = new MillisTimer();
   private boolean hasLanded = false;
   private final MillisTimer actionTimer = new MillisTimer();
   private final MillisTimer healTimer = new MillisTimer();

   public boolean isAdjacentSolid(BlockPos pos) {
      for (Direction direction2 : Direction.values()) {
         BlockPos pos2 = pos.offset(direction2);
         if (WorldUtils.isSolidBlock(mc.world.getBlockState(pos2))) {
            return true;
         }

         if (WorldUtils.isSolidBlock(mc.world.getBlockState(pos2.up()))) {
            return true;
         }
      }

      return false;
   }

   @EventHandler
   public void onPacketSend(PacketSendEvent event) {
      if (event.getPacket() instanceof PlayerInteractEntityC2SPacket arg
         && arg.type.getType() == InteractType.ATTACK
         && getTargetEntity(arg) == this.fakePlayer
         && this.fakePlayer != null
         && this.fakePlayer.hurtTime == 0) {
         mc.world
            .playSound(
               mc.player,
               this.fakePlayer.getX(),
               this.fakePlayer.getY(),
               this.fakePlayer.getZ(),
               SoundEvents.ENTITY_PLAYER_HURT,
               SoundCategory.PLAYERS,
               1.0F,
               1.0F
            );
         if (mc.player.fallDistance > 0.0F || ((Criticals)GGBoyClient.moduleManager.getModule(Criticals.class)).isEnabled()) {
            mc.world
               .playSound(
                  mc.player,
                  this.fakePlayer.getX(),
                  this.fakePlayer.getY(),
                  this.fakePlayer.getZ(),
                  SoundEvents.ENTITY_PLAYER_ATTACK_CRIT,
                  SoundCategory.PLAYERS,
                  1.0F,
                  1.0F
               );
         }

         this.fakePlayer.onDamaged(mc.world.getDamageSources().generic());
         float f = DamageUtils.getBaseItemDamage(mc.player.getMainHandStack(), this.fakePlayer);
         if (this.fakePlayer.getAbsorptionAmount() >= f) {
            this.fakePlayer.setAbsorptionAmount(this.fakePlayer.getAbsorptionAmount() - f);
         } else {
            float f2 = f - this.fakePlayer.getAbsorptionAmount();
            this.fakePlayer.setAbsorptionAmount(0.0F);
            this.fakePlayer.setHealth(this.fakePlayer.getHealth() - f2);
         }

         if (this.fakePlayer.isDead() && this.fakePlayer.tryUseDeathProtector(mc.world.getDamageSources().generic())) {
            this.fakePlayer.setHealth(10.0F);
            this.triggerTotemPop(this.fakePlayer);

            try {
               mc.getNetworkHandler().onEntityStatus(new EntityStatusS2CPacket(this.fakePlayer, (byte)35));
            } catch (Exception e) {
               e.printStackTrace();
            }
         }
      }
   }

   @EventHandler
   public void onPacketReceive(PacketReceiveEvent event) {
      if (this.fakePlayer != null && this.fakePlayer.hurtTime == 0) {
         if (this.fakePlayer.getOffHandStack().getItem() != Items.TOTEM_OF_UNDYING) {
            this.fakePlayer.setStackInHand(Hand.OFF_HAND, new ItemStack(Items.TOTEM_OF_UNDYING));
         }

         if (event.getPacket() instanceof ExplosionS2CPacket explosionS2CPacket) {
            if (explosionS2CPacket.center().distanceTo(this.fakePlayer.getPos()) > 10.0) {
               return;
            }

            float f;
            if (mc.world.getBlockState(new PreciseBlockPos(explosionS2CPacket.center())).getBlock() == Blocks.RESPAWN_ANCHOR) {
               f = DamageUtils.getAnchorDamageIgnoreSelf(this.fakePlayer, explosionS2CPacket.center());
            } else {
               f = DamageUtils.getCrystalDamage(this.fakePlayer, explosionS2CPacket.center());
            }

            this.fakePlayer.onDamaged(mc.world.getDamageSources().generic());
            if (this.fakePlayer.getAbsorptionAmount() >= f) {
               this.fakePlayer.setAbsorptionAmount(this.fakePlayer.getAbsorptionAmount() - f);
            } else {
               float f2 = f - this.fakePlayer.getAbsorptionAmount();
               this.fakePlayer.setAbsorptionAmount(0.0F);
               this.fakePlayer.setHealth(this.fakePlayer.getHealth() - f2);
            }
         }

         if (this.fakePlayer.isDead()) {
            if (this.fakePlayer.getOffHandStack().getItem() != Items.TOTEM_OF_UNDYING) {
               OtherClientPlayerEntity fakePlayer = this.fakePlayer;
               Hand OFF_HAND = Hand.OFF_HAND;
               ItemStack stack = new ItemStack(Items.TOTEM_OF_UNDYING);
               Hand hand = OFF_HAND;
               fakePlayer.setStackInHand(hand, stack);
            }

            if (this.fakePlayer.tryUseDeathProtector(mc.world.getDamageSources().generic())) {
               this.triggerTotemPop(this.fakePlayer);
               this.fakePlayer.setHealth(10.0F);
               this.fakePlayer.clearStatusEffects();
               OtherClientPlayerEntity fakePlayer2 = this.fakePlayer;
               StatusEffectInstance statusEffectInstance = new StatusEffectInstance(StatusEffects.REGENERATION, 900, 1);
               fakePlayer2.addStatusEffect(statusEffectInstance);
               fakePlayer2 = this.fakePlayer;
               StatusEffectInstance statusEffectInstance2 = new StatusEffectInstance(StatusEffects.ABSORPTION, 100, 1);
               fakePlayer2.addStatusEffect(statusEffectInstance2);
               this.fakePlayer.addStatusEffect(new StatusEffectInstance(StatusEffects.FIRE_RESISTANCE, 800, 0));
               Reference ITEM_INTERACT_FINISH = GameEvent.ITEM_INTERACT_FINISH;
               this.fakePlayer.emitGameEvent(ITEM_INTERACT_FINISH);
               this.fakePlayer
                  .getWorld()
                  .addParticle(
                     ParticleTypes.TOTEM_OF_UNDYING, this.fakePlayer.getPos().x, this.fakePlayer.getPos().y + 0.5, this.fakePlayer.getPos().z, 0.0, 0.0, 0.0
                  );

               try {
                  mc.getNetworkHandler().onEntityStatus(new EntityStatusS2CPacket(this.fakePlayer, (byte)35));
               } catch (Exception e) {
                  e.printStackTrace();
               }
            }
         }
      }
   }

   @Override
   public void onDisable() {
      if (mc.world != null && this.fakePlayer != null) {
         mc.world.removeEntity(this.fakePlayer.getId(), RemovalReason.DISCARDED);
      }
   }

   public float getGroundDepth(PlayerEntity player2) {
      if (mc.world.getBlockState(player2.getBlockPos().down()).getBlock() == Blocks.AIR && !this.hasLanded) {
         return -1.0F;
      } else if (this.isAdjacentSolid(player2.getBlockPos())) {
         for (Direction direction2 : Direction.values()) {
            BlockPos pos = player2.getBlockPos().offset(direction2);
            if (WorldUtils.isSolidBlock(mc.world.getBlockState(pos))
               && !WorldUtils.isSolidBlock(mc.world.getBlockState(pos.up()))
               && player2.getHorizontalFacing().equals(direction2)
               && !WorldUtils.isSolidBlock(mc.world.getBlockState(pos.up().up()))) {
               this.hasLanded = true;
               this.actionTimer.reset();
               return 1.0F;
            }

            if (WorldUtils.isSolidBlock(mc.world.getBlockState(pos.up()))
               && player2.getHorizontalFacing().equals(direction2)
               && !WorldUtils.isSolidBlock(mc.world.getBlockState(pos.up().up()))) {
               this.hasLanded = true;
               this.actionTimer.reset();
               return 2.0F;
            }
         }

         return 0.0F;
      } else {
         return 0.0F;
      }
   }

   public static Entity getTargetEntity(PlayerInteractEntityC2SPacket playerInteractEntityC2SPacket) {
      return mc.world == null ? null : mc.world.getEntityById(playerInteractEntityC2SPacket.entityId);
   }

   public void triggerTotemPop(OtherClientPlayerEntity otherClientPlayerEntity) {
      if (otherClientPlayerEntity != null) {
         int i = (Integer)GGBoyClient.playerTracker.getMap().getOrDefault(otherClientPlayerEntity.getUuid(), 0);
         GGBoyClient.playerTracker.getMap().put(otherClientPlayerEntity.getUuid(), ++i);
         GGBoyClient.EVENT_BUS.post(new TotemPopEvent(otherClientPlayerEntity, i));
      }
   }

   public static InteractType getInteractType(PlayerInteractEntityC2SPacket playerInteractEntityC2SPacket) {
      return playerInteractEntityC2SPacket.type.getType();
   }

   @Override
   public void onEnable() {
      if (mc.world == null) {
         this.setEnabled(false);
      } else {
         this.fakePlayer = new OtherClientPlayerEntity(mc.world, new GameProfile(UUID.randomUUID(), this.name.getValue()));
         this.fakePlayer.copyPositionAndRotation(mc.player);
         this.fakePlayer.setId(-673);
         this.fakePlayer.copyFrom(mc.player);
         this.fakePlayer.setPose(mc.player.getPose());
         this.fakePlayer.setHealth(this.health.getValue().floatValue());
         this.fakePlayer.setAbsorptionAmount(this.absorption.getValue().floatValue());
         this.fakePlayer.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 9999, 2));
         OtherClientPlayerEntity fakePlayer = this.fakePlayer;
         StatusEffectInstance statusEffectInstance = new StatusEffectInstance(StatusEffects.ABSORPTION, 9999, 3);
         fakePlayer.addStatusEffect(statusEffectInstance);
         fakePlayer = this.fakePlayer;
         StatusEffectInstance statusEffectInstance2 = new StatusEffectInstance(StatusEffects.RESISTANCE, 9999, 1);
         fakePlayer.addStatusEffect(statusEffectInstance2);
         NbtCompound nbtCompound = new NbtCompound();
         mc.player.writeCustomDataToNbt(nbtCompound);
         this.fakePlayer.readCustomDataFromNbt(nbtCompound);
         mc.world.addEntity(this.fakePlayer);
         this.fakePlayer.tick();
         this.millisTimer.reset();
      }
   }

   public double[] randomMoveVector() {
      double d = MathUtils.randomBetween(Math.PI * 2, 0.0);
      double[] doubles = new double[]{-Math.sin(d), Math.cos(d)};
      return new double[]{doubles[0] * this.velocity.getValue().floatValue(), doubles[1] * this.velocity.getValue().floatValue()};
   }

   @Generated
   public OtherClientPlayerEntity getFakePlayer() {
      return this.fakePlayer;
   }

   public FakePlayer() {
      super("FakePlayer", "Spawns in a fake player entity that you can use to test modules on.", ModuleCategory.MISCELLANEOUS);
      String s2 = "假人";
      this.setDescription(s2);
   }

   @EventHandler
   public void onPlayerTickPre(PlayerTickPreEvent event) {
      if (mc.player != null && mc.world != null && this.fakePlayer != null) {
         if (this.fakePlayer.getHealth() < 20.0F && this.healTimer.hasElapsed(800L)) {
            if (this.fakePlayer.getHealth() + 0.5F >= 20.0F) {
               this.fakePlayer.setHealth(20.0F);
            } else {
               this.fakePlayer.setHealth(this.fakePlayer.getHealth() + 0.5F);
            }

            this.healTimer.reset();
         }

         if (Objects.equals("Random".toUpperCase(), this.movement2.getValue().toUpperCase())) {
            if (this.fakePlayer.getPose() == EntityPose.SWIMMING) {
               this.fakePlayer.setPose(EntityPose.STANDING);
            }

            label108: {
               label117: {
                  BlockPos blockPos = this.fakePlayer.getBlockPos();
                  Direction[] directions;
                  int i;
                  int i2;
                  if (this.changeDirection.getValue() && this.millisTimer.hasElapsed(this.timeout.getValue().longValue() * 1000L)) {
                     this.millisTimer.reset();
                     if (!this.isAdjacentSolid(blockPos)) {
                        break label117;
                     }

                     directions = Direction.values();
                     i2 = directions.length;
                     i = 0;
                  } else {
                     if (!this.isAdjacentSolid(blockPos)) {
                        break label108;
                     }

                     directions = Direction.values();
                     i2 = directions.length;
                     i = 0;

                     while (true) {
                        if (i >= i2) {
                           break label108;
                        }

                        Direction direction2 = directions[i];
                        BlockPos pos = blockPos.offset(direction2);
                        if (WorldUtils.isSolidBlock(mc.world.getBlockState(pos)) || WorldUtils.isSolidBlock(mc.world.getBlockState(pos.up()))) {
                           ClientWorld world = mc.world;
                           BlockPos pos2 = pos.up().up();
                           if (WorldUtils.isSolidBlock(world.getBlockState(pos2)) && this.fakePlayer.getHorizontalFacing().equals(direction2)) {
                              this.millisTimer.reset();
                              i++;
                              break;
                           }
                        }

                        i++;
                     }
                  }

                  for (; i < i2; i++) {
                     Direction direction3 = directions[i];
                     BlockPos pos3 = blockPos.offset(direction3);
                     if (WorldUtils.isSolidBlock(mc.world.getBlockState(pos3)) || WorldUtils.isSolidBlock(mc.world.getBlockState(pos3.up()))) {
                        ClientWorld world2 = mc.world;
                        BlockPos pos4 = pos3.up().up();
                        if (WorldUtils.isSolidBlock(world2.getBlockState(pos4)) && this.fakePlayer.getHorizontalFacing().equals(direction3)) {
                           this.millisTimer.reset();
                        }
                     }
                  }
               }

               double[] randomMoveVector2 = this.randomMoveVector();
               if (this.moveVector == randomMoveVector2) {
                  randomMoveVector2 = this.randomMoveVector();
               }

               this.moveVector = randomMoveVector2;
            }

            if (this.hasLanded && this.actionTimer.hasElapsed(500L)) {
               this.hasLanded = false;
               this.actionTimer.reset();
            }

            this.fakePlayer.jump();
            OtherClientPlayerEntity fakePlayer = this.fakePlayer;
            double d = this.fakePlayer.getX() + this.moveVector[0];
            double d2 = this.fakePlayer.getY();
            OtherClientPlayerEntity fakePlayer2 = this.fakePlayer;
            float[] floats = RotationCalculator.rotationFrom(fakePlayer, d, d2 + this.getGroundDepth(fakePlayer2), this.fakePlayer.getZ() + this.moveVector[1]);
            float f = floats[0];
            this.fakePlayer.setYaw(f);
            this.fakePlayer.headYaw = floats[0];
            this.fakePlayer.setPitch(0.0F);
            this.fakePlayer
               .setPosition(
                  this.fakePlayer.getX() + this.moveVector[0], this.fakePlayer.getY() + this.getGroundDepth(this.fakePlayer), this.fakePlayer.getZ() + this.moveVector[1]
               );
            this.fakePlayer.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 9999, 2));
         }

         if (this.fakePlayer.getOffHandStack().getItem() != Items.TOTEM_OF_UNDYING) {
            this.fakePlayer.setStackInHand(Hand.OFF_HAND, new ItemStack(Items.TOTEM_OF_UNDYING));
         }
      }
   }
}
