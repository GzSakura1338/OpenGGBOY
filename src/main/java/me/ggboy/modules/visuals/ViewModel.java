package me.ggboy.modules.visuals;

import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.RenderFirstPersonItemEvent;
import me.ggboy.events.impl.RenderHeldArmEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.BooleanVisibility;
import me.ggboy.settings.GroupExpandedVisibility;
import me.ggboy.settings.GroupSetting;
import me.ggboy.settings.NumberSetting;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Hand;
import net.minecraft.util.math.RotationAxis;
import org.joml.Vector3d;
public class ViewModel extends Module {
   public GroupSetting speed = new GroupSetting("Speed", "The category containing all settings related to swing speed.");
   public BooleanSetting modifySpeed = new BooleanSetting("ModifySpeed", "Enabled", "Modifies the speed of your swing animation.", new GroupExpandedVisibility(this.speed), false);
   public NumberSetting speed2 = new NumberSetting(
      "Speed", "Amount", "The speed at which your hand will be swinging.", new BooleanVisibility(this.modifySpeed, true), 15, 1, 20
   );
   public GroupSetting main = new GroupSetting("Main", "The category that contains settings relating to modifying the items.");
   public NumberSetting scaleXM = new NumberSetting("ScaleX_M", "ScaleX", "The scaling on of the items the X axis.", new GroupExpandedVisibility(this.main), 1.0F, 0.0F, 5.0F);
   public NumberSetting scaleYM = new NumberSetting("ScaleY_M", "ScaleY", "The scaling on of the items the Y axis.", new GroupExpandedVisibility(this.main), 1.0F, 0.0F, 5.0F);
   public NumberSetting scaleZM = new NumberSetting("ScaleZ_M", "ScaleZ", "The scaling on of the items the Z axis.", new GroupExpandedVisibility(this.main), 1.0F, 0.0F, 5.0F);
   public NumberSetting posXM = new NumberSetting("PosX_M", "PosX", "The pos on of the items the X axis.", new GroupExpandedVisibility(this.main), 0.0F, -3.0F, 3.0F);
   public NumberSetting posYM = new NumberSetting("PosY_M", "PosY", "The pos on of the items the Y axis.", new GroupExpandedVisibility(this.main), 0.0F, -3.0F, 3.0F);
   public NumberSetting posZM = new NumberSetting("PosZ_M", "PosZ", "The pos on of the items the Z axis.", new GroupExpandedVisibility(this.main), 0.0F, -3.0F, 3.0F);
   public NumberSetting rotateXM = new NumberSetting("RotateX_M", "RotateX", "The rotation of the items on the X axis.", new GroupExpandedVisibility(this.main), 0, -180, 180);
   public NumberSetting rotateYM = new NumberSetting("RotateY_M", "RotateY", "The rotation of the items on the Y axis.", new GroupExpandedVisibility(this.main), 0, -180, 180);
   public NumberSetting rotateZM = new NumberSetting("RotateZ_M", "RotateZ", "The rotation of the items on the Z axis.", new GroupExpandedVisibility(this.main), 0, -180, 180);
   public GroupSetting oFF = new GroupSetting("OFF", "The category that contains settings relating to modifying the items.");
   public NumberSetting scaleXO = new NumberSetting("ScaleX_O", "ScaleX", "The scaling on of the items the X axis.", new GroupExpandedVisibility(this.oFF), 1.0F, 0.0F, 5.0F);
   public NumberSetting scaleYO = new NumberSetting("ScaleY_O", "ScaleY", "The scaling on of the items the Y axis.", new GroupExpandedVisibility(this.oFF), 1.0F, 0.0F, 5.0F);
   public NumberSetting scaleZO = new NumberSetting("ScaleZ_O", "ScaleZ", "The scaling on of the items the Z axis.", new GroupExpandedVisibility(this.oFF), 1.0F, 0.0F, 5.0F);
   public NumberSetting posXO = new NumberSetting("PosX_O", "PosX", "The pos on of the items the X axis.", new GroupExpandedVisibility(this.oFF), 0.0F, -3.0F, 3.0F);
   public NumberSetting posYO = new NumberSetting("PosY_O", "PosY", "The pos on of the items the Y axis.", new GroupExpandedVisibility(this.oFF), 0.0F, -3.0F, 3.0F);
   public NumberSetting posZO = new NumberSetting("PosZ_O", "PosZ", "The pos on of the items the Z axis.", new GroupExpandedVisibility(this.oFF), 0.0F, -3.0F, 3.0F);
   public NumberSetting rotateXO = new NumberSetting("RotateX_O", "RotateX", "The rotation of the items on the X axis.", new GroupExpandedVisibility(this.oFF), 0, -180, 180);
   public NumberSetting rotateYO = new NumberSetting("RotateY_O", "RotateY", "The rotation of the items on the Y axis.", new GroupExpandedVisibility(this.oFF), 0, -180, 180);
   public NumberSetting rotateZO = new NumberSetting("RotateZ_O", "RotateZ", "The rotation of the items on the Z axis.", new GroupExpandedVisibility(this.oFF), 0, -180, 180);
   public GroupSetting arm = new GroupSetting("Arm", "The category that contains settings relating to modifying the items.");
   public NumberSetting scaleXA = new NumberSetting("ScaleX_A", "ScaleX", "The scaling on of the items the X axis.", new GroupExpandedVisibility(this.arm), 1.0F, 0.0F, 5.0F);
   public NumberSetting scaleYA = new NumberSetting("ScaleY_A", "ScaleY", "The scaling on of the items the Y axis.", new GroupExpandedVisibility(this.arm), 1.0F, 0.0F, 5.0F);
   public NumberSetting scaleZA = new NumberSetting("ScaleZ_A", "ScaleZ", "The scaling on of the items the Z axis.", new GroupExpandedVisibility(this.arm), 1.0F, 0.0F, 5.0F);
   public NumberSetting posXA = new NumberSetting("PosX_A", "PosX", "The pos on of the items the X axis.", new GroupExpandedVisibility(this.arm), 0.0F, -3.0F, 3.0F);
   public NumberSetting posYA = new NumberSetting("PosY_A", "PosY", "The pos on of the items the Y axis.", new GroupExpandedVisibility(this.arm), 0.0F, -3.0F, 3.0F);
   public NumberSetting posZA = new NumberSetting("PosZ_A", "PosZ", "The pos on of the items the Z axis.", new GroupExpandedVisibility(this.arm), 0.0F, -3.0F, 3.0F);
   public NumberSetting rotateXA = new NumberSetting("RotateX_A", "RotateX", "The rotation of the items on the X axis.", new GroupExpandedVisibility(this.arm), 0, -180, 180);
   public NumberSetting rotateYA = new NumberSetting("RotateY_A", "RotateY", "The rotation of the items on the Y axis.", new GroupExpandedVisibility(this.arm), 0, -180, 180);
   public NumberSetting rotateZA = new NumberSetting("RotateZ_A", "RotateZ", "The rotation of the items on the Z axis.", new GroupExpandedVisibility(this.arm), 0, -180, 180);

   private void rotateStack(Object obj, Object obj2) {
      ((MatrixStack)obj).multiply(RotationAxis.POSITIVE_X.rotationDegrees((float)((Vector3d)obj2).x));
      ((MatrixStack)obj).multiply(RotationAxis.POSITIVE_Y.rotationDegrees((float)((Vector3d)obj2).y));
      ((MatrixStack)obj).multiply(RotationAxis.POSITIVE_Z.rotationDegrees((float)((Vector3d)obj2).z));
   }

   private void translateStack(Object obj, Object obj2) {
      ((MatrixStack)obj).translate((float)((Vector3d)obj2).x, (float)((Vector3d)obj2).y, (float)((Vector3d)obj2).z);
   }

   @EventHandler
   public void onRenderHeldArm(RenderHeldArmEvent event) {
      this.rotateStack(
         event.matrices,
         new Vector3d(this.rotateXA.getValue().floatValue(), this.rotateYA.getValue().floatValue(), this.rotateZA.getValue().floatValue())
      );
      this.scaleStack(
         event.matrices, new Vector3d(this.scaleXA.getValue().floatValue(), this.scaleYA.getValue().floatValue(), this.scaleZA.getValue().floatValue())
      );
      this.translateStack(
         event.matrices, new Vector3d(this.posXA.getValue().floatValue(), this.posYA.getValue().floatValue(), this.posZA.getValue().floatValue())
      );
   }

   @EventHandler
   public void onRenderFirstPersonItem(RenderFirstPersonItemEvent event) {
      if (event.hand == Hand.MAIN_HAND) {
         this.rotateStack(
            event.matrices,
            new Vector3d(this.rotateXM.getValue().floatValue(), this.rotateYM.getValue().floatValue(), this.rotateZM.getValue().floatValue())
         );
         this.scaleStack(
            event.matrices,
            new Vector3d(this.scaleXM.getValue().floatValue(), this.scaleYM.getValue().floatValue(), this.scaleZM.getValue().floatValue())
         );
         MatrixStack matrices = event.matrices;
         Vector3d vector3d = new Vector3d(this.posXM.getValue().floatValue(), this.posYM.getValue().floatValue(), this.posZM.getValue().floatValue());
         MatrixStack matrices2 = matrices;
         this.translateStack(matrices2, vector3d);
      } else {
         MatrixStack matrices3 = event.matrices;
         Vector3d vector3d2 = new Vector3d(this.rotateXO.getValue().floatValue(), this.rotateYO.getValue().floatValue(), this.rotateZO.getValue().floatValue());
         MatrixStack matrices4 = matrices3;
         this.rotateStack(matrices4, vector3d2);
         this.scaleStack(
            event.matrices,
            new Vector3d(this.scaleXO.getValue().floatValue(), this.scaleYO.getValue().floatValue(), this.scaleZO.getValue().floatValue())
         );
         this.translateStack(
            event.matrices, new Vector3d(this.posXO.getValue().floatValue(), this.posYO.getValue().floatValue(), this.posZO.getValue().floatValue())
         );
      }
   }

   private void scaleStack(Object obj, Object obj2) {
      ((MatrixStack)obj).scale((float)((Vector3d)obj2).x, (float)((Vector3d)obj2).y, (float)((Vector3d)obj2).z);
   }

   public ViewModel() {
      super("ViewModel", "修改手部样式", ModuleCategory.VISUALS);
      this.setDescription("手部视图调整");
   }
}
