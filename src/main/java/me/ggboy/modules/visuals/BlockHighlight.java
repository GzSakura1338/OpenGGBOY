package me.ggboy.modules.visuals;

import java.util.Objects;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.Render3DEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.render.RenderUtils;
import me.ggboy.render.anim.AnimationUtils;
import me.ggboy.render.anim.Easing;
import me.ggboy.render.color.ColorUtil;
import me.ggboy.settings.ColorSetting;
import me.ggboy.settings.ModeSetting;
import me.ggboy.settings.ModeVisibility;
import me.ggboy.settings.NumberSetting;
import me.ggboy.utils.math.MathUtils;
import me.ggboy.utils.world.WorldUtils;
import net.minecraft.block.BlockState;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
public class BlockHighlight extends Module {
   public ModeSetting animation = new ModeSetting("Animation", "The animation that will be applied to the rendering.", "Static", new String[]{"Static", "Slide"});
   public ModeSetting mode = new ModeSetting(
      "Mode", "The rendering that will be applied to the target block.", "Outline", new String[]{"None", "Fill", "Outline", "Both"}
   );
   public NumberSetting smoothness = new NumberSetting("Smoothness", "The smoothness for the slide while target block is changing.", 1, 0, 20);
   public ColorSetting fillColor = new ColorSetting(
      "FillColor", "The color that will be used for the fill rendering.", new ModeVisibility(this.mode, "Fill", "Both"), ColorUtil.getLightBlue40()
   );
   public ColorSetting outlineColor = new ColorSetting(
      "OutlineColor", "The color that will be used for the outline rendering.", new ModeVisibility(this.mode, "Outline", "Both"), ColorUtil.getLightBlue120()
   );
   private BlockPos pos = null;
   private Vec3d vec = null;
   private long lastChangeTime = 0L;

   @EventHandler
   public void onRender3D(Render3DEvent event) {
      if (mc.player != null && mc.world != null) {
         if (!Objects.equals("None".toUpperCase(), this.mode.getValue().toUpperCase())) {
            if (mc.crosshairTarget instanceof BlockHitResult hitResult) {
               BlockPos blockPos = hitResult.getBlockPos();
               if (this.animation.getValue().equals("Slide") && blockPos != null) {
                  if (this.vec == null) {
                     this.vec = MathUtils.toVec3d(blockPos);
                  }

                  if (!WorldUtils.isSameBlockPos(blockPos, this.pos)) {
                     this.lastChangeTime = System.currentTimeMillis();
                     this.pos = blockPos;
                  }
               }

               Vec3d vec = MathUtils.toVec3d(blockPos);
               if (Objects.equals("Slide".toUpperCase(), this.animation.getValue().toUpperCase()) && this.vec != null) {
                  float f = AnimationUtils.ease(
                     AnimationUtils.getProgress(this.lastChangeTime, (int)(Math.pow(this.smoothness.getValue().doubleValue(), 1.4) * 1000.0)), Easing.EASE_OUT_QUART
                  );
                  this.vec = this.vec.add(MathUtils.scale(MathUtils.toVec3d(blockPos).subtract(this.vec), f));
                  vec = this.vec;
               }

               BlockState state = mc.world.getBlockState(blockPos);
               if (!state.isAir() && mc.world.getWorldBorder().contains(blockPos)) {
                  VoxelShape voxelShape = state.getOutlineShape(mc.world, blockPos);
                  if (!voxelShape.isEmpty()) {
                     if (Objects.equals("Fill".toUpperCase(), this.mode.getValue().toUpperCase())
                        || Objects.equals("Both".toUpperCase(), this.mode.getValue().toUpperCase())) {
                        RenderUtils.queueFilledBox(event.getMatrices(), voxelShape.getBoundingBox().offset(vec), this.fillColor.getColor());
                     }

                     if (Objects.equals("Outline".toUpperCase(), this.mode.getValue().toUpperCase())
                        || Objects.equals("Both".toUpperCase(), this.mode.getValue().toUpperCase())) {
                        RenderUtils.queueBoxOutline(event.getMatrices(), voxelShape.getBoundingBox().offset(vec), this.outlineColor.getColor());
                     }
                  }
               }
            }
         }
      }
   }

   public BlockHighlight() {
      super("BlockHighlight", "Replaces the default Minecraft block highlight with a more customizable one.", ModuleCategory.VISUALS);
      this.setDescription("高亮视角方块");
   }

   @Override
   public String getSuffix() {
      return this.mode.getValue();
   }
}
