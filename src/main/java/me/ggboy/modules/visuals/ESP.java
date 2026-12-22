package me.ggboy.modules.visuals;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.events.impl.Render3DEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.render.RenderUtils;
import me.ggboy.render.color.ColorUtil;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.ColorSetting;
import me.ggboy.settings.ModeSetting;
import me.ggboy.settings.ModeVisibility;
import me.ggboy.utils.player.EntityInfoUtils;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
public class ESP extends Module {
   public BooleanSetting players = new BooleanSetting("Players", "Renders the box ESP on player entities.", true);
   public BooleanSetting hostiles = new BooleanSetting("Hostiles", "Renders the box ESP on hostile entities.", true);
   public BooleanSetting animals = new BooleanSetting("Animals", "Renders the box ESP on animal entities.", true);
   public BooleanSetting ambient = new BooleanSetting("Ambient", "Renders the box ESP on ambient entities.", false);
   public BooleanSetting invisibles = new BooleanSetting("Invisibles", "Renders the box ESP on invisible entities.", true);
   public BooleanSetting items = new BooleanSetting("Items", "Renders the box ESP on item entities.", true);
   public BooleanSetting others = new BooleanSetting("Others", "Renders the box ESP on miscellaneous entities.", false);
   public ModeSetting mode = new ModeSetting(
      "Mode", "The rendering that will be applied to the target entities.", "Both", new String[]{"None", "Fill", "Outline", "Both"}
   );
   public ColorSetting fillColor = new ColorSetting(
      "FillColor", "The color that will be used for the fill rendering.", new ModeVisibility(this.mode, "Fill", "Both"), ColorUtil.getLightBlue40()
   );
   public ColorSetting outlineColor = new ColorSetting(
      "OutlineColor", "The color that will be used for the outline rendering.", new ModeVisibility(this.mode, "Outline", "Both"), ColorUtil.getLightBlue120()
   );
   private List<Entity> entities = new ArrayList<>();

   @EventHandler
   public void onRender3D(Render3DEvent event) {
      if (mc.world != null) {
         if (!this.entities.isEmpty()) {
            for (Entity entity : this.entities) {
               Vec3d vec = EntityInfoUtils.getInterpolatedPos(entity, event.getTickDelta());
               Box box2 = new Box(
                  vec.x - entity.getBoundingBox().getLengthX() / 2.0,
                  vec.y,
                  vec.z - entity.getBoundingBox().getLengthZ() / 2.0,
                  vec.x + entity.getBoundingBox().getLengthX() / 2.0,
                  vec.y + entity.getBoundingBox().getLengthY(),
                  vec.z + entity.getBoundingBox().getLengthZ() / 2.0
               );
               if (Objects.equals("Fill".toUpperCase(), this.mode.getValue().toUpperCase())
                  || Objects.equals("Both".toUpperCase(), this.mode.getValue().toUpperCase())) {
                  RenderUtils.queueFilledBox(event.getMatrices(), box2, this.fillColor.getColor());
               }

               if (Objects.equals("Outline".toUpperCase(), this.mode.getValue().toUpperCase())
                  || Objects.equals("Both".toUpperCase(), this.mode.getValue().toUpperCase())) {
                  RenderUtils.queueBoxOutline(event.getMatrices(), box2, this.outlineColor.getColor());
               }
            }
         }
      }
   }

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      if (mc.world != null) {
         ArrayList list = new ArrayList();

         for (Entity entity : mc.world.getEntities()) {
            if (entity != mc.player && this.matchesEntityFilter(entity)) {
               list.add(entity);
            }
         }

         this.entities = list;
      }
   }

   private boolean matchesEntityFilter(Object obj) {
      if (this.players.getValue() && ((Entity)obj).getType() == EntityType.PLAYER) {
         return true;
      } else if (this.hostiles.getValue() && ((Entity)obj).getType().getSpawnGroup() == SpawnGroup.MONSTER) {
         return true;
      } else if (!this.animals.getValue()
         || ((Entity)obj).getType().getSpawnGroup() != SpawnGroup.CREATURE
            && ((Entity)obj).getType().getSpawnGroup() != SpawnGroup.WATER_CREATURE
            && ((Entity)obj).getType().getSpawnGroup() != SpawnGroup.WATER_AMBIENT
            && ((Entity)obj).getType().getSpawnGroup() != SpawnGroup.UNDERGROUND_WATER_CREATURE
            && ((Entity)obj).getType().getSpawnGroup() != SpawnGroup.AXOLOTLS) {
         if (this.ambient.getValue() && ((Entity)obj).getType().getSpawnGroup() == SpawnGroup.AMBIENT) {
            return true;
         } else if (this.invisibles.getValue() && ((Entity)obj).isInvisible()) {
            return true;
         } else {
            return !this.items.getValue() || ((Entity)obj).getType() != EntityType.ITEM && ((Entity)obj).getType() != EntityType.EXPERIENCE_BOTTLE
               ? this.others.getValue()
               : true;
         }
      } else {
         return true;
      }
   }

   public ESP() {
      super("ESP", "Renders a box ESP around entities that you have selected.", ModuleCategory.VISUALS);
      this.setDescription("实体边框");
   }
}
