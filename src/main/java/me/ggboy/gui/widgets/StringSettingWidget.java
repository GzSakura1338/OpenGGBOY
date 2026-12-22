package me.ggboy.gui.widgets;

import java.awt.Color;
import me.ggboy.GGBoyClient;
import me.ggboy.gui.CategoryPanel;
import me.ggboy.gui.ClickGuiScreen;
import me.ggboy.render.Render2DUtils;
import me.ggboy.settings.StringSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Formatting;
import org.apache.commons.lang3.StringUtils;
public class StringSettingWidget extends GuiWidget {
   private final StringSetting stringSetting;
   private String textBuffer = "";
   private boolean focused = false;
   private boolean replaceOnNextChar = false;
   private int cursorOffset = 0;

   @Override
   public void keyPressed(int i, int i2, int i3) {
      if (this.focused) {
         long l = mc.getWindow().getHandle();
         boolean flag = InputUtil.isKeyPressed(l, MinecraftClient.IS_SYSTEM_MAC ? 343 : 341);
         if (i == 256) {
            this.replaceOnNextChar = false;
         } else if (i == 257) {
            this.stringSetting.setValue(this.textBuffer);
            this.replaceOnNextChar = false;
            this.focused = false;
         } else if (i == 263 && !this.textBuffer.isEmpty()) {
            if (this.replaceOnNextChar) {
               this.replaceOnNextChar = false;
               this.cursorOffset = 0;
            } else if (this.cursorOffset > 0) {
               this.cursorOffset--;
            }
         } else if (i == 262 && !this.textBuffer.isEmpty()) {
            if (this.replaceOnNextChar) {
               this.replaceOnNextChar = false;
               this.cursorOffset = this.textBuffer.length();
            } else if (this.cursorOffset < this.textBuffer.length()) {
               this.cursorOffset++;
            }
         } else if (i == 259) {
            if (this.replaceOnNextChar) {
               this.textBuffer = "";
               this.cursorOffset = 0;
               this.replaceOnNextChar = false;
            } else if (this.cursorOffset > 0) {
               this.textBuffer = this.textBuffer.substring(0, this.cursorOffset - 1) + this.textBuffer.substring(this.cursorOffset);
               this.cursorOffset--;
            }
         } else if (i == 261) {
            if (this.replaceOnNextChar) {
               this.textBuffer = "";
               this.cursorOffset = 0;
               this.replaceOnNextChar = false;
            } else if (this.cursorOffset < this.textBuffer.length()) {
               this.textBuffer = this.textBuffer.substring(0, this.cursorOffset) + this.textBuffer.substring(this.cursorOffset + 1);
            }
         } else {
            if (flag) {
               if (i == 86) {
                  try {
                     String clipboard2 = mc.keyboard.getClipboard();
                     if (this.replaceOnNextChar) {
                        this.textBuffer = clipboard2;
                        this.cursorOffset = this.textBuffer.length();
                        this.replaceOnNextChar = false;
                     } else {
                        String s = this.textBuffer.substring(0, this.cursorOffset);
                        int i4 = this.cursorOffset;
                        this.textBuffer = s + clipboard2 + this.textBuffer.substring(i4);
                        this.cursorOffset = this.cursorOffset + clipboard2.length();
                     }
                  } catch (Exception e) {
                     GGBoyClient.LOGGER.error("{}: Failed to process clipboard paste", e.getClass().getName(), e);
                  }

                  while (true) {
                     try {
                        return;
                     } catch (Exception e2) {
                        GGBoyClient.LOGGER.error("{}: Failed to process clipboard paste", e2.getClass().getName(), e2);
                     }
                  }
               }

               if (i == 67 && this.replaceOnNextChar) {
                  try {
                     mc.keyboard.setClipboard(this.textBuffer);
                  } catch (Exception e3) {
                     GGBoyClient.LOGGER.error("{}: Failed to process clipboard change", e3.getClass().getName(), e3);
                  }

                  return;
               }

               if (i == 65 && !this.textBuffer.isEmpty()) {
                  this.replaceOnNextChar = true;
                  this.cursorOffset = this.textBuffer.length();
               }
            }
         }
      }
   }

   @Override
   public void render(DrawContext context, int i, int i2, float f) {
      Render2DUtils.fillRect(
         context.getMatrices(),
         this.getX() + this.getPadding() + 1,
         this.getY(),
         this.getX() + this.getWidth() - this.getPadding() - 1,
         this.getY() + this.getHeight() - 1,
         ClickGuiScreen.getThemeColor(this.getY(), 100)
      );
      String textBuffer = this.textBuffer;
      if (this.focused) {
         if (this.replaceOnNextChar) {
            textBuffer = this.textBuffer;
         } else {
            int i3 = Math.max(0, Math.min(this.cursorOffset, this.textBuffer.length()));
            String s = this.textBuffer.substring(0, i3);
            String s2 = this.textBuffer.substring(i3);
            String s3 = GGBoyClient.clickGui.isOpen() ? "|" : " ";
            textBuffer = s + s3 + s2;
         }
      } else {
         textBuffer = StringUtils.capitalize(this.stringSetting.getDisplayName()) + " " + Formatting.GRAY + this.stringSetting.getValue();
      }

      GGBoyClient.fontManager
         .drawString(
            context,
            textBuffer,
            this.getX() + this.getMargin() + 1,
            this.getY() + 2,
            this.replaceOnNextChar ? ClickGuiScreen.getThemeColor(this.getY(), 255) : Color.WHITE
         );
   }

   @Override
   public void mouseClicked(double d, double d2, int i) {
      if (i == 0) {
         if (this.isMouseOver(d, d2) && !this.focused) {
            this.focused = true;
            this.textBuffer = this.stringSetting.getValue();
            this.cursorOffset = this.textBuffer.length();
            this.replaceOnNextChar = false;
            this.playClickSound();
         } else if (!this.isMouseOver(d, d2)) {
            this.focused = false;
            this.replaceOnNextChar = false;
         }
      }
   }

   public StringSettingWidget(StringSetting stringSetting, CategoryPanel categoryPanel, int i) {
      super(stringSetting, categoryPanel, i, stringSetting.getDescription());
      this.stringSetting = stringSetting;
   }

   @Override
   public void charTyped(char c, int i) {
      if (this.focused) {
         if (!Character.isISOControl(c)) {
            if (this.replaceOnNextChar) {
               this.textBuffer = String.valueOf(c);
               this.cursorOffset = 1;
               this.replaceOnNextChar = false;
            } else {
               this.textBuffer = this.textBuffer.substring(0, this.cursorOffset) + c + this.textBuffer.substring(this.cursorOffset);
               this.cursorOffset++;
            }
         }
      }
   }
}
