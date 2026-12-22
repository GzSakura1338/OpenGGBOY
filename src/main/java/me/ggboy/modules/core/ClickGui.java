package me.ggboy.modules.core;

import java.util.ArrayList;
import java.util.Iterator;
import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.MouseButtonEvent;
import me.ggboy.events.impl.SettingChangedEvent;
import me.ggboy.gui.CategoryPanel;
import me.ggboy.gui.widgets.ColorSettingWidget;
import me.ggboy.gui.widgets.GuiWidget;
import me.ggboy.gui.widgets.ModuleButton;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.render.color.ColorValue;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.ColorSetting;
import me.ggboy.settings.NumberSetting;
import net.minecraft.client.gui.screen.Screen;
public class ClickGui extends Module {
   public BooleanSetting sounds = new BooleanSetting("Sounds", "Plays Minecraft UI sounds when interacting with the client's GUI.", true);
   public BooleanSetting blur = new BooleanSetting("Blur", "Whether or not to blur the background behind the GUI.", true);
   public BooleanSetting showBind = new BooleanSetting("ShowBind", "显示绑定的按键", true);
   public NumberSetting width = new NumberSetting("Width", "按钮宽度", 84, 30, 150);
   public NumberSetting height = new NumberSetting("Height", "按钮高度", 11, 5, 30);
   public NumberSetting scrollSpeed = new NumberSetting("ScrollSpeed", "The speed at which the scrolling of the frames will be at.", 15, 1, 50);
   public ColorSetting color = new ColorSetting("Color", "The color that will be used in the GUI.", new ColorValue(new java.awt.Color(130, 202, 255), true, false));
   public ColorSetting outLineColor = new ColorSetting(
      "OutLineColor", "The color that will be used in the GUI.", new ColorValue(new java.awt.Color(130, 202, 255), true, false)
   );
   public ColorSetting buttonLineColor = new ColorSetting(
      "ButtonLineColor", "The color that will be used in the GUI.", new ColorValue(new java.awt.Color(130, 202, 255), true, false)
   );
   public boolean dragging = false;

   @EventHandler
   public void onMouseButton(MouseButtonEvent event) {
      if (this.dragging && event.getButton() == 0 && event.getAction() == 0) {
         this.dragging = false;
         int i = 6;

         for (CategoryPanel categoryPanel : (Iterable<CategoryPanel>) (GGBoyClient.clickGui.getCategoryPanels())) {
            categoryPanel.setX(i);
            i += categoryPanel.getWidth() + 4;
         }
      }
   }

   @Override
   public void onDisable() {
      Object obj = null;
      mc.setScreen((Screen)obj);
   }

   @EventHandler
   public void onSettingChanged(SettingChangedEvent event) {
      if (event.getSetting().equals(this.width)) {
         ArrayList categoryPanels = GGBoyClient.clickGui.getCategoryPanels();
         Iterator iterator = categoryPanels.iterator();

         while (iterator.hasNext()) {
            CategoryPanel categoryPanel = (CategoryPanel)iterator.next();
            categoryPanel.setWidth(this.width.getValue().intValue());

            for (GuiWidget guiWidget : (Iterable<GuiWidget>) (categoryPanel.getGuiWidgets())) {
               ModuleButton moduleButton = (ModuleButton)guiWidget;

               for (GuiWidget guiWidget2 : (Iterable<GuiWidget>) (moduleButton.getGuiWidgets())) {
                  if (guiWidget2 instanceof ColorSettingWidget colorSettingWidget) {
                     colorSettingWidget.setPickerSize(Math.max(10, this.width.getValue().intValue() - 16));
                  }
               }
            }
         }

         this.dragging = true;
      }

      if (event.getSetting().equals(this.height)) {
         ArrayList categoryPanels2 = GGBoyClient.clickGui.getCategoryPanels();
         Iterator iterator2 = categoryPanels2.iterator();

         while (iterator2.hasNext()) {
            CategoryPanel categoryPanel2 = (CategoryPanel)iterator2.next();
            categoryPanel2.setHeaderHeight(this.height.getValue().intValue());

            for (GuiWidget guiWidget3 : (Iterable<GuiWidget>) (categoryPanel2.getGuiWidgets())) {
               guiWidget3.setHeight(this.height.getValue().intValue());
               ModuleButton moduleButton2 = (ModuleButton)guiWidget3;
               ArrayList guiWidgets = moduleButton2.getGuiWidgets();
               Iterator iterator3 = guiWidgets.iterator();

               while (iterator3.hasNext()) {
                  GuiWidget guiWidget4 = (GuiWidget)iterator3.next();
                  guiWidget4.setHeight(this.height.getValue().intValue());
               }
            }
         }
      }
   }

   public ClickGui() {
      super("ClickGui", "Allows you to change and interact with the client's modules and settings through a GUI.", ModuleCategory.CORE, false, false, false, 344);
   }

   public boolean isRainbowEnabled() {
      return this.color.isSyncWithClientColor() ? ((Color)GGBoyClient.moduleManager.getModule(Color.class)).color.isRainbow() : this.color.isRainbow();
   }

   @Override
   public void onEnable() {
      if (mc.player == null) {
         this.setEnabled(false);
      } else {
         this.dragging = false;
         mc.setScreen(GGBoyClient.clickGui);
      }
   }
}
