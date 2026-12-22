package me.ggboy.mixins.network;

import io.netty.buffer.ByteBuf;
import io.netty.handler.codec.DecoderException;
import java.util.List;
import me.ggboy.GGBoyClient;
import me.ggboy.api.MinecraftAccess;
import me.ggboy.modules.core.AntiCheat;
import net.minecraft.network.encoding.VarInts;
import net.minecraft.network.handler.PacketCodecDispatcher.PacketType;
import net.minecraft.network.handler.PacketCodecDispatcher;
import net.minecraft.network.packet.PlayPackets;
import net.minecraft.network.packet.s2c.play.DeathMessageS2CPacket;
import net.minecraft.network.packet.s2c.play.GameMessageS2CPacket;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(PacketCodecDispatcher.class)
public class PacketCodecDispatcherMixin<B extends ByteBuf, V, T> implements MinecraftAccess {
   @Shadow
   private final List<PacketType<B, V, T>> packetTypes;

   public PacketCodecDispatcherMixin(List<PacketType<B, V, T>> packetTypes) {
      this.packetTypes = packetTypes;
   }

   @Inject(method = "decode(Lio/netty/buffer/ByteBuf;)Ljava/lang/Object;", at = @At("HEAD"), cancellable = true)
   public void decode(B byteBuf, CallbackInfoReturnable<Object> cir) {
      if (((AntiCheat)GGBoyClient.moduleManager.getModule(AntiCheat.class)).noViaErr.getValue()) {
         cir.cancel();
         int i = VarInts.read(byteBuf);
         if (i < 0 || i >= this.packetTypes.size()) {
            throw new DecoderException("Received unknown packet id " + i);
         }

         PacketType<B, V, T> packetType = (PacketType<B, V, T>)this.packetTypes.get(i);

         try {
            cir.setReturnValue(packetType.codec().decode(byteBuf));
         } catch (Exception e) {
            if (packetType.id().toString().contains(PlayPackets.PLAYER_COMBAT_KILL.id().toString())) {
               byteBuf.skipBytes(byteBuf.readableBytes());
               cir.setReturnValue(new DeathMessageS2CPacket(mc.player.getId(), Text.of("未知击杀信息...")));
            } else {
               if (!packetType.id().toString().contains(PlayPackets.SYSTEM_CHAT.id().toString())) {
                  throw new DecoderException("Failed to decode packet '" + packetType.id() + "'", e);
               }

               byteBuf.skipBytes(byteBuf.readableBytes());
               cir.setReturnValue(new GameMessageS2CPacket(Text.of("未知系统信息！"), false));
            }
         }
      }
   }
}
