package me.ggboy.render;

import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import lombok.Generated;
import me.ggboy.GGBoyClient;
import me.ggboy.api.MinecraftAccess;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.Render2DEvent;
import me.ggboy.events.impl.Render3DEvent;
import me.ggboy.events.impl.Render3DLateEvent;
import me.ggboy.modules.core.Renders;
import me.ggboy.utils.math.RateCounter;
import me.ggboy.utils.world.TimedBlockPos;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
public class FadingBoxRenderer implements MinecraftAccess {
   private final RateCounter rateCounter = new RateCounter();
   private int recentCount;
   public CopyOnWriteArrayList<FadingBox> fadingBoxes = new CopyOnWriteArrayList<>();
   private TimedBlockPos timedBlockPos;
   private BlockPos pos = null;
   private Vec3d vec = null;
   private long lastUpdateMs = 0L;

   @EventHandler
   public void onRender3D(Render3DEvent event) {
      if (mc.player != null && mc.world != null && !this.fadingBoxes.isEmpty()) {
         Renders renders = (Renders)GGBoyClient.moduleManager.getModule(Renders.class);

         for (FadingBox fadingBox : this.fadingBoxes) {
            float f = fadingBox.getAlphaProgress();
            Box box = new Box(fadingBox.getPos());
            if (renders.mode.getValue().equals("Shrink")) {
               box = new Box(fadingBox.getPos()).contract(0.5).expand(MathHelper.clamp(f / 2.0, 0.0, 0.5));
            }

            if (Objects.equals("Fill".toUpperCase(), renders.renderMode.getValue().toUpperCase())
               || Objects.equals("Both".toUpperCase(), renders.renderMode.getValue().toUpperCase())) {
               RenderUtils.queueFilledBox(event.getMatrices(), box, renders.resolveRenderColor(renders.mode.getValue(), renders.fillColor.getColor(), f));
            }

            if (Objects.equals("Outline".toUpperCase(), renders.renderMode.getValue().toUpperCase())
               || Objects.equals("Both".toUpperCase(), renders.renderMode.getValue().toUpperCase())) {
               RenderUtils.queueBoxOutline(event.getMatrices(), box, renders.resolveRenderColor(renders.mode.getValue(), renders.outlineColor.getColor(), f));
            }
         }

         this.fadingBoxes.removeIf(arg -> arg.getAlphaProgress() <= 0.0F);
      }
   }

   @EventHandler
   public void onRenderFadingBoxes(Render3DEvent event) {
      if (mc.player != null && mc.world != null) {
         if (this.timedBlockPos == null || this.timedBlockPos.getPos() == null) {
            ;
         }
      }
   }

   public FadingBoxRenderer() {
      GGBoyClient.EVENT_BUS.subscribe(this);
   }

   @Generated
   public CopyOnWriteArrayList getFadingBoxes() {
      return this.fadingBoxes;
   }

   @EventHandler
   public void onRender3DLate(Render3DLateEvent event) {
      if (mc.player != null && mc.world != null) {
         if (this.timedBlockPos != null && this.timedBlockPos.getPos() != null) {
            if (this.timedBlockPos.getAge() == 1) {
               ;
            }
         }
      }
   }

   @EventHandler
   public void onRender2D(Render2DEvent event) {
      this.recentCount = this.rateCounter.getCount();
      this.rateCounter.record();
   }

   @Generated
   public int getRecentCount() {
      return this.recentCount;
   }

   public void onBreakPos(BlockPos pos) {
   }
}
