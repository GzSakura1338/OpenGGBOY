package me.ggboy.mixins.accessors;

import net.minecraft.client.render.item.ItemRenderState.Glint;
import net.minecraft.client.render.item.ItemRenderState.LayerRenderState;
import net.minecraft.client.render.item.model.special.SpecialModelRenderer;
import net.minecraft.client.render.model.BakedModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
@Mixin(LayerRenderState.class)
public interface ItemRenderStateLayerRenderStateAccessor {
   @Accessor("model")
   BakedModel getModel();

   @Accessor("specialModelType")
   SpecialModelRenderer<Object> getSpecialModelType();

   @Accessor("data")
   Object getData();

   @Accessor("glint")
   Glint getGlint();

   @Accessor("tints")
   int[] getTints();
}
