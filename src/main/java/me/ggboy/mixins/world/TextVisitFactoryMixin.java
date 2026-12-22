package me.ggboy.mixins.world;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import me.ggboy.GGBoyClient;
import me.ggboy.api.MinecraftAccess;
import me.ggboy.modules.misc.NameProtect;
import me.ggboy.render.color.CustomColorFormat;
import me.ggboy.utils.misc.TextStyleUtils;
import net.minecraft.text.Style;
import net.minecraft.text.TextVisitFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
@Mixin(TextVisitFactory.class)
public class TextVisitFactoryMixin implements MinecraftAccess {
   @WrapOperation(
      method = "visitFormatted(Ljava/lang/String;ILnet/minecraft/text/Style;Lnet/minecraft/text/Style;Lnet/minecraft/text/CharacterVisitor;)Z",
      at = @At(value = "INVOKE", target = "Ljava/lang/String;charAt(I)C", ordinal = 1)
   )
   private static char visitFormatted(String instance, int index, Operation<Character> original, @Local(ordinal = 2) LocalRef<Style> style) {
      CustomColorFormat customFormatting = CustomColorFormat.byCode(instance.charAt(index));
      if (customFormatting != null) {
         style.set(TextStyleUtils.applyCustomColor((Style)style.get(), customFormatting));
      }

      return (Character)original.call(instance, index);
   }

   @ModifyVariable(
      method = "visitFormatted(Ljava/lang/String;ILnet/minecraft/text/Style;Lnet/minecraft/text/Style;Lnet/minecraft/text/CharacterVisitor;)Z",
      at = @At("HEAD"),
      ordinal = 0,
      argsOnly = true
   )
   private static String replaceText(String value) {
      NameProtect module = (NameProtect)GGBoyClient.moduleManager.getModule(NameProtect.class);
      return module.isEnabled() ? value.replaceAll(mc.getSession().getUsername(), module.name.getValue()) : value;
   }
}
