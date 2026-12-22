package me.ggboy.mixins.render;

import me.ggboy.GGBoyClient;
import me.ggboy.modules.visuals.NameTags;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(EntityRenderer.class)
public class EntityRendererMixin<T extends Entity, S extends EntityRenderState> {
   @Inject(method = "getDisplayName", at = @At("HEAD"), cancellable = true)
   private void getDisplayName(T entity, CallbackInfoReturnable<Text> info) {
      if (entity instanceof PlayerEntity && ((NameTags)GGBoyClient.moduleManager.getModule(NameTags.class)).isEnabled()) {
         info.setReturnValue(null);
      }
   }
}
