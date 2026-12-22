package me.ggboy.render;

import me.ggboy.GGBoyClient;
import me.ggboy.api.MinecraftAccess;
import me.ggboy.api.ducks.PlayerEntityRendererAccess;
import me.ggboy.modules.visuals.NoInterpolation;
import net.minecraft.client.render.entity.EndCrystalEntityRenderer;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.state.EndCrystalEntityRenderState;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
public class EntityModelRenderer implements MinecraftAccess {
   public static RenderStyle renderStyle;
   public static Matrix4f matrix;
   public static Vec3d vec;
   public static Vec3d cameraPos;

   public static void renderModel(Entity entity, boolean flag, float f, float f2, RenderStyle renderStyle2) {
      renderStyle = renderStyle2;
      cameraPos = mc.gameRenderer.getCamera().getPos();
      if (!((NoInterpolation)GGBoyClient.moduleManager.getModule(NoInterpolation.class)).isEnabled()) {
         vec = new Vec3d(
            MathHelper.lerp((double)f2, entity.lastRenderX, entity.getX()),
            MathHelper.lerp((double)f2, entity.lastRenderY, entity.getY()),
            MathHelper.lerp((double)f2, entity.lastRenderZ, entity.getZ())
         );
      } else {
         vec = new Vec3d(entity.getX(), entity.getY(), entity.getZ());
      }

      EntityRenderer entityRenderer = mc.getEntityRenderDispatcher().getRenderer(entity);
      EntityRenderState entityRenderState = entityRenderer.getAndUpdateRenderState(entity, f2);
      MatrixStack matrices = new MatrixStack();
      matrix = matrices.peek().getPositionMatrix();
      matrices.push();
      matrices.scale(f, f, f);
      if (entity instanceof PlayerEntity && entity.getPose() == EntityPose.SWIMMING) {
         Direction horizontalFacing = entity.getHorizontalFacing();
         float f3 = (1.0F - f) * 1.3F * f;
         matrices.translate(-horizontalFacing.getOffsetX() * f3, 0.0F, -horizontalFacing.getOffsetZ() * f3);
      }

      if (entityRenderer instanceof LivingEntityRenderer && entityRenderState instanceof LivingEntityRenderState livingEntityRenderState) {
         ((PlayerEntityRendererAccess)entityRenderer).sydney$render(livingEntityRenderState, matrices, ModelOutlineVertexProvider.modelOutlineVertexProvider, 15);
      }

      if (entityRenderer instanceof EndCrystalEntityRenderer arg && entityRenderState instanceof EndCrystalEntityRenderState endCrystalEntityRenderState) {
         arg.render(endCrystalEntityRenderState, matrices, ModelOutlineVertexProvider.modelOutlineVertexProvider, 15);
      }

      matrices.push();
   }

   public static void renderEntityModel(Entity entity, float f, float f2, RenderStyle renderStyle2) {
      renderModel(entity, false, f, f2, renderStyle2);
   }
}
