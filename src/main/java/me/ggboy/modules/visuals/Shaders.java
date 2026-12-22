package me.ggboy.modules.visuals;

import java.util.Objects;
import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.HeldItemVertexConsumerEvent;
import me.ggboy.events.impl.Render3DEndEvent;
import me.ggboy.events.impl.RenderEntityEvent;
import me.ggboy.events.impl.RenderHeldItemEndEvent;
import me.ggboy.events.impl.RenderWorldEndEvent;
import me.ggboy.events.impl.WorldRenderEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.render.OutlineRenderer;
import me.ggboy.render.color.ColorUtil;
import me.ggboy.render.color.ColorValue;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.ColorSetting;
import me.ggboy.settings.GroupExpandedVisibility;
import me.ggboy.settings.GroupSetting;
import me.ggboy.settings.ModeSetting;
import me.ggboy.settings.ModeVisibility;
import me.ggboy.settings.NumberSetting;
import me.ggboy.utils.player.PlayerUtils;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.player.PlayerEntity;
public class Shaders extends Module {
   public NumberSetting renderDistance = new NumberSetting("RenderDistance", "渲染距离", 80, 1, 300);
   public GroupSetting targets = new GroupSetting("Targets", "The things that the shader rendering will be applied onto.");
   public BooleanSetting players = new BooleanSetting("Players", "Renders the shader effect on player entities.", new GroupExpandedVisibility(this.targets), true);
   public BooleanSetting hostiles = new BooleanSetting("Hostiles", "Renders the shader effect on hostile entities.", new GroupExpandedVisibility(this.targets), true);
   public BooleanSetting animals = new BooleanSetting("Animals", "Renders the shader effect on animal entities.", new GroupExpandedVisibility(this.targets), true);
   public BooleanSetting ambient = new BooleanSetting("Ambient", "Renders the shader effect on ambient entities.", new GroupExpandedVisibility(this.targets), false);
   public BooleanSetting invisibles = new BooleanSetting("Invisibles", "Renders the shader effect on invisible entities.", new GroupExpandedVisibility(this.targets), true);
   public BooleanSetting items = new BooleanSetting("Items", "Renders the shader effect on item entities.", new GroupExpandedVisibility(this.targets), true);
   public BooleanSetting crystals = new BooleanSetting("Crystals", "Renders the shader effect on crystal entities.", new GroupExpandedVisibility(this.targets), true);
   public BooleanSetting pearl = new BooleanSetting("Pearl", "渲染珍珠实体", new GroupExpandedVisibility(this.targets), true);
   public BooleanSetting others = new BooleanSetting("Others", "Renders the shader effect on miscellaneous entities.", new GroupExpandedVisibility(this.targets), false);
   public GroupSetting hand = new GroupSetting("Hand", "The things that the shader rendering will be applied onto.");
   public BooleanSetting hands = new BooleanSetting("Hands", "enable", "Renders the shader effect on your hands.", new GroupExpandedVisibility(this.hand), true);
   public ColorSetting handsColor = new ColorSetting("HandsColor", "handsColor", new GroupExpandedVisibility(this.hand), ColorUtil.getLightBlue());
   public ModeSetting mode = new ModeSetting("Mode", "The rendering that will be applied to the target block.", "Both", new String[]{"Fill", "Outline", "Both"});
   public NumberSetting opacity = new NumberSetting("Opacity", "The opacity of the shader effect.", new ModeVisibility(this.mode, "Fill", "Both"), 80, 0, 255);
   public NumberSetting width = new NumberSetting("Width", "The opacity of the shader effect.", new ModeVisibility(this.mode, "Outline", "Both"), 1, 0, 30);
   public NumberSetting strength = new NumberSetting("Strength", "The opacity of the shader effect.", new ModeVisibility(this.mode, "Outline", "Both"), 0.1F, 0.1F, 1.5F);
   public NumberSetting step = new NumberSetting("Step", "step.", new ModeVisibility(this.mode, "Outline", "Both"), 3, 1, 5);
   public ColorSetting color = new ColorSetting("Color", "The color that will be used for the fill rendering.", ColorUtil.getLightBlue());
   public ColorSetting crystalColor = new ColorSetting("CrystalColor", "crystalColor", ColorUtil.getLightBlue());
   public ModeSetting friends = new ModeSetting(
      "Friends", "The color that will be applied to friended entities.", "Default", new String[]{"Default", "Custom", "Sync"}
   );
   public ColorSetting friendColor = new ColorSetting(
      "FriendColor",
      "The color that will be used for the shader effect on friends.",
      new ModeVisibility(this.friends, "Custom"),
      new ColorValue(new java.awt.Color(85, 255, 255, ColorUtil.getLightBlue40().getColor().getAlpha()), false, false)
   );

   @EventHandler
   public void onRenderHeldItemEnd(RenderHeldItemEndEvent event) {
      if (mc.player != null && mc.world != null) {
         if (this.hands.getValue()) {
            GGBoyClient.outlineRenderer.getOutlineConsumers().draw();
         }
      }
   }

   public Shaders() {
      super("Shaders", "Overlays specified entities with a customizable shader.", ModuleCategory.VISUALS);
      this.setDescription("着色器");
   }

   @EventHandler
   public void onRender3DEnd(Render3DEndEvent event) {
      if (mc.player != null && mc.world != null) {
         if (this.players.getValue()
            || this.hostiles.getValue()
            || this.animals.getValue()
            || this.ambient.getValue()
            || this.invisibles.getValue()
            || this.items.getValue()
            || this.crystals.getValue()
            || this.others.getValue()) {
            GGBoyClient.outlineRenderer.getOutlineConsumers().draw();
         }

         if (!this.hands.getValue()) {
            OutlineRenderer outlineRenderer = GGBoyClient.outlineRenderer;
            String value = this.mode.getValue();
            int i;
            if (Objects.equals("Fill".toUpperCase(), value.toUpperCase())) {
               i = 0;
            } else {
               value = this.mode.getValue();
               i = Objects.equals("Outline".toUpperCase(), value.toUpperCase()) ? 1 : 2;
            }

            float f = this.opacity.getValue().intValue() / 255.0F;
            float f2 = this.width.getValue().floatValue();
            float f3 = this.strength.getValue().floatValue();
            float f4 = this.step.getValue().floatValue();
            float f5 = f3;
            float f6 = f2;
            float f7 = f;
            int i2 = i;
            outlineRenderer.applyPostEffect(i2, f7, f6, f5, f4);
         }
      }
   }

   @EventHandler
   public void onRenderWorldEnd(RenderWorldEndEvent event) {
      if (mc.player != null && mc.world != null) {
         if (this.hands.getValue()) {
            GGBoyClient.outlineRenderer
               .applyPostEffect(
                  Objects.equals("Fill".toUpperCase(), this.mode.getValue().toUpperCase())
                     ? 0
                     : (Objects.equals("Outline".toUpperCase(), this.mode.getValue().toUpperCase()) ? 1 : 2),
                  this.opacity.getValue().intValue() / 255.0F,
                  this.width.getValue().floatValue(),
                  this.strength.getValue().floatValue(),
                  this.step.getValue().floatValue()
               );
         }
      }
   }

   @EventHandler
   public void onHeldItemVertexConsumer(HeldItemVertexConsumerEvent event) {
      if (mc.player != null && mc.world != null) {
         if (this.hands.getValue()) {
            OutlineRenderer outlineRenderer = GGBoyClient.outlineRenderer;
            VertexConsumerProvider vertexConsumers = event.getVertexConsumers();
            java.awt.Color color = this.handsColor.getColor();
            VertexConsumerProvider vertexConsumers2 = vertexConsumers;
            event.setVertexConsumers(outlineRenderer.wrapVertexConsumers(vertexConsumers2, color));
         }
      }
   }

   @EventHandler
   public void onWorldRender(WorldRenderEvent event) {
      if (mc.player != null && mc.world != null) {
         GGBoyClient.outlineRenderer.clearFramebuffer();
      }
   }

   public boolean matchesEntityFilter(Entity entity) {
      if (PlayerUtils.distanceTo(entity) > this.renderDistance.getValue().floatValue()) {
         return false;
      } else if (this.players.getValue() && entity.getType() == EntityType.PLAYER) {
         return true;
      } else if (this.hostiles.getValue() && entity.getType().getSpawnGroup() == SpawnGroup.MONSTER) {
         return true;
      } else if (!this.animals.getValue()
         || entity.getType().getSpawnGroup() != SpawnGroup.CREATURE
            && entity.getType().getSpawnGroup() != SpawnGroup.WATER_CREATURE
            && entity.getType().getSpawnGroup() != SpawnGroup.WATER_AMBIENT
            && entity.getType().getSpawnGroup() != SpawnGroup.UNDERGROUND_WATER_CREATURE
            && entity.getType().getSpawnGroup() != SpawnGroup.AXOLOTLS) {
         if (this.ambient.getValue() && entity.getType().getSpawnGroup() == SpawnGroup.AMBIENT) {
            return true;
         } else if (this.invisibles.getValue() && entity.isInvisible()) {
            return true;
         } else if (!this.items.getValue() || entity.getType() != EntityType.ITEM && entity.getType() != EntityType.EXPERIENCE_BOTTLE) {
            if (this.crystals.getValue() && entity.getType() == EntityType.END_CRYSTAL) {
               return true;
            } else {
               return this.pearl.getValue() && entity.getType() == EntityType.ENDER_PEARL ? true : this.others.getValue();
            }
         } else {
            return true;
         }
      } else {
         return true;
      }
   }

   @EventHandler
   public void onRenderEntity(RenderEntityEvent event) {
      if (mc.player != null && mc.world != null) {
         if (this.matchesEntityFilter(event.getEntity())) {
            java.awt.Color color = event.getEntity() instanceof PlayerEntity arg
                  && GGBoyClient.friendManager.getList().contains(arg.getName().getString())
                  && !this.friends.getValue().equals("Sync")
               ? (this.friends.getValue().equals("Default") ? GGBoyClient.friendManager.getFriendColor() : this.friendColor.getColor())
               : this.color.getColor();
            if (event.getEntity() instanceof EndCrystalEntity endCrystalEntity) {
               color = this.crystalColor.getColor();
            }

            event.setVertexConsumers(GGBoyClient.outlineRenderer.wrapVertexConsumers(event.getVertexConsumers(), color));
         }
      }
   }
}
