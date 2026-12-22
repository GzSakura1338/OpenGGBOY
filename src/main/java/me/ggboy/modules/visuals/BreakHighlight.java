package me.ggboy.modules.visuals;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.BlockBreakingInfoEvent;
import me.ggboy.events.impl.Render3DEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.render.RenderUtils;
import me.ggboy.render.anim.AnimationUtils;
import me.ggboy.render.color.ColorUtil;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.BooleanVisibility;
import me.ggboy.settings.ColorSetting;
import me.ggboy.settings.ModeSetting;
import me.ggboy.settings.ModeVisibility;
import me.ggboy.settings.NumberSetting;
import me.ggboy.utils.world.Mine;
import me.ggboy.utils.world.WorldUtils;
import net.minecraft.block.Blocks;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
public class BreakHighlight extends Module {
   public BooleanSetting showName = new BooleanSetting("ShowName", "Shows the name of the player mining the block.", true);
   public BooleanSetting doubleBreak = new BooleanSetting("DoubleBreak", "Shows the name of the player mining the block.", true);
   public ColorSetting fontColr = new ColorSetting(
      "FontColr", "The color used for the outline rendering.", new BooleanVisibility(this.showName, true), ColorUtil.getLightBlue120()
   );
   public NumberSetting fontScale = new NumberSetting("FontScale", "The scale of font.", new BooleanVisibility(this.showName, true), 30, 10, 100);
   public ModeSetting mode = new ModeSetting("Mode", "The rendering that will be applied to the mine esp.", "Outline", new String[]{"Fill", "Outline", "Both"});
   public ColorSetting fillColor = new ColorSetting(
      "FillColor", "The color used for the fill rendering.", new ModeVisibility(this.mode, "Fill", "Both"), ColorUtil.getLightBlue40()
   );
   public ColorSetting outlineColor = new ColorSetting(
      "OutlineColor", "The color used for the outline rendering.", new ModeVisibility(this.mode, "Outline", "Both"), ColorUtil.getLightBlue120()
   );
   private final Map<Object, List> map = new HashMap<>();

   public BreakHighlight() {
      super("BreakHighlight", "Renders blocks that are being mined by other players.", ModuleCategory.VISUALS);
      this.setDescription("高亮挖掘方块");
   }

   private boolean pruneEntityMines(int i) {
      if (mc.world.getEntityById(i) == null) {
         return true;
      } else {
         List list = (List)this.map.get(i);
         list.removeIf(
            arg -> Math.sqrt(mc.world.getEntityById(i).squaredDistanceTo(((Mine) arg).pos.toCenterPos())) > 6.0
               || AnimationUtils.getProgress(((Mine) arg).time, (int)((Mine) arg).breakTime) == 1.0F && list.size() == 2 && list.indexOf(((Mine) arg)) == 0
         );
         return list.isEmpty();
      }
   }

   @EventHandler
   public void onRender3D(Render3DEvent event) {
      if (!this.isOutOfWorld() && !this.map.isEmpty()) {
         this.map.entrySet().removeIf(arg -> this.pruneEntityMines((Integer)arg.getKey()));
         this.map
            .forEach(
               (arg2, arg3) -> {
                  for (Mine mine2 : (Iterable<Mine>) (arg3)) {
                     if (mc.world.getBlockState(mine2.pos).getBlock().equals(Blocks.AIR)) {
                        return;
                     }

                     float f = AnimationUtils.getProgress(mine2.time, (int)mine2.breakTime);
                     Box box = new Box(mine2.pos).contract(0.5).expand(f / 2.0);
                     if (Objects.equals("Fill".toUpperCase(), this.mode.getValue().toUpperCase())
                        || Objects.equals("Both".toUpperCase(), this.mode.getValue().toUpperCase())) {
                        RenderUtils.queueFilledBox(event.getMatrices(), box, this.fillColor.getColor());
                     }

                     if (Objects.equals("Outline".toUpperCase(), this.mode.getValue().toUpperCase())
                        || Objects.equals("Both".toUpperCase(), this.mode.getValue().toUpperCase())) {
                        RenderUtils.queueBoxOutline(event.getMatrices(), box, this.outlineColor.getColor());
                     }

                     if (this.showName.getValue()) {
                        RenderUtils.drawScaledWorldText(
                           event.getMatrices(),
                           mc.world.getEntityById(((int) arg2)).getName().getString(),
                           mine2.pos.toCenterPos().x,
                           mine2.pos.toCenterPos().y,
                           mine2.pos.toCenterPos().z,
                           this.fontScale.getValue().intValue(),
                           false,
                           this.fontColr.getColor()
                        );
                     }
                  }
               }
            );
      }
   }

   @EventHandler
   public void onBlockBreakingInfo(BlockBreakingInfoEvent event) {
      if (!this.isOutOfWorld() && event.getActorId() != mc.player.getId()) {
         if (mc.world.getEntityById(event.getActorId()) instanceof PlayerEntity) {
            BlockPos pos = event.getPos();
            PlayerEntity player2 = (PlayerEntity)mc.world.getEntityById(event.getActorId());
            ClientWorld world = mc.world;
            BlockPos pos2 = event.getPos();
            Mine mine2 = new Mine(pos, WorldUtils.estimateBreakTimeMs(player2, world.getBlockState(pos2)), System.currentTimeMillis());
            if (!this.map.containsKey(event.getActorId())) {
               ArrayList list = new ArrayList();
               list.add(mine2);
               this.map.put(event.getActorId(), list);
            } else {
               List list2 = (List)this.map.get(event.getActorId());
               if (this.containsMinePos(list2, event.getPos())) {
                  return;
               }

               if (((List)this.map.get(event.getActorId())).size() == 2) {
                  Map map = this.map;
                  Integer actorId = event.getActorId();
                  ((List)map.get(actorId)).remove(1);
                  ((List)this.map.get(event.getActorId())).add(mine2);
               } else if (this.doubleBreak.getValue()) {
                  ((List)this.map.get(event.getActorId())).add(mine2);
               } else {
                  Map map2 = this.map;
                  Integer actorId2 = event.getActorId();
                  ((List)map2.get(actorId2)).clear();
                  map2 = this.map;
                  Integer actorId3 = event.getActorId();
                  ((List)map2.get(actorId3)).add(mine2);
               }
            }
         }
      }
   }

   public boolean containsMinePos(List list, BlockPos pos) {
      for (Mine mine2 : (Iterable<Mine>) (list)) {
         if (mine2.pos.equals(pos)) {
            return true;
         }
      }

      return false;
   }
}
