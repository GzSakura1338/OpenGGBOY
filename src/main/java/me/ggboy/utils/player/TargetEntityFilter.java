package me.ggboy.utils.player;

import me.ggboy.GGBoyClient;
import me.ggboy.api.MinecraftAccess;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
public class TargetEntityFilter implements MinecraftAccess {
   public static boolean isValidTarget(Entity entity) {
      return entity != null
         && entity.isAlive()
         && !entity.equals(mc.player)
         && !(entity instanceof PlayerEntity arg && GGBoyClient.friendManager.isFriend(arg.getName().getString()));
   }
}
