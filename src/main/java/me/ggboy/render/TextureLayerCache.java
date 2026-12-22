package me.ggboy.render;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import me.ggboy.mixins.accessors.RenderPhaseTextureBaseAccessor;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderPhase.TextureBase;
import net.minecraft.client.render.RenderPhase;
import net.minecraft.util.Identifier;
public class TextureLayerCache implements Function {
   private final Map<Object, RenderLayer> map;
   public final Function delegate;

   public Object apply(Object obj) {
      return this.getWrappedRenderLayer((TextureBase)obj);
   }

   public TextureLayerCache(OutlineRenderer outlineRenderer, Function function) {
      this.delegate = function;
      this.map = new HashMap();
   }

    public RenderLayer getWrappedRenderLayer(RenderPhase.TextureBase textureBase) {
        return this.map.computeIfAbsent(((RenderPhaseTextureBaseAccessor)((Object)textureBase)).invokeGetId().get(), identifier -> (RenderLayer)this.delegate.apply(textureBase));
    }
}
