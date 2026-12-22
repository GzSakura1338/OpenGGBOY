package me.ggboy.utils.player;

import com.mojang.authlib.GameProfile;
import java.awt.Color;
import java.util.UUID;
import me.ggboy.api.MinecraftAccess;
import me.ggboy.api.ducks.StaticPlayerAccess;
import me.ggboy.events.impl.Render3DEvent;
import me.ggboy.mixins.accessors.LimbAnimatorAccessor;
import me.ggboy.render.EntityModelRenderer;
import me.ggboy.render.RenderStyle;
import me.ggboy.utils.math.Stopwatch;
import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;
public class GhostPlayerEntity extends OtherClientPlayerEntity implements MinecraftAccess {
   public Vec3d vec = null;
   public Stopwatch stopwatch;

   public void renderFade(Render3DEvent event, boolean flag, Color color, boolean flag2, Color color2, float f) {
      EntityModelRenderer.renderModel(this, true, f, event.getTickDelta(), new RenderStyle(flag, color, flag2, color2, false));
      int i = 0;

      do {
         EntityModelRenderer.renderModel(this, true, f, event.getTickDelta(), new RenderStyle(false, color, flag2, color2, false));
      } while (++i < 5);
   }

   public void renderSolid(Render3DEvent event, boolean flag, Color color, boolean flag2, Color color2) {
      EntityModelRenderer.renderModel(this, true, 1.0F, event.getTickDelta(), new RenderStyle(flag, color, flag2, color2, false));
      int i = 0;

      do {
         EntityModelRenderer.renderModel(this, true, 1.0F, event.getTickDelta(), new RenderStyle(false, color, flag2, color2, false));
      } while (++i < 20);
   }

   public GhostPlayerEntity(PlayerEntity player) {
      super(mc.world, new GameProfile(UUID.randomUUID(), player.getName().getString()));
      ((StaticPlayerAccess)this).sydney$setStaticPlayerEntity(true);
      this.copyPositionAndRotation(player);
      this.prevYaw = this.getYaw();
      this.prevPitch = this.getPitch();
      this.headYaw = player.headYaw;
      this.prevHeadYaw = this.headYaw;
      this.bodyYaw = player.bodyYaw;
      this.prevBodyYaw = this.bodyYaw;
      this.setSneaking(player.isSneaking());
      this.limbAnimator.setSpeed(player.limbAnimator.getSpeed());
      ((LimbAnimatorAccessor)this.limbAnimator).setPos(player.limbAnimator.getPos());
      this.vec = player.getPos();
      this.setPose(player.getPose());
      this.stopwatch = new Stopwatch();
   }
}
