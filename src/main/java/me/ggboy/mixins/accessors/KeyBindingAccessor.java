package me.ggboy.mixins.accessors;

import java.util.Map;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil.Key;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
@Mixin(KeyBinding.class)
public interface KeyBindingAccessor {
   @Accessor("CATEGORY_ORDER_MAP")
   static Map<String, Integer> getCategoryOrderMap() {
      return null;
   }

   @Accessor("boundKey")
   Key getKey();

   @Accessor("timesPressed")
   int meteor$getTimesPressed();

   @Accessor("timesPressed")
   void meteor$setTimesPressed(int i);
}
