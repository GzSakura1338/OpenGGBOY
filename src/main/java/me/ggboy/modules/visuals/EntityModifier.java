package me.ggboy.modules.visuals;

import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.render.color.ColorValue;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.BooleanVisibility;
import me.ggboy.settings.ColorSetting;
import me.ggboy.settings.GroupExpandedVisibility;
import me.ggboy.settings.GroupSetting;
import me.ggboy.settings.NumberSetting;
public class EntityModifier extends Module {
   public GroupSetting players = new GroupSetting("Players", "The category for the settings related to player models.");
   public BooleanSetting players2 = new BooleanSetting("Players", "Enabled", "Whether or not to modify player rendering.", new GroupExpandedVisibility(this.players), true);
   public ColorSetting playerColor = new ColorSetting(
      "PlayerColor",
      "Color",
      "The color that will be applied to the player models.",
      new GroupExpandedVisibility(this.players),
      new ColorValue(new java.awt.Color(255, 255, 255, 255), false, false)
   );
   public BooleanSetting dynamicColor = new BooleanSetting("DynamicColor", "根据血量渲染玩家透明度", new GroupExpandedVisibility(this.players), false);
   public BooleanSetting dynamicScale = new BooleanSetting("DynamicScale", "根据血量渲染玩家大小", new GroupExpandedVisibility(this.players), false);
   public NumberSetting minScale = new NumberSetting("MinScale", "根据血量渲染玩家大小，最小值", new BooleanVisibility(this.dynamicScale, true), 0.0F, 0.3F, 1.0F);
   public NumberSetting dynamicRange = new NumberSetting("DynamicRange", "根据血量渲染玩家大小", new GroupExpandedVisibility(this.players), 3.0F, 0.0F, 10.0F);
   public NumberSetting playerScale = new NumberSetting(
      "PlayerScale", "Scale", "The scale that will be applied to the player models.", new GroupExpandedVisibility(this.players), 1.0, 0.0, 10.0
   );
   public GroupSetting crystals = new GroupSetting("Crystals", "The category for the settings related to crystal models.");
   public BooleanSetting crystals2 = new BooleanSetting("Crystals", "Enabled", "Whether or not to modify crystal rendering.", new GroupExpandedVisibility(this.crystals), true);
   public ColorSetting crystalColor = new ColorSetting(
      "CrystalColor",
      "Color",
      "The color that will be applied to the crystal models.",
      new GroupExpandedVisibility(this.crystals),
      new ColorValue(new java.awt.Color(255, 255, 255, 255), false, false)
   );
   public NumberSetting crystalScale = new NumberSetting(
      "CrystalScale", "Scale", "The scale that will be applied to the crystal models.", new GroupExpandedVisibility(this.crystals), 1.0, 0.0, 10.0
   );
   public NumberSetting crystalSpeed = new NumberSetting(
      "CrystalSpeed", "Speed", "The modifier that will be applied to the speed of crystal rotations.", new GroupExpandedVisibility(this.crystals), 1.0F, 0.0F, 10.0F
   );
   public NumberSetting crystalBounce = new NumberSetting(
      "CrystalBounce", "Bounce", "The modifier that will be applied to the bouncing of crystals.", new GroupExpandedVisibility(this.crystals), 1.0F, 0.0F, 10.0F
   );
   public BooleanSetting inner = new BooleanSetting(
      "Inner", "Inner", "The modifier that will be applied to the bouncing of crystals.", new GroupExpandedVisibility(this.crystals), true
   );
   public BooleanSetting outer = new BooleanSetting(
      "Outer", "Outer", "The modifier that will be applied to the bouncing of crystals.", new GroupExpandedVisibility(this.crystals), true
   );
   public BooleanSetting cube = new BooleanSetting("Cube", "Cube", "The modifier that will be applied to the bouncing of crystals.", new GroupExpandedVisibility(this.crystals), true);
   public GroupSetting items = new GroupSetting("Items", "The category for the settings related to item models.");
   public BooleanSetting items2 = new BooleanSetting("Items", "Enabled", "Whether or not to modify item rendering.", new GroupExpandedVisibility(this.items), true);
   public ColorSetting itemColor = new ColorSetting(
      "ItemColor",
      "Color",
      "The color that will be applied to the item models.",
      new GroupExpandedVisibility(this.items),
      new ColorValue(new java.awt.Color(255, 255, 255, 255), false, false)
   );
   public BooleanSetting itemGlobal = new BooleanSetting(
      "ItemGlobal", "Global", "Applies the modifications to every single item regardless of where it is.", new GroupExpandedVisibility(this.items), false
   );

   public EntityModifier() {
      super("EntityModifier", "Lets you customize the rendering of entities.", ModuleCategory.VISUALS);
      this.setDescription("实体模型");
   }
}
