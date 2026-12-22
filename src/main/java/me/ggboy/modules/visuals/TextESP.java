package me.ggboy.modules.visuals;

import java.util.ArrayList;
import java.util.Iterator;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.PacketReceiveEvent;
import me.ggboy.events.impl.Render3DEvent;
import me.ggboy.gui.hud.TextEspEntry;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.render.RenderUtils;
import me.ggboy.render.color.ColorValue;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.ColorSetting;
import me.ggboy.settings.NumberSetting;
import me.ggboy.utils.player.EntityInfoUtils;
import net.minecraft.client.sound.SoundManager;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.projectile.thrown.EnderPearlEntity;
import net.minecraft.network.packet.s2c.play.PlaySoundS2CPacket;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
public class TextESP extends Module {
   public BooleanSetting items = new BooleanSetting("Items", "Renders text ESP on item entities.", true);
   public BooleanSetting pearls = new BooleanSetting("Pearls", "Renders text ESP on pearl entities.", true);
   public BooleanSetting chorus = new BooleanSetting("Chorus", "Renders text ESP on chorus sounds.", true);
   public NumberSetting scale = new NumberSetting("Scale", "The scaling that will be applied to the text ESP rendering.", 30, 10, 100);
   public ColorSetting color = new ColorSetting("Color", "The color that will be used for the text ESP rendering.", new ColorValue(java.awt.Color.WHITE, false, false));
   private final ArrayList<TextEspEntry> textEspEntries = new ArrayList<>();

   @EventHandler
   public void onRender3D(Render3DEvent event) {
      if (!this.isOutOfWorld()) {
         for (Entity entity : mc.world.getEntities()) {
            if (RenderUtils.isInFrustum(entity.getBoundingBox())) {
               Vec3d vec;
               MatrixStack matrices;
               String s;
               if (entity instanceof ItemEntity arg && this.items.getValue()) {
                  vec = EntityInfoUtils.getInterpolatedPos(arg, event.getTickDelta());
                  String string = arg.getName().getString();
                  int i = arg.getStack().getCount();
                  byte b = 1;
                  int i2 = i;
                  String s2 = string;
                  String s3;
                  if (i2 > b) {
                     s = " x" + arg.getStack().getCount();
                     s3 = s2;
                  } else {
                     s = "";
                     s3 = s2;
                  }

                  String s4 = s3 + s;
                  MatrixStack matrices2 = event.getMatrices();
                  s = s4;
                  matrices = matrices2;
               } else {
                  if (!(entity instanceof EnderPearlEntity enderPearlEntity) || enderPearlEntity.getOwner() == null || !this.pearls.getValue()) {
                     continue;
                  }

                  vec = EntityInfoUtils.getInterpolatedPos(enderPearlEntity, event.getTickDelta());
                  MatrixStack matrices3 = event.getMatrices();
                  s = enderPearlEntity.getOwner().getName().getString();
                  matrices = matrices3;
               }

               RenderUtils.drawScaledWorldText(matrices, s, vec.x, vec.y, vec.z, this.scale.getValue().intValue(), false, this.color.getColor());
            }
         }

         if (this.chorus.getValue()) {
            synchronized (this.textEspEntries) {
               this.textEspEntries.removeIf(arg2 -> System.currentTimeMillis() - arg2.createdAt >= 1500L);
               Iterator iterator = this.textEspEntries.iterator();
               Iterator iterator2 = iterator;

               while (true) {
                  boolean flag = iterator2.hasNext();
                  if (!flag) {
                     break;
                  }

                  TextEspEntry textEspEntry = (TextEspEntry)iterator2.next();
                  RenderUtils.drawScaledWorldText(
                     event.getMatrices(),
                     textEspEntry.text,
                     textEspEntry.vec.x,
                     textEspEntry.vec.y,
                     textEspEntry.vec.z,
                     this.scale.getValue().intValue(),
                     false,
                     this.color.getColor()
                  );
               }
            }
         }
      }
   }

   public TextESP() {
      super("TextESP", "Renders text ESP on the world.", ModuleCategory.VISUALS);
      this.setDescription("掉落物名称");
   }

   @EventHandler
   public void onPacketReceive(PacketReceiveEvent event) {
      if (!this.isOutOfWorld()) {
         synchronized (this.textEspEntries) {
            if (event.getPacket() instanceof PlaySoundS2CPacket playSoundS2CPacket) {
               SoundEvent value = playSoundS2CPacket.getSound().value();
               if (value != SoundEvents.ITEM_CHORUS_FRUIT_TELEPORT) {
                  SoundEvent ENTITY_ENDERMAN_TELEPORT = SoundEvents.ENTITY_ENDERMAN_TELEPORT;
                  if (value != ENTITY_ENDERMAN_TELEPORT) {
                     return;
                  }
               }

               ArrayList textEspEntries = this.textEspEntries;
               SoundManager soundManager = mc.getSoundManager();
               Identifier id = value.id();
               boolean flag = textEspEntries.add(new TextEspEntry(this, soundManager.get(id).getSubtitle().getString(), new Vec3d(playSoundS2CPacket.getX(), playSoundS2CPacket.getY(), playSoundS2CPacket.getZ())));
            }
         }
      }
   }
}
