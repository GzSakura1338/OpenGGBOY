package me.ggboy.modules.misc;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Iterator;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.events.impl.Render3DEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.render.RenderUtils;
import me.ggboy.settings.NumberSetting;
import me.ggboy.utils.math.MillisTimer;
import me.ggboy.utils.world.WorldUtils;
import net.minecraft.item.Items;
import net.minecraft.item.SwordItem;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
public class AnvilDupe extends Module {
   public NumberSetting delay = new NumberSetting("Delay", "The delay for placing anvils.", 10, 0, 100);
   private final ArrayList<BlockPos> positions = new ArrayList<>();
   private final ArrayList list = new ArrayList();
   private final MillisTimer millisTimer = new MillisTimer();
   private boolean armed = false;
   private boolean useKeyHeld = false;

   public AnvilDupe() {
      super("AnvilDupe", "Automatically places anvils in whitelisted positions.", ModuleCategory.MISCELLANEOUS);
   }

   @EventHandler
   public void onRender3D(Render3DEvent event) {
      if (!this.isOutOfWorld() && !this.positions.isEmpty()) {
         Iterator iterator2 = this.positions.iterator();

         while (iterator2.hasNext()) {
            BlockPos pos = (BlockPos)iterator2.next();
            RenderUtils.queueFilledBox(event.getMatrices(), new Box(pos), new java.awt.Color(255, 0, 0, 40));
            RenderUtils.queueBoxOutline(event.getMatrices(), new Box(pos), new java.awt.Color(255, 0, 0, 120));
         }
      }
   }

   @EventHandler
    public void onClientTick(ClientTickEvent event) {
        if (this.isOutOfWorld()) {
            return;
        }
        if (AnvilDupe.mc.player.getMainHandStack().getItem() == Items.ANVIL && AnvilDupe.mc.options.sneakKey.isPressed() && !this.armed) {
            this.armed = true;
            this.list.clear();
            this.list.addAll(this.positions);
        }
        if (AnvilDupe.mc.player.getMainHandStack().getItem() instanceof SwordItem) {
            Object object = AnvilDupe.mc.crosshairTarget;
            if (!(object instanceof BlockHitResult)) return;
            BlockHitResult blockHitResult = (BlockHitResult)object;
            object = blockHitResult.getBlockPos().offset(blockHitResult.getSide());
            if (AnvilDupe.mc.options.useKey.isPressed() && !this.useKeyHeld) {
                if (this.positions.contains(object)) {
                    this.positions.remove(object);
                } else {
                    this.positions.add((BlockPos)object);
                }
                this.useKeyHeld = true;
                return;
            }
            this.useKeyHeld = false;
            return;
        }
        if (AnvilDupe.mc.player.getMainHandStack().getItem() != Items.ANVIL) return;
        if (this.list.isEmpty()) return;
        if (!this.armed) return;
        ArrayList arrayList = this.list;
        synchronized (arrayList) {
            Object object = new ArrayList(this.list).iterator();
            Iterator iterator = ((Iterator) object);
            while (true) {
                BlockPos blockPos;
                block14: {
                    block13: {
                        boolean bl;
                        if (!(bl = iterator.hasNext())) break block13;
                        blockPos = (BlockPos)iterator.next();
                        bl = this.millisTimer.hasElapsed(this.delay.getValue().intValue() * 10);
                        if (bl) break block14;
                    }
                    // MONITOREXIT @DISABLED, blocks:[2, 3] lbl37 : MonitorExitStatement: MONITOREXIT : var6_5
                    if (!this.list.isEmpty()) return;
                    this.armed = false;
                    return;
                }
                boolean bl = false;
                BlockPos blockPos2 = blockPos;
                object = blockPos;
                WorldUtils.interactBlockNoSwing((BlockPos)object, WorldUtils.findPlaceDirectionVisible(blockPos2, bl), Hand.MAIN_HAND, true, false);
                this.list.remove(blockPos);
                this.millisTimer.reset();
            }
        }
    }

   @Override
   public void onEnable() {
      this.positions.clear();
   }
}
