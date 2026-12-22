package me.ggboy.modules.visuals;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.EntityAddEvent;
import me.ggboy.events.impl.PacketReceiveEvent;
import me.ggboy.events.impl.Render3DEvent;
import me.ggboy.gui.hud.FloatingIcon;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.modules.modes.TeleportItem;
import me.ggboy.render.Render2DUtils;
import me.ggboy.render.color.ColorValue;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.ColorSetting;
import me.ggboy.settings.GroupExpandedVisibility;
import me.ggboy.settings.GroupSetting;
import me.ggboy.settings.NumberSetting;
import net.minecraft.block.Blocks;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.entity.projectile.thrown.EnderPearlEntity;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.PlaySoundS2CPacket;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import net.minecraft.world.RaycastContext;
public class Icons extends Module {
   public GroupSetting chorus = new GroupSetting("Chorus", "The category for chorus icons.");
   public BooleanSetting chorus2 = new BooleanSetting("Chorus", "Enabled", "Renders an icon for chorus positions.", new GroupExpandedVisibility(this.chorus), true);
   public ColorSetting chorusColor = new ColorSetting(
      "ChorusColor", "Color", "The color for the chorus icons.", new GroupExpandedVisibility(this.chorus), new ColorValue(new java.awt.Color(192, 147, 212), false, false)
   );
   public NumberSetting duration = new NumberSetting("Duration", "The duration of icon renders.", new GroupExpandedVisibility(this.chorus), 1500, 0, 5000);
   public GroupSetting pearls = new GroupSetting("Pearls", "The category for pearl icons.");
   public BooleanSetting pearls2 = new BooleanSetting("Pearls", "Enabled", "Renders an icon for pearl positions.", new GroupExpandedVisibility(this.pearls), true);
   public ColorSetting pearlsColor = new ColorSetting(
      "PearlsColor", "Color", "The color for the pearl icons.", new GroupExpandedVisibility(this.pearls), new ColorValue(new java.awt.Color(30, 131, 89), false, false)
   );
   public NumberSetting scale = new NumberSetting("Scale", "The scaling that will be applied to the text ESP rendering.", 40, 10, 50);
   private final ArrayList<FloatingIcon> floatingIcons = new ArrayList<>();
   private final Map<Object, Integer> map = new HashMap<>();

   @EventHandler
   public void onPacketReceive(PacketReceiveEvent event) {
      if (!this.isOutOfWorld()) {
         synchronized (this.floatingIcons) {
            Packet packet = event.getPacket();
            boolean flag = packet instanceof PlaySoundS2CPacket;
            if (flag) {
               PlaySoundS2CPacket playSoundS2CPacket = (PlaySoundS2CPacket)packet;
               SoundEvent value = playSoundS2CPacket.getSound().value();
               SoundEvent ITEM_CHORUS_FRUIT_TELEPORT = SoundEvents.ITEM_CHORUS_FRUIT_TELEPORT;
               if (value == ITEM_CHORUS_FRUIT_TELEPORT || value == SoundEvents.ENTITY_ENDERMAN_TELEPORT) {
                  flag = this.floatingIcons.add(new FloatingIcon(this, new Vec3d(playSoundS2CPacket.getX(), playSoundS2CPacket.getY(), playSoundS2CPacket.getZ()), TeleportItem.CHORUS));
               }
            }
         }
      }
   }

   @EventHandler
   public void onEntityAdd(EntityAddEvent event) {
      if (!this.isOutOfWorld()) {
         synchronized (this.floatingIcons) {
            Entity entity = event.getEntity();
            boolean flag = entity instanceof EnderPearlEntity;
            if (flag) {
               EnderPearlEntity enderPearlEntity = (EnderPearlEntity)entity;
               mc.world.getPlayers().stream().min(Comparator.comparingDouble(arg -> arg.distanceTo(enderPearlEntity))).ifPresent(arg2 -> {
                  Vec3d vec = this.calcThrowOrigin(enderPearlEntity.getPos(), arg2.getYaw(), arg2.getPitch(), arg2.getVelocity());
                  if (vec != null) {
                     FloatingIcon floatingIcon = new FloatingIcon(this, new Vec3d(vec.x, vec.y, vec.z), TeleportItem.PEARL);
                     this.map.put(floatingIcon, enderPearlEntity.getId());
                     this.floatingIcons.add(floatingIcon);
                  }
               });
            }
         }
      }
   }

   private Vec3d calcThrowOrigin(Object obj, float f, float f2, Object obj2) {
      double d = ((Vec3d)obj).x;
      double d2 = ((Vec3d)obj).y;
      double d3 = ((Vec3d)obj).z;
      d2 = d2 + mc.player.getEyeHeight(mc.player.getPose()) - 0.1000000014901161;
      double d4 = -MathHelper.sin(f / 180.0F * (float) Math.PI) * MathHelper.cos(f2 / 180.0F * (float) Math.PI) * 0.4F;
      double d5 = -MathHelper.sin(f2 / 180.0F * 3.141593F) * 0.4F;
      double d6 = MathHelper.cos(f / 180.0F * (float) Math.PI) * MathHelper.cos(f2 / 180.0F * (float) Math.PI) * 0.4F;
      float f3 = MathHelper.sqrt((float)(d4 * d4 + d5 * d5 + d6 * d6));
      d4 /= f3;
      d5 /= f3;
      d6 /= f3;
      d4 *= 1.5;
      d5 *= 1.5;
      d6 *= 1.5;
      d4 += ((Vec3d)obj2).x;
      d5 += ((Vec3d)obj2).y;
      d6 += ((Vec3d)obj2).z;

      while (d2 > -65.0) {
         Vec3d vec = new Vec3d(d, d2, d3);
         d += d4;
         d2 += d5;
         d3 += d6;
         if (mc.world.getBlockState(new BlockPos((int)d, (int)d2, (int)d3)).getBlock() == Blocks.WATER) {
            d4 *= 0.8;
            d5 *= 0.8;
            d6 *= 0.8;
         } else {
            d4 *= 0.99;
            d5 *= 0.99;
            d6 *= 0.99;
         }

         d5 -= 0.03F;
         Vec3d vec2 = new Vec3d(d, d2, d3);

         for (Entity entity : mc.world.getEntities()) {
            if (entity != mc.player
               && !(entity instanceof ArrowEntity)
               && !(entity instanceof EnderPearlEntity)
               && entity.getBoundingBox().intersects(new Box(d - 1.0, d2 - 1.0, d3 - 1.0, d + 1.0, d2 + 1.0, d3 + 1.0))) {
               return entity.getBoundingBox().getCenter();
            }
         }

         BlockHitResult hitResult = mc.world.raycast(new RaycastContext(vec, vec2, ShapeType.OUTLINE, FluidHandling.NONE, mc.player));
         if (hitResult != null && hitResult.getType() != Type.MISS) {
            return hitResult.getPos();
         }
      }

      return null;
   }

   public Icons() {
      super("Icons", "Renders icons for specific events.", ModuleCategory.VISUALS);
      this.setDescription("图标");
   }

   @EventHandler
   public void onRender3D(Render3DEvent event) {
      if (!this.isOutOfWorld()) {
         MatrixStack matrices = event.getMatrices();
         synchronized (this.floatingIcons) {
            this.floatingIcons
               .removeIf(
                  arg -> arg.teleportItem == TeleportItem.CHORUS && System.currentTimeMillis() - arg.createdAt >= this.duration.getValue().intValue() + 1200
                     || arg.teleportItem == TeleportItem.PEARL
                        && !(mc.world.getEntityById((Integer)this.map.get(arg)) instanceof EnderPearlEntity)
                        && arg.animation.animateTo(0.0F) == 0.0F
               );
            if (this.chorus2.getValue()) {
               Iterator iterator = this.floatingIcons.stream().filter(arg2 -> arg2.teleportItem == TeleportItem.CHORUS).toList().iterator();
               Iterator iterator2 = iterator;

               while (iterator2.hasNext()) {
                  FloatingIcon floatingIcon = (FloatingIcon)iterator2.next();
                  long l = System.currentTimeMillis() - floatingIcon.createdAt;
                  int i = this.duration.getValue().intValue();
                  short s = 600;
                  long l2 = l;
                  long l3;
                  int i2 = (l3 = l2 - (s + i)) == 0L ? 0 : (l3 < 0L ? -1 : 1);
                  MatrixStack matrices2;
                  float f;
                  FloatingIcon floatingIcon2;
                  if (i2 >= 0) {
                     f = 0.0F;
                     matrices2 = matrices;
                     floatingIcon2 = floatingIcon;
                  } else {
                     f = 1.0F;
                     matrices2 = matrices;
                     floatingIcon2 = floatingIcon;
                  }

                  floatingIcon2.render(
                     matrices2,
                     f,
                     () -> Render2DUtils.drawTexturedQuad(matrices, -6.0F, -6.5F, 6.0F, 6.5F, Identifier.of("ggboy", "textures/chorus.png"), java.awt.Color.WHITE),
                     this.chorusColor.getColor()
                  );
               }
            }

            if (this.pearls2.getValue()) {
               Iterator iterator3 = this.floatingIcons.stream().filter(arg2 -> arg2.teleportItem == TeleportItem.PEARL).toList().iterator();

               while (true) {
                  boolean flag = iterator3.hasNext();
                  if (!flag) {
                     break;
                  }

                  FloatingIcon floatingIcon3 = (FloatingIcon)iterator3.next();
                  boolean flag2 = mc.world.getEntityById((Integer)this.map.get(floatingIcon3)) instanceof EnderPearlEntity;
                  MatrixStack matrices3;
                  FloatingIcon floatingIcon4;
                  float f2;
                  if (!flag2) {
                     f2 = 0.0F;
                     matrices3 = matrices;
                     floatingIcon4 = floatingIcon3;
                  } else {
                     f2 = 1.0F;
                     matrices3 = matrices;
                     floatingIcon4 = floatingIcon3;
                  }

                  floatingIcon4.render(
                     matrices3,
                     f2,
                     () -> Render2DUtils.drawTexturedQuad(matrices, -6.5F, -6.5F, 6.5F, 6.5F, Identifier.of("ggboy", "textures/pearl.png"), java.awt.Color.WHITE),
                     this.pearlsColor.getColor()
                  );
               }
            }
         }
      }
   }
}
