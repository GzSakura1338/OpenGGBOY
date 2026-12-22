package me.ggboy.modules.player;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.AttackBlockEvent;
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
import me.ggboy.utils.math.Stopwatch;
import me.ggboy.utils.player.PlayerUtils;
import net.minecraft.block.Blocks;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
public class LinkCutTree extends Module {
   public List logBlocks = Arrays.asList(
      Blocks.OAK_LOG,
      Blocks.SPRUCE_LOG,
      Blocks.BIRCH_LOG,
      Blocks.JUNGLE_LOG,
      Blocks.ACACIA_LOG,
      Blocks.DARK_OAK_LOG,
      Blocks.CHERRY_LOG,
      Blocks.CRIMSON_STEM,
      Blocks.WARPED_STEM
   );
   public NumberSetting range = new NumberSetting("range", "距离", 7.0F, 1.0F, 10.0F);
   public NumberSetting delay = new NumberSetting("delay", "延迟", 7, 1, 100);
   public BooleanSetting grimV3 = new BooleanSetting("GrimV3", "GrimV3", false);
   public BooleanSetting render = new BooleanSetting("render", "渲染", false);
   public ColorSetting sideColor = new ColorSetting("sideColor", "侧面颜色", new BooleanVisibility(this.render, true), ColorUtil.getLightBlue());
   public ColorSetting lineColor = new ColorSetting("lineColor", "边框线颜色", new BooleanVisibility(this.render, true), ColorUtil.getLightBlue());
   private List<BlockPos> positions = new CopyOnWriteArrayList<>();
   private boolean waitingDelay = false;
   private Stopwatch stopwatch = new Stopwatch();

   public void expandConnectedLogs(BlockPos pos) {
      for (Direction direction : Direction.values()) {
         if (!this.positions.contains(pos.offset(direction))
            && this.logBlocks.contains(mc.world.getBlockState(pos.offset(direction)).getBlock())
            && PlayerUtils.distanceTo(pos.offset(direction)) <= this.range.getValue().floatValue()) {
            List positions = this.positions;
            BlockPos pos2 = pos.offset(direction);
            positions.add(pos2);
            this.expandConnectedLogs(pos.offset(direction));
         }
      }
   }

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      if (this.isInWorld()) {
         if (this.positions.size() != 0) {
            if (!this.waitingDelay) {
               if (this.grimV3.getValue()) {
                  mc.player
                     .networkHandler
                     .sendPacket(
                        new PlayerActionC2SPacket(
                           Action.ABORT_DESTROY_BLOCK, (BlockPos)this.positions.get(0), PlayerUtils.getClosestFacing((BlockPos)this.positions.get(0))
                        )
                     );
                  mc.player
                     .networkHandler
                     .sendPacket(
                        new PlayerActionC2SPacket(
                           Action.START_DESTROY_BLOCK, (BlockPos)this.positions.get(0), PlayerUtils.getClosestFacing((BlockPos)this.positions.get(0))
                        )
                     );
               } else {
                  ClientPlayNetworkHandler networkHandler = mc.player.networkHandler;
                  Action STOP_DESTROY_BLOCK = Action.STOP_DESTROY_BLOCK;
                  BlockPos pos = (BlockPos)this.positions.get(0);
                  byte b = 0;
                  networkHandler.sendPacket(new PlayerActionC2SPacket(STOP_DESTROY_BLOCK, pos, PlayerUtils.getClosestFacing((BlockPos)this.positions.get(b))));
                  mc.player
                     .networkHandler
                     .sendPacket(
                        new PlayerActionC2SPacket(
                           Action.START_DESTROY_BLOCK, (BlockPos)this.positions.get(0), PlayerUtils.getClosestFacing((BlockPos)this.positions.get(0))
                        )
                     );
                  mc.player
                     .networkHandler
                     .sendPacket(
                        new PlayerActionC2SPacket(
                           Action.STOP_DESTROY_BLOCK, (BlockPos)this.positions.get(0), PlayerUtils.getClosestFacing((BlockPos)this.positions.get(0))
                        )
                     );
               }

               this.waitingDelay = true;
               this.stopwatch.reset();
            }

            if (this.waitingDelay && this.stopwatch.hasPassed(100 * this.delay.getValue().intValue())) {
               if (this.grimV3.getValue()) {
                  mc.player
                     .networkHandler
                     .sendPacket(new PlayerActionC2SPacket(Action.START_DESTROY_BLOCK, mc.player.getBlockPos().up(11451), Direction.DOWN));
                  mc.player
                     .networkHandler
                     .sendPacket(new PlayerActionC2SPacket(Action.START_DESTROY_BLOCK, mc.player.getBlockPos().up(11451), Direction.DOWN));
                  ClientPlayNetworkHandler networkHandler2 = mc.player.networkHandler;
                  Action START_DESTROY_BLOCK = Action.START_DESTROY_BLOCK;
                  BlockPos blockPos = mc.player.getBlockPos();
                  short s = 11451;
                  networkHandler2.sendPacket(new PlayerActionC2SPacket(START_DESTROY_BLOCK, blockPos.up(s), Direction.DOWN));
               }

               mc.player
                  .networkHandler
                  .sendPacket(
                     new PlayerActionC2SPacket(
                        Action.STOP_DESTROY_BLOCK, (BlockPos)this.positions.get(0), PlayerUtils.getClosestFacing((BlockPos)this.positions.get(0))
                     )
                  );
               this.stopwatch.reset();
            }

            if (mc.world.getBlockState((BlockPos)this.positions.get(0)).getBlock() == Blocks.AIR) {
               this.positions.remove(0);
               this.waitingDelay = false;
            }

            for (BlockPos pos2 : this.positions) {
               if (!this.logBlocks.contains(mc.world.getBlockState(pos2).getBlock())) {
                  this.positions.remove(pos2);
               }
            }
         }
      }
   }

   public LinkCutTree() {
      super("LinkCutTree", "连锁砍树", ModuleCategory.PLAYER);
      this.setDescription("连锁砍树");
   }

   @Override
   public void onEnable() {
      this.positions.clear();
      this.waitingDelay = false;
      this.stopwatch.reset();
   }

   @EventHandler
   public void onAttackBlock(AttackBlockEvent event) {
      BlockPos pos = event.getPos();
      this.positions.clear();
      if (this.logBlocks.contains(mc.world.getBlockState(pos).getBlock())) {
         this.positions.add(pos);
         this.expandConnectedLogs(pos);
      }
   }

   @EventHandler
   public void onRender3D(Render3DEvent event) {
      if (this.render.getValue() && this.positions.size() > 0) {
         for (BlockPos pos : this.positions) {
            double d = pos.getX();
            double d2 = pos.getY();
            double d3 = pos.getZ();
            double d4 = pos.getX() + 1;
            double d5 = pos.getY() + 1;
            double d6 = pos.getZ() + 1;
            RenderUtils.queueBoxOutline(event.getMatrices(), new Box(d, d2, d3, d4, d5, d6), this.lineColor.getColor());
            RenderUtils.queueFilledBox(event.getMatrices(), new Box(d, d2, d3, d4, d5, d6), this.sideColor.getColor());
         }
      }
   }
}
