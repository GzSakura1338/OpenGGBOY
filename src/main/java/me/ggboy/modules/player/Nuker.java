package me.ggboy.modules.player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.IntFunction;
import java.util.stream.Stream;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.events.impl.NukerBlockEvent;
import me.ggboy.events.impl.Render3DEvent;
import me.ggboy.managers.BlockIterator;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.modules.modes.NukerMode;
import me.ggboy.modules.modes.NukerShape;
import me.ggboy.modules.modes.NukerSortMode;
import me.ggboy.render.BlockBoxRenderer;
import me.ggboy.render.RenderMode;
import me.ggboy.render.RenderUtils;
import me.ggboy.render.color.ColorUtil;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.BooleanVisibility;
import me.ggboy.settings.ColorSetting;
import me.ggboy.settings.ListMode;
import me.ggboy.settings.ModeSetting;
import me.ggboy.settings.ModeVisibility;
import me.ggboy.settings.NumberSetting;
import me.ggboy.settings.RegistryKind;
import me.ggboy.settings.RegistryListSetting;
import me.ggboy.utils.player.NameUtils;
import me.ggboy.utils.world.MiningUtils;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos.Mutable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
public class Nuker extends Module {
   public ModeSetting shape = new ModeSetting("shape", "范围类型", "Sphere", (String[])Arrays.stream(NukerShape.values()).map(Enum::name).toArray(String[]::new));
   public ModeSetting mode;
   public NumberSetting range;
   public NumberSetting up;
   public NumberSetting down;
   public NumberSetting left;
   public NumberSetting right;
   public NumberSetting forward;
   public NumberSetting back;
   public NumberSetting delay;
   public NumberSetting maxBlocksPerTick;
   public ModeSetting sortMode;
   public BooleanSetting swingHand;
   public BooleanSetting packetMine;
   public ModeSetting listMode;
   public RegistryListSetting blacklist;
   public RegistryListSetting whitelist;
   public BooleanSetting enableRenderBounding;
   public ColorSetting sideColorBox;
   public ColorSetting lineColorBox;
   public BooleanSetting enableRenderBreaking;
   public ColorSetting sideColor;
   public ColorSetting lineColor;
   private final List<Vec3i> vectors;
   private boolean canBreak;
   private final Mutable pos;
   private int cooldownTicks;
   private int delayTicks;
   private final Mutable minBoundPos;
   private final Mutable maxBoundPos;
   public int lastHorizontalRange;
   public int lastVerticalRange;

   @Override
   public void onEnable() {
      this.canBreak = true;
      this.cooldownTicks = 0;
      this.delayTicks = 0;
   }

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      if (this.isInWorld()) {
         if (this.cooldownTicks > 0) {
            this.cooldownTicks--;
         } else {
            double d = mc.player.getX();
            double d2 = mc.player.getY();
            double d3 = mc.player.getZ();
            double d4 = Math.pow(this.range.getValue().intValue(), 2.0);
            if (this.shape.getValue() == NukerShape.UniformCube.displayName) {
               this.range.setValue((double)Math.round(this.range.getValue().intValue()));
            }

            int i = Math.round(this.range.getValue().intValue());
            if (this.shape.getValue() == NukerShape.UniformCube.displayName) {
               double d5 = d + 1.0;
               this.minBoundPos.set(d5 - i, d2 - i + 1.0, d3 - i + 1.0);
               this.maxBoundPos.set(d5 + i - 1.0, d2 + i, d3 + i);
            } else {
               int i2 = Math.round(mc.player.getRotationClient().y % 360.0F / 90.0F);
               i2 = Math.floorMod(i2, 4);
               this.minBoundPos
                  .set(
                     d - this.forward.getValue().intValue(),
                     Math.ceil(d2) - this.down.getValue().intValue(),
                     d3 - this.right.getValue().intValue()
                  );
               this.maxBoundPos
                  .set(
                     d + this.back.getValue().intValue() + 1.0,
                     Math.ceil(d2 + this.up.getValue().intValue() + 1.0),
                     d3 + this.left.getValue().intValue() + 1.0
                  );
               switch (i2) {
                  case 0:
                     double d6 = d3 + 1.0;
                     double d7 = d + 1.0;
                     this.minBoundPos
                        .set(
                           d7 - (this.right.getValue().intValue() + 1),
                           Math.ceil(d2) - this.down.getValue().intValue(),
                           d6 - (this.back.getValue().intValue() + 1)
                        );
                     this.maxBoundPos
                        .set(
                           d7 + this.left.getValue().intValue(),
                           Math.ceil(d2 + this.up.getValue().intValue() + 1.0),
                           d6 + this.forward.getValue().intValue()
                        );
                  case 1:
                  default:
                     break;
                  case 2:
                     double d8 = d + 1.0;
                     double d9 = d3 + 1.0;
                     this.minBoundPos
                        .set(
                           d8 - (this.left.getValue().intValue() + 1),
                           Math.ceil(d2) - this.down.getValue().intValue(),
                           d9 - (this.forward.getValue().intValue() + 1)
                        );
                     this.maxBoundPos
                        .set(
                           d8 + this.right.getValue().intValue(),
                           Math.ceil(d2 + this.up.getValue().intValue() + 1.0),
                           d9 + this.back.getValue().intValue()
                        );
                     break;
                  case 3:
                     double d10 = d + 1.0;
                     this.minBoundPos
                        .set(
                           d10 - (this.back.getValue().intValue() + 1),
                           Math.ceil(d2) - this.down.getValue().intValue(),
                           d3 - this.left.getValue().intValue()
                        );
                     this.maxBoundPos
                        .set(
                           d10 + this.forward.getValue().intValue(),
                           Math.ceil(d2 + this.up.getValue().intValue() + 1.0),
                           d3 + this.right.getValue().intValue() + 1.0
                        );
               }

               this.lastHorizontalRange = 1
                  + Math.max(
                     Math.max(Math.max(this.back.getValue().intValue(), this.right.getValue().intValue()), this.forward.getValue().intValue()),
                     this.left.getValue().intValue()
                  );
               this.lastVerticalRange = 1 + Math.max(this.up.getValue().intValue(), this.down.getValue().intValue());
            }

            if (this.mode.getValue() == NukerMode.Flatten.displayName) {
               this.minBoundPos.setY((int)Math.floor(d2));
            }

            Box box = new Box(this.minBoundPos.toCenterPos(), this.maxBoundPos.toCenterPos());
            BlockIterator.register(
               Math.max((int)Math.ceil(this.range.getValue().intValue() + 1), this.lastHorizontalRange),
               Math.max((int)Math.ceil(this.range.getValue().intValue()), this.lastVerticalRange),
               (i3, flag) -> {
                  String value = this.shape.getValue();
                  switch (value) {
                     case "Sphere":
                        if (NameUtils.squaredDistance(d, d2, d3, ((BlockPos) i3).getX() + 0.5, ((BlockPos) i3).getY() + 0.5, ((BlockPos) i3).getZ() + 0.5) > d4) {
                           return;
                        
                        }
                        break;
                     case "Cube":
                        if (!box.contains(Vec3d.ofCenter(((Vec3i) ((BlockPos) i3))))) {
                           return;
                        
                        }
                        break;
                     case "UniformCube":
                        if (chebyshevDistance(
                                 mc.player.getBlockPos().getX(),
                                 mc.player.getBlockPos().getY(),
                                 mc.player.getBlockPos().getZ(),
                                 ((BlockPos) i3).getX(),
                                 ((BlockPos) i3).getY(),
                                 ((BlockPos) i3).getZ()
                              )
                              >= this.range.getValue().intValue()) {
                           return;
                        
                        }
                        break;
                  }

                  if (MiningUtils.isBlockBreakable(((BlockPos) ((BlockPos) i3)), ((BlockState) flag))) {
                     if (this.mode.getValue() != NukerMode.Flatten.displayName || !(((BlockPos) i3).getY() < Math.floor(mc.player.getY()))) {
                        if (this.mode.getValue() != NukerMode.Smash.displayName || ((BlockState) flag).getHardness(mc.world, ((BlockPos) i3)) == 0.0F) {
                           String value2 = this.listMode.getValue();
                           if (!Objects.equals(ListMode.Whitelist.displayName, value2) || this.whitelist.getEntries().contains(((BlockState) flag).getBlock())) {
                              if (this.listMode.getValue().equals(ListMode.Blacklist.displayName)) {
                                 Set entries = this.blacklist.getEntries();
                                 Block block = ((BlockState) flag).getBlock();
                                 if (entries.contains(block)) {
                                    return;
                                 }
                              }

                              this.vectors.add(((BlockPos) i3).toImmutable());
                           }
                        }
                     }
                  }
               }
            );
            BlockIterator.enqueuePostTask(
               () -> {
                  if (this.sortMode.getValue() == NukerSortMode.TopDown.displayName) {
                     this.vectors.sort(Comparator.comparingDouble(arg -> -arg.getY()));
                  } else if (this.sortMode.getValue() != NukerSortMode.None.displayName) {
                     this.vectors
                        .sort(
                           Comparator.comparingDouble(
                              arg2 -> NameUtils.squaredDistance(d, d2, d3, arg2.getX() + 0.5, arg2.getY() + 0.5, arg2.getZ() + 0.5)
                                 * (this.sortMode.getValue() == NukerSortMode.Closest.displayName ? 1 : -1)
                           )
                        );
                  }

                  if (this.vectors.isEmpty()) {
                     if (this.delayTicks++ >= this.delay.getValue().intValue()) {
                        this.canBreak = true;
                     }
                  } else {
                     this.delayTicks = 0;
                     if (!this.canBreak) {
                        Mutable value2 = this.pos;
                        Object first = this.vectors.getFirst();
                        if (!value2.equals(first)) {
                           this.cooldownTicks = this.delay.getValue().intValue();
                           this.canBreak = false;
                           value2 = this.pos;
                           Vec3i first2 = (Vec3i)this.vectors.getFirst();
                           value2.set(first2);
                           if (this.cooldownTicks > 0) {
                              return;
                           }
                        }
                     }

                     int i3 = 0;
                     Iterator iterator = this.vectors.iterator();

                     while (iterator.hasNext()) {
                        BlockPos pos = (BlockPos)iterator.next();
                        if (i3 >= this.maxBlocksPerTick.getValue().intValue()) {
                           break;
                        }

                        boolean flag = MiningUtils.canInstantBreak(pos);
                        this.breakBlock(pos);
                        if (this.enableRenderBreaking.getValue()) {
                           BlockBoxRenderer.addBox(
                              pos, this.sideColor.getColorValue().getColor(), this.lineColor.getColorValue().getColor(), RenderMode.Both, 0, 8, true, false
                           );
                        }

                        this.pos.set(pos);
                        i3++;
                        if (!flag && !this.packetMine.getValue()) {
                           break;
                        }
                     }

                     this.canBreak = false;
                     this.vectors.clear();
                  }
               }
            );
         }
      }
   }

   private void breakBlock(Object obj) {
      if (this.packetMine.getValue()) {
         mc.getNetworkHandler().sendPacket(new PlayerActionC2SPacket(Action.STOP_DESTROY_BLOCK, (BlockPos)obj, MiningUtils.getClosestFacing((BlockPos)obj)));
         mc.getNetworkHandler().sendPacket(new PlayerActionC2SPacket(Action.START_DESTROY_BLOCK, (BlockPos)obj, MiningUtils.getClosestFacing((BlockPos)obj)));
         mc.player.swingHand(Hand.MAIN_HAND);
         mc.getNetworkHandler().sendPacket(new PlayerActionC2SPacket(Action.STOP_DESTROY_BLOCK, (BlockPos)obj, MiningUtils.getClosestFacing((BlockPos)obj)));
      } else {
         MiningUtils.tryBreakBlock((BlockPos)obj, this.swingHand.getValue());
      }
   }

   public static int chebyshevDistance(int i, int i2, int i3, int i4, int i5, int i6) {
      int i7 = Math.abs(i4 - i);
      int i8 = Math.abs(i5 - i2);
      int i9 = Math.abs(i6 - i3);
      return Math.max(Math.max(i7, i8), i9);
   }

   @EventHandler(priority = 200)
   public void onNukerBlock(NukerBlockEvent event) {
      event.blockId = 0;
   }

   public Nuker() {
      super("Nuker", "挖掘四周", ModuleCategory.PLAYER);
      Stream stream = Arrays.stream(NukerMode.values()).map(Enum::name);
      IntFunction intFunction = String[]::new;
      this.mode = new ModeSetting("mode", "挖掘模式", "Flatten", (String[])stream.toArray(intFunction));
      this.range = new NumberSetting("range", "挖掘范围", new ModeVisibility(this.shape, NukerShape.Sphere.displayName, NukerShape.UniformCube.displayName), 4, 0, 6);
      this.up = new NumberSetting("up", "挖掘范围", new ModeVisibility(this.shape, NukerShape.Cube.displayName), 4, 0, 6);
      this.down = new NumberSetting("down", "挖掘范围", new ModeVisibility(this.shape, NukerShape.Cube.displayName), 4, 0, 6);
      this.left = new NumberSetting("left", "挖掘范围", new ModeVisibility(this.shape, NukerShape.Cube.displayName), 4, 0, 6);
      this.right = new NumberSetting("right", "挖掘范围", new ModeVisibility(this.shape, NukerShape.Cube.displayName), 4, 0, 6);
      this.forward = new NumberSetting("forward", "挖掘范围", new ModeVisibility(this.shape, NukerShape.Cube.displayName), 4, 0, 6);
      this.back = new NumberSetting("back", "挖掘范围", new ModeVisibility(this.shape, NukerShape.Cube.displayName), 4, 0, 6);
      this.delay = new NumberSetting("delay", "挖掘延迟", 0, 0, 20);
      this.maxBlocksPerTick = new NumberSetting("maxBlocksPerTick", "每tick挖掘最大方块数", 1, 1, 50);
      this.sortMode = new ModeSetting("sortMode", "优先挖掘", "Closest", (String[])Arrays.stream(NukerSortMode.values()).map(Enum::name).toArray(String[]::new));
      this.swingHand = new BooleanSetting("swingHand", "Swing hand client side.", true);
      this.packetMine = new BooleanSetting("packetMine", "尝试一次挖掘所有方块.", false);
      this.listMode = new ModeSetting("listMode", "list mode.", "Blacklist", (String[])Arrays.stream(ListMode.values()).map(Enum::name).toArray(String[]::new));
      this.blacklist = new RegistryListSetting("blacklist", "除了此方块不挖 别的都挖", new ModeVisibility(this.listMode, ListMode.Blacklist.displayName), RegistryKind.BLOCKS);
      this.whitelist = new RegistryListSetting("whitelist", "只会挖掘此方块", new ModeVisibility(this.listMode, ListMode.Whitelist.displayName), RegistryKind.BLOCKS);
      this.enableRenderBounding = new BooleanSetting("enableRenderBounding", "渲染挖掘框", false);
      this.sideColorBox = new ColorSetting("sideColorBox", "挖掘范围面颜色", new BooleanVisibility(this.enableRenderBounding, true), ColorUtil.getLightBlue());
      this.lineColorBox = new ColorSetting("lineColorBox", "挖掘范围边框线颜色", new BooleanVisibility(this.enableRenderBounding, true), ColorUtil.getLightBlue());
      this.enableRenderBreaking = new BooleanSetting("enableRenderBreaking", "渲染挖掘", false);
      this.sideColor = new ColorSetting("sideColor", "挖掘面颜色", new BooleanVisibility(this.enableRenderBreaking, true), ColorUtil.getLightBlue());
      this.lineColor = new ColorSetting("lineColor", "挖掘边框线颜色", new BooleanVisibility(this.enableRenderBreaking, true), ColorUtil.getLightBlue());
      this.vectors = new ArrayList();
      this.pos = new Mutable();
      this.minBoundPos = new Mutable();
      this.maxBoundPos = new Mutable();
      this.lastHorizontalRange = 0;
      this.lastVerticalRange = 0;
      this.setDescription("挖掘四周");
   }

   @EventHandler
   public void onRender3D(Render3DEvent event) {
      if (this.enableRenderBounding.getValue() && this.shape.getValue() != NukerShape.Sphere.displayName && this.mode.getValue() != NukerMode.Smash.displayName
         )
       {
         int i = Math.min(this.minBoundPos.getX(), this.maxBoundPos.getX());
         int i2 = Math.min(this.minBoundPos.getY(), this.maxBoundPos.getY());
         int i3 = Math.min(this.minBoundPos.getZ(), this.maxBoundPos.getZ());
         int i4 = Math.max(this.minBoundPos.getX(), this.maxBoundPos.getX());
         int i5 = Math.max(this.minBoundPos.getY(), this.maxBoundPos.getY());
         int i6 = Math.max(this.minBoundPos.getZ(), this.maxBoundPos.getZ());
         RenderUtils.queueBoxOutline(event.getMatrices(), new Box(i, i2, i3, i4, i5, i6), this.lineColorBox.getColor());
         RenderUtils.queueFilledBox(event.getMatrices(), new Box(i, i2, i3, i4, i5, i6), this.sideColorBox.getColor());
      }
   }
}
