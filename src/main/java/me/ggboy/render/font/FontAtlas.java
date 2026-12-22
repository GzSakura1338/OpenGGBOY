package me.ggboy.render.font;

import it.unimi.dsi.fastutil.chars.Char2ObjectArrayMap;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.font.FontRenderContext;
import java.awt.geom.AffineTransform;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.awt.image.ColorModel;
import java.awt.image.WritableRaster;
import java.nio.IntBuffer;
import java.util.ArrayList;
import lombok.Generated;
import me.ggboy.mixins.accessors.NativeImageAccessor;
import net.minecraft.client.texture.NativeImage.Format;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import org.lwjgl.system.MemoryUtil;
public class FontAtlas {
   private NativeImageBackedTexture texture;
   private final Font[] fonts;
   private int width;
   private int height;
   private final char fromChar;
   private final char toChar;
   private final int padding;
   private final Char2ObjectArrayMap glyphs = new Char2ObjectArrayMap();
   public boolean built = false;

   public void ensureBuilt() {
      synchronized (this) {
         this.build();
      }
   }

   @Generated
   public Font[] getFonts() {
      return this.fonts;
   }

   public FontAtlas(Font[] fonts, char c, char c2, int i) {
      this.fonts = fonts;
      this.fromChar = c;
      this.toChar = c2;
      this.padding = i;
   }

   public void destroy() {
      synchronized (this) {
         boolean flag = false;
         this.built = flag;
         if (this.texture != null) {
            this.texture.close();
         }

         this.glyphs.clear();
         this.width = -1;
         this.height = -1;
      }
   }

   @Generated
   public NativeImageBackedTexture getTexture() {
      return this.texture;
   }

   @Generated
   public char getToChar() {
      return this.toChar;
   }

   @Generated
   public char getFromChar() {
      return this.fromChar;
   }

   private Font findFontForChar(char c) {
      for (Font font : this.fonts) {
         if (font.canDisplay(c)) {
            return font;
         }
      }

      return this.fonts[0];
   }

   private void build() {
      if (!this.built) {
         int i = this.toChar - this.fromChar - 1;
         int i2 = (int)(Math.ceil(Math.sqrt(i)) * 1.5);
         int i3 = 0;
         int i4 = 0;
         int i5 = 0;
         int i6 = 0;
         int i7 = 0;
         int i8 = 0;
         int i9 = 0;
         ArrayList list = new ArrayList();
         AffineTransform affineTransform = new AffineTransform();

         for (FontRenderContext fontRenderContext = new FontRenderContext(affineTransform, true, true); i3 <= i; i4++) {
            char c = (char)(this.fromChar + i3);
            Font font = this.findFontForChar(c);
            Rectangle2D rectangle2D = font.getStringBounds(String.valueOf(c), fontRenderContext);
            int i10 = (int)Math.ceil(rectangle2D.getWidth());
            int i11 = (int)Math.ceil(rectangle2D.getHeight());
            i3++;
            i5 = Math.max(i5, i7 + i10);
            i6 = Math.max(i6, i8 + i11);
            if (i4 >= i2) {
               i7 = 0;
               i8 += i9 + this.padding;
               i4 = 0;
               i9 = 0;
            }

            i9 = Math.max(i9, i11);
            list.add(new Glyph(this, i7, i8, i10, i11, c));
            i7 += i10 + this.padding;
         }

         BufferedImage bufferedImage = new BufferedImage(Math.max(i5 + this.padding, 1), Math.max(i6 + this.padding, 1), 2);
         this.width = bufferedImage.getWidth();
         this.height = bufferedImage.getHeight();
         Graphics2D createGraphics = bufferedImage.createGraphics();
         createGraphics.setColor(new Color(255, 255, 255, 0));
         createGraphics.fillRect(0, 0, this.width, this.height);
         createGraphics.setColor(Color.WHITE);
         createGraphics.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
         createGraphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
         createGraphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

         for (Glyph glyph : (Iterable<Glyph>) (list)) {
            createGraphics.setFont(this.findFontForChar(glyph.value()));
            FontMetrics fontMetrics = createGraphics.getFontMetrics();
            createGraphics.drawString(String.valueOf(glyph.value()), glyph.u(), glyph.v() + fontMetrics.getAscent());
            this.glyphs.put(glyph.value(), glyph);
         }

         NativeImage nativeImage = new NativeImage(Format.RGBA, bufferedImage.getWidth(), bufferedImage.getHeight(), false);
         IntBuffer intBuffer = MemoryUtil.memIntBuffer(((NativeImageAccessor)(Object)nativeImage).getPointer(), nativeImage.getWidth() * nativeImage.getHeight());
         WritableRaster raster = bufferedImage.getRaster();
         ColorModel colorModel = bufferedImage.getColorModel();
         int i12 = raster.getNumBands();
         int i13 = raster.getDataBuffer().getDataType();

         Object obj = switch (i13) {
            case 0 -> new byte[i12];
            case 1 -> new short[i12];
            default -> throw new IllegalArgumentException("Unknown data buffer type: " + i13);
            case 3 -> new int[i12];
            case 4 -> new float[i12];
            case 5 -> new double[i12];
         };

         for (int i14 = 0; i14 < bufferedImage.getHeight(); i14++) {
            for (int j = 0; j < bufferedImage.getWidth(); j++) {
               raster.getDataElements(j, i14, obj);
               intBuffer.put(colorModel.getAlpha(obj) << 24 | colorModel.getBlue(obj) << 16 | colorModel.getGreen(obj) << 8 | colorModel.getRed(obj));
            }
         }

         NativeImageBackedTexture nativeImageBackedTexture = new NativeImageBackedTexture(nativeImage);
         nativeImageBackedTexture.upload();
         this.texture = nativeImageBackedTexture;
         this.built = true;
      }
   }

   @Generated
   public Char2ObjectArrayMap getGlyphs() {
      return this.glyphs;
   }

   public Glyph getGlyph(char c) {
      synchronized (this) {
         if (!this.built) {
            this.build();
         }

         return (Glyph)this.glyphs.get(c);
      }
   }

   @Generated
   public int getPadding() {
      return this.padding;
   }

   public boolean containsChar(char c) {
      return c >= this.fromChar && c < this.toChar;
   }

   @Generated
   public int getHeight() {
      return this.height;
   }

   @Generated
   public boolean isBuilt() {
      return this.built;
   }

   @Generated
   public int getWidth() {
      return this.width;
   }
}
