package me.ggboy.mixins.accessors;

import net.minecraft.client.render.RenderLayer.MultiPhaseParameters;
import net.minecraft.client.render.RenderLayer.OutlineMode;
import net.minecraft.client.render.RenderPhase.TextureBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
@Mixin(MultiPhaseParameters.class)
public interface RenderLayerMultiPhaseParametersAccessor {
   @Accessor("outlineMode")
   OutlineMode getOutlineMode();

   @Accessor("texture")
   TextureBase getTexture();
}
