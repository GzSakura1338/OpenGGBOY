package me.ggboy.gui.widgets;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Objects;
import lombok.Generated;
import me.ggboy.GGBoyClient;
import me.ggboy.gui.CategoryPanel;
import me.ggboy.gui.ClickGuiScreen;
import me.ggboy.managers.FontManager;
import me.ggboy.modules.Module;
import me.ggboy.modules.core.ClickGui;
import me.ggboy.modules.core.Font;
import me.ggboy.render.Render2DUtils;
import me.ggboy.render.font.CustomFont;
import me.ggboy.settings.BindSetting;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.ColorSetting;
import me.ggboy.settings.GroupSetting;
import me.ggboy.settings.KeyCodes;
import me.ggboy.settings.ModeSetting;
import me.ggboy.settings.NumberSetting;
import me.ggboy.settings.RegistryListSetting;
import me.ggboy.settings.Setting;
import me.ggboy.settings.StringSetting;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Formatting;
import org.apache.commons.lang3.StringUtils;
public class ModuleButton extends GuiWidget {
   private final Module module;
   private boolean expanded = false;
   private final ArrayList<GuiWidget> guiWidgets = new ArrayList<>();
   private boolean hovered = false;

   @Generated
   public void setHovered(boolean flag) {
      this.hovered = flag;
   }

   @Generated
   public ArrayList getGuiWidgets() {
      return this.guiWidgets;
   }

   public ModuleButton(Module module, CategoryPanel categoryPanel, int i) {
      super(categoryPanel, i, module.getDisplayName());
      this.module = module;
      Iterator iterator = module.getSettings().iterator();

      while (iterator.hasNext()) {
         Setting setting = (Setting)iterator.next();
         if (setting instanceof BooleanSetting booleanSetting) {
            this.guiWidgets.add(new BooleanSettingWidget(booleanSetting, categoryPanel, i));
         } else if (setting instanceof NumberSetting numberSetting) {
            this.guiWidgets.add(new NumberSettingWidget(numberSetting, categoryPanel, i));
         } else if (setting instanceof GroupSetting groupSetting) {
            ArrayList guiWidgets = this.guiWidgets;
            GroupSettingWidget groupSettingWidget = new GroupSettingWidget(groupSetting, categoryPanel, i);
            guiWidgets.add(groupSettingWidget);
         } else if (setting instanceof BindSetting bindSetting) {
            this.guiWidgets.add(new BindSettingWidget(bindSetting, categoryPanel, i));
         } else if (setting instanceof ModeSetting modeSetting) {
            this.guiWidgets.add(new ModeSettingWidget(modeSetting, categoryPanel, i));
         } else if (setting instanceof RegistryListSetting registryListSetting) {
            this.guiWidgets.add(new RegistryListSettingWidget(registryListSetting, categoryPanel, i));
         } else if (setting instanceof StringSetting stringSetting) {
            ArrayList guiWidgets2 = this.guiWidgets;
            StringSettingWidget stringSettingWidget = new StringSettingWidget(stringSetting, categoryPanel, i);
            guiWidgets2.add(stringSettingWidget);
         } else if (setting instanceof ColorSetting colorSetting) {
            ArrayList guiWidgets3 = this.guiWidgets;
            ColorSettingWidget colorSettingWidget = new ColorSettingWidget(colorSetting, categoryPanel, i);
            guiWidgets3.add(colorSettingWidget);
         }
      }
   }

   @Override
   public boolean isMouseOver(double d, double d2) {
      boolean flag;
      if (this.getX() + this.getPadding() <= d
         && this.getY() <= d2
         && this.getX() + this.getWidth() - this.getPadding() > d
         && this.getY() + this.getHeight() > d2) {
         flag = true;
         if (!this.hovered) {
            this.hovered = true;
            GGBoyClient.soundManager.playKeyPress();
         }
      } else {
         flag = false;
         this.hovered = false;
      }

      return flag;
   }

   @Override
   public void mouseClicked(double d, double d2, int i) {
      if (this.isMouseOver(d, d2)) {
         if (i == 0) {
            Module module = this.module;
            boolean flag = !this.module.isEnabled();
            module.setEnabled(flag);
            this.playClickSound();
         } else if (i == 1) {
            this.expanded = !this.expanded;
            this.playClickSound();
         }
      }

      if (this.expanded) {
         Iterator iterator = this.guiWidgets.iterator();

         while (iterator.hasNext()) {
            GuiWidget guiWidget = (GuiWidget)iterator.next();
            if (guiWidget.isActive()) {
               guiWidget.mouseClicked(d, d2, i);
            }
         }
      }
   }

   public String getBindLabel() {
      return this.module.getBindKey() == 0 ? "" : KeyCodes.getKeyName(this.module.getBindKey()).toUpperCase();
   }

   @Generated
   public boolean isExpanded() {
      return this.expanded;
   }

   @Generated
   public void setExpanded(boolean flag) {
      this.expanded = flag;
   }

   @Override
   public void render(DrawContext context, int i, int i2, float f) {
      if (this.isMouseOver(i, i2) && GGBoyClient.clickGui.getDraggableHudPanel().getDescription().isEmpty()) {
         GGBoyClient.clickGui.getDraggableHudPanel().setDescription(this.getLabel());
      }

      boolean flag = this.module.isEnabled();
      int i3 = this.getY();
      short s;
      if (flag) {
         s = 155;
      } else {
         flag = this.isMouseOver(i, i2);
         if (flag) {
            s = 155;
         } else {
            s = 30;
         }
      }

      Color color = ClickGuiScreen.getThemeColor(i3, s);
      Color color2 = ClickGuiScreen.getButtonLineColor(this.getY(), 155);
      Render2DUtils.fillGradientRect(
         context.getMatrices(),
         this.getX() + this.getPadding(),
         this.getY(),
         this.getX() + this.getWidth() - this.getPadding(),
         this.getY() + this.getHeight() - 1,
         color,
         color2
      );
      Render2DUtils.drawVerticalLine(
         context.getMatrices(),
         this.getX() + this.getPadding(),
         this.getY(),
         this.getX() + this.getWidth() - this.getPadding(),
         this.getY() + this.getHeight() - 1,
         color2
      );
      GGBoyClient.fontManager.drawString(context, this.getDisplayName(), this.getX() + this.getMargin(), this.getY() + 2, Color.WHITE);
      if (((ClickGui)GGBoyClient.moduleManager.getModule(ClickGui.class)).showBind.getValue()) {
         if (GGBoyClient.fontManager.getFallbackFont() == null) {
            FontManager fontManager = GGBoyClient.fontManager;
            java.awt.Font[] fonts = new java.awt.Font[1];
            byte b = 0;
            java.awt.Font[] fonts2 = fonts;
            java.awt.Font[] fonts3 = fonts;
            String value = ((Font)GGBoyClient.moduleManager.getModule(Font.class)).name.getValue();
            flag = Objects.equals("BoldItalic".toUpperCase(), ((Font)GGBoyClient.moduleManager.getModule(Font.class)).style.getValue().toUpperCase());
            String s2 = value;
            byte b2;
            if (flag) {
               b2 = 3;
            } else {
               Class<Font> classValue = Font.class;
               String value2 = ((Font)GGBoyClient.moduleManager.getModule(classValue)).style.getValue();
               flag = Objects.equals("Bold".toUpperCase(), value2.toUpperCase());
               if (flag) {
                  b2 = 1;
               } else {
                  flag = Objects.equals("Italic".toUpperCase(), ((Font)GGBoyClient.moduleManager.getModule(Font.class)).style.getValue().toUpperCase());
                  if (flag) {
                     b2 = 2;
                  } else {
                     b2 = 0;
                  }
               }
            }

            int i4 = ((Font)GGBoyClient.moduleManager.getModule(Font.class)).size.getValue().intValue();
            fonts2[b] = new java.awt.Font(s2, b2, i4);
            float f2 = ((Font)GGBoyClient.moduleManager.getModule(Font.class)).size.getValue().floatValue() / 3.0F;
            fontManager.setFallbackFont(new CustomFont(fonts3, f2));
         }

         FontManager fontManager2 = GGBoyClient.fontManager;
         flag = this.module.isEnabled();
         FontManager fontManager3 = fontManager2;
         Object obj;
         DrawContext context2;
         if (flag) {
            obj = "";
            context2 = context;
         } else {
            flag = this.isMouseOver(i, i2);
            if (flag) {
               obj = "";
               context2 = context;
            } else {
               obj = Formatting.GRAY;
               context2 = context;
            }
         }

         fontManager3.drawStringAlt(
            context2, obj + this.getBindLabel(), this.getX() + this.getWidth() - 10 - this.getBindLabel().length() * 2, this.getY() + 2, Color.WHITE
         );
      }

      if (this.expanded) {
         for (GuiWidget guiWidget : this.guiWidgets) {
            if (guiWidget.isActive()) {
               guiWidget.render(context, i, i2, f);
               if (guiWidget.isMouseOver(i, i2) && GGBoyClient.clickGui.getDraggableHudPanel().getDescription().isEmpty()) {
                  GGBoyClient.clickGui.getDraggableHudPanel().setDescription(guiWidget.getLabel());
               }
            }
         }
      }
   }

   @Override
   public void charTyped(char c, int i) {
      if (this.expanded) {
         Iterator iterator = this.guiWidgets.iterator();

         while (iterator.hasNext()) {
            GuiWidget guiWidget = (GuiWidget)iterator.next();
            if (guiWidget.isActive()) {
               guiWidget.charTyped(c, i);
            }
         }
      }
   }

   @Override
   public void mouseDragged(double d, double d2, int i, double d3, double d4) {
      for (GuiWidget guiWidget : this.guiWidgets) {
         guiWidget.mouseDragged(d, d2, i, d3, d4);
      }
   }

   @Generated
   public boolean isHovered() {
      return this.hovered;
   }

   @Override
   public void mouseReleased(double d, double d2, int i) {
      for (GuiWidget guiWidget : this.guiWidgets) {
         guiWidget.mouseReleased(d, d2, i);
      }
   }

   @Generated
   public Module getModule() {
      return this.module;
   }

   public String getDisplayName() {
      return ((Font)GGBoyClient.moduleManager.getModule(Font.class)).chinese.getValue() && !Objects.equals("无", this.module.getDescription())
         ? this.module.getDescription()
         : StringUtils.capitalize(this.module.getName());
   }

   @Override
   public void keyPressed(int i, int i2, int i3) {
      if (this.expanded) {
         for (GuiWidget guiWidget : this.guiWidgets) {
            if (guiWidget.isActive()) {
               guiWidget.keyPressed(i, i2, i3);
            }
         }
      }
   }
}
