package me.ggboy.render;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import me.ggboy.GGBoyClient;
import me.ggboy.api.MinecraftAccess;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.events.impl.Render3DEvent;
import me.ggboy.utils.misc.ObjectPool;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
public class BlockBoxRenderer implements MinecraftAccess {
   public static Vec3d vec;
   private static final ObjectPool objectPool = new ObjectPool(BlockBox::new);
   private static final List<BlockBox> blockBoxes = new ArrayList<>();

   public BlockBoxRenderer() {
      GGBoyClient.EVENT_BUS.subscribe(this);
   }

   public static void addBox(BlockPos pos, Color color, Color color2, RenderMode renderMode, int i, int i2, boolean flag, boolean flag2) {
      Iterator iterator = blockBoxes.iterator();

      while (iterator.hasNext()) {
         BlockBox blockBox = (BlockBox)iterator.next();
         if (blockBox.pos.equals(pos)) {
            iterator.remove();
            objectPool.release(blockBox);
         }
      }

      blockBoxes.add(((BlockBox)objectPool.acquire()).set(pos, color, color2, renderMode, i, i2, flag, flag2));
   }

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      if (!blockBoxes.isEmpty()) {
         blockBoxes.forEach(BlockBox::tick);
         Iterator iterator = blockBoxes.iterator();

         while (iterator.hasNext()) {
            BlockBox blockBox = (BlockBox)iterator.next();
            if (blockBox.ticksRemaining <= 0) {
               iterator.remove();
               objectPool.release(blockBox);
            }
         }
      }
   }

   @EventHandler
   public void onRender3D(Render3DEvent event) {
      blockBoxes.forEach(arg -> arg.render(event));
   }
}
