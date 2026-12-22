package me.ggboy.mixins.world;

import com.mojang.authlib.GameProfile;
import me.ggboy.GGBoyClient;
import me.ggboy.api.MinecraftAccess;
import me.ggboy.modules.core.Capes;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.util.SkinTextures;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(PlayerListEntry.class)
public class PlayerListEntryMixin implements MinecraftAccess {
   @Shadow
   @Final
   private GameProfile profile;

   @Inject(method = "getSkinTextures", at = @At("TAIL"), cancellable = true)
   private void getSkinTextures(CallbackInfoReturnable<SkinTextures> info) {
      if (this.profile.getName().equals(mc.player.getGameProfile().getName())
         && this.profile.getId().equals(mc.player.getGameProfile().getId())
         && ((Capes)GGBoyClient.moduleManager.getModule(Capes.class)).isEnabled()
         && ((Capes)GGBoyClient.moduleManager.getModule(Capes.class)).getId() != null) {
         Identifier identifier = ((Capes)GGBoyClient.moduleManager.getModule(Capes.class)).getId();
         SkinTextures texture = (SkinTextures)info.getReturnValue();
         info.setReturnValue(new SkinTextures(texture.texture(), texture.textureUrl(), identifier, identifier, texture.model(), texture.secure()));
      }
   }
}
