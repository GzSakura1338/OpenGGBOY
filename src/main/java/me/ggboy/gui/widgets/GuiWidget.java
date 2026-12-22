package me.ggboy.gui.widgets;

import lombok.Generated;
import me.ggboy.GGBoyClient;
import me.ggboy.api.MinecraftAccess;
import me.ggboy.gui.CategoryPanel;
import me.ggboy.modules.core.ClickGui;
import me.ggboy.settings.Setting;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvents;
public class GuiWidget implements MinecraftAccess {
   private final Setting setting;
   private final CategoryPanel style;
   private int x;
   private int y;
   private int height;
   private int padding = 2;
   private int margin = 5;
   private final String label;
   private boolean active = true;

   @Generated
   public CategoryPanel getPanel() {
      return this.style;
   }

   @Generated
   public int getY() {
      return this.y;
   }

   @Generated
   public void setY(int i) {
      this.y = i;
   }

   public void mouseReleased(double d, double d2, int i) {
   }

   @Generated
   public int getHeight() {
      return this.height;
   }

   @Generated
   public void setPadding(int i) {
      this.padding = i;
   }

   @Generated
   public boolean isActive() {
      return this.active;
   }

   @Generated
   public void setX(int i) {
      this.x = i;
   }

   public GuiWidget(Setting setting, CategoryPanel categoryPanel, int i, String s) {
      this.setting = setting;
      this.style = categoryPanel;
      this.height = i;
      this.label = s;
   }

   public void mouseDragged(double d, double d2, int i, double d3, double d4) {
   }

   @Generated
   public int getPadding() {
      return this.padding;
   }

   public void mouseScrolled(double d, double d2, double d3, double d4) {
   }

   public void charTyped(char c, int i) {
   }

   public void keyPressed(int i, int i2, int i3) {
   }

   @Generated
   public Setting getSetting() {
      return this.setting;
   }

   public boolean isMouseOver(double d, double d2) {
      return this.x + this.padding <= d
         && this.y <= d2
         && this.x + this.getWidth() - this.padding > d
         && this.y + this.getHeight() > d2;
   }

   @Generated
   public String getLabel() {
      return this.label;
   }

   public void playClickSound() {
      if (((ClickGui)GGBoyClient.moduleManager.getModule(ClickGui.class)).sounds.getValue()) {
         mc.getSoundManager().play(PositionedSoundInstance.master(SoundEvents.UI_BUTTON_CLICK, 1.0F));
      }
   }

   @Generated
   public void setActive(boolean flag) {
      this.active = flag;
   }

   @Generated
   public int getX() {
      return this.x;
   }

   @Generated
   public void setMargin(int i) {
      this.margin = i;
   }

   public void render(DrawContext context, int i, int i2, float f) {
   }

   public GuiWidget(CategoryPanel categoryPanel, int i, String s) {
      this.setting = null;
      this.style = categoryPanel;
      this.height = i;
      this.label = s;
   }

   @Generated
   public int getMargin() {
      return this.margin;
   }

   @Generated
   public void setHeight(int i) {
      this.height = i;
   }

   public void mouseClicked(double d, double d2, int i) {
   }

   public int getWidth() {
      return this.style.getWidth();
   }
}
