package me.ggboy.api.ducks;

import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
@Mixin(EntityVelocityUpdateS2CPacket.class)
public interface EntityVelocityUpdatePacketAccessor {
}
