package me.ggboy.modules.visuals;

import java.util.concurrent.CopyOnWriteArrayList;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.events.impl.Render3DEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.render.RenderUtils;
import me.ggboy.render.color.ColorUtil;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.BooleanVisibility;
import me.ggboy.settings.ColorSetting;
import me.ggboy.settings.NumberSetting;
import me.ggboy.utils.world.MiningUtils;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction.Axis;
public class RangeCheck extends Module {
   public NumberSetting range = new NumberSetting("Range", "检测范围", 5, 1, 128);
   public NumberSetting step = new NumberSetting("Step", "渲染计算线程数量", 15, 1, 30);
   public BooleanSetting render = new BooleanSetting("Render", "渲染", true);
   public ColorSetting sideColor = new ColorSetting("SideColor", "侧面颜色", new BooleanVisibility(this.render, true), ColorUtil.getLightBlue());
   public ColorSetting lineColor = new ColorSetting("LineColor", "边框线颜色", new BooleanVisibility(this.render, true), ColorUtil.getLightBlue());
   public ColorSetting centerSideColor = new ColorSetting("CenterSideColor", "侧面颜色", new BooleanVisibility(this.render, true), ColorUtil.getLightBlue());
   public ColorSetting centerLineColor = new ColorSetting("CenterLineColor", "边框线颜色", new BooleanVisibility(this.render, true), ColorUtil.getLightBlue());
   private CopyOnWriteArrayList list = new CopyOnWriteArrayList();
   private CopyOnWriteArrayList<BlockPos> positions = new CopyOnWriteArrayList<>();
   private boolean alerted = false;
   private BlockPos pos = null;

   public RangeCheck() {
      super("RangeCheck", "渲染指定范围内的刷怪方块", ModuleCategory.VISUALS);
      this.setDescription("刷怪方块渲染");
   }

   @Override
   public void onEnable() {
      this.list.clear();
      this.alerted = false;
      this.pos = null;
   }

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      if (this.isInWorld()) {
         if (!this.alerted) {
            this.alerted = true;
            this.pos = mc.player.getBlockPos();
            int i = this.range.getValue().intValue() * 2 / this.step.getValue().intValue();
            if (this.range.getValue().intValue() * 2 % this.step.getValue().intValue() > 0) {
               i++;
            }

            for (int i2 = 1; i2 <= i; i2++) {
               int i3 = i2;
               int i4 = i;
               new Thread(
                     () -> {
                        int i5 = this.range.getValue().intValue();
                        int i6 = this.pos.getX() - i5 + (i3 - 1) * this.step.getValue().intValue();
                        int i7 = i3 == i4
                           ? this.pos.getX()
                              - i5
                              + (i3 - 1) * this.step.getValue().intValue()
                              + this.range.getValue().intValue() % this.step.getValue().intValue()
                           : this.pos.getX() - i5 + i3 * this.step.getValue().intValue();

                        for (double d = i6; d < i7; d++) {
                           for (double d2 = this.pos.getZ() - i5; d2 < this.pos.getZ() + i5; d2++) {
                              for (double d3 = this.pos.getY() - i5; d3 < this.pos.getY() + i5; d3++) {
                                 BlockPos pos = new BlockPos((int)d, (int)d3, (int)d2);
                                 if (!(pos.toCenterPos().distanceTo(this.pos.toCenterPos()) > i5)
                                    && !this.list.contains(pos)
                                    && (
                                       mc.world.getBlockState(pos.down()).isFullCube(mc.world, pos.down())
                                             && !(mc.world.getBlockState(pos.down()).getBlock() instanceof ShulkerBoxBlock)
                                          || 1.0 > mc.world.getBlockState(pos.down()).getCollisionShape(mc.world, pos.down()).getMax(Axis.Y)
                                             && mc.world.getBlockState(pos.down()).getCollisionShape(mc.world, pos.down()).getMax(Axis.Y) > 0.8
                                    )
                                    && MiningUtils.canPlaceObsidianStrict(pos, false)
                                    && mc.world.getBlockState(pos).isAir()
                                    && pos.getY() <= 127
                                    && mc.world.getBlockState(pos.up()).isAir()) {
                                    this.list.add(pos);
                                 }
                              }
                           }
                        }
                     }
                  )
                  .start();
            }
         }
      }
   }

   @EventHandler
   public void onRender3D(Render3DEvent event) {
      if (this.render.getValue()) {
         this.positions.clear();
         this.positions.addAll(this.list);
         if (this.positions.size() > 0) {
            for (int i = 0; i < this.positions.size(); i++) {
               if (!mc.world.getBlockState((BlockPos)this.positions.get(i)).isAir()) {
                  this.list.remove(this.positions.get(i));
               } else {
                  double d = ((BlockPos)this.positions.get(i)).getX();
                  double d2 = ((BlockPos)this.positions.get(i)).getY();
                  double d3 = ((BlockPos)this.positions.get(i)).getZ();
                  double d4 = ((BlockPos)this.positions.get(i)).getX() + 1;
                  double d5 = ((BlockPos)this.positions.get(i)).getY() + 1;
                  double d6 = ((BlockPos)this.positions.get(i)).getZ() + 1;
                  RenderUtils.queueFilledBox(event.getMatrices(), new Box(d, d2, d3, d4, d5, d6), this.sideColor.getColor());
                  RenderUtils.queueBoxOutline(event.getMatrices(), new Box(d, d2, d3, d4, d5, d6), this.lineColor.getColor());
               }
            }
         }

         if (this.pos != null) {
            double d7 = this.pos.getX();
            double d8 = this.pos.getY();
            double d9 = this.pos.getZ();
            double d10 = this.pos.getX() + 1;
            double d11 = this.pos.getY() + 1;
            double d12 = this.pos.getZ() + 1;
            RenderUtils.queueFilledBox(event.getMatrices(), new Box(d7, d8, d9, d10, d11, d12), this.centerSideColor.getColor());
            RenderUtils.queueBoxOutline(event.getMatrices(), new Box(d7, d8, d9, d10, d11, d12), this.centerLineColor.getColor());
         }
      }
   }
}
