package me.ggboy.render.font;

import com.google.common.base.Preconditions;
import com.mojang.blaze3d.systems.RenderSystem;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntIterator;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectList;
import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import java.awt.Font;
import java.io.Closeable;
import java.util.List;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import me.ggboy.GGBoyClient;
import me.ggboy.api.MinecraftAccess;
import me.ggboy.modules.misc.NameProtect;
import net.minecraft.client.gl.ShaderProgramKey;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexFormat.DrawMode;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import org.joml.Matrix4f;
public class CustomFont implements Closeable, MinecraftAccess {
   private final Int2ObjectMap drawQueues = new Int2ObjectOpenHashMap();
   private final ObjectList atlases = new ObjectArrayList();
   private Font[] fonts;
   private final float fontSize;
   private final int atlasSize;
   private final int atlasPadding;
   private int scaleFactor = 0;
   private int lastScaleFactor = -1;
   private boolean initialized;
   private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();

   public void drawOrderedText(MatrixStack matrices, OrderedText orderedText, float f, float f2, int i, boolean flag) {
      if ((int)mc.getWindow().getScaleFactor() != this.lastScaleFactor) {
         this.close();
         this.init(this.fonts, this.fontSize);
      }

      if (GGBoyClient.moduleManager != null && ((me.ggboy.modules.core.Font)GGBoyClient.moduleManager.getModule(me.ggboy.modules.core.Font.class)).isEnabled()) {
         f += ((me.ggboy.modules.core.Font)GGBoyClient.moduleManager.getModule(me.ggboy.modules.core.Font.class)).xOffset.getValue().floatValue();
         f2 += ((me.ggboy.modules.core.Font)GGBoyClient.moduleManager.getModule(me.ggboy.modules.core.Font.class)).yOffset.getValue().floatValue();
      }

      if ((i & -67108864) == 0) {
         i |= -16777216;
      }

      if (flag) {
         i = (i & 16579836) >> 2 | i & 0xFF000000;
      }

      float f3 = (i >> 16 & 0xFF) / 255.0F;
      float f4 = (i >> 8 & 0xFF) / 255.0F;
      float f5 = (i & 0xFF) / 255.0F;
      float f6 = (i >> 24 & 0xFF) / 255.0F;
      matrices.push();
      matrices.translate(f, f2, 0.0F);
      matrices.scale(1.0F / this.scaleFactor, 1.0F / this.scaleFactor, 1.0F);
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      RenderSystem.setShader(ShaderProgramKeys.POSITION_TEX_COLOR);
      Matrix4f positionMatrix = matrices.peek().getPositionMatrix();
      float[] floats = new float[]{0.0F};
      synchronized (this.drawQueues) {
         orderedText.accept(
            (arg, arg2, arg3) -> {
               char[] chars = Character.toChars(arg3);
               float f7 = f3;
               float f8 = f4;
               float f9 = f5;
               if (arg2.getColor() != null) {
                  int i2 = arg2.getColor().getRgb();
                  if ((i2 & -67108864) == 0) {
                     i2 |= -16777216;
                  }

                  if (flag) {
                     i2 = (i2 & 16579836) >> 2 | i2 & 0xFF000000;
                  }

                  f7 = (i2 >> 16 & 0xFF) / 255.0F;
                  f8 = (i2 >> 8 & 0xFF) / 255.0F;
                  f9 = (i2 & 0xFF) / 255.0F;
               }

               for (char c2 : chars) {
                  Glyph glyph = this.getOrCreateGlyph(c2);
                  if (glyph != null) {
                     if (glyph.value() != ' ') {
                        ((ObjectList)this.drawQueues.computeIfAbsent(glyph.parent().getTexture().getGlId(), arg4 -> new ObjectArrayList()))
                           .add(new QueuedGlyph(floats[0], 0.0F, f7, f8, f9, glyph));
                     }

                     floats[0] += glyph.width();
                  }
               }

               return true;
            }
         );
         IntIterator iterator = this.drawQueues.keySet().iterator();

         while (iterator.hasNext()) {
            int i3 = (Integer)iterator.next();
            RenderSystem.setShaderTexture(0, i3);
            List list = (List)this.drawQueues.get(i3);
            BufferBuilder bufferBuilder = RenderSystem.renderThreadTesselator().begin(DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);

            for (QueuedGlyph queuedGlyph : (Iterable<QueuedGlyph>) (list)) {
               Glyph toDraw = queuedGlyph.toDraw();
               FontAtlas parent = toDraw.parent();
               float f10 = (float)toDraw.u() / parent.getWidth();
               float f11 = (float)toDraw.v() / parent.getHeight();
               float f12 = (float)(toDraw.u() + toDraw.width()) / parent.getWidth();
               float f13 = (float)(toDraw.v() + toDraw.height()) / parent.getHeight();
               bufferBuilder.vertex(positionMatrix, queuedGlyph.atX() + 0.0F, queuedGlyph.atY() + toDraw.height(), 0.0F).texture(f10, f13).color(queuedGlyph.r(), queuedGlyph.g(), queuedGlyph.b(), f6);
               bufferBuilder.vertex(positionMatrix, queuedGlyph.atX() + toDraw.width(), queuedGlyph.atY() + toDraw.height(), 0.0F).texture(f12, f13).color(queuedGlyph.r(), queuedGlyph.g(), queuedGlyph.b(), f6);
               bufferBuilder.vertex(positionMatrix, queuedGlyph.atX() + toDraw.width(), queuedGlyph.atY() + 0.0F, 0.0F).texture(f12, f11).color(queuedGlyph.r(), queuedGlyph.g(), queuedGlyph.b(), f6);
               VertexConsumer vertexConsumer = bufferBuilder.vertex(positionMatrix, queuedGlyph.atX() + 0.0F, queuedGlyph.atY() + 0.0F, 0.0F)
                  .texture(f10, f11)
                  .color(queuedGlyph.r(), queuedGlyph.g(), queuedGlyph.b(), f6);
            }

            BufferRenderer.drawWithGlobalProgram(bufferBuilder.end());
         }

         this.drawQueues.clear();
      }

      RenderSystem.disableBlend();
      matrices.pop();
   }

   public void drawString(MatrixStack matrices, String s, float f, float f2, int i, boolean flag) {
      this.drawOrderedText(matrices, Text.literal(s).styled(arg -> arg.withParent(Style.EMPTY.withColor(i))).asOrderedText(), f, f2, i, flag);
   }

   private void init(Font[] fonts, float f) {
      if (this.initialized) {
         throw new IllegalStateException("Double call to init()");
      } else {
         this.lock.writeLock().lock();
         CustomFont customFont = this;

         try {
            customFont.lastScaleFactor = (int)mc.getWindow().getScaleFactor();
            this.scaleFactor = this.lastScaleFactor;
            this.fonts = new Font[fonts.length];

            for (int i = 0; i < fonts.length; i++) {
               this.fonts[i] = fonts[i].deriveFont(f * this.scaleFactor);
            }

            boolean flag = true;
            this.initialized = flag;
         } finally {
            this.lock.writeLock().unlock();
         }
      }
   }

   public CustomFont(Font[] fonts, float f) {
      this(fonts, f, 256, 5);
   }

   public static String stripColorCodes(String s) {
      char[] toCharArray = s.toCharArray();
      StringBuilder sb = new StringBuilder();

      for (int i = 0; i < toCharArray.length; i++) {
         char c2 = toCharArray[i];
         if (c2 == 167) {
            i++;
         } else {
            sb.append(c2);
         }
      }

      return sb.toString();
   }

   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    private Glyph getOrCreateGlyph(char c) {
        FontAtlas fontAtlas;
        this.lock.readLock().lock();
        try {
            for (FontAtlas fontAtlas2 : (Iterable<FontAtlas>) (this.atlases)) {
                if (!fontAtlas2.containsChar(c)) continue;
                Glyph glyph = fontAtlas2.getGlyph(c);
                return glyph;
            }
        }
        finally {
            this.lock.readLock().unlock();
        }
        int n = this.atlasSize * (int)Math.floor((double)c / (double)this.atlasSize);
        fontAtlas = new FontAtlas(this.fonts, (char)n, (char)(n + this.atlasSize), this.atlasPadding);
        this.lock.writeLock().lock();
        try {
            fontAtlas.ensureBuilt();
            this.atlases.add((Object)fontAtlas);
        }
        catch (Throwable throwable) {
            this.lock.writeLock().unlock();
            throw throwable;
        }
        this.lock.writeLock().unlock();
        return fontAtlas.getGlyph(c);
    }

    public void close() {
        CustomFont customFont = this;
        customFont.lock.writeLock().lock();
        customFont = this;
        try {
            for (FontAtlas fontAtlas : (Iterable<FontAtlas>) (customFont.atlases)) {
                fontAtlas.destroy();
            }
        }
        catch (Throwable throwable) {
            customFont = this;
            customFont.lock.writeLock().unlock();
            throw throwable;
        }
        customFont = this;
        {
            customFont.atlases.clear();
            this.initialized = false;
            this.lock.writeLock().unlock();
            return;
        }
    }

   public float getStringWidth(String s) {
      NameProtect nameProtect = (NameProtect)GGBoyClient.moduleManager.getModule(NameProtect.class);
      if (nameProtect.isEnabled()) {
         s = s.replaceAll(mc.getSession().getUsername(), nameProtect.name.getValue());
      }

      char[] toCharArray = stripColorCodes(s).toCharArray();
      float f = 0.0F;

      for (char c2 : toCharArray) {
         Glyph glyph = this.getOrCreateGlyph(c2);
         if (glyph != null) {
            f += (float)glyph.width() / this.scaleFactor;
         }
      }

      return Math.max(f, 0.0F);
   }

   public float getOrderedTextWidth(OrderedText orderedText) {
      float[] floats = new float[2];
      orderedText.accept((arg, arg2, arg3) -> {
         char c2 = (char)arg3;
         Glyph glyph = this.getOrCreateGlyph(c2);
         if (glyph != null) {
            floats[0] += (float)glyph.width() / this.scaleFactor;
         }

         return true;
      });
      return Math.max(floats[0], floats[1]);
   }

   public float getFontHeight() {
      Glyph glyph = this.getOrCreateGlyph('A');
      return glyph != null ? (float)glyph.height() / this.scaleFactor : 0.0F;
   }

   public CustomFont(Font[] fonts, float f, int i, int i2) {
      Preconditions.checkArgument(f > 0.0F, "size <= 0");
      Preconditions.checkArgument(fonts.length > 0, "fonts.length <= 0");
      Preconditions.checkArgument(i > 4, "Unreasonable charactersPerPage count");
      Preconditions.checkArgument(i2 > 0, "paddingBetweenCharacters <= 0");
      this.fontSize = f;
      this.atlasSize = i;
      this.atlasPadding = i2;
      this.init(fonts, f);
   }
}
