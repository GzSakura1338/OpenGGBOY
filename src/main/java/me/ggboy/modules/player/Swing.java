package me.ggboy.modules.player;

import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.BooleanVisibility;
import me.ggboy.settings.GroupExpandedVisibility;
import me.ggboy.settings.GroupSetting;
import me.ggboy.settings.ModeSetting;
import me.ggboy.settings.ModeVisibility;
import me.ggboy.settings.NumberSetting;
public class Swing extends Module {
   public ModeSetting hand = new ModeSetting(
      "Hand", "The hand that will be used for swinging.", "Default", new String[]{"Default", "None", "Packet", "Mainhand", "Offhand", "Both"}
   );
   public BooleanSetting noPacket = new BooleanSetting(
      "NoPacket",
      "Only swings clientside, meaning nobody will be able to tell if you're swinging or not.",
      new ModeVisibility(this.hand, "Default", "Mainhand", "Offhand", "Both"),
      false
   );
   public GroupSetting speed = new GroupSetting("Speed", "The category containing all settings related to swing speed.");
   public BooleanSetting modifySpeed = new BooleanSetting("ModifySpeed", "Enabled", "Modifies the speed of your swing animation.", new GroupExpandedVisibility(this.speed), false);
   public NumberSetting speed2 = new NumberSetting(
      "Speed", "Amount", "The speed at which your hand will be swinging.", new BooleanVisibility(this.modifySpeed, true), 15, 1, 20
   );
   public GroupSetting translation = new GroupSetting("Translation", "The category related to the swing translations.");
   public BooleanSetting translateX = new BooleanSetting("TranslateX", "X", "Enables the swing translation on the X axis.", new GroupExpandedVisibility(this.translation), true);
   public BooleanSetting translateY = new BooleanSetting("TranslateY", "Y", "Enables the swing translation on the Y axis.", new GroupExpandedVisibility(this.translation), true);
   public BooleanSetting translateZ = new BooleanSetting("TranslateZ", "Z", "Enables the swing translation on the Z axis.", new GroupExpandedVisibility(this.translation), true);
   public GroupSetting rotation = new GroupSetting("Rotation", "The category related to the swing rotations.");
   public BooleanSetting rotationX = new BooleanSetting("RotationX", "X", "Enables the swing rotation on the X axis.", new GroupExpandedVisibility(this.rotation), true);
   public BooleanSetting rotationY = new BooleanSetting("RotationY", "Y", "Enables the swing rotation on the Y axis.", new GroupExpandedVisibility(this.rotation), true);
   public BooleanSetting rotationZ = new BooleanSetting("RotationZ", "Z", "Enables the swing rotation on the Z axis.", new GroupExpandedVisibility(this.rotation), true);

   public Swing() {
      super("Swing", "Allows you to modify the swing animation and the hand that will be used for swinging.", ModuleCategory.PLAYER);
   }
}
