package me.ggboy.api.ducks;

import me.ggboy.utils.player.EntityInteractionType;
import net.minecraft.entity.Entity;
public interface InteractEntityPacketAccess {
   EntityInteractionType getType();

   Entity getEntity();
}
