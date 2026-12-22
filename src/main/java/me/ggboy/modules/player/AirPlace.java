package me.ggboy.modules.player;

import java.util.Objects;
import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.events.impl.Render3DEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.modules.visuals.BlockHighlight;
import me.ggboy.render.RenderUtils;
import me.ggboy.utils.world.WorldUtils;
import net.minecraft.block.Blocks;
import net.minecraft.item.BlockItem;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
public class AirPlace extends Module {
   private HitResult hitResult;

   public AirPlace() {
      super("AirPlace", "Lets you place blocks in the air in servers that allow it.", ModuleCategory.PLAYER);
      this.setDescription("空中放置");
   }

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      if (!this.isOutOfWorld()) {
         this.hitResult = mc.getCameraEntity().raycast(mc.player.getBlockInteractionRange(), 0.0F, false);
         if (this.hitResult instanceof BlockHitResult arg && mc.player.getMainHandStack().getItem() instanceof BlockItem) {
            if (mc.options.useKey.isPressed() && mc.world.getBlockState(arg.getBlockPos()).getBlock().equals(Blocks.AIR)) {
               WorldUtils.interactBlockNoSwing(arg.getBlockPos(), WorldUtils.findPlaceDirectionVisible(arg.getBlockPos(), false), Hand.MAIN_HAND, false, false);
            }
         }
      }
   }

   @EventHandler
   public void onRender3D(Render3DEvent event) {
      if (!this.isOutOfWorld()) {
         BlockHighlight blockHighlight = (BlockHighlight)GGBoyClient.moduleManager.getModule(BlockHighlight.class);
         if (blockHighlight.isEnabled() && this.hitResult instanceof BlockHitResult arg && mc.player.getMainHandStack().getItem() instanceof BlockItem) {
            if (mc.world.getBlockState(arg.getBlockPos()).getBlock().equals(Blocks.AIR)) {
               Box box = new Box(arg.getBlockPos());
               if (Objects.equals("Fill".toUpperCase(), blockHighlight.mode.getValue().toUpperCase())
                  || Objects.equals("Both".toUpperCase(), blockHighlight.mode.getValue().toUpperCase())) {
                  RenderUtils.queueFilledBox(event.getMatrices(), box, blockHighlight.fillColor.getColor());
               }

               if (Objects.equals("Outline".toUpperCase(), blockHighlight.mode.getValue().toUpperCase())
                  || Objects.equals("Both".toUpperCase(), blockHighlight.mode.getValue().toUpperCase())) {
                  RenderUtils.queueBoxOutline(event.getMatrices(), box, blockHighlight.outlineColor.getColor());
               }
            }
         }
      }
   }
}
