package me.ggboy.modules.visuals;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.Render3DEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.render.RenderLine;
import me.ggboy.render.RenderUtils;
import me.ggboy.render.RenderVertex;
import me.ggboy.render.color.ColorUtil;
import me.ggboy.settings.ColorSetting;
import me.ggboy.settings.GroupExpandedVisibility;
import me.ggboy.settings.GroupSetting;
import me.ggboy.settings.ModeSetting;
import me.ggboy.settings.ModeVisibility;
import me.ggboy.utils.player.EntityInfoUtils;
import net.minecraft.block.Blocks;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.item.BowItem;
import net.minecraft.item.CrossbowItem;
import net.minecraft.item.ExperienceBottleItem;
import net.minecraft.item.Item;
import net.minecraft.item.LingeringPotionItem;
import net.minecraft.item.SplashPotionItem;
import net.minecraft.item.TridentItem;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import net.minecraft.world.RaycastContext;
import org.joml.Matrix4f;
public class Trajectories extends Module {
   public ColorSetting lineColor = new ColorSetting("LineColor", "The color of the trajectory line.", ColorUtil.getLightBlue120());
   public GroupSetting entities = new GroupSetting("Entities", "The rendering that will be applied to entities hit by the trajectory.");
   public ModeSetting entitiesMode = new ModeSetting(
      "EntitiesMode",
      "Mode",
      "The rendering that will be applied to the target entity.",
      new GroupExpandedVisibility(this.entities),
      "Both",
      new String[]{"None", "Fill", "Outline", "Both"}
   );
   public ColorSetting entitiesFillColor = new ColorSetting(
      "EntitiesFillColor",
      "FillColor",
      "The color that will be used for the fill rendering.",
      new ModeVisibility(this.entitiesMode, "Fill", "Both"),
      ColorUtil.getLightBlue40()
   );
   public ColorSetting entitiesOutlineColor = new ColorSetting(
      "EntitiesOutlineColor",
      "OutlineColor",
      "The color that will be used for the outline rendering.",
      new ModeVisibility(this.entitiesMode, "Outline", "Both"),
      ColorUtil.getLightBlue120()
   );
   public GroupSetting blocks = new GroupSetting("Blocks", "The rendering that will be applied to blocks hit by the trajectory.");
   public ModeSetting blocksMode = new ModeSetting(
      "BlocksMode",
      "Mode",
      "The rendering that will be applied to the target block.",
      new GroupExpandedVisibility(this.blocks),
      "Both",
      new String[]{"None", "Fill", "Outline", "Both"}
   );
   public ColorSetting blocksFillColor = new ColorSetting(
      "BlocksFillColor",
      "FillColor",
      "The color that will be used for the fill rendering.",
      new ModeVisibility(this.blocksMode, "Fill", "Both"),
      ColorUtil.getLightBlue40()
   );
   public ColorSetting blocksOutlineColor = new ColorSetting(
      "BlocksOutlineColor",
      "OutlineColor",
      "The color that will be used for the outline rendering.",
      new ModeVisibility(this.blocksMode, "Outline", "Both"),
      ColorUtil.getLightBlue120()
   );
   private List list = new ArrayList();

   private float getThrowVelocity(Object obj) {
      if ((Item)obj instanceof SplashPotionItem || (Item)obj instanceof LingeringPotionItem) {
         return 0.5F;
      } else if ((Item)obj instanceof ExperienceBottleItem) {
         return 0.59F;
      } else {
         return (Item)obj instanceof TridentItem ? 2.0F : 1.5F;
      }
   }

   public Trajectories() {
      super("Trajectories", "Draws a predicted trajectory of where throwables will end up when you throw them.", ModuleCategory.VISUALS);
      this.setDescription("投掷物路径渲染");
   }

   private Entity findEntityHit(Object obj) {
      for (Entity entity4 : mc.world.getEntities()) {
         if (entity4 != mc.player && !(entity4 instanceof ArrowEntity) && entity4.getBoundingBox().intersects((Box)obj)) {
            return entity4;
         }
      }

      return null;
   }

   private int getThrowPitchOffset(Object obj) {
      return !((Item)obj instanceof SplashPotionItem) && !((Item)obj instanceof LingeringPotionItem) && !((Item)obj instanceof ExperienceBottleItem)
         ? 0
         : 20;
   }

   @EventHandler
   public void onRender3D(Render3DEvent event) {
      if (mc.player != null && mc.world != null) {
         if (!mc.options.hudHidden && mc.options.getPerspective().isFirstPerson()) {
            Hand hand;
            if (!(mc.player.getMainHandStack().getItem() instanceof BowItem)
               && !(mc.player.getMainHandStack().getItem() instanceof CrossbowItem)
               && !EntityInfoUtils.isThrowableItem(mc.player.getMainHandStack().getItem())) {
               if (!(mc.player.getOffHandStack().getItem() instanceof BowItem)
                  && !(mc.player.getOffHandStack().getItem() instanceof CrossbowItem)
                  && !EntityInfoUtils.isThrowableItem(mc.player.getOffHandStack().getItem())) {
                  return;
               }

               hand = Hand.OFF_HAND;
            } else {
               hand = Hand.MAIN_HAND;
            }

            boolean flag;
            label75: {
               label76: {
                  label77: {
                     flag = mc.options.getBobView().getValue();
                     mc.options.getBobView().setValue(false);
                     this.list.clear();
                     if (mc.player.getOffHandStack().getItem() instanceof CrossbowItem) {
                        DynamicRegistryManager registryManager = mc.world.getRegistryManager();
                        RegistryKey ENCHANTMENT = RegistryKeys.ENCHANTMENT;
                        if (EnchantmentHelper.getLevel(registryManager.getOrThrow(ENCHANTMENT).getOrThrow(Enchantments.MULTISHOT), mc.player.getOffHandStack()) != 0) {
                           break label77;
                        }
                     }

                     if (!(mc.player.getMainHandStack().getItem() instanceof CrossbowItem)) {
                        break label76;
                     }

                     Registry registry = mc.world.getRegistryManager().getOrThrow(RegistryKeys.ENCHANTMENT);
                     RegistryKey MULTISHOT = Enchantments.MULTISHOT;
                     if (EnchantmentHelper.getLevel(registry.getOrThrow(MULTISHOT), mc.player.getMainHandStack()) == 0) {
                        break label76;
                     }
                  }

                  this.renderTrajectory(
                     event.getMatrices(),
                     hand == Hand.OFF_HAND ? mc.player.getOffHandStack().getItem() : mc.player.getMainHandStack().getItem(),
                     mc.player.getYaw() - 10.0F,
                     event.getTickDelta()
                  );
                  this.renderTrajectory(
                     event.getMatrices(),
                     hand == Hand.OFF_HAND ? mc.player.getOffHandStack().getItem() : mc.player.getMainHandStack().getItem(),
                     mc.player.getYaw(),
                     event.getTickDelta()
                  );
                  this.renderTrajectory(
                     event.getMatrices(),
                     hand == Hand.OFF_HAND ? mc.player.getOffHandStack().getItem() : mc.player.getMainHandStack().getItem(),
                     mc.player.getYaw() + 10.0F,
                     event.getTickDelta()
                  );
                  break label75;
               }

               this.renderTrajectory(
                  event.getMatrices(),
                  hand == Hand.OFF_HAND ? mc.player.getOffHandStack().getItem() : mc.player.getMainHandStack().getItem(),
                  mc.player.getYaw(),
                  event.getTickDelta()
               );
            }

            mc.options.getBobView().setValue(flag);
         }
      }
   }

    private void renderTrajectory(Object object, Object object2, float f, float f2) {
        double d = MathHelper.lerp((double)f2, Trajectories.mc.player.prevX, Trajectories.mc.player.getX());
        double d2 = MathHelper.lerp((double)f2, Trajectories.mc.player.prevY, Trajectories.mc.player.getY());
        double d3 = MathHelper.lerp((double)f2, Trajectories.mc.player.prevZ, Trajectories.mc.player.getZ());
        EntityPose entityPose = Trajectories.mc.player.getPose();
        d2 = d2 + (double)Trajectories.mc.player.getEyeHeight(entityPose) - 0.1000000014901161;
        if ((Item)object2 == Trajectories.mc.player.getMainHandStack().getItem()) {
            d -= (double)(MathHelper.cos(f / 180.0f * (float)Math.PI) * 0.16f);
            d3 -= (double)(MathHelper.sin(f / 180.0f * (float)Math.PI) * 0.16f);
        } else {
            d += (double)(MathHelper.cos(f / 180.0f * (float)Math.PI) * 0.16f);
            d3 += (double)(MathHelper.sin(f / 180.0f * (float)Math.PI) * 0.16f);
        }
        float f3 = (Item)object2 instanceof BowItem ? 1.0f : 0.4f;
        double d4 = -MathHelper.sin(f / 180.0f * (float)Math.PI) * MathHelper.cos(Trajectories.mc.player.getPitch() / 180.0f * (float)Math.PI) * f3;
        double d5 = -MathHelper.sin((Trajectories.mc.player.getPitch() - (float)this.getThrowPitchOffset((Item)object2)) / 180.0f * 3.141593f) * f3;
        double d6 = MathHelper.cos(f / 180.0f * (float)Math.PI) * MathHelper.cos(Trajectories.mc.player.getPitch() / 180.0f * (float)Math.PI) * f3;
        float f4 = (float)Trajectories.mc.player.getItemUseTime() / 20.0f;
        if ((f4 = (f4 * f4 + f4 * 2.0f) / 3.0f) > 1.0f || f4 == 0.0f) {
            f4 = 1.0f;
        }
        float f5 = MathHelper.sqrt((float)(d4 * d4 + d5 * d5 + d6 * d6));
        d4 /= (double)f5;
        d5 /= (double)f5;
        d6 /= (double)f5;
        float f6 = ((Item)object2 instanceof BowItem ? f4 * 2.0f : ((Item)object2 instanceof CrossbowItem ? 2.2f : 1.0f)) * this.getThrowVelocity((Item)object2);
        d4 *= (double)f6;
        d5 *= (double)f6;
        d6 *= (double)f6;
        if (!Trajectories.mc.player.isOnGround()) {
            d5 += Trajectories.mc.player.getVelocity().getY();
        }
        Matrix4f matrix4f = ((MatrixStack)object).peek().getPositionMatrix();
        while (d2 > -65.0) {
            Object object3;
            Vec3d vec3d;
            block14: {
                block16: {
                    block15: {
                        vec3d = new Vec3d(d, d2, d3);
                        if (Trajectories.mc.world.getBlockState(new BlockPos((int)(d += d4), (int)(d2 += d5), (int)(d3 += d6))).getBlock() == Blocks.WATER) {
                            d4 *= 0.8;
                            d5 *= 0.8;
                            d6 *= 0.8;
                        } else {
                            d4 *= 0.99;
                            d5 *= 0.99;
                            d6 *= 0.99;
                        }
                        d5 = (Item)object2 instanceof BowItem ? (d5 -= (double)0.05f) : (Trajectories.mc.player.getMainHandStack().getItem() instanceof CrossbowItem ? (d5 -= (double)0.05f) : (d5 -= (double)0.03f));
                        object3 = new Vec3d(d, d2, d3);
                        Entity entity = this.findEntityHit(new Box(d - 1.0, d2 - 1.0, d3 - 1.0, d + 1.0, d2 + 1.0, d3 + 1.0));
                        BlockHitResult blockHitResult = Trajectories.mc.world.raycast(new RaycastContext(vec3d, (Vec3d)object3, RaycastContext.ShapeType.OUTLINE, RaycastContext.FluidHandling.NONE, Trajectories.mc.player));
                        if (entity != null) {
                            Entity entity2 = entity;
                            RenderUtils.lineSegments.add(new RenderLine(new RenderVertex(matrix4f, (float)(vec3d.getX() - Trajectories.mc.gameRenderer.getCamera().getPos().getX()), (float)(vec3d.getY() - Trajectories.mc.gameRenderer.getCamera().getPos().getY()), (float)(vec3d.getZ() - Trajectories.mc.gameRenderer.getCamera().getPos().getZ()), this.lineColor.getColor().getRGB()), new RenderVertex(matrix4f, (float)(((Vec3d) object3).getX() - Trajectories.mc.gameRenderer.getCamera().getPos().getX()), (float)(((Vec3d) object3).getY() - Trajectories.mc.gameRenderer.getCamera().getPos().getY()), (float)(((Vec3d) object3).getZ() - Trajectories.mc.gameRenderer.getCamera().getPos().getZ()), this.lineColor.getColor().getRGB())));
                            if (entity2 == null) return;
                            if (this.list.contains(entity2)) return;
                            if (Objects.equals("Fill".toUpperCase(), this.entitiesMode.getValue().toUpperCase()) || Objects.equals("Both".toUpperCase(), this.entitiesMode.getValue().toUpperCase())) {
                                RenderUtils.queueFilledBox((MatrixStack)object, entity2.getBoundingBox(), this.entitiesFillColor.getColor());
                            }
                            if (Objects.equals("Outline".toUpperCase(), this.entitiesMode.getValue().toUpperCase()) || Objects.equals("Both".toUpperCase(), this.entitiesMode.getValue().toUpperCase())) {
                                RenderUtils.queueBoxOutline((MatrixStack)object, entity2.getBoundingBox(), this.entitiesOutlineColor.getColor());
                            }
                            Entity entity3 = entity2;
                            this.list.add(entity3);
                            return;
                        }
                        if (blockHitResult == null || ((HitResult)blockHitResult).getType() == HitResult.Type.MISS) break block14;
                        BlockHitResult blockHitResult2 = blockHitResult;
                        RenderUtils.lineSegments.add(new RenderLine(new RenderVertex(matrix4f, (float)(vec3d.getX() - Trajectories.mc.gameRenderer.getCamera().getPos().getX()), (float)(vec3d.getY() - Trajectories.mc.gameRenderer.getCamera().getPos().getY()), (float)(vec3d.getZ() - Trajectories.mc.gameRenderer.getCamera().getPos().getZ()), this.lineColor.getColor().getRGB()), new RenderVertex(matrix4f, (float)(((Vec3d) object3).getX() - Trajectories.mc.gameRenderer.getCamera().getPos().getX()), (float)(((Vec3d) object3).getY() - Trajectories.mc.gameRenderer.getCamera().getPos().getY()), (float)(((Vec3d) object3).getZ() - Trajectories.mc.gameRenderer.getCamera().getPos().getZ()), this.lineColor.getColor().getRGB())));
                        if (blockHitResult2 == null) return;
                        if (blockHitResult2.getType() != HitResult.Type.BLOCK) return;
                        object3 = new Box(blockHitResult2.getPos().getX() - 0.15, blockHitResult2.getPos().getY() - 0.15, blockHitResult2.getPos().getZ() - 0.15, blockHitResult2.getPos().getX() + 0.15, blockHitResult2.getPos().getY() + 0.15, blockHitResult2.getPos().getZ() + 0.15);
                        if (Objects.equals("Fill".toUpperCase(), this.blocksMode.getValue().toUpperCase())) break block15;
                        if (!Objects.equals("Both".toUpperCase(), this.blocksMode.getValue().toUpperCase())) break block16;
                    }
                    RenderUtils.queueFilledBox((MatrixStack)object, (Box)object3, this.blocksFillColor.getColor());
                }
                if (!Objects.equals("Outline".toUpperCase(), this.blocksMode.getValue().toUpperCase())) {
                    if (!Objects.equals("Both".toUpperCase(), this.blocksMode.getValue().toUpperCase())) return;
                }
                RenderUtils.queueBoxOutline((MatrixStack)object, (Box)object3, this.blocksOutlineColor.getColor());
                return;
            }
            RenderUtils.lineSegments.add(new RenderLine(new RenderVertex(matrix4f, (float)(vec3d.getX() - Trajectories.mc.gameRenderer.getCamera().getPos().getX()), (float)(vec3d.getY() - Trajectories.mc.gameRenderer.getCamera().getPos().getY()), (float)(vec3d.getZ() - Trajectories.mc.gameRenderer.getCamera().getPos().getZ()), this.lineColor.getColor().getRGB()), new RenderVertex(matrix4f, (float)(((Vec3d) object3).getX() - Trajectories.mc.gameRenderer.getCamera().getPos().getX()), (float)(((Vec3d) object3).getY() - Trajectories.mc.gameRenderer.getCamera().getPos().getY()), (float)(((Vec3d) object3).getZ() - Trajectories.mc.gameRenderer.getCamera().getPos().getZ()), this.lineColor.getColor().getRGB())));
        }
    }
}
