package me.ggboy.api.ducks;

import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
@Mixin(ExplosionS2CPacket.class)
public interface ExplosionPacketAccessor {
}
