package me.ggboy.utils.network;

import net.minecraft.network.packet.s2c.common.KeepAliveS2CPacket;
public record DelayedKeepAlive(KeepAliveS2CPacket packet, long time) {
}
