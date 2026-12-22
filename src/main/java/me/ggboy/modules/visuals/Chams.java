package me.ggboy.modules.visuals;

import java.util.Objects;
import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.Render3DEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.render.EntityModelRenderer;
import me.ggboy.render.RenderStyle;
import me.ggboy.render.RenderUtils;
import me.ggboy.render.color.ColorUtil;
import me.ggboy.render.color.ColorValue;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.BooleanVisibility;
import me.ggboy.settings.ColorSetting;
import me.ggboy.settings.GroupExpandedVisibility;
import me.ggboy.settings.GroupSetting;
import me.ggboy.settings.ModeSetting;
import me.ggboy.settings.ModeVisibility;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.player.PlayerEntity;
public class Chams extends Module {
   public GroupSetting entities = new GroupSetting("Entities", "The category for settings related to chams rendered on living entities.");
   public BooleanSetting players = new BooleanSetting("Players", "Renders the chams on player entities.", new GroupExpandedVisibility(this.entities), true);
   public BooleanSetting hostiles = new BooleanSetting("Hostiles", "Renders the chams on hostile entities.", new GroupExpandedVisibility(this.entities), false);
   public BooleanSetting passives = new BooleanSetting("Passives", "Renders the chams on passive entities.", new GroupExpandedVisibility(this.entities), false);
   public BooleanSetting entityPulse = new BooleanSetting("EntityPulse", "Pulse", "Adds a pulsing effect to the chams opacity.", new GroupExpandedVisibility(this.entities), false);
   public BooleanSetting entityShine = new BooleanSetting("EntityShine", "Shine", "Adds a shine effect to the chams.", new GroupExpandedVisibility(this.entities), false);
   public ModeSetting entityMode = new ModeSetting(
      "EntityMode",
      "Mode",
      "The rendering that will be applied to living entities.",
      new GroupExpandedVisibility(this.entities),
      "Both",
      new String[]{"Fill", "Outline", "Both"}
   );
   public ColorSetting entityFillColor = new ColorSetting(
      "EntityFillColor",
      "FillColor",
      "The color that will be used for the fill rendering.",
      new ModeVisibility(this.entityMode, "Fill", "Both"),
      ColorUtil.getLightBlue40()
   );
   public ColorSetting entityOutlineColor = new ColorSetting(
      "EntityOutlineColor",
      "OutlineColor",
      "The color that will be used for the outline rendering.",
      new ModeVisibility(this.entityMode, "Outline", "Both"),
      ColorUtil.getLightBlue120()
   );
   public ModeSetting friendMode = new ModeSetting(
      "FriendMode", "The mode for the friend color.", new ModeVisibility(this.entityMode, "Fill", "Both"), "Default", new String[]{"Default", "Custom", "Sync"}
   );
   public ColorSetting friendFillColor = new ColorSetting(
      "FriendFillColor",
      "The color that will be used for the fill rendering on friends.",
      new ModeVisibility(this.entityMode, "Fill", "Both"),
      new ColorValue(new java.awt.Color(85, 255, 255, ColorUtil.getLightBlue40().getColor().getAlpha()), false, false)
   );
   public ColorSetting friendOutlineColor = new ColorSetting(
      "FriendOutlineColor",
      "The color that will be used for the outline rendering on friends.",
      new ModeVisibility(this.entityMode, "Outline", "Both"),
      new ColorValue(new java.awt.Color(85, 255, 255, ColorUtil.getLightBlue120().getColor().getAlpha()), false, false)
   );
   public BooleanSetting damageModify = new BooleanSetting(
      "DamageModify", "Changes the color of the chams when a player takes damage.", new ModeVisibility(this.entityMode, "Fill", "Both"), false
   );
   public ColorSetting damageColor = new ColorSetting(
      "DamageColor",
      "The color to apply on chams when a player takes damage.",
      new BooleanVisibility(this.damageModify, true),
      new ColorValue(new java.awt.Color(255, 0, 0), false, false)
   );
   public GroupSetting crystals = new GroupSetting("Crystals", "The category for settings related to crystal chams.");
   public BooleanSetting crystals2 = new BooleanSetting("Crystals", "Enabled", "Renders the chams on crystal entities.", new GroupExpandedVisibility(this.crystals), true);
   public BooleanSetting crystalPulse = new BooleanSetting("CrystalPulse", "Pulse", "Adds a pulsing effect to the chams opacity.", new GroupExpandedVisibility(this.crystals), false);
   public BooleanSetting crystalShine = new BooleanSetting("CrystalShine", "Shine", "Adds a shine effect on crystal chams.", new GroupExpandedVisibility(this.crystals), false);
   public ModeSetting crystalMode = new ModeSetting(
      "CrystalMode",
      "Mode",
      "The rendering that will be applied to crystal entities.",
      new GroupExpandedVisibility(this.crystals),
      "Both",
      new String[]{"Fill", "Outline", "Both"}
   );
   public ColorSetting crystalFillColor = new ColorSetting(
      "CrystalFillColor",
      "FillColor",
      "The color that will be used for the fill rendering.",
      new ModeVisibility(this.crystalMode, "Fill", "Both"),
      ColorUtil.getLightBlue40()
   );
   public ColorSetting crystalOutlineColor = new ColorSetting(
      "CrystalOutlineColor",
      "OutlineColor",
      "The color that will be used for the outline rendering.",
      new ModeVisibility(this.crystalMode, "Outline", "Both"),
      ColorUtil.getLightBlue120()
   );
   public GroupSetting perspective = new GroupSetting("Perspective", "透视");
   public BooleanSetting perspective2 = new BooleanSetting("Perspective", "Enabled", "透视", new GroupExpandedVisibility(this.perspective), false);
   public BooleanSetting player = new BooleanSetting("Player", "透视玩家", new GroupExpandedVisibility(this.perspective), true);
   public BooleanSetting crystal = new BooleanSetting("Crystal", "透视水晶", new GroupExpandedVisibility(this.perspective), false);

   @EventHandler
   public void onRender3D(Render3DEvent event) {
      if (mc.world != null) {
         for (Entity entity : mc.world.getEntities()) {
            if ((entity != mc.player || !mc.options.getPerspective().isFirstPerson()) && RenderUtils.isInFrustum(entity.getBoundingBox())) {
               if (entity instanceof LivingEntity entity2) {
                  if (!this.matchesEntityFilter(entity2)) {
                     continue;
                  }

                  java.awt.Color color2;
                  java.awt.Color color3;
                  label185: {
                     java.awt.Color color4;
                     label156:
                     if (this.damageModify.getValue() && entity2.hurtTime > 0) {
                        java.awt.Color color5 = ColorUtil.withAlpha(this.damageColor.getColor(), this.friendFillColor.getColor().getAlpha());
                        color4 = ColorUtil.withAlpha(this.damageColor.getColor(), this.friendOutlineColor.getColor().getAlpha());
                        color2 = entity2 instanceof PlayerEntity arg
                              && GGBoyClient.friendManager.isFriend(arg.getName().getString())
                              && !this.friendMode.getValue().equals("Sync")
                           ? color5
                           : ColorUtil.withAlpha(this.damageColor.getColor(), this.entityFillColor.getColor().getAlpha());
                        if (entity2 instanceof PlayerEntity arg2 && GGBoyClient.friendManager.isFriend(arg2.getName().getString())) {
                           String value = this.friendMode.getValue();
                           if (!Objects.equals("Sync", value)) {
                              break label156;
                           }
                        }

                        color3 = ColorUtil.withAlpha(this.damageColor.getColor(), this.entityOutlineColor.getColor().getAlpha());
                        break label185;
                     } else {
                        label198: {
                           java.awt.Color color6 = this.friendMode.getValue().equals("Default")
                              ? GGBoyClient.friendManager.getFriendColorWithAlpha(this.friendFillColor.getColor().getAlpha())
                              : this.friendFillColor.getColor();
                           color4 = this.friendMode.getValue().equals("Default")
                              ? GGBoyClient.friendManager.getFriendColorWithAlpha(this.friendOutlineColor.getColor().getAlpha())
                              : this.friendOutlineColor.getColor();
                           color2 = entity2 instanceof PlayerEntity arg3
                                 && GGBoyClient.friendManager.isFriend(arg3.getName().getString())
                                 && !this.friendMode.getValue().equals("Sync")
                              ? color6
                              : this.entityFillColor.getColor();
                           if (entity2 instanceof PlayerEntity arg4 && GGBoyClient.friendManager.isFriend(arg4.getName().getString())) {
                              String value2 = this.friendMode.getValue();
                              if (!Objects.equals("Sync", value2)) {
                                 break label198;
                              }
                           }

                           color3 = this.entityOutlineColor.getColor();
                           break label185;
                        }
                     }

                     color3 = color4;
                  }

                  java.awt.Color color7 = color3;
                  EntityModifier entityModifier = (EntityModifier)GGBoyClient.moduleManager.getModule(EntityModifier.class);
                  float f = entity2 instanceof PlayerEntity
                     ? (entityModifier.isEnabled() && entityModifier.players2.getValue() ? entityModifier.playerScale.getValue().floatValue() : 1.0F)
                     : 1.0F;
                  EntityModelRenderer.renderEntityModel(
                     entity2,
                     f,
                     event.getTickDelta(),
                     new RenderStyle(
                        this.entityMode.getValue().equals("Fill") || this.entityMode.getValue().equals("Both"),
                        this.entityPulse.getValue() ? ColorUtil.pulseAlphaDefault(color2) : color2,
                        this.entityMode.getValue().equals("Outline") || this.entityMode.getValue().equals("Both"),
                        this.entityPulse.getValue() ? ColorUtil.pulseAlphaDefault(color7) : color7,
                        this.entityShine.getValue()
                     )
                  );
               }

               if (this.crystals2.getValue() && entity instanceof EndCrystalEntity endCrystalEntity) {
                  EntityModelRenderer.renderEntityModel(
                     endCrystalEntity,
                     1.0F,
                     event.getTickDelta(),
                     new RenderStyle(
                        this.crystalMode.getValue().equals("Fill") || this.crystalMode.getValue().equals("Both"),
                        this.crystalPulse.getValue() ? ColorUtil.pulseAlphaDefault(this.crystalFillColor.getColor()) : this.crystalFillColor.getColor(),
                        this.crystalMode.getValue().equals("Outline") || this.crystalMode.getValue().equals("Both"),
                        this.crystalPulse.getValue() ? ColorUtil.pulseAlphaDefault(this.crystalOutlineColor.getColor()) : this.crystalOutlineColor.getColor(),
                        this.crystalShine.getValue()
                     )
                  );
               }
            }
         }
      }
   }

   public boolean shouldRenderEntity(Entity entity) {
      if (!this.perspective2.getValue()) {
         return false;
      } else {
         return this.player.getValue() && entity.getType() == EntityType.PLAYER ? true : this.crystal.getValue() && entity instanceof EndCrystalEntity;
      }
   }

   private boolean matchesEntityFilter(Object obj) {
      if (this.players.getValue() && ((Entity)obj).getType() == EntityType.PLAYER) {
         return true;
      } else {
         return this.hostiles.getValue() && ((Entity)obj).getType().getSpawnGroup() == SpawnGroup.MONSTER
            ? true
            : this.passives.getValue()
               && (
                  ((Entity)obj).getType().getSpawnGroup() == SpawnGroup.CREATURE
                     || ((Entity)obj).getType().getSpawnGroup() == SpawnGroup.WATER_CREATURE
                     || ((Entity)obj).getType().getSpawnGroup() == SpawnGroup.WATER_AMBIENT
                     || ((Entity)obj).getType().getSpawnGroup() == SpawnGroup.UNDERGROUND_WATER_CREATURE
                     || ((Entity)obj).getType().getSpawnGroup() == SpawnGroup.AXOLOTLS
               );
      }
   }

   public Chams() {
      super("Chams", "Adds a customizable render on top of the default Minecraft rendering.", ModuleCategory.VISUALS);
      this.setDescription("透视");
   }
}
