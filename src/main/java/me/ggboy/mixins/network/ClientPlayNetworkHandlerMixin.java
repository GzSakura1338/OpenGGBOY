package me.ggboy.mixins.network;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Set;
import me.ggboy.GGBoyClient;
import me.ggboy.events.impl.EntityVelocityEvent;
import me.ggboy.events.impl.GameJoinEvent;
import me.ggboy.events.impl.PlaySoundPacketEvent;
import me.ggboy.managers.CommandManager;
import me.ggboy.modules.core.Commands;
import me.ggboy.modules.movement.Velocity;
import me.ggboy.utils.math.SharedRandom;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientCommonNetworkHandler;
import net.minecraft.client.network.ClientConnectionState;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerPosition;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.NetworkThreadUtils;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import net.minecraft.network.packet.s2c.play.GameJoinS2CPacket;
import net.minecraft.network.packet.s2c.play.PlaySoundS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.network.packet.s2c.play.PositionFlag;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;
@Mixin(ClientPlayNetworkHandler.class)
public abstract class ClientPlayNetworkHandlerMixin extends ClientCommonNetworkHandler {
   @Shadow
   public static boolean setPosition(PlayerPosition pos, Set<PositionFlag> flags, Entity entity, boolean bl) {
      return false;
   }

   protected ClientPlayNetworkHandlerMixin(MinecraftClient client, ClientConnection connection, ClientConnectionState connectionState) {
      super(client, connection, connectionState);
   }

   @Inject(method = "onGameJoin", at = @At("TAIL"))
   private void onGameJoin(GameJoinS2CPacket packet, CallbackInfo info) {
      GGBoyClient.EVENT_BUS.post(new GameJoinEvent());
   }

   @Redirect(method = "onEntityVelocityUpdate", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;setVelocityClient(DDD)V"), require = 0)
   private void velocityHook(Entity instance, double x, double y, double z) {
      EntityVelocityEvent event = EntityVelocityEvent.create(instance, x, y, z, false);
      GGBoyClient.EVENT_BUS.post(event);
      if (!event.isCancelled()) {
         instance.setVelocityClient(event.getX(), event.getY(), event.getZ());
      }
   }

   @Inject(method = "sendChatMessage", at = @At("HEAD"), cancellable = true)
   private void onSendChatMessage(String message, CallbackInfo ci) {
      if (message.startsWith(((Commands)GGBoyClient.moduleManager.getModule(Commands.class)).prefix.getValue())) {
         try {
            CommandManager.execute(message.substring(1));
         } catch (CommandSyntaxException e) {
            GGBoyClient.chatManager.sendError(e.getMessage());
         }

         this.client.inGameHud.getChatHud().addToMessageHistory(message);
         ci.cancel();
      }
   }

   @Inject(method = "onExplosion", at = @At("HEAD"), cancellable = true)
   public void onExplosion(ExplosionS2CPacket packet, CallbackInfo ci) {
      if (((Velocity)GGBoyClient.moduleManager.getModule(Velocity.class)).isEnabled()
         && ((Velocity)GGBoyClient.moduleManager.getModule(Velocity.class)).explocsion.getValue()) {
         NetworkThreadUtils.forceMainThread(packet, (ClientPlayNetworkHandler)((Object) this), this.client);
         Vec3d vec3d = packet.center();
         this.client
            .world
            .playSound(
               vec3d.getX(),
               vec3d.getY(),
               vec3d.getZ(),
               (SoundEvent)packet.explosionSound().value(),
               SoundCategory.BLOCKS,
               4.0F,
               (1.0F + (SharedRandom.getRandom().nextFloat() - SharedRandom.getRandom().nextFloat()) * 0.2F) * 0.7F,
               false
            );
         this.client.world.addParticle(packet.explosionParticle(), vec3d.getX(), vec3d.getY(), vec3d.getZ(), 1.0, 0.0, 0.0);
         ci.cancel();
      }
   }

   @Inject(method = "onPlaySound", at = @At("HEAD"), cancellable = true)
   private void onPlaySound(PlaySoundS2CPacket packet, CallbackInfo info) {
      PlaySoundPacketEvent packetEvent = PlaySoundPacketEvent.create(packet);
      GGBoyClient.EVENT_BUS.post(packetEvent);
      if (packetEvent.isCancelled()) {
         info.cancel();
      }
   }

   @Inject(
      method = "onPlayerPositionLook",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/network/ClientConnection;send(Lnet/minecraft/network/packet/Packet;)V",
         ordinal = 1,
         shift = Shift.BEFORE
      ),
      locals = LocalCapture.CAPTURE_FAILHARD,
      cancellable = true
   )
   private void onTeleportConfirmResponse(PlayerPositionLookS2CPacket packet, CallbackInfo ci, @Local PlayerEntity playerEntity) {
   }
}
