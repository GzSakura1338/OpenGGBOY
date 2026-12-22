package me.ggboy.modules.movement;

import lombok.Generated;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.BooleanVisibility;
import me.ggboy.utils.math.MillisTimer;
import net.minecraft.util.math.Vec3d;
public class HitboxDesync extends Module {
   public BooleanSetting alternating = new BooleanSetting("Alternating", "Modifies your position in such a way that it messes with other clients.", false);
   public BooleanSetting minimal = new BooleanSetting(
      "Minimal", "Makes alternating minimal, only required on certain servers.", new BooleanVisibility(this.alternating, true), false
   );
   public BooleanSetting specific = new BooleanSetting(
      "Specific", "Specific alternating mode, only required against certain clients.", new BooleanVisibility(this.alternating, true), false
   );
   public BooleanSetting close = new BooleanSetting("Close", "Whether or not to have the surround place blocks on desynced positions.", false);
   public BooleanSetting selfDisable = new BooleanSetting(
      "SelfDisable", "Toggles off the module after having desynced your hitbox.", new BooleanVisibility(this.alternating, false), true
   );
   public BooleanSetting jumpDisable = new BooleanSetting(
      "JumpDisable", "Toggles off the module whenever your Y level changes.", new BooleanVisibility(this.alternating, true), true
   );
   private final MillisTimer millisTimer = new MillisTimer();
   private double startY;

   public HitboxDesync() {
      super("HitboxDesync", "Precisely offsets your position to glitch out Minecraft hitbox calculations.", ModuleCategory.MOVEMENT);
   }

   @Generated
   public MillisTimer getMillisTimer() {
      return this.millisTimer;
   }

   @Override
   public void onEnable() {
      if (mc.player != null && mc.world != null) {
         this.startY = mc.player.getY();
      } else {
         this.setEnabled(false);
      }
   }

   @EventHandler(priority = Integer.MAX_VALUE)
   public void onClientTick(ClientTickEvent event) {
      if (!this.isOutOfWorld() && (!this.jumpDisable.getValue() || mc.player.getY() == this.startY)) {
         double d;
         double d2;
         double d3;
         double d4;
         byte b;
         label78: {
            label95: {
               Vec3d toCenterPos = mc.player.getBlockPos().toCenterPos();
               double d5 = this.minimal.getValue() ? 0.001 : 0.002;
               d2 = this.specific.getValue() ? 500.0 : 1500.0;
               label66:
               if (this.millisTimer.hasElapsed(d2) && this.alternating.getValue() && !mc.player.isSneaking()) {
                  label62: {
                     if (toCenterPos.x - mc.player.getX() > 0.0) {
                        if (toCenterPos.z - mc.player.getZ() > 0.0) {
                           d3 = toCenterPos.x + d5 * 1.0;
                           d4 = 0.20000000009497754;
                           b = -1;
                           break label62;
                        }

                        d3 = toCenterPos.x + d5 * 1.0;
                        d4 = 0.20000000009497754;
                        b = -1;
                     } else {
                        if (toCenterPos.z - mc.player.getZ() > 0.0) {
                           d3 = toCenterPos.x + d5 * -1.0;
                           d4 = 0.20000000009497754;
                           b = 1;
                           break label62;
                        }

                        d3 = toCenterPos.x + d5 * -1.0;
                        d4 = 0.20000000009497754;
                        b = 1;
                     }

                     d = d3 + d4 * b;
                     d3 = toCenterPos.z;
                     d4 = d5;
                     break label66;
                  }

                  d = d3 + d4 * b;
                  d3 = toCenterPos.z;
                  d4 = d5;
                  break label95;
               } else {
                  label94: {
                     label74: {
                        if (toCenterPos.x - mc.player.getX() > 0.0) {
                           if (toCenterPos.z - mc.player.getZ() > 0.0) {
                              d3 = toCenterPos.x + 0.0;
                              d4 = 0.20000000009497754;
                              b = -1;
                              break label74;
                           }

                           d3 = toCenterPos.x + 0.0;
                           d4 = 0.20000000009497754;
                           b = -1;
                        } else {
                           if (toCenterPos.z - mc.player.getZ() > 0.0) {
                              d3 = toCenterPos.x + -0.0;
                              d4 = 0.20000000009497754;
                              b = 1;
                              break label74;
                           }

                           d3 = toCenterPos.x + -0.0;
                           d4 = 0.20000000009497754;
                           b = 1;
                        }

                        d = d3 + d4 * b;
                        d3 = toCenterPos.z;
                        d4 = 0.0;
                        break label94;
                     }

                     d = d3 + d4 * b;
                     d3 = toCenterPos.z;
                     d4 = 0.0;
                     break label95;
                  }
               }

               d3 += d4 * -1.0;
               d4 = 0.2000000000949811;
               b = 1;
               break label78;
            }

            d3 += d4 * 1.0;
            d4 = 0.2000000000949811;
            b = -1;
         }

         double d6 = d3 + d4 * b;
         mc.player.setPosition(d, mc.player.getY(), d6);
         if (this.millisTimer.hasElapsed(d2)) {
            this.millisTimer.reset();
         }

         if (this.selfDisable.getValue() && !this.alternating.getValue()) {
            this.setEnabled(false);
         }
      } else {
         this.setEnabled(false);
      }
   }
}
