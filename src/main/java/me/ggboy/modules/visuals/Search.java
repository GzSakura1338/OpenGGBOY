package me.ggboy.modules.visuals;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.events.impl.Render3DEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.render.ColoredBox;
import me.ggboy.render.RenderUtils;
import me.ggboy.render.color.ColorUtil;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.BooleanVisibility;
import me.ggboy.settings.ColorSetting;
import me.ggboy.settings.ModeSetting;
import me.ggboy.settings.ModeVisibility;
import me.ggboy.settings.NumberSetting;
import me.ggboy.settings.RegistryKind;
import me.ggboy.settings.RegistryListSetting;
import me.ggboy.utils.math.MillisTimer;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.EntityPose;
import net.minecraft.util.Util;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.thread.NameableExecutor;
import net.minecraft.world.Heightmap.Type;
public class Search extends Module {
   public NumberSetting range = new NumberSetting("Range", "The range to render blocks at.", 100, 0, 200);
   public RegistryListSetting whitelist = new RegistryListSetting("Whitelist", "The list of whitelisted blocks.", RegistryKind.BLOCKS);
   public ModeSetting color = new ModeSetting("Color", "The color mode for the block render.", "Default", new String[]{"Default", "Custom"});
   public ModeSetting mode = new ModeSetting("Mode", "The rendering that will be applied to the blocks.", "Both", new String[]{"Fill", "Outline", "Both"});
   public ColorSetting fillColor = new ColorSetting(
      "FillColor", "The color that will be used for the fill rendering.", new ModeVisibility(this.mode, "Fill", "Both"), ColorUtil.getLightBlue40()
   );
   public ColorSetting outlineColor = new ColorSetting(
      "OutlineColor", "The color that will be used for the outline rendering.", new ModeVisibility(this.mode, "Outline", "Both"), ColorUtil.getLightBlue120()
   );
   public BooleanSetting tracer = new BooleanSetting("Tracer", "追踪线", false);
   public ColorSetting tracerColor = new ColorSetting(
      "TracerColor", "The color that will be used for the outline rendering.", new BooleanVisibility(this.tracer, true), ColorUtil.getLightBlue120()
   );
   private List<ColoredBox> coloredBoxes = new ArrayList<>();
   private final ExecutorService executor = Executors.newSingleThreadExecutor();
   private final MillisTimer millisTimer = new MillisTimer();
   private boolean scanTriggered;

   private java.awt.Color resolveBlockColor(Object obj, Object obj2) {
      if (((BlockState)obj).getBlock() == Blocks.NETHER_PORTAL) {
         return new java.awt.Color(100, 50, 255);
      } else if (((BlockState)obj).getBlock() == Blocks.DIAMOND_ORE) {
         return new java.awt.Color(70, 150, 255);
      } else if (((BlockState)obj).getBlock() == Blocks.DIAMOND_BLOCK) {
         return new java.awt.Color(70, 150, 255);
      } else if (((BlockState)obj).getBlock() == Blocks.GOLD_ORE) {
         return new java.awt.Color(255, 200, 70);
      } else if (((BlockState)obj).getBlock() == Blocks.GOLD_BLOCK) {
         return new java.awt.Color(255, 200, 70);
      } else if (((BlockState)obj).getBlock() == Blocks.EMERALD_ORE) {
         return new java.awt.Color(70, 255, 90);
      } else if (((BlockState)obj).getBlock() == Blocks.EMERALD_BLOCK) {
         return new java.awt.Color(70, 255, 90);
      } else if (((BlockState)obj).getBlock() == Blocks.REDSTONE_ORE) {
         return new java.awt.Color(250, 30, 30);
      } else if (((BlockState)obj).getBlock() == Blocks.REDSTONE_BLOCK) {
         return new java.awt.Color(250, 30, 30);
      } else if (((BlockState)obj).getBlock() == Blocks.LAPIS_ORE) {
         return new java.awt.Color(30, 50, 250);
      } else if (((BlockState)obj).getBlock() == Blocks.LAPIS_BLOCK) {
         return new java.awt.Color(30, 50, 250);
      } else if (((BlockState)obj).getBlock() == Blocks.IRON_ORE) {
         return new java.awt.Color(170, 150, 130);
      } else if (((BlockState)obj).getBlock() == Blocks.IRON_BLOCK) {
         return new java.awt.Color(170, 150, 130);
      } else if (((BlockState)obj).getBlock() == Blocks.COAL_ORE) {
         return new java.awt.Color(35, 35, 35);
      } else if (((BlockState)obj).getBlock() == Blocks.COAL_BLOCK) {
         return new java.awt.Color(35, 35, 35);
      } else {
         return ((BlockState)obj).getBlock() == Blocks.NETHERITE_BLOCK
            ? new java.awt.Color(140, 30, 15)
            : new java.awt.Color(((BlockState)obj).getMapColor(mc.world, (BlockPos)obj2).color);
      }
   }

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      if (!this.isOutOfWorld()) {
         if (this.millisTimer.hasElapsed(1000) && !this.scanTriggered) {
            CompletableFuture completableFuture = CompletableFuture.supplyAsync(
               () -> {
                  ArrayList list2 = new ArrayList();

                  for (int i = (int)(mc.player.getX() - this.range.getValue().floatValue());
                     i <= (int)(mc.player.getX() + this.range.getValue().floatValue());
                     i++
                  ) {
                     for (int j = (int)(mc.player.getZ() - this.range.getValue().floatValue());
                        j <= (int)(mc.player.getZ() + this.range.getValue().floatValue());
                        j++
                     ) {
                        for (int k = mc.world.getBottomY() + 1; k <= mc.world.getTopY(Type.WORLD_SURFACE, i, j); k++) {
                           BlockPos pos = new BlockPos(i, k, j);
                           BlockState state = mc.world.getBlockState(pos);
                           RegistryListSetting whitelist = this.whitelist;
                           Block block2 = state.getBlock();
                           if (whitelist.contains(block2)) {
                              Box box = mc.world.getBlockState(pos).getOutlineShape(mc.world, pos).getBoundingBox().offset(pos);
                              ColoredBox coloredBox = new ColoredBox(box, this.resolveBlockColor(state, pos));
                              ((List)list2).add(coloredBox);
                           }
                        }
                     }
                  }

                  return list2;
               },
               this.executor
            );
            Consumer consumer = arg -> {
               this.coloredBoxes = ((List<ColoredBox>) arg);
               this.scanTriggered = false;
            };
            NameableExecutor mainWorkerExecutor = Util.getMainWorkerExecutor();
            Consumer consumer2 = consumer;
            completableFuture.thenAcceptAsync(consumer2, mainWorkerExecutor);
            this.millisTimer.reset();
            this.scanTriggered = true;
         }
      }
   }

   @EventHandler
   public void onRender3D(Render3DEvent event) {
      if (!this.isOutOfWorld() && !this.coloredBoxes.isEmpty()) {
         for (ColoredBox coloredBox : this.coloredBoxes) {
            java.awt.Color color;
            label35: {
               java.awt.Color color2 = this.color.getValue().equals("Default")
                  ? ColorUtil.withAlpha(coloredBox.color, this.fillColor.getAlpha())
                  : this.fillColor.getColor();
               String value = this.color.getValue();
               color = Objects.equals("Default", value) ? ColorUtil.withAlpha(coloredBox.color, this.outlineColor.getAlpha()) : this.outlineColor.getColor();
               if (!Objects.equals("Fill".toUpperCase(), this.mode.getValue().toUpperCase())) {
                  value = this.mode.getValue();
                  if (!Objects.equals("Both".toUpperCase(), value.toUpperCase())) {
                     break label35;
                  }
               }

               RenderUtils.queueFilledBox(event.getMatrices(), coloredBox.box, color2);
            }

            if (Objects.equals("Outline".toUpperCase(), this.mode.getValue().toUpperCase())
               || Objects.equals("Both".toUpperCase(), this.mode.getValue().toUpperCase())) {
               RenderUtils.queueBoxOutline(event.getMatrices(), coloredBox.box, color);
            }

            if (this.tracer.getValue()) {
               double d = mc.player.prevX + (mc.player.getX() - mc.player.prevX) * getTickDelta();
               ClientPlayerEntity player = mc.player;
               EntityPose pose = mc.player.getPose();
               double d2 = player.getEyeHeight(pose) + mc.player.prevY + (mc.player.getY() - mc.player.prevY) * getTickDelta();
               double d3 = mc.player.prevZ + (mc.player.getZ() - mc.player.prevZ) * getTickDelta();
               Vec3d vec = new Vec3d(0.0, 0.0, 75.0)
                  .rotateX(-((float)Math.toRadians(mc.gameRenderer.getCamera().getPitch())))
                  .rotateY(-((float)Math.toRadians(mc.gameRenderer.getCamera().getYaw())))
                  .add(d, d2, d3);
               int i = 0;
               RenderUtils.queueLine(event.getMatrices(), vec, coloredBox.box.getCenter(), this.tracerColor.getColor());
               i++;

               while (true) {
                  RenderUtils.queueLine(event.getMatrices(), vec, coloredBox.box.getCenter(), this.tracerColor.getColor());
                  if (++i < 5) {
                     continue;
                  }
               }
            }
         }
      }
   }

   @Override
   public String getSuffix() {
      return this.whitelist.getEntries().size() + "";
   }

   @Override
   public void onEnable() {
      this.coloredBoxes.clear();
      this.scanTriggered = false;
   }

   public Search() {
      super("Search", "Renders ESP on selected blocks.", ModuleCategory.VISUALS);
      String s = "方块搜索";
      this.setDescription(s);
   }
}
