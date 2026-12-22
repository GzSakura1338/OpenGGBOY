package me.ggboy.gui;

import java.awt.Color;
import java.net.URI;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import me.ggboy.GGBoyClient;
import me.ggboy.api.MinecraftAccess;
import me.ggboy.modules.core.Menu;
import me.ggboy.render.Render2DUtils;
import me.ggboy.render.color.ColorUtil;
import me.ggboy.utils.math.MathUtils;
import me.ggboy.utils.math.Stopwatch;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.sound.SoundManager;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.resource.Resource;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;
public class MainMenuScreen extends Screen implements MinecraftAccess {
   private String splashText;
   private final int BUTTON_WIDTH = 80;
   private final int BUTTON_HEIGHT = 16;
   private Stopwatch stopwatch = new Stopwatch();
   private Stopwatch frameTimer = new Stopwatch();
   private boolean initialized = false;
   private int backgroundIndex = 1;
   private static final double GOLDEN_RATIO = 1.618033988749895;
   private final List<Vec3d> panoramaOffsets = List.of(
      new Vec3d(0.0, 1.0, 1.618033988749895),
      new Vec3d(0.0, 1.0, -1.618033988749895),
      new Vec3d(0.0, -1.0, 1.618033988749895),
      new Vec3d(0.0, -1.0, -1.618033988749895),
      new Vec3d(1.0, 1.618033988749895, 0.0),
      new Vec3d(1.0, -1.618033988749895, 0.0),
      new Vec3d(-1.0, 1.618033988749895, 0.0),
      new Vec3d(-1.0, -1.618033988749895, 0.0),
      new Vec3d(1.618033988749895, 0.0, 1.0),
      new Vec3d(1.618033988749895, 0.0, -1.0),
      new Vec3d(-1.618033988749895, 0.0, 1.0),
      new Vec3d(-1.618033988749895, 0.0, -1.0)
   );
   public float rotationY = 0.0F;
   public float rotationX = 0.0F;

   public void renderParticles(MatrixStack matrices) {
      this.rotationY += 0.012F;
      this.rotationX += 0.008F;
      float f = this.rotationY;
      Color color = this.getParticleColor(f);
      Iterator iterator = this.panoramaOffsets.iterator();

      while (iterator.hasNext()) {
         Vec3d vec = (Vec3d)iterator.next();
         Vec3d vec2 = this.rotateY(vec, this.rotationY);
         vec2 = this.rotateX(vec2, this.rotationX);
         Vec2f vec3 = this.projectToNormalized(vec2);
         Vec2f vec4 = this.normalizedToScreen(vec3);
         this.drawGlowDot(matrices, vec4, color);
      }
   }

   private void playClickSound() {
      mc.getSoundManager().play(PositionedSoundInstance.master(SoundEvents.UI_BUTTON_CLICK, 1.0F));
   }

   private void drawButton(Object obj, Object obj2, float f, float f2, int i, int i2) {
      Render2DUtils.fillRect(
         ((DrawContext)obj).getMatrices(),
         f - 40.0F,
         f2,
         f + 40.0F,
         f2 + 16.0F,
         this.isButtonHovered(f, f2, i, i2) ? new Color(0, 0, 0, 100) : new Color(0, 0, 0, 50)
      );
      Render2DUtils.drawVerticalLine(((DrawContext)obj).getMatrices(), f - 40.0F, f2, f + 40.0F, f2 + 16.0F, new Color(253, 253, 253, 255));
      DrawContext context = (DrawContext)obj;
      String s2 = (String)obj2;
      float f3 = f - GGBoyClient.fontManager.getStringWidth((String)obj2) / 2.0F;
      float f4 = f2 + 4.0F;
      float f5 = this.isButtonHovered(f, f2, i, i2) ? 1.1F : 1.0F;
      Color WHITE = Color.WHITE;
      float f6 = f5;
      float f7 = f4;
      float f8 = f3;
      String s3 = s2;
      DrawContext context2 = context;
      this.drawScaledText(context2, s3, f8, f7, f6, WHITE);
   }

   @Override
   public boolean mouseClicked(double d, double d2, int i) {
      if (i == 0) {
         if (this.width / 2.0F - GGBoyClient.fontManager.getStringWidth("Sydney") <= d
            && this.height / 2.0F - GGBoyClient.fontManager.getFontHeight() * 2 - 5.0F <= d2
            && this.width / 2.0F + GGBoyClient.fontManager.getStringWidth("Sydney") > d
            && this.height / 2.0F - 5.0F > d2) {
            try {
               Util.getOperatingSystem().open(new URI("https://space.bilibili.com/1828082147?spm_id_from=333.337.0.0"));
            } catch (Exception e) {
            }

            this.getClass();
            mc.getSoundManager().play(PositionedSoundInstance.master(SoundEvents.UI_BUTTON_CLICK, 1.0F));
         }

         if (this.isButtonHovered(this.width / 2.0F - 80.0F - 2.0F, this.height / 2.0F, d, d2)) {
            mc.setScreen(new SelectWorldScreen(this));
            this.getClass();
            SoundManager soundManager = mc.getSoundManager();
            PositionedSoundInstance positionedSoundInstance = PositionedSoundInstance.master(SoundEvents.UI_BUTTON_CLICK, 1.0F);
            soundManager.play(positionedSoundInstance);
         }

         if (this.isButtonHovered(this.width / 2.0F, this.height / 2.0F, d, d2)) {
            mc.setScreen(new MultiplayerScreen(this));
            this.getClass();
            mc.getSoundManager().play(PositionedSoundInstance.master(SoundEvents.UI_BUTTON_CLICK, 1.0F));
         }

         double d3 = this.width / 2.0F + 80.0F + 2.0F;
         double d4 = this.height / 2.0F;
         double d5 = d3;
         if (this.isButtonHovered(d5, d4, d, d2)) {
            mc.setScreen(new OptionsScreen(this, mc.options));
            this.getClass();
            SoundManager soundManager2 = mc.getSoundManager();
            PositionedSoundInstance positionedSoundInstance2 = PositionedSoundInstance.master(SoundEvents.UI_BUTTON_CLICK, 1.0F);
            soundManager2.play(positionedSoundInstance2);
         }

         if (this.isButtonHovered(this.width - 40.0F - 2.0F, this.height - 16 - 2, d, d2)) {
            mc.scheduleStop();
            this.getClass();
            mc.getSoundManager().play(PositionedSoundInstance.master(SoundEvents.UI_BUTTON_CLICK, 1.0F));
         }
      }

      return super.mouseClicked(d, d2, i);
   }

   private void drawScaledText(Object obj, Object obj2, float f, float f2, float f3, Object obj3) {
      ((DrawContext)obj).getMatrices().push();
      ((DrawContext)obj).getMatrices().translate(f, f2, 0.0F);
      MatrixStack matrices = ((DrawContext)obj).getMatrices();
      float f4 = 0.0F;
      matrices.scale(f3, f3, f4);
      GGBoyClient.fontManager.drawStringNoShadow((DrawContext)obj, (String)obj2, 0, 0, (Color)obj3);
      ((DrawContext)obj).getMatrices().pop();
   }

   private void drawBackground(Object obj) {
      Integer hCode = "none".toUpperCase().hashCode();
      Integer integer = 2402104;
      if (!hCode.equals(integer)) {
         String s2;
         Color color;
         label43: {
            String s3;
            label38: {
               label37: {
                  label36: {
                     color = Color.WHITE;
                     hCode = "update-available".toUpperCase().hashCode();
                     if (hCode.equals(2402104)) {
                        s3 = "An update is available for Sydney.";
                        s2 = "Please restart the game to apply changes.";
                        color = Color.ORANGE;
                        hCode = "failed-connection".toUpperCase().hashCode();
                        if (!hCode.equals(2402104)) {
                           break label36;
                        }
                     } else {
                        hCode = "failed-connection".toUpperCase().hashCode();
                        if (!hCode.equals(2402104)) {
                           hCode = "failed".toUpperCase().hashCode();
                           Integer integer2 = 2402104;
                           if (!hCode.equals(integer2)) {
                              hCode = "up-to-date".toUpperCase().hashCode();
                              if (!hCode.equals(2402104)) {
                                 "".isEmpty();
                                 return;
                              }

                              s2 = "Sydney is on the latest version.";
                              "Sydney is on the latest version.".isEmpty();
                              "".isEmpty();
                              break label43;
                           }
                           break label37;
                        }
                     }

                     s3 = "Failed to connect to Sydney's servers.";
                     s2 = "Please make sure you have a working internet connection.";
                     color = Color.RED;
                  }

                  hCode = "failed".toUpperCase().hashCode();
                  Integer integer3 = 2402104;
                  if (!hCode.equals(integer3)) {
                     break label38;
                  }
               }

               s3 = "Failed to update Sydney.";
               s2 = "Please make sure the auto-updater is working properly.";
               color = Color.RED;
            }

            hCode = "up-to-date".toUpperCase().hashCode();
            if (hCode.equals(2402104)) {
               s2 = "Sydney is on the latest version.";
            }

            s2.isEmpty();
            s3.isEmpty();
            this.drawScaledText((DrawContext)obj, s3, this.width / 2.0F - GGBoyClient.fontManager.getStringWidth(s3) / 2.0F, this.height - 30, 1.0F, color);
         }

         this.drawScaledText((DrawContext)obj, s2, this.width / 2.0F - GGBoyClient.fontManager.getStringWidth(s2) / 2.0F, this.height - 20, 1.0F, color);
      }
   }

   public Vec3d rotateY(Vec3d vec, float f) {
      float f2 = (float)Math.cos(f);
      float f3 = (float)Math.sin(f);
      float f4 = (float)(vec.x * f2 + vec.z * f3);
      float f5 = (float)(-vec.x * f3 + vec.z * f2);
      return new Vec3d(f4, vec.y, f5);
   }

   public boolean isButtonHovered(double d, double d2, double d3, double d4) {
      return d - 40.0 <= d3 && d2 <= d4 && d + 40.0 > d3 && d2 + 16.0 > d4;
   }

   public MainMenuScreen() {
      super(Text.literal("ggboy-menu"));
      this.splashText = this.loadSplashText();
   }

   @Override
   public boolean shouldPause() {
      return false;
   }

   @Override
   public boolean shouldCloseOnEsc() {
      return false;
   }

   @Override
   public void render(DrawContext context, int i, int i2, float f) {
      MatrixStack matrices = context.getMatrices();
      Render2DUtils.fillRect(matrices, 0.0F, 0.0F, this.width, this.height, new Color(25, 25, 25, 255));
      if (!((Menu)GGBoyClient.moduleManager.getModule(Menu.class)).custom.getValue()) {
         if (this.frameTimer.hasPassed(110L)) {
            this.frameTimer.reset();
            if (this.backgroundIndex == 11) {
               this.backgroundIndex = 1;
            } else {
               this.backgroundIndex++;
            }
         }

         Render2DUtils.drawTexturedQuad(
            matrices,
            0.0F,
            0.0F,
            this.width,
            this.height,
            Identifier.of("ggboy", "textures/bgs/" + (this.backgroundIndex < 10 ? "0" + this.backgroundIndex : this.backgroundIndex) + ".png"),
            Color.WHITE
         );
      } else {
         Class<Menu> classValue = Menu.class;
         if (this.frameTimer.hasPassed(((Menu)GGBoyClient.moduleManager.getModule(classValue)).delay.getValue().intValue() * 100L)) {
            this.frameTimer.reset();
            if (this.backgroundIndex == ((Menu)GGBoyClient.moduleManager.getModule(Menu.class)).nums.getValue().intValue()) {
               this.backgroundIndex = 1;
            } else {
               this.backgroundIndex++;
            }
         }

         Render2DUtils.drawTexturedQuad(
            matrices,
            0.0F,
            0.0F,
            this.width,
            this.height,
            Identifier.of("ggboy", "textures/backgrounds/" + (this.backgroundIndex < 10 ? "0" + this.backgroundIndex : this.backgroundIndex) + ".png"),
            Color.WHITE
         );
      }

      Render2DUtils.fillRect(
         matrices,
         this.width / 2.0F - 120.0F - 10.0F,
         this.height / 2.0F - 25.0F,
         this.width / 2.0F + 120.0F + 10.0F,
         this.height / 2.0F + 40.0F,
         new Color(44, 43, 43, 150)
      );
      this.drawScaledText(
         context,
         Formatting.WHITE + "GG" + Formatting.RESET + "BOY",
         this.width / 2.0F - GGBoyClient.fontManager.getStringWidth("GGBOY"),
         this.height / 2.0F - GGBoyClient.fontManager.getFontHeight() * 2 - 5.0F,
         2.5F,
         ColorUtil.rainbowColor(2L, 0.7F, 1.0F, 255, this.width / 2 * 5L)
      );
      String s2 = new SimpleDateFormat("MM/dd/yy").format(new Date()) + " " + new SimpleDateFormat("hh:mm aa").format(new Date());
      this.drawScaledText(context, s2, this.width / 2.0F - GGBoyClient.fontManager.getStringWidth(s2) / 2.0F, 6.0F, 1.0F, Color.WHITE);
      this.drawScaledText(context, "GGBOY 0.3.5-mc1.21.4-" + GGBoyClient.shortTag, 2.0F, this.height - GGBoyClient.fontManager.getFontHeight() - 2, 1.0F, Color.GRAY);
      this.drawButton(context, "Singleplayer", this.width / 2.0F - 80.0F - 2.0F, this.height / 2.0F, i, i2);
      this.drawButton(context, "Multiplayer", this.width / 2.0F, this.height / 2.0F, i, i2);
      this.drawButton(context, "Game Settings", this.width / 2.0F + 80.0F + 2.0F, this.height / 2.0F, i, i2);
      this.drawButton(context, "Quit Game", this.width - 40.0F - 2.0F, this.height - 16 - 2, i, i2);
      Color color = new Color(255, 255, 255, 0);
      if (this.stopwatch.getElapsedMillis() < 2000L) {
         color = new Color(255, 255, 255, (int)(255.0F * ((float)this.stopwatch.getElapsedMillis() / 2000.0F)));
      } else if (this.stopwatch.getElapsedMillis() >= 2000L && this.stopwatch.getElapsedMillis() < 10000L) {
         color = Color.WHITE;
      } else if (this.stopwatch.getElapsedMillis() >= 10000L && this.stopwatch.getElapsedMillis() < 12000L) {
         color = new Color(255, 255, 255, (int)(255.0F * (1.0F - ((float)this.stopwatch.getElapsedMillis() - 10000.0F) / 2000.0F)));
      } else if (this.stopwatch.getElapsedMillis() >= 12000L) {
         this.stopwatch.reset();
         this.splashText = this.loadSplashText();
         color = new Color(255, 255, 255, 0);
      }

      this.drawScaledText(
         context, this.splashText, this.width / 2.0F - GGBoyClient.fontManager.getStringWidth(this.splashText) / 2.0F, this.height / 2.0F + 16.0F + 5.0F, 1.0F, color
      );
      this.drawBackground(context);
   }

   public Vec2f projectToNormalized(Vec3d vec) {
      float f = (float)(vec.z + 3.0);
      if (Math.abs(f) < 0.001F) {
         f = 0.001F;
      }

      return new Vec2f((float)(vec.x / f), (float)(vec.y / f));
   }

   public Vec2f normalizedToScreen(Vec2f vec) {
      float f = (vec.x + 1.0F) / 2.0F * this.width;
      float f2 = (1.0F - (vec.y + 1.0F) / 2.0F) * this.height;
      return new Vec2f(f, f2);
   }

   private Vec3d rotateX(Object obj, float f) {
      float f2 = (float)Math.cos(f);
      float f3 = (float)Math.sin(f);
      double d = ((Vec3d)obj).y * f2 - ((Vec3d)obj).z * f3;
      double d2 = ((Vec3d)obj).y * f3 + ((Vec3d)obj).z * f2;
      return new Vec3d(((Vec3d)obj).x, d, d2);
   }

   private String loadSplashText() {
      String s2 = "";
      Identifier id = Identifier.of("ggboy", "splash.txt");

      String s3;
      try {
         Resource orElseThrow = (Resource)mc.getResourceManager().getResource(id).orElseThrow();
         List toList = orElseThrow.getReader().lines().toList();
         s3 = (String)toList.get((int)MathUtils.randomBetween(toList.size(), 0.0));
      } catch (Exception e) {
         return s2;
      }

      return s3;
   }

   private Color getParticleColor(float f) {
      float f2 = (f * 180.0F / (float) Math.PI + 180.0F) % 360.0F;
      return ColorUtil.rainbowColor(2L, 0.8F, 1.0F, 255, (long)(f2 * 5.0F));
   }

   public void drawGlowDot(MatrixStack matrices, Vec2f vec, Color color) {
      Render2DUtils.drawCircle(matrices, vec.x, vec.y, 6.0F, new Color(color.getRed(), color.getGreen(), color.getBlue(), 220));
      Render2DUtils.drawCircle(matrices, vec.x, vec.y, 2.0F, new Color(255, 255, 255, 180));
      Render2DUtils.drawCircle(matrices, vec.x, vec.y, 8.0F, new Color(color.getRed(), color.getGreen(), color.getBlue(), 40));
   }
}
