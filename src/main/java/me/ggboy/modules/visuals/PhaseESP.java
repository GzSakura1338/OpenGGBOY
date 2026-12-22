package me.ggboy.modules.visuals;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.events.impl.Render3DEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.render.RenderUtils;
import me.ggboy.render.color.ColorUtil;
import me.ggboy.render.color.ColorValue;
import me.ggboy.settings.ColorSetting;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
public class PhaseESP extends Module {
   public ColorSetting safeSideColor = new ColorSetting(
      "SafeSideColor",
      "The color for the fill rendering",
      new ColorValue(new java.awt.Color(255, 0, 0, ColorUtil.getLightBlue40().getColor().getAlpha()), false, false)
   );
   public ColorSetting safeLineColor = new ColorSetting(
      "SafeLineColor",
      "The color for the outline rendering ",
      new ColorValue(new java.awt.Color(255, 0, 0, ColorUtil.getLightBlue120().getColor().getAlpha()), false, false)
   );
   public ColorSetting normalSideColor = new ColorSetting(
      "NormalSideColor",
      "The color for the fill rendering",
      new ColorValue(new java.awt.Color(255, 0, 0, ColorUtil.getLightBlue40().getColor().getAlpha()), false, false)
   );
   public ColorSetting normalLineColor = new ColorSetting(
      "NormalLineColor",
      "The color for the outline rendering ",
      new ColorValue(new java.awt.Color(255, 0, 0, ColorUtil.getLightBlue120().getColor().getAlpha()), false, false)
   );
   public ColorSetting unSafeSideColor = new ColorSetting(
      "UnSafeSideColor",
      "The color for the fill rendering",
      new ColorValue(new java.awt.Color(255, 0, 0, ColorUtil.getLightBlue40().getColor().getAlpha()), false, false)
   );
   public ColorSetting unSsafeLineColor = new ColorSetting(
      "UnSsafeLineColor",
      "The color for the outline rendering ",
      new ColorValue(new java.awt.Color(255, 0, 0, ColorUtil.getLightBlue120().getColor().getAlpha()), false, false)
   );
   private List<BlockPos> positions = new ArrayList<>();

   @EventHandler
   public void onRender3D(Render3DEvent event) {
      if (this.positions.size() > 0) {
         for (BlockPos pos : this.positions) {
            Box box = new Box(pos.getX(), pos.getY(), pos.getZ(), pos.getX() + 1, pos.getY(), pos.getZ() + 1);
            if (mc.world.getBlockState(pos.down()).isSolid() && mc.world.getBlockState(pos.down()).getBlock() != Blocks.BEDROCK) {
               RenderUtils.queueFilledBox(event.getMatrices(), box, this.normalSideColor.getColor());
               RenderUtils.queueBoxOutline(event.getMatrices(), box, this.normalLineColor.getColor());
            } else if (mc.world.getBlockState(pos.down()).isSolid() && mc.world.getBlockState(pos.down()).getBlock() == Blocks.BEDROCK) {
               RenderUtils.queueFilledBox(event.getMatrices(), box, this.safeSideColor.getColor());
               RenderUtils.queueBoxOutline(event.getMatrices(), box, this.safeLineColor.getColor());
            } else {
               RenderUtils.queueFilledBox(event.getMatrices(), box, this.unSafeSideColor.getColor());
               RenderUtils.queueBoxOutline(event.getMatrices(), box, this.unSsafeLineColor.getColor());
            }
         }
      }
   }

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      this.positions.clear();
      if (this.isInWorld()) {
         if (mc.player.isOnGround() && !mc.player.isGliding()) {
            BlockPos blockPos = mc.player.getBlockPos();
            Vec3d pos = mc.player.getPos();
            double d = pos.getX() - blockPos.getX();
            double d2 = pos.getZ() - blockPos.getZ();
            if (d <= 0.5) {
               this.positions.add(blockPos.offset(Direction.WEST));
            }

            if (d > 0.5) {
               Direction EAST = Direction.EAST;
               this.positions.add(blockPos.offset(EAST));
            }

            if (d2 <= 0.5) {
               this.positions.add(blockPos.offset(Direction.NORTH));
            }

            if (d2 > 0.5) {
               List positions = this.positions;
               BlockPos pos2 = blockPos.offset(Direction.SOUTH);
               positions.add(pos2);
            }

            if (d >= 0.5 && d2 >= 0.5) {
               this.positions.add(blockPos.offset(Direction.EAST).offset(Direction.SOUTH));
            }

            if (d >= 0.5 && d2 <= 0.5) {
               List positions2 = this.positions;
               BlockPos pos3 = blockPos.offset(Direction.EAST).offset(Direction.NORTH);
               positions2.add(pos3);
            }

            if (d <= 0.5 && d2 >= 0.5) {
               List positions3 = this.positions;
               Direction WEST = Direction.WEST;
               BlockPos pos4 = blockPos.offset(WEST);
               Direction SOUTH = Direction.SOUTH;
               positions3.add(pos4.offset(SOUTH));
            }

            if (d <= 0.5 && d2 <= 0.5) {
               this.positions.add(blockPos.offset(Direction.WEST).offset(Direction.NORTH));
            }

            this.positions = (List<BlockPos>)this.positions.stream().filter(arg -> mc.world.getBlockState(arg).isSolid()).collect(Collectors.toList());
         }
      }
   }

   public PhaseESP() {
      super("PhaseESP", "Renders ESP on blocks which have a safe base.", ModuleCategory.VISUALS);
      this.setDescription("穿墙点渲染");
   }
}
