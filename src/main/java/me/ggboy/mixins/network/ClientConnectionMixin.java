package me.ggboy.mixins.network;

import io.netty.channel.ChannelHandlerContext;
import me.ggboy.GGBoyClient;
import me.ggboy.events.impl.DisconnectEvent;
import me.ggboy.events.impl.PacketReceiveEvent;
import me.ggboy.events.impl.PacketSendEvent;
import me.ggboy.events.impl.PacketSentEvent;
import me.ggboy.modules.misc.AntiPacketKick;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.DisconnectionInfo;
import net.minecraft.network.PacketCallbacks;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BundleS2CPacket;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(ClientConnection.class)
public class ClientConnectionMixin {
   @Inject(method = "send(Lnet/minecraft/network/packet/Packet;Lnet/minecraft/network/PacketCallbacks;)V", at = @At("HEAD"), cancellable = true)
   private void send$HEAD(Packet<?> packet, @Nullable PacketCallbacks callbacks, CallbackInfo info) {
      PacketSendEvent event = new PacketSendEvent(packet);
      GGBoyClient.EVENT_BUS.post(event);
      if (event.isCancelled()) {
         info.cancel();
      }
   }

   @Inject(method = "send(Lnet/minecraft/network/packet/Packet;Lnet/minecraft/network/PacketCallbacks;)V", at = @At("TAIL"))
   private void send$TAIL(Packet<?> packet, @Nullable PacketCallbacks callbacks, CallbackInfo info) {
      GGBoyClient.EVENT_BUS.post(new PacketSentEvent(packet));
   }

   @Inject(method = "channelRead0(Lio/netty/channel/ChannelHandlerContext;Lnet/minecraft/network/packet/Packet;)V", at = @At("HEAD"), cancellable = true)
   private void channelRead0(ChannelHandlerContext channelHandlerContext, Packet<?> packet, CallbackInfo info) {
      PacketReceiveEvent event = new PacketReceiveEvent(packet);
      GGBoyClient.EVENT_BUS.post(event);
      if (packet instanceof BundleS2CPacket bundleS2CPacket) {
         for (Packet<?> subPacket : bundleS2CPacket.getPackets()) {
            GGBoyClient.EVENT_BUS.post(new PacketReceiveEvent(subPacket));
         }
      }

      if (event.isCancelled()) {
         info.cancel();
      }
   }

   @Inject(method = "disconnect(Lnet/minecraft/network/DisconnectionInfo;)V", at = @At("HEAD"))
   private void disconnect(DisconnectionInfo disconnectionInfo, CallbackInfo info) {
      GGBoyClient.EVENT_BUS.post(new DisconnectEvent());
   }

   @Inject(method = "exceptionCaught", at = @At("HEAD"), cancellable = true)
   private void exceptionCaught(ChannelHandlerContext context, Throwable ex, CallbackInfo info) {
      if (((AntiPacketKick)GGBoyClient.moduleManager.getModule(AntiPacketKick.class)).isEnabled()) {
         GGBoyClient.chatManager.sendError("An exception happened in the packet handler. Check stacktrace for more details.");
         GGBoyClient.LOGGER.error("The packet handler has thrown an exception!", ex);
         info.cancel();
      }
   }
}
