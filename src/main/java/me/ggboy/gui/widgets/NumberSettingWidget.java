package me.ggboy.gui.widgets;

import java.awt.Color;
import me.ggboy.GGBoyClient;
import me.ggboy.gui.CategoryPanel;
import me.ggboy.gui.ClickGuiScreen;
import me.ggboy.managers.FontManager;
import me.ggboy.render.Render2DUtils;
import me.ggboy.render.color.ChatColors;
import me.ggboy.settings.NumberSetting;
import me.ggboy.settings.NumberType;
import me.ggboy.utils.math.MathUtils;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Formatting;
import org.apache.commons.lang3.StringUtils;
public class NumberSettingWidget extends GuiWidget {
   private final NumberSetting numberSetting;
   private boolean dragging = false;
   private String inputBuffer = "";
   private boolean typing = false;
   private boolean selectAll = false;

   @Override
   public void charTyped(char c, int i) {
      if (this.typing) {
         this.inputBuffer = this.selectAll ? String.valueOf(c) : this.inputBuffer + c;
         if (this.selectAll) {
            this.selectAll = false;
         }
      }
   }

   public NumberSettingWidget(NumberSetting numberSetting, CategoryPanel categoryPanel, int i) {
      super(numberSetting, categoryPanel, i, numberSetting.getDescription());
      this.numberSetting = numberSetting;
   }

   @Override
   public void mouseReleased(double d, double d2, int i) {
      if (i == 0) {
         if (this.dragging) {
            this.playClickSound();
         }

         this.dragging = false;
      }
   }

   @Override
   public void render(DrawContext context, int i, int i2, float f) {
      double d = this.getWidth() - 2 - this.getPadding() * 2;
      double d2 = Math.min(d, Math.max(0, i - this.getX() - 1 - this.getPadding()));
      double d3;
      if (this.numberSetting.getNumberType() == NumberType.INTEGER) {
         d3 = d
            * (this.numberSetting.getValue().intValue() - this.numberSetting.getMin().intValue())
            / (this.numberSetting.getMax().intValue() - this.numberSetting.getMin().intValue());
         if (this.dragging) {
            int i3 = (int)MathUtils.round(
               d2 / d * (this.numberSetting.getMax().intValue() - this.numberSetting.getMin().intValue()) + this.numberSetting.getMin().intValue(), 0
            );
            this.numberSetting.setValue(i3);
         }
      } else if (this.numberSetting.getNumberType() == NumberType.FLOAT) {
         d3 = d
            * (this.numberSetting.getValue().floatValue() - this.numberSetting.getMin().floatValue())
            / (this.numberSetting.getMax().floatValue() - this.numberSetting.getMin().floatValue());
         if (this.dragging) {
            float f2 = (float)MathUtils.round(
               d2 / d * (this.numberSetting.getMax().floatValue() - this.numberSetting.getMin().floatValue()) + this.numberSetting.getMin().floatValue(),
               2
            );
            this.numberSetting.setValue(f2);
         }
      } else if (this.numberSetting.getNumberType() == NumberType.DOUBLE) {
         d3 = d
            * (this.numberSetting.getValue().doubleValue() - this.numberSetting.getMin().doubleValue())
            / (this.numberSetting.getMax().doubleValue() - this.numberSetting.getMin().doubleValue());
         if (this.dragging) {
            double d4 = MathUtils.round(
               d2 / d * (this.numberSetting.getMax().doubleValue() - this.numberSetting.getMin().doubleValue())
                  + this.numberSetting.getMin().doubleValue(),
               2
            );
            this.numberSetting.setValue(d4);
         }
      } else {
         d3 = d
            * (this.numberSetting.getValue().longValue() - this.numberSetting.getMin().longValue())
            / (this.numberSetting.getMax().longValue() - this.numberSetting.getMin().longValue());
         if (this.dragging) {
            long l = (long)MathUtils.round(
               d2 / d * (this.numberSetting.getMax().longValue() - this.numberSetting.getMin().longValue()) + this.numberSetting.getMin().longValue(), 0
            );
            this.numberSetting.setValue(l);
         }
      }

      Render2DUtils.fillRect(
         context.getMatrices(),
         this.getX() + this.getPadding() + 1,
         this.getY(),
         this.getX() + this.getPadding() + 1 + (float)d3,
         this.getY() + this.getHeight() - 1,
         ClickGuiScreen.getThemeColor(this.getY(), 100)
      );
      Render2DUtils.fillRect(
         context.getMatrices(),
         this.getX() + this.getPadding() + 1,
         this.getY(),
         this.getX() + this.getPadding() + 2,
         this.getY() + this.getHeight() - 1,
         ClickGuiScreen.getThemeColor(this.getY(), 255)
      );
      GGBoyClient.fontManager
         .drawString(
            context,
            this.typing
               ? this.inputBuffer + (this.selectAll ? "" : (GGBoyClient.clickGui.isOpen() ? "|" : ""))
               : StringUtils.capitalize(this.numberSetting.getDisplayName()),
            this.getX() + this.getMargin() + 1,
            this.getY() + 2,
            Color.WHITE
         );
      if (!this.typing) {
         FontManager fontManager = GGBoyClient.fontManager;
         String value = "" + Formatting.GRAY + this.numberSetting.getValue();
         int i4 = this.getX() + this.getWidth() - this.getMargin() - 1 - GGBoyClient.fontManager.getStringWidth(this.numberSetting.getValue() + "");
         int i5 = this.getY() + 2;
         Color WHITE = Color.WHITE;
         int i6 = i5;
         int i7 = i4;
         String s = value;
         fontManager.drawString(context, s, i7, i6, WHITE);
      }
   }

   @Override
   public void keyPressed(int i, int i2, int i3) {
      if (this.typing) {
         if (InputUtil.isKeyPressed(mc.getWindow().getHandle(), 256)) {
            this.selectAll = false;
         } else if (!InputUtil.isKeyPressed(mc.getWindow().getHandle(), 257)) {
            if (InputUtil.isKeyPressed(mc.getWindow().getHandle(), 259)) {
               this.inputBuffer = this.selectAll ? "" : (!this.inputBuffer.isEmpty() ? this.inputBuffer.substring(0, this.inputBuffer.length() - 1) : this.inputBuffer);
               this.selectAll = false;
            } else {
               if (InputUtil.isKeyPressed(mc.getWindow().getHandle(), MinecraftClient.IS_SYSTEM_MAC ? 343 : 341)
                  && InputUtil.isKeyPressed(mc.getWindow().getHandle(), 65)) {
                  this.selectAll = true;
               }
            }
         } else {
            label64: {
               label63: {
                  label72: {
                     try {
                        switch (this.numberSetting.getNumberType()) {
                           case LONG:
                              break label63;
                           case DOUBLE:
                              break label72;
                           case FLOAT:
                              break;
                           default:
                              this.numberSetting.setValue(Integer.parseInt(this.inputBuffer));
                              break label64;
                        }
                     } catch (NumberFormatException e) {
                        GGBoyClient.chatManager
                           .sendWarning(
                              "Please input a valid "
                                 + ChatColors.getPrimaryColor()
                                 + this.numberSetting.getNumberType().name().toLowerCase()
                                 + ChatColors.getSecondaryColor()
                                 + " number."
                           );
                        break label64;
                     }

                     NumberSettingWidget numberSettingWidget = this;

                     try {
                        numberSettingWidget.numberSetting.setValue(Float.parseFloat(this.inputBuffer));
                     } catch (NumberFormatException e2) {
                        GGBoyClient.chatManager
                           .sendWarning(
                              "Please input a valid "
                                 + ChatColors.getPrimaryColor()
                                 + this.numberSetting.getNumberType().name().toLowerCase()
                                 + ChatColors.getSecondaryColor()
                                 + " number."
                           );
                     }
                     break label64;
                  }

                  try {
                     this.numberSetting.setValue(Double.parseDouble(this.inputBuffer));
                  } catch (NumberFormatException e3) {
                     GGBoyClient.chatManager
                        .sendWarning(
                           "Please input a valid "
                              + ChatColors.getPrimaryColor()
                              + this.numberSetting.getNumberType().name().toLowerCase()
                              + ChatColors.getSecondaryColor()
                              + " number."
                        );
                  }
                  break label64;
               }

               try {
                  NumberSetting numberSetting = this.numberSetting;
                  Long longValue = Long.parseLong(this.inputBuffer);
                  numberSetting.setValue(longValue);
               } catch (NumberFormatException e4) {
                  GGBoyClient.chatManager
                     .sendWarning(
                        "Please input a valid "
                           + ChatColors.getPrimaryColor()
                           + this.numberSetting.getNumberType().name().toLowerCase()
                           + ChatColors.getSecondaryColor()
                           + " number."
                     );
               }
            }

            this.selectAll = false;
            this.typing = false;
         }
      }
   }

   @Override
   public void mouseClicked(double d, double d2, int i) {
      if (this.isMouseOver(d, d2) && i == 0) {
         this.dragging = true;
      }

      if (i == 1) {
         if (this.isMouseOver(d, d2) && !this.typing) {
            this.typing = true;
            this.inputBuffer = "";
         } else {
            this.typing = false;
            this.selectAll = false;
         }
      }
   }
}
