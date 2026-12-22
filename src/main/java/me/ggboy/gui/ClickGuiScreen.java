package me.ggboy.gui;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Optional;
import java.util.function.Predicate;
import lombok.Generated;
import me.ggboy.GGBoyClient;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.modules.core.ClickGui;
import me.ggboy.render.Render2DUtils;
import me.ggboy.render.color.ColorUtil;
import me.ggboy.utils.math.MillisTimer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
public class ClickGuiScreen extends Screen {
   private final ArrayList<CategoryPanel> categoryPanels = new ArrayList<>();
   private final ArrayList list = new ArrayList();
   private final DraggableHudPanel draggableHudPanel;
   private final MillisTimer millisTimer = new MillisTimer();
   private boolean open = false;
   private Color color = null;
   private int backgroundAlpha = 100;

   @Override
   public boolean mouseReleased(double d, double d2, int i) {
      for (CategoryPanel categoryPanel : this.categoryPanels) {
         categoryPanel.mouseReleased(d, d2, i);
      }

      this.draggableHudPanel.mouseReleased(d, d2, i);
      return super.mouseReleased(d, d2, i);
   }

   @Generated
   public void setBackgroundAlpha(int i) {
      this.backgroundAlpha = i;
   }

   @Override
   public boolean mouseDragged(double d, double d2, int i, double d3, double d4) {
      for (CategoryPanel categoryPanel : this.categoryPanels) {
         categoryPanel.mouseDragged(d, d2, i, d3, d4);
      }

      return super.mouseDragged(d, d2, i, d3, d4);
   }

   @Generated
   public int getBackgroundAlpha() {
      return this.backgroundAlpha;
   }

   @Generated
   public boolean isOpen() {
      return this.open;
   }

   public static Color getThemeColor(int i, int i2) {
      Color color = ((ClickGui)GGBoyClient.moduleManager.getModule(ClickGui.class)).isRainbowEnabled()
         ? ColorUtil.rainbowOpaque(i * 10L)
         : ((ClickGui)GGBoyClient.moduleManager.getModule(ClickGui.class)).color.getColor();
      return ColorUtil.withAlpha(color, i2);
   }

   @Generated
   public void setOpen(boolean flag) {
      this.open = flag;
   }

   @Generated
   public ArrayList getCategoryPanels() {
      return this.categoryPanels;
   }

   @Override
   public void renderBackground(DrawContext context, int i, int i2, float f) {
      if (((ClickGui)GGBoyClient.moduleManager.getModule(ClickGui.class)).blur.getValue()) {
         this.applyBlur();
      }

      Render2DUtils.fillRect(context.getMatrices(), 0.0F, 0.0F, this.width, this.height, new Color(0, 0, 0, this.backgroundAlpha));
   }

   @Override
   public boolean charTyped(char c, int i) {
      for (CategoryPanel categoryPanel : this.categoryPanels) {
         categoryPanel.charTyped(c, i);
      }

      return super.charTyped(c, i);
   }

   @Override
   public boolean mouseScrolled(double d, double d2, double d3, double d4) {
      for (CategoryPanel categoryPanel : this.categoryPanels) {
         categoryPanel.mouseScrolled(d, d2, d3, d4);
      }

      Optional optional = this.hoveredElement(d, d2);
      Predicate predicate = arg -> ((Element) arg).mouseScrolled(d, d2, d3, d4);
      return optional.filter(predicate).isPresent();
   }

   @Override
   public boolean mouseClicked(double d, double d2, int i) {
      for (CategoryPanel categoryPanel : this.categoryPanels) {
         categoryPanel.mouseClicked(d, d2, i);
      }

      this.draggableHudPanel.mouseClicked(d, d2, i);
      return super.mouseClicked(d, d2, i);
   }

   public static Color getButtonLineColor(int i, int i2) {
      Color color = ((ClickGui)GGBoyClient.moduleManager.getModule(ClickGui.class)).isRainbowEnabled()
         ? ColorUtil.rainbowOpaque(i * 10L)
         : ((ClickGui)GGBoyClient.moduleManager.getModule(ClickGui.class)).buttonLineColor.getColor();
      return ColorUtil.withAlpha(color, i2);
   }

   @Override
   public void close() {
      super.close();
      ClickGui clickGui = (ClickGui)GGBoyClient.moduleManager.getModule(ClickGui.class);
      boolean flag = false;
      clickGui.setEnabled(flag);
   }

   @Generated
   public void setColor(Color color) {
      this.color = color;
   }

   @Override
   public boolean keyPressed(int i, int i2, int i3) {
      for (CategoryPanel categoryPanel : this.categoryPanels) {
         categoryPanel.keyPressed(i, i2, i3);
      }

      return super.keyPressed(i, i2, i3);
   }

   @Generated
   public Color getColor() {
      return this.color;
   }

   @Generated
   public DraggableHudPanel getDraggableHudPanel() {
      return this.draggableHudPanel;
   }

   public static Color getOutlineColor(int i, int i2) {
      Color color = ((ClickGui)GGBoyClient.moduleManager.getModule(ClickGui.class)).isRainbowEnabled()
         ? ColorUtil.rainbowOpaque(i * 10L)
         : ((ClickGui)GGBoyClient.moduleManager.getModule(ClickGui.class)).outLineColor.getColor();
      return ColorUtil.withAlpha(color, i2);
   }

   @Override
   public void render(DrawContext context, int i, int i2, float f) {
      super.render(context, i, i2, f);
      if (this.millisTimer.hasElapsed(400L)) {
         this.open = !this.open;
         this.millisTimer.reset();
      }

      this.draggableHudPanel.setDescription("");

      for (CategoryPanel categoryPanel : this.categoryPanels) {
         categoryPanel.render(context, i, i2, f);
      }

      this.draggableHudPanel.render(context, i, i2, f);
   }

   public ClickGuiScreen() {
      super(Text.literal("ggboy-click-gui"));
      int i = 6;
      ModuleCategory[] values = ModuleCategory.values();
      int i2 = values.length;
      int i3 = 0;

      do {
         ModuleCategory moduleCategory = values[i3];
         ArrayList categoryPanels = this.categoryPanels;
         Class<ClickGui> classValue = ClickGui.class;
         int i4 = ((ClickGui)GGBoyClient.moduleManager.getModule(classValue)).width.getValue().intValue();
         Class<ClickGui> classValue2 = ClickGui.class;
         categoryPanels.add(new CategoryPanel(moduleCategory, i, 3, i4, ((ClickGui)GGBoyClient.moduleManager.getModule(classValue2)).height.getValue().intValue()));
         Class<ClickGui> classValue3 = ClickGui.class;
         i += ((ClickGui)GGBoyClient.moduleManager.getModule(classValue3)).width.getValue().intValue() + 4;
      } while (++i3 < 6);

      this.draggableHudPanel = new DraggableHudPanel(i, 3, 200, 13);
   }

   @Generated
   public MillisTimer getMillisTimer() {
      return this.millisTimer;
   }

   @Override
   public boolean shouldPause() {
      return false;
   }

   @Generated
   public ArrayList getList() {
      return this.list;
   }
}
