package me.ggboy.mixins.accessors;

import net.minecraft.client.render.item.ItemRenderState.LayerRenderState;
import net.minecraft.client.render.item.ItemRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
@Mixin(ItemRenderState.class)
public interface ItemRenderStateAccessor {
   @Accessor("layerCount")
   int getLayerCount();

   @Accessor("layers")
   LayerRenderState[] getLayers();
}
