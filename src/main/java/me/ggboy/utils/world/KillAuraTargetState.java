package me.ggboy.utils.world;

import java.util.ArrayList;
import java.util.List;
import me.ggboy.modules.combat.KillAura;
import me.ggboy.utils.math.Stopwatch;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
public class KillAuraTargetState {
   public ArrayList list = new ArrayList();
   public ArrayList<BlockPos> positions = new ArrayList<>();
   public Stopwatch stopwatch = new Stopwatch();
   public Stopwatch lastHitTimer = new Stopwatch();
   public PlayerEntity player;
   public int hitCount;

   public KillAuraTargetState(KillAura killAura, List list, PlayerEntity player) {
      for (int i = 0; i < list.size(); i++) {
         this.list.add(((BlockPos)list.get(i)).down());
      }

      this.positions.addAll(this.list);
      this.hitCount = 0;
      this.player = player;
      this.stopwatch.reset();
      this.lastHitTimer.reset();
   }

   public List getFilteredPositions() {
      ArrayList list = new ArrayList();
      ArrayList list2 = new ArrayList();
      list.addAll(this.list);
      list2.addAll(this.list);

      for (int i = 0; i < this.hitCount; i++) {
         list.clear();

         for (BlockPos pos : (Iterable<BlockPos>) (list2)) {
            for (Direction direction : Direction.values()) {
               if (direction != Direction.DOWN && direction != Direction.UP) {
                  BlockPos pos2 = pos.offset(direction);
                  if (!((List)list).contains(pos2) && !list2.contains(pos2)) {
                     ((List)list).add(pos2);
                  }
               }
            }
         }

         list2.addAll(list);
      }

      this.positions.clear();
      this.positions.addAll(list);
      this.recordHit();
      return list;
   }

   public void recordHit() {
      this.hitCount++;
      this.stopwatch.reset();
   }
}
