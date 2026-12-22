package me.ggboy.utils.player;

import com.mojang.authlib.GameProfile;
import java.util.UUID;
import me.ggboy.api.MinecraftAccess;
import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.entity.Entity.RemovalReason;
import net.minecraft.entity.player.PlayerEntity;
import org.jetbrains.annotations.Nullable;
public class BlinkPlayerEntity extends OtherClientPlayerEntity implements MinecraftAccess {
   public boolean spawned;
   public boolean removedFlag;

   @Nullable
   @Override
   protected PlayerListEntry getPlayerListEntry() {
      if (this.playerListEntry == null) {
         this.playerListEntry = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
      }

      return this.playerListEntry;
   }

   public void spawn() {
      this.unsetRemoved();
      mc.world.addEntity(this);
   }

   public BlinkPlayerEntity(PlayerEntity player, String s, float f, boolean flag) {
      super(mc.world, new GameProfile(UUID.randomUUID(), s));
      this.copyPositionAndRotation(player);
      this.prevYaw = this.getYaw();
      this.prevPitch = this.getPitch();
      this.headYaw = player.headYaw;
      this.prevHeadYaw = this.headYaw;
      this.bodyYaw = player.bodyYaw;
      this.prevBodyYaw = this.bodyYaw;
      Byte byteValue = player.getDataTracker().get(PlayerEntity.PLAYER_MODEL_PARTS);
      this.dataTracker.set(PlayerEntity.PLAYER_MODEL_PARTS, byteValue);
      this.getAttributes().setFrom(player.getAttributes());
      this.setPose(player.getPose());
      this.capeX = this.getX();
      this.capeY = this.getY();
      this.capeZ = this.getZ();
      if (f <= 20.0F) {
         this.setHealth(f);
      } else {
         this.setHealth(f);
         this.setAbsorptionAmount(f - 20.0F);
      }

      if (flag) {
         this.getInventory().clone(player.getInventory());
      }
   }

   public void despawn() {
      mc.world.removeEntity(this.getId(), RemovalReason.DISCARDED);
      this.setRemoved(RemovalReason.DISCARDED);
   }
}
