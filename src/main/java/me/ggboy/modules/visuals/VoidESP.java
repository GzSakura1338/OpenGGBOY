package me.ggboy.modules.visuals;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.events.impl.Render3DEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.render.RenderUtils;
import me.ggboy.render.color.ColorUtil;
import me.ggboy.render.color.ColorValue;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.ColorSetting;
import me.ggboy.settings.GroupExpandedVisibility;
import me.ggboy.settings.GroupSetting;
import me.ggboy.settings.ModeSetting;
import me.ggboy.settings.ModeVisibility;
import me.ggboy.settings.NumberSetting;
import net.minecraft.block.Blocks;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
public class VoidESP extends Module {
   public NumberSetting range = new NumberSetting("Range", "The maximum range at which void blocks will be rendered.", 10, 1, 50);
   public BooleanSetting asynchronous = new BooleanSetting("Asynchronous", "Performs calculations on separate threads.", true);
   public GroupSetting fill = new GroupSetting("Fill", "The category for settings related to fill rendering.");
   public ModeSetting fill2 = new ModeSetting(
      "Fill", "Mode", "The mode for the fill rendering on the void blocks.", new GroupExpandedVisibility(this.fill), "Normal", new String[]{"None", "Normal", "Gradient"}
   );
   public NumberSetting fillHeight = new NumberSetting(
      "FillHeight", "Height", "The height of the fill rendering on the void blocks.", new ModeVisibility(this.fill2, "Normal", "Gradient"), 1.0, 0.0, 2.0
   );
   public ColorSetting fillColor = new ColorSetting(
      "FillColor",
      "Color",
      "The color for the fill rendering on the void blocks.",
      new ModeVisibility(this.fill2, "Normal", "Gradient"),
      new ColorValue(new java.awt.Color(255, 0, 0, ColorUtil.getLightBlue40().getColor().getAlpha()), false, false)
   );
   public GroupSetting outline = new GroupSetting("Outline", "The category for settings related to outline rendering.");
   public ModeSetting outline2 = new ModeSetting(
      "Outline",
      "Mode",
      "The mode for the outline rendering on the void blocks.",
      new GroupExpandedVisibility(this.outline),
      "Normal",
      new String[]{"None", "Normal", "Gradient"}
   );
   public NumberSetting outlineHeight = new NumberSetting(
      "OutlineHeight", "Height", "The height of the outline rendering on the void blocks.", new ModeVisibility(this.outline2, "Normal", "Gradient"), 1.0, 0.0, 2.0
   );
   public ColorSetting outlineColor = new ColorSetting(
      "OutlineColor",
      "Color",
      "The color for the outline rendering on the void blocks.",
      new ModeVisibility(this.outline2, "Normal", "Gradient"),
      new ColorValue(new java.awt.Color(255, 0, 0, ColorUtil.getLightBlue120().getColor().getAlpha()), false, false)
   );
   private final ExecutorService executor = Executors.newSingleThreadExecutor();
   private final List<BlockPos> positions = Collections.synchronizedList(new ArrayList());

   public VoidESP() {
      super("VoidESP", "Highlights any non-bedrock blocks that can drop you into the void.", ModuleCategory.VISUALS);
      this.setDescription("虚空ESP");
   }

   @EventHandler
   public void onRender3D(Render3DEvent event) {
      if (mc.world != null) {
         synchronized (this.positions) {
            boolean flag = this.positions.isEmpty();
            if (!flag) {
               Iterator iterator = this.positions.iterator();
               Iterator iterator2 = iterator;

               while (true) {
                  flag = iterator2.hasNext();
                  if (!flag) {
                     break;
                  }

                  BlockPos pos = (BlockPos)iterator2.next();
                  Box box = new Box(pos);
                  Box box2 = new Box(box.minX, box.minY, box.minZ, box.maxX, box.minY + this.fillHeight.getValue().doubleValue(), box.maxZ);
                  Box box3 = new Box(box.minX, box.minY, box.minZ, box.maxX, box.minY + this.outlineHeight.getValue().doubleValue(), box.maxZ);
                  flag = Objects.equals("Normal".toUpperCase(), this.fill2.getValue().toUpperCase());
                  if (flag) {
                     RenderUtils.queueFilledBox(event.getMatrices(), box2, this.fillColor.getColor());
                  }

                  if (Objects.equals("Gradient".toUpperCase(), this.fill2.getValue().toUpperCase())) {
                     MatrixStack matrices = event.getMatrices();
                     float f;
                     int i = (f = this.fillHeight.getValue().floatValue() - 0.0F) == 0.0F ? 0 : (f < 0.0F ? -1 : 1);
                     MatrixStack matrices2 = matrices;
                     Box box4;
                     java.awt.Color color2;
                     MatrixStack matrices3;
                     if (i < 0) {
                        color2 = this.fillColor.getColor();
                        box4 = box2;
                        matrices3 = matrices2;
                     } else {
                        color2 = new java.awt.Color(0, 0, 0, 0);
                        box4 = box2;
                        matrices3 = matrices2;
                     }

                     float f2;
                     i = (f2 = this.fillHeight.getValue().floatValue() - 0.0F) == 0.0F ? 0 : (f2 < 0.0F ? -1 : 1);
                     java.awt.Color color3;
                     MatrixStack matrices4;
                     if (i < 0) {
                        color3 = new java.awt.Color(0, 0, 0, 0);
                        matrices4 = matrices3;
                     } else {
                        color3 = this.fillColor.getColor();
                        matrices4 = matrices3;
                     }

                     RenderUtils.queueFilledBox(matrices4, box4, color2, color3);
                  }

                  flag = Objects.equals("Normal".toUpperCase(), this.outline2.getValue().toUpperCase());
                  if (flag) {
                     RenderUtils.queueBoxOutline(event.getMatrices(), box3, this.outlineColor.getColor());
                  }

                  if (Objects.equals("Gradient".toUpperCase(), this.outline2.getValue().toUpperCase())) {
                     MatrixStack matrices5 = event.getMatrices();
                     float f3;
                     int i2 = (f3 = this.outlineHeight.getValue().floatValue() - 0.0F) == 0.0F ? 0 : (f3 < 0.0F ? -1 : 1);
                     MatrixStack matrices6 = matrices5;
                     Box box5;
                     MatrixStack matrices7;
                     java.awt.Color color4;
                     if (i2 < 0) {
                        color4 = this.outlineColor.getColor();
                        box5 = box3;
                        matrices7 = matrices6;
                     } else {
                        color4 = new java.awt.Color(0, 0, 0, 0);
                        box5 = box3;
                        matrices7 = matrices6;
                     }

                     float f4 = this.outlineHeight.getValue().floatValue();
                     float f5;
                     i2 = (f5 = f4 - 0.0F) == 0.0F ? 0 : (f5 < 0.0F ? -1 : 1);
                     MatrixStack matrices8;
                     java.awt.Color color5;
                     if (i2 < 0) {
                        color5 = new java.awt.Color(0, 0, 0, 0);
                        matrices8 = matrices7;
                     } else {
                        color5 = this.outlineColor.getColor();
                        matrices8 = matrices7;
                     }

                     RenderUtils.queueBoxOutline(matrices8, box5, color4, color5);
                  }
               }
            }
         }
      }
   }

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      if (mc.player != null && mc.world != null) {
         Runnable task = () -> {
            ArrayList list = new ArrayList();

            for (int i = (int)(mc.player.getX() - this.range.getValue().intValue());
               i < mc.player.getX() + this.range.getValue().intValue();
               i++
            ) {
               for (int j = (int)(mc.player.getZ() - this.range.getValue().intValue());
                  j < mc.player.getZ() + this.range.getValue().intValue();
                  j++
               ) {
                  BlockPos pos = BlockPos.ofFloored(i, mc.world.getBottomY(), j);
                  if (mc.world.getBlockState(pos).getBlock() != Blocks.BEDROCK && mc.world.getWorldBorder().contains(pos)) {
                     list.add(pos);
                  }
               }
            }

            synchronized (this.positions) {
               this.positions.clear();
               this.positions.addAll(list);
            }
         };
         if (this.asynchronous.getValue()) {
            this.executor.submit(task);
         } else {
            task.run();
         }
      }
   }

   @Override
   public String getSuffix() {
      return String.valueOf(this.positions.size());
   }
}
