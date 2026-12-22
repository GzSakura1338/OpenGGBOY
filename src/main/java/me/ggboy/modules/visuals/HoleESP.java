package me.ggboy.modules.visuals;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Stream;
import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.events.impl.Render3DEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.modules.modes.HoleEspMode;
import me.ggboy.render.RenderUtils;
import me.ggboy.render.anim.AnimationUtils;
import me.ggboy.render.anim.Easing;
import me.ggboy.render.color.ColorUtil;
import me.ggboy.render.color.ColorValue;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.BooleanVisibility;
import me.ggboy.settings.ColorSetting;
import me.ggboy.settings.GroupExpandedVisibility;
import me.ggboy.settings.GroupSetting;
import me.ggboy.settings.ModeSetting;
import me.ggboy.settings.ModeVisibility;
import me.ggboy.settings.NumberSetting;
import me.ggboy.utils.world.Hole;
import me.ggboy.utils.world.HoleUtils;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
public class HoleESP extends Module {
   public ModeSetting mode = new ModeSetting(
      "Mode", "坑模式", HoleEspMode.Normal.name(), (String[])Arrays.stream(HoleEspMode.values()).map(Enum::name).toArray(String[]::new)
   );
   public NumberSetting range = new NumberSetting("Range", "The maximum range at which holes will be rendered.", 10, 1, 50);
   public BooleanSetting asynchronous = new BooleanSetting("Asynchronous", "Performs calculations on separate threads.", true);
   public BooleanSetting doubleHoles = new BooleanSetting(
      "DoubleHoles", "Whether or not to render the ESP on double holes.", new ModeVisibility(this.mode, HoleEspMode.Normal.name()), true
   );
   public BooleanSetting quadHoles = new BooleanSetting(
      "QuadHoles", "Whether or not to render the ESP on quad holes.", new ModeVisibility(this.mode, HoleEspMode.Normal.name()), true
   );
   public BooleanSetting fade = new BooleanSetting(
      "Fade", "Fades the holes in and out based on your distance to them.", new ModeVisibility(this.mode, HoleEspMode.Normal.name()), false
   );
   public ModeSetting fill = new ModeSetting(
      "Fill",
      "The mode for the fill rendering on the hole boxes.",
      new ModeVisibility(this.mode, HoleEspMode.Normal.name()),
      "Normal",
      new String[]{"None", "Normal", "Gradient"}
   );
   public NumberSetting fillHeight = new NumberSetting(
      "FillHeight", "The height of the fill rendering on the holes.", new ModeVisibility(this.fill, "Normal", "Gradient"), 1.0, -2.0, 2.0
   );
   public ModeSetting outline = new ModeSetting(
      "Outline",
      "The mode for the outline rendering on the hole boxes.",
      new ModeVisibility(this.mode, HoleEspMode.Normal.name()),
      "Normal",
      new String[]{"None", "Normal", "Gradient"}
   );
   public NumberSetting outlineHeight = new NumberSetting(
      "OutlineHeight", "The height of the outline rendering on the holes.", new ModeVisibility(this.outline, "Normal", "Gradient"), 1.0, -2.0, 2.0
   );
   public GroupSetting bedrock = new GroupSetting(
      "Bedrock", "The category that contains the settings for coloring of bedrock holes.", new ModeVisibility(this.mode, HoleEspMode.Normal.name())
   );
   public ColorSetting bedrockFillColor = new ColorSetting(
      "BedrockFillColor",
      "Fill",
      "The color for the fill rendering on bedrock holes.",
      new GroupExpandedVisibility(this.bedrock),
      new ColorValue(new java.awt.Color(0, 255, 0, ColorUtil.getLightBlue40().getColor().getAlpha()), false, false)
   );
   public ColorSetting bedrockOutlineColor = new ColorSetting(
      "BedrockOutlineColor",
      "Outline",
      "The color for the outline rendering on bedrock holes.",
      new GroupExpandedVisibility(this.bedrock),
      new ColorValue(new java.awt.Color(0, 255, 0, ColorUtil.getLightBlue120().getColor().getAlpha()), false, false)
   );
   public GroupSetting mixed = new GroupSetting(
      "Mixed", "The category that contains the settings for coloring of mixed holes.", new ModeVisibility(this.mode, HoleEspMode.Normal.name())
   );
   public ColorSetting mixedFillColor = new ColorSetting(
      "MixedFillColor",
      "Fill",
      "The color for the fill rendering on mixed holes.",
      new GroupExpandedVisibility(this.mixed),
      new ColorValue(new java.awt.Color(255, 255, 0, ColorUtil.getLightBlue40().getColor().getAlpha()), false, false)
   );
   public ColorSetting mixedOutlineColor = new ColorSetting(
      "MixedOutlineColor",
      "Outline",
      "The color for the outline rendering on mixed holes.",
      new GroupExpandedVisibility(this.mixed),
      new ColorValue(new java.awt.Color(255, 255, 0, ColorUtil.getLightBlue120().getColor().getAlpha()), false, false)
   );
   public GroupSetting obsidian = new GroupSetting(
      "Obsidian", "The category that contains the settings for coloring of obsidian holes.", new ModeVisibility(this.mode, HoleEspMode.Normal.name())
   );
   public ColorSetting obsidianFillColor = new ColorSetting(
      "ObsidianFillColor",
      "Fill",
      "The color for the fill rendering on obsidian holes.",
      new GroupExpandedVisibility(this.obsidian),
      new ColorValue(new java.awt.Color(255, 0, 0, ColorUtil.getLightBlue40().getColor().getAlpha()), false, false)
   );
   public ColorSetting obsidianOutlineColor = new ColorSetting(
      "ObsidianOutlineColor",
      "Outline",
      "The color for the outline rendering on obsidian holes.",
      new GroupExpandedVisibility(this.obsidian),
      new ColorValue(new java.awt.Color(255, 0, 0, ColorUtil.getLightBlue120().getColor().getAlpha()), false, false)
   );
   public BooleanSetting holeRender = new BooleanSetting("HoleRender", "渲染洞口", new ModeVisibility(this.mode, HoleEspMode.PhaseHole.name()), true);
   public NumberSetting holeHeight = new NumberSetting("HoleHeight", "渲染高度", new BooleanVisibility(this.holeRender, true), 0.0F, 0.0F, 1.0F);
   public ColorSetting holeFillColor = new ColorSetting(
      "HoleFillColor",
      "Fill",
      "The color for the fill rendering on obsidian holes.",
      new BooleanVisibility(this.holeRender, true),
      new ColorValue(new java.awt.Color(255, 0, 0, ColorUtil.getLightBlue40().getColor().getAlpha()), false, false)
   );
   public ColorSetting holeOutlineColor = new ColorSetting(
      "HoleOutlineColor",
      "Outline",
      "The color for the outline rendering on obsidian holes.",
      new BooleanVisibility(this.holeRender, true),
      new ColorValue(new java.awt.Color(255, 0, 0, ColorUtil.getLightBlue120().getColor().getAlpha()), false, false)
   );
   public BooleanSetting closeRender = new BooleanSetting("CloseRender", "渲染离你最近的穿墙点位", new ModeVisibility(this.mode, HoleEspMode.PhaseHole.name()), true);
   public ColorSetting closeColor = new ColorSetting(
      "CloseColor",
      "",
      new BooleanVisibility(this.closeRender, true),
      new ColorValue(new java.awt.Color(255, 0, 0, ColorUtil.getLightBlue120().getColor().getAlpha()), false, false)
   );
   private final ExecutorService executor = Executors.newSingleThreadExecutor();
   private final List<Hole> holes = Collections.synchronizedList(new ArrayList());
   private Hole hole;
   private float wavePhase = 0.0F;
   private boolean waveIncreasing = true;

   @EventHandler
   public void onRender3D(Render3DEvent event) {
      if (mc.world != null) {
         synchronized (this.holes) {
            boolean flag = this.holes.isEmpty();
            if (!flag) {
               flag = Objects.equals(HoleEspMode.Normal.name(), this.mode.getValue());
               if (flag) {
                  Iterator iterator = this.holes.iterator();
                  Iterator iterator2 = iterator;

                  while (true) {
                     flag = iterator2.hasNext();
                     if (!flag) {
                        break;
                     }

                     Hole hole = (Hole)iterator2.next();
                     Box box = new Box(
                        hole.box().minX,
                        hole.box().minY,
                        hole.box().minZ,
                        hole.box().maxX,
                        hole.box().minY + this.fillHeight.getValue().doubleValue(),
                        hole.box().maxZ
                     );
                     Box box2 = new Box(
                        hole.box().minX,
                        hole.box().minY,
                        hole.box().minZ,
                        hole.box().maxX,
                        hole.box().minY + this.outlineHeight.getValue().doubleValue(),
                        hole.box().maxZ
                     );
                     if (Objects.equals("Normal".toUpperCase(), this.fill.getValue().toUpperCase())) {
                        RenderUtils.queueFilledBox(event.getMatrices(), box, this.getHoleFillColor(hole));
                     }

                     String value = this.fill.getValue();
                     flag = Objects.equals("Gradient".toUpperCase(), value.toUpperCase());
                     if (flag) {
                        MatrixStack matrices = event.getMatrices();
                        float f = this.fillHeight.getValue().floatValue();
                        MatrixStack matrices2 = matrices;
                        float f2;
                        int i = (f2 = f - 0.0F) == 0.0F ? 0 : (f2 < 0.0F ? -1 : 1);
                        Box box3;
                        java.awt.Color color2;
                        MatrixStack matrices3;
                        if (i < 0) {
                           color2 = this.getHoleFillColor(hole);
                           box3 = box;
                           matrices3 = matrices2;
                        } else {
                           color2 = new java.awt.Color(0, 0, 0, 0);
                           box3 = box;
                           matrices3 = matrices2;
                        }

                        float f3;
                        i = (f3 = this.fillHeight.getValue().floatValue() - 0.0F) == 0.0F ? 0 : (f3 < 0.0F ? -1 : 1);
                        java.awt.Color color3;
                        MatrixStack matrices4;
                        if (i < 0) {
                           color3 = new java.awt.Color(0, 0, 0, 0);
                           matrices4 = matrices3;
                        } else {
                           color3 = this.getHoleFillColor(hole);
                           matrices4 = matrices3;
                        }

                        RenderUtils.queueFilledBox(matrices4, box3, color2, color3);
                     }

                     flag = Objects.equals("Normal".toUpperCase(), this.outline.getValue().toUpperCase());
                     if (flag) {
                        RenderUtils.queueBoxOutline(event.getMatrices(), box2, this.getHoleOutlineColor(hole));
                     }

                     flag = Objects.equals("Gradient".toUpperCase(), this.outline.getValue().toUpperCase());
                     if (flag) {
                        MatrixStack matrices5 = event.getMatrices();
                        float f4 = this.outlineHeight.getValue().floatValue();
                        MatrixStack matrices6 = matrices5;
                        float f5;
                        int i2 = (f5 = f4 - 0.0F) == 0.0F ? 0 : (f5 < 0.0F ? -1 : 1);
                        Box box4;
                        MatrixStack matrices7;
                        java.awt.Color color4;
                        if (i2 < 0) {
                           color4 = this.getHoleOutlineColor(hole);
                           box4 = box2;
                           matrices7 = matrices6;
                        } else {
                           color4 = new java.awt.Color(0, 0, 0, 0);
                           box4 = box2;
                           matrices7 = matrices6;
                        }

                        float f6 = this.outlineHeight.getValue().floatValue();
                        float f7;
                        i2 = (f7 = f6 - 0.0F) == 0.0F ? 0 : (f7 < 0.0F ? -1 : 1);
                        MatrixStack matrices8;
                        java.awt.Color color5;
                        if (i2 < 0) {
                           color5 = new java.awt.Color(0, 0, 0, 0);
                           matrices8 = matrices7;
                        } else {
                           color5 = this.getHoleOutlineColor(hole);
                           matrices8 = matrices7;
                        }

                        RenderUtils.queueBoxOutline(matrices8, box4, color4, color5);
                     }
                  }
               } else {
                  flag = Objects.equals(HoleEspMode.PhaseHole.name(), this.mode.getValue());
                  if (flag) {
                     flag = this.holeRender.getValue();
                     if (flag) {
                        Iterator iterator3 = this.holes.iterator();

                        while (iterator3.hasNext()) {
                           Hole hole2 = (Hole)iterator3.next();
                           Box box5 = new Box(
                              hole2.box().minX,
                              hole2.box().minY,
                              hole2.box().minZ,
                              hole2.box().maxX,
                              hole2.box().minY + this.holeHeight.getValue().doubleValue(),
                              hole2.box().maxZ
                           );
                           Box box6 = new Box(
                              hole2.box().minX,
                              hole2.box().minY,
                              hole2.box().minZ,
                              hole2.box().maxX,
                              hole2.box().minY + this.holeHeight.getValue().doubleValue(),
                              hole2.box().maxZ
                           );
                           RenderUtils.queueFilledBox(event.getMatrices(), box5, this.holeFillColor.getColor());
                           RenderUtils.queueBoxOutline(event.getMatrices(), box6, this.holeOutlineColor.getColor());
                        }
                     }
                  }
               }

               if (this.mode.getValue().equals(HoleEspMode.PhaseHole.name())) {
                  flag = this.closeRender.getValue();
                  if (flag) {
                     Stream stream = this.holes.stream();
                     Comparator comparator = Comparator.comparing(
                        arg -> mc.player.squaredDistanceTo(((Hole) arg).box().getCenter().x, ((Hole) arg).box().getCenter().y, ((Hole) arg).box().getCenter().z)
                     );
                     Hole first = (Hole)stream.sorted(comparator).toList().getFirst();
                     if (first != null) {
                        label99: {
                           first = this.hole;
                           if (first != null) {
                              flag = this.hole.equals(first);
                              if (flag) {
                                 flag = this.hole.equals(first);
                                 if (flag) {
                                    float f8 = this.wavePhase;
                                    if (f8 > 1.0F) {
                                       flag = this.waveIncreasing;
                                       if (flag) {
                                          boolean flag2 = false;
                                          this.waveIncreasing = flag2;
                                       }
                                    }

                                    f8 = this.wavePhase;
                                    if (f8 < 0.0F) {
                                       flag = this.waveIncreasing;
                                       if (!flag) {
                                          boolean flag3 = true;
                                          this.waveIncreasing = flag3;
                                       }
                                    }

                                    flag = this.waveIncreasing;
                                    if (flag) {
                                       this.wavePhase = (float)(this.wavePhase + 0.01);
                                    }

                                    flag = this.waveIncreasing;
                                    if (!flag) {
                                       this.wavePhase = (float)(this.wavePhase - 0.01);
                                    }
                                 }
                                 break label99;
                              }
                           }

                           this.hole = first;
                           this.wavePhase = 0.0F;
                           this.waveIncreasing = true;
                        }

                        Vec3d vec = new Vec3d(first.box().minX, first.box().minY + this.wavePhase, first.box().minZ);
                        Vec3d vec2 = new Vec3d(first.box().minX + 1.0, first.box().minY + this.wavePhase, first.box().minZ + 1.0);
                        Vec3d vec3 = new Vec3d(first.box().minX + 1.0, first.box().minY + this.wavePhase, first.box().minZ);
                        Vec3d vec4 = new Vec3d(first.box().minX, first.box().minY + this.wavePhase, first.box().minZ + 1.0);
                        Vec3d vec5 = vec4;
                        int i3 = 0;
                        RenderUtils.queueLine(event.getMatrices(), vec, vec2, this.closeColor.getColor());
                        RenderUtils.queueLine(event.getMatrices(), vec3, vec4, this.closeColor.getColor());
                        i3++;

                        do {
                           RenderUtils.queueLine(event.getMatrices(), vec, vec2, this.closeColor.getColor());
                           RenderUtils.queueLine(event.getMatrices(), vec3, vec5, this.closeColor.getColor());
                        } while (++i3 < 10);
                     }
                  }
               }
            }
         }
      }
   }

   private java.awt.Color getHoleFillColor(Object obj) {
      java.awt.Color color2 = switch (((Hole)obj).safety()) {
         case BEDROCK -> this.bedrockFillColor.getColor();
         case MIXED -> this.mixedFillColor.getColor();
         default -> this.obsidianFillColor.getColor();
      };
      if (!this.fade.getValue()) {
         return color2;
      } else {
         float f = color2.getAlpha();
         Hole hole = (Hole)obj;
         return ColorUtil.withAlpha(color2, (int)(f * this.getFadeAlpha(hole)));
      }
   }

   public HoleESP() {
      super("HoleESP", "Highlights all holes in a specified radius.", ModuleCategory.VISUALS);
      this.setDescription("洞口渲染");
   }

   @Override
   public String getSuffix() {
      return String.valueOf(this.holes.size());
   }

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      if (mc.player != null && mc.world != null) {
         ArrayList list = new ArrayList();

         for (int i = 0; i < GGBoyClient.playerTracker.lookupReach(this.range.getValue().doubleValue()); i++) {
            list.add(mc.player.getBlockPos().add(GGBoyClient.playerTracker.getOffsetVector(i)));
         }

         Runnable task = () -> {
            ArrayList list2 = new ArrayList();

            for (BlockPos pos : (Iterable<BlockPos>) (list)) {
               Hole hole;
               List list3;
               if (this.mode.getValue().equals(HoleEspMode.Normal.name())) {
                  Hole hole2 = HoleUtils.checkSafeHole(pos, 1.0);
                  if (hole2 == null) {
                     if (this.doubleHoles.getValue()) {
                        Hole hole3 = HoleUtils.checkDoubleHole(pos, 1.0);
                        if (hole3 != null) {
                           ((List)list2).add(hole3);
                           continue;
                        }
                     }

                     if (this.quadHoles.getValue()) {
                        Hole hole4 = HoleUtils.checkQuadHole(pos, 1.0);
                        if (hole4 != null) {
                           ((List)list2).add(hole4);
                        }
                     }
                     continue;
                  }

                  hole = hole2;
                  list3 = list2;
               } else {
                  if (!this.mode.getValue().equals(HoleEspMode.PhaseHole.name())) {
                     continue;
                  }

                  Hole hole5 = HoleUtils.checkSingleHole(pos, true);
                  if (hole5 == null) {
                     continue;
                  }

                  List list4 = (List)list2;
                  hole = hole5;
                  list3 = list4;
               }

               list3.add(hole);
            }

            synchronized (this.holes) {
               this.holes.clear();
               this.holes.addAll(list2);
            }
         };
         if (this.asynchronous.getValue()) {
            this.executor.submit(task);
         } else {
            task.run();
         }
      }
   }

   private java.awt.Color getHoleOutlineColor(Object obj) {
      java.awt.Color color2 = switch (((Hole)obj).safety()) {
         case BEDROCK -> this.bedrockOutlineColor.getColor();
         case MIXED -> this.mixedOutlineColor.getColor();
         default -> this.obsidianOutlineColor.getColor();
      };
      return !this.fade.getValue() ? color2 : ColorUtil.withAlpha(color2, (int)(color2.getAlpha() * this.getFadeAlpha((Hole)obj)));
   }

   private float getFadeAlpha(Object obj) {
      float f = (float)(
         1.0
            - MathHelper.clamp(
               Math.sqrt(mc.player.squaredDistanceTo(((Hole)obj).box().getCenter())) / this.range.getValue().doubleValue(), 0.0, 1.0
            )
      );
      return AnimationUtils.ease(f, Easing.EASE_OUT_CUBIC);
   }

   @Override
   public void onEnable() {
      this.hole = null;
      this.wavePhase = 0.0F;
      this.waveIncreasing = true;
   }
}
