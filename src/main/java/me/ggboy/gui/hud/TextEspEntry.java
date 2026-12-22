package me.ggboy.gui.hud;

import me.ggboy.modules.visuals.TextESP;
import net.minecraft.util.math.Vec3d;
public class TextEspEntry {
   public final String text;
   public final Vec3d vec;
   public final long createdAt;

   public TextEspEntry(TextESP textESP, String s, Vec3d vec) {
      this.text = s;
      this.vec = vec;
      this.createdAt = System.currentTimeMillis();
   }
}
