package me.ggboy.mixins.accessors;

import net.minecraft.client.world.ClientChunkManager.ClientChunkMap;
import net.minecraft.client.world.ClientChunkManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
@Mixin(ClientChunkManager.class)
public interface ClientChunkManagerAccessor {
   @Accessor("chunks")
   ClientChunkMap getChunks();
}
