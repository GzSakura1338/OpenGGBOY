package me.ggboy.modules.visuals;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.Render3DEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.render.RenderUtils;
import me.ggboy.render.color.ColorUtil;
import me.ggboy.render.color.ColorValue;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.ColorSetting;
import net.minecraft.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.block.entity.BarrelBlockEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.entity.DispenserBlockEntity;
import net.minecraft.block.entity.EnderChestBlockEntity;
import net.minecraft.block.entity.HopperBlockEntity;
import net.minecraft.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.block.entity.TrappedChestBlockEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.chunk.WorldChunk;
public class StrorageESP extends Module {
   public final BooleanSetting outline = new BooleanSetting("Outline", "渲染边框", true);
   public final BooleanSetting fill = new BooleanSetting("Fill", "填充", true);
   public final BooleanSetting tracer = new BooleanSetting("Tracer", "追踪线", true);
   public final BooleanSetting chest = new BooleanSetting("Chest", "箱子", true);
   public final BooleanSetting trappedChest = new BooleanSetting("Trapped Chest", "陷阱箱", true);
   public final BooleanSetting dispenser = new BooleanSetting("Dispenser", "发射器", false);
   public final BooleanSetting shulker = new BooleanSetting("Shulker", "潜影盒", true);
   public final BooleanSetting enderChest = new BooleanSetting("Ender Chest", "末影箱", true);
   public final BooleanSetting furnace = new BooleanSetting("Furnace", "熔炉", false);
   public final BooleanSetting hopper = new BooleanSetting("Hopper", "漏斗", false);
   public final BooleanSetting barrel = new BooleanSetting("Barrel", "木桶", false);
   private final ColorSetting chestColor = new ColorSetting(
      "ChestColor", "箱子颜色", new ColorValue(new java.awt.Color(85, 255, 255, ColorUtil.getLightBlue40().getColor().getAlpha()), false, false)
   );
   private final ColorSetting trappedChestColor = new ColorSetting(
      "TrappedChestColor", "陷阱箱颜色", new ColorValue(new java.awt.Color(85, 255, 255, ColorUtil.getLightBlue40().getColor().getAlpha()), false, false)
   );
   private final ColorSetting shulkerColor = new ColorSetting(
      "ShulkerColor", "潜影盒颜色", new ColorValue(new java.awt.Color(85, 255, 255, ColorUtil.getLightBlue40().getColor().getAlpha()), false, false)
   );
   private final ColorSetting eChestColor = new ColorSetting(
      "EChestColor", "末影箱颜色", new ColorValue(new java.awt.Color(85, 255, 255, ColorUtil.getLightBlue40().getColor().getAlpha()), false, false)
   );
   private final ColorSetting shulkFrameColor = new ColorSetting(
      "ShulkFrameColor", "箱子颜色", new ColorValue(new java.awt.Color(85, 255, 255, ColorUtil.getLightBlue40().getColor().getAlpha()), false, false)
   );
   private final ColorSetting furnaceColor = new ColorSetting(
      "FurnaceColor", "熔炉颜色", new ColorValue(new java.awt.Color(85, 255, 255, ColorUtil.getLightBlue40().getColor().getAlpha()), false, false)
   );
   private final ColorSetting hopperColor = new ColorSetting(
      "HopperColor", "漏斗颜色", new ColorValue(new java.awt.Color(85, 255, 255, ColorUtil.getLightBlue40().getColor().getAlpha()), false, false)
   );
   private final ColorSetting dispenserColor = new ColorSetting(
      "DispenserColor", "发射器颜色", new ColorValue(new java.awt.Color(85, 255, 255, ColorUtil.getLightBlue40().getColor().getAlpha()), false, false)
   );
   private final ColorSetting barrelColor = new ColorSetting(
      "BarrelColor", "木桶颜色", new ColorValue(new java.awt.Color(85, 255, 255, ColorUtil.getLightBlue40().getColor().getAlpha()), false, false)
   );

   public static List getLoadedChunks() {
      ArrayList list = new ArrayList();
      int i = mc.options.getViewDistance().getValue();

      for (int i2 = -i; i2 <= i; i2++) {
         for (int j = -i; j <= i; j++) {
            WorldChunk worldChunk = mc.world.getChunkManager().getWorldChunk((int)mc.player.getX() / 16 + i2, (int)mc.player.getZ() / 16 + j);
            if (worldChunk != null) {
               list.add(worldChunk);
            }
         }
      }

      return list;
   }

   public StrorageESP() {
      super("StrorageESP", "Renders Storage ESP on the world.", ModuleCategory.VISUALS);
      this.setDescription("箱子显示");
   }

   public static List getBlockEntities() {
      ArrayList list = new ArrayList();

      for (WorldChunk worldChunk : (Iterable<WorldChunk>) (getLoadedChunks())) {
         list.addAll(worldChunk.getBlockEntities().values());
      }

      return list;
   }

   private java.awt.Color resolveBlockColor(Object obj) {
      java.awt.Color color = null;
      if ((BlockEntity)obj instanceof TrappedChestBlockEntity && this.trappedChest.getValue()) {
         color = this.trappedChestColor.getColor();
      } else if ((BlockEntity)obj instanceof ChestBlockEntity && this.chest.getValue() && ((BlockEntity)obj).getType() != BlockEntityType.TRAPPED_CHEST) {
         color = this.chestColor.getColor();
      } else if ((BlockEntity)obj instanceof EnderChestBlockEntity && this.enderChest.getValue()) {
         color = this.eChestColor.getColor();
      } else if ((BlockEntity)obj instanceof BarrelBlockEntity && this.barrel.getValue()) {
         color = this.barrelColor.getColor();
      } else if ((BlockEntity)obj instanceof ShulkerBoxBlockEntity && this.shulker.getValue()) {
         color = this.shulkerColor.getColor();
      } else if ((BlockEntity)obj instanceof AbstractFurnaceBlockEntity && this.furnace.getValue()) {
         color = this.furnaceColor.getColor();
      } else if ((BlockEntity)obj instanceof DispenserBlockEntity && this.dispenser.getValue()) {
         color = this.dispenserColor.getColor();
      } else if ((BlockEntity)obj instanceof HopperBlockEntity && this.hopper.getValue()) {
         color = this.hopperColor.getColor();
      }

      return color;
   }

   @EventHandler
   public void onRender3D(Render3DEvent event) {
      if (!mc.options.hudHidden) {
         double d = mc.player.prevX + (mc.player.getX() - mc.player.prevX) * getTickDelta();
         double d2 = mc.player.getEyeHeight(mc.player.getPose())
            + mc.player.prevY
            + (mc.player.getY() - mc.player.prevY) * getTickDelta();
         double d3 = mc.player.prevZ + (mc.player.getZ() - mc.player.prevZ) * getTickDelta();
         Vec3d vec = new Vec3d(0.0, 0.0, 75.0)
            .rotateX(-((float)Math.toRadians(mc.gameRenderer.getCamera().getPitch())))
            .rotateY(-((float)Math.toRadians(mc.gameRenderer.getCamera().getYaw())))
            .add(d, d2, d3);
         Iterator iterator = getBlockEntities().iterator();

         while (iterator.hasNext()) {
            BlockEntity blockEntity = (BlockEntity)iterator.next();
            java.awt.Color color = this.resolveBlockColor(blockEntity);
            if (color != null) {
               Box box = new Box(
                  blockEntity.getPos().getX() + 0.06,
                  blockEntity.getPos().getY(),
                  blockEntity.getPos().getZ() + 0.06,
                  blockEntity.getPos().getX() + 0.94,
                  blockEntity.getPos().getY() - 0.125 + 1.0,
                  blockEntity.getPos().getZ() + 0.94
               );
               if (this.fill.getValue()) {
                  if (blockEntity instanceof ChestBlockEntity) {
                     RenderUtils.queueFilledBox(event.getMatrices(), box, color);
                  } else if (blockEntity instanceof EnderChestBlockEntity) {
                     RenderUtils.queueFilledBox(event.getMatrices(), box, color);
                  } else {
                     RenderUtils.queueFilledBox(event.getMatrices(), new Box(blockEntity.getPos()), color);
                  }
               }

               if (this.outline.getValue()) {
                  if (blockEntity instanceof ChestBlockEntity) {
                     RenderUtils.queueBoxOutline(event.getMatrices(), box, color);
                  } else if (blockEntity instanceof EnderChestBlockEntity) {
                     RenderUtils.queueBoxOutline(event.getMatrices(), box, color);
                  } else {
                     RenderUtils.queueBoxOutline(event.getMatrices(), new Box(blockEntity.getPos()), color);
                  }
               }

               if (this.tracer.getValue()) {
                  if (blockEntity instanceof ChestBlockEntity) {
                     int i = 0;
                     RenderUtils.queueLine(event.getMatrices(), vec, box.getCenter(), color);
                     i++;

                     while (true) {
                        RenderUtils.queueLine(event.getMatrices(), vec, box.getCenter(), color);
                        if (++i < 10) {
                           continue;
                        }
                     }
                  } else if (blockEntity instanceof EnderChestBlockEntity) {
                     int i2 = 0;

                     while (true) {
                        RenderUtils.queueLine(event.getMatrices(), vec, box.getCenter(), color);
                        if (++i2 >= 10) {
                           break;
                        }
                     }
                  } else {
                     int i3 = 0;

                     while (true) {
                        RenderUtils.queueLine(event.getMatrices(), vec, new Box(blockEntity.getPos()).getCenter(), color);
                        if (++i3 >= 10) {
                           break;
                        }
                     }
                  }
               }
            }
         }
      }
   }
}
