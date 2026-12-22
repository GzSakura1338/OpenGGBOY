package me.ggboy.mixins.network;

import io.netty.buffer.Unpooled;
import me.ggboy.api.MinecraftAccess;
import me.ggboy.api.ducks.InteractEntityPacketAccess;
import me.ggboy.utils.player.EntityInteractionType;
import net.minecraft.entity.Entity;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
@Mixin(PlayerInteractEntityC2SPacket.class)
public abstract class PlayerInteractEntityC2SPacketMixin implements InteractEntityPacketAccess {
   @Shadow
   @Final
   private int entityId;

   @Shadow
   public abstract void write(PacketByteBuf packetByteBuf);

   @Override
   public Entity getEntity() {
      return MinecraftAccess.mc.world == null ? null : MinecraftAccess.mc.world.getEntityById(this.entityId);
   }

   @Override
   public EntityInteractionType getType() {
      PacketByteBuf packetBuf = new PacketByteBuf(Unpooled.buffer());
      this.write(packetBuf);
      packetBuf.readVarInt();
      return packetBuf.readEnumConstant(EntityInteractionType.class);
   }
}
