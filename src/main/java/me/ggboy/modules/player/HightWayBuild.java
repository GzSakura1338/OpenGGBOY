package me.ggboy.modules.player;

import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.settings.NumberSetting;
import me.ggboy.utils.world.HighwayDirection;
import net.minecraft.util.math.BlockPos;
public class HightWayBuild extends Module {
   public NumberSetting leftRange = new NumberSetting("LeftRange", "距离左边几格.", 1, 1, 5);
   public NumberSetting rightRange = new NumberSetting("RightRange", "距离右边几格", 1, 1, 5);
   public BlockPos pos = null;
   public BlockPos leftBoundPos = null;
   public BlockPos rightBoundPos = null;
   public HighwayDirection highwayDirection = HighwayDirection.North;

   @Override
   public void onEnable() {
      if (!this.isInWorld()) {
         this.setEnabled(false);
      } else {
         this.highwayDirection = getHighwayDirection(mc.player.getYaw());
         this.pos = mc.player.getBlockPos();
         switch (this.highwayDirection) {
            case North:
               this.leftBoundPos = this.pos.add(this.leftRange.getValue().intValue() * -1, 0, 0);
               this.rightBoundPos = this.pos.add(this.rightRange.getValue().intValue(), 0, 0);
               break;
            case South:
               this.leftBoundPos = this.pos.add(this.leftRange.getValue().intValue(), 0, 0);
               this.rightBoundPos = this.pos.add(this.rightRange.getValue().intValue() * -1, 0, 0);
               break;
            case East:
               this.leftBoundPos = this.pos.add(0, 0, this.leftRange.getValue().intValue() * -1);
               BlockPos pos = this.pos;
               int i = this.rightRange.getValue().intValue();
               byte b = 0;
               byte b2 = 0;
               this.rightBoundPos = pos.add(b2, b, i);
               break;
            case West:
               this.leftBoundPos = this.pos.add(0, 0, this.rightRange.getValue().intValue());
               this.rightBoundPos = this.pos.add(0, 0, this.leftRange.getValue().intValue() * -1);
               break;
            default:
               this.leftBoundPos = this.pos.add(this.leftRange.getValue().intValue() * -1, 0, 0);
               this.rightBoundPos = this.pos.add(this.rightRange.getValue().intValue(), 0, 0);
         }
      }
   }

   public void onTickCheck(ClientTickEvent event) {
      if (!this.isInWorld()) {
         this.setEnabled(false);
      } else if (!this.isAlignedOnHighway()) {
         this.sendInfoMessage("位置错误");
         this.setEnabled(false);
      }
   }

   public HightWayBuild() {
      super("HightWayBuild", "高速建造", ModuleCategory.PLAYER);
      this.setDescription("建造高速");
   }

   public Boolean isAlignedOnHighway() {
      BlockPos blockPos = mc.player.getBlockPos();
      if (mc.player.getBlockY() != this.pos.getY()) {
         return false;
      } else {
         switch (this.highwayDirection) {
            case North:
               if (mc.player.getBlockX() >= this.leftBoundPos.getX() && mc.player.getBlockX() <= this.rightBoundPos.getX()) {
                  break;
               }

               return false;
            case South:
               if (mc.player.getBlockX() >= this.rightBoundPos.getX() && mc.player.getBlockX() <= this.leftBoundPos.getX()) {
                  break;
               }

               return false;
            case East:
               if (mc.player.getBlockZ() >= this.leftBoundPos.getX() && mc.player.getBlockZ() <= this.rightBoundPos.getX()) {
                  break;
               }

               return false;
            case West:
               if (mc.player.getBlockZ() < this.rightBoundPos.getX() || mc.player.getBlockZ() > this.leftBoundPos.getX()) {
                  return false;
               }
            case NorthEast:
            case NorthWest:
            case SouthEast:
            case SouthWest:
         }

         return true;
      }
   }

   public static HighwayDirection getHighwayDirection(float f) {
      f %= 360.0F;
      if (f < 0.0F) {
         f += 360.0F;
      }

      if (f >= 337.5 || f < 22.5) {
         return HighwayDirection.South;
      } else if (f >= 22.5 && f < 67.5) {
         return HighwayDirection.SouthWest;
      } else if (f >= 67.5 && f < 112.5) {
         return HighwayDirection.West;
      } else if (f >= 112.5 && f < 157.5) {
         return HighwayDirection.NorthWest;
      } else if (f >= 157.5 && f < 202.5) {
         return HighwayDirection.North;
      } else if (f >= 202.5 && f < 247.5) {
         return HighwayDirection.NorthEast;
      } else if (f >= 247.5 && f < 292.5) {
         return HighwayDirection.East;
      } else {
         return f >= 292.5 && f < 337.5 ? HighwayDirection.SouthEast : HighwayDirection.North;
      }
   }

   @Override
   public void onDisable() {
      this.highwayDirection = HighwayDirection.North;
   }
}
