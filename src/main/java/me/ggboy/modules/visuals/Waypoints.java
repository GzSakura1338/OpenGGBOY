package me.ggboy.modules.visuals;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.Objects;
import lombok.Generated;
import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.PlayerAddEvent;
import me.ggboy.events.impl.PlayerDeathEvent;
import me.ggboy.events.impl.PlayerRemoveEvent;
import me.ggboy.events.impl.Render3DEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.render.RenderUtils;
import me.ggboy.render.color.ChatColors;
import me.ggboy.render.color.ColorUtil;
import me.ggboy.render.color.ColorValue;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.ColorSetting;
import me.ggboy.settings.ModeSetting;
import me.ggboy.settings.ModeVisibility;
import me.ggboy.settings.NumberSetting;
import me.ggboy.utils.player.GhostPlayerEntity;
import me.ggboy.utils.world.PlayerWaypoint;
import me.ggboy.utils.world.Waypoint;
import me.ggboy.utils.world.WorldUtils;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
public class Waypoints extends Module {
   @Generated
   private static final Logger logger = LoggerFactory.getLogger(Waypoints.class);
   public BooleanSetting logoutSpots = new BooleanSetting("LogoutSpots", "Renders waypoints where players have logged out.", true);
   public BooleanSetting deaths = new BooleanSetting("Deaths", "Renders a waypoint in your last death position.", true);
   public BooleanSetting rally = new BooleanSetting("Rally", "Renders a waypoint in the position of the current IRC rally.", true);
   public ModeSetting textMode = new ModeSetting(
      "TextMode", "The mode for the waypoints text render.", "Coordinates", new String[]{"Coordinates", "Distance", "None"}
   );
   public ColorSetting textColor = new ColorSetting("TextColor", "The color for the waypoints text render.", new ColorValue(java.awt.Color.WHITE, false, false));
   public NumberSetting scale = new NumberSetting("Scale", "The scaling that will be applied to the text rendering.", 30, 10, 100);
   public BooleanSetting notification = new BooleanSetting("Notification", "Sends a message to notify when a player logs in or logs out of the server.", true);
   public ModeSetting mode = new ModeSetting("Mode", "The rendering that will be applied to the waypoint chams.", "Both", new String[]{"Fill", "Outline", "Both"});
   public ColorSetting fillColor = new ColorSetting(
      "FillColor", "The color used for the fill rendering.", new ModeVisibility(this.mode, "Fill", "Both"), ColorUtil.getLightBlue40()
   );
   public ColorSetting outlineColor = new ColorSetting(
      "OutlineColor", "The color used for the outline rendering.", new ModeVisibility(this.mode, "Outline", "Both"), ColorUtil.getLightBlue120()
   );
   private final ArrayList<PlayerWaypoint> playerWaypoints = new ArrayList<>();
   private PlayerWaypoint playerWaypoint;
   private Waypoint waypoint;
   private long lastRallyTime;

   @EventHandler
   public void onRender3D(Render3DEvent event) {
      if (!this.isOutOfWorld()) {
         if (this.logoutSpots.getValue() && !this.playerWaypoints.isEmpty()) {
            synchronized (this.playerWaypoints) {
               Iterator iterator = this.playerWaypoints
                  .stream()
                  .filter(
                     arg -> arg == null ? false : WorldUtils.getDimensionName().equals(arg.dimension) && GGBoyClient.serverTracker.getServerAddress().equals(arg.serverAddress)
                  )
                  .toList()
                  .iterator();

               while (true) {
                  boolean flag = iterator.hasNext();
                  if (!flag) {
                     break;
                  }

                  PlayerWaypoint playerWaypoint = (PlayerWaypoint)iterator.next();
                  if (RenderUtils.isInFrustum(playerWaypoint.ghostPlayerEntity.getBoundingBox())) {
                     Render3DEvent event2;
                     GhostPlayerEntity ghostPlayerEntity;
                     boolean flag2;
                     label98: {
                        GhostPlayerEntity ghostPlayerEntity2 = playerWaypoint.ghostPlayerEntity;
                        flag2 = this.mode.getValue().equals("Fill");
                        ghostPlayerEntity = ghostPlayerEntity2;
                        event2 = event;
                        if (!flag2) {
                           flag2 = this.mode.getValue().equals("Both");
                           if (!flag2) {
                              flag2 = false;
                              event2 = event;
                              break label98;
                           }

                           event2 = event;
                        }

                        flag2 = true;
                     }

                     java.awt.Color color2;
                     boolean flag3;
                     label91: {
                        java.awt.Color color3 = this.fillColor.getColor();
                        flag3 = this.mode.getValue().equals("Outline");
                        color2 = color3;
                        if (!flag3) {
                           flag3 = Objects.equals("Both", this.mode.getValue());
                           if (!flag3) {
                              flag3 = false;
                              break label91;
                           }

                        }

                        flag3 = true;
                     }

                     ghostPlayerEntity.renderSolid(event2, flag2, color2, flag3, this.outlineColor.getColor());
                     RenderUtils.drawScaledWorldText(
                        event.getMatrices(),
                        playerWaypoint.playerName + this.formatPlayerWaypoint(playerWaypoint),
                        playerWaypoint.vec.x,
                        playerWaypoint.vec.y + 2.0,
                        playerWaypoint.vec.z,
                        this.scale.getValue().intValue(),
                        false,
                        this.textColor.getColor()
                     );
                  }
               }
            }
         }

         if (this.deaths.getValue() && this.isSameDimensionAndServer(this.playerWaypoint) && RenderUtils.isInFrustum(this.playerWaypoint.ghostPlayerEntity.getBoundingBox())) {
            Render3DEvent event3;
            GhostPlayerEntity ghostPlayerEntity3;
            boolean flag4;
            label82: {
               GhostPlayerEntity ghostPlayerEntity4 = this.playerWaypoint.ghostPlayerEntity;
               boolean flag5 = this.mode.getValue().equals("Fill");
               ghostPlayerEntity3 = ghostPlayerEntity4;
               if (!flag5) {
                  flag5 = this.mode.getValue().equals("Both");
                  if (!flag5) {
                     flag4 = false;
                     event3 = event;
                     break label82;
                  }

                  event3 = event;
               } else {
                  event3 = event;
               }

               flag4 = true;
            }

            java.awt.Color color4;
            boolean flag6;
            label76: {
               java.awt.Color color5 = this.fillColor.getColor();
               boolean flag7 = this.mode.getValue().equals("Outline");
               color4 = color5;
               if (!flag7) {
                  flag7 = this.mode.getValue().equals("Both");
                  if (!flag7) {
                     flag6 = false;
                     break label76;
                  }

               }

               flag6 = true;
            }

            ghostPlayerEntity3.renderSolid(event3, flag4, color4, flag6, this.outlineColor.getColor());
            RenderUtils.drawScaledWorldText(
               event.getMatrices(),
               "Death" + this.formatPlayerWaypoint(this.playerWaypoint),
               this.playerWaypoint.vec.x,
               this.playerWaypoint.vec.y + 2.0,
               this.playerWaypoint.vec.z,
               this.scale.getValue().intValue(),
               false,
               this.textColor.getColor()
            );
         }

         if (this.rally.getValue()
            && this.waypoint != null
            && System.currentTimeMillis() - this.lastRallyTime <= 120000L
            && this.waypoint.getDimension().equals(WorldUtils.getDimensionName())
            && this.waypoint.getServerAddress().equals(GGBoyClient.serverTracker.getServerAddress())) {
            MatrixStack matrices = event.getMatrices();
            Vec3d vec = this.waypoint.getVec();
            RenderUtils.drawScaledWorldText(
               matrices,
               this.waypoint.getName() + this.formatWaypointText(vec),
               this.waypoint.getVec().x,
               this.waypoint.getVec().y,
               this.waypoint.getVec().z,
               this.scale.getValue().intValue(),
               true,
               this.textColor.getColor()
            );
         }

         if (!GGBoyClient.waypointManager.getWaypoints().isEmpty()) {
            for (Waypoint waypointManager : (Iterable<Waypoint>) (GGBoyClient.waypointManager
               .getWaypoints()
               .stream()
               .filter(arg -> ((Waypoint) arg).getDimension().equals(WorldUtils.getDimensionName()) && ((Waypoint) arg).getServerAddress().equals(GGBoyClient.serverTracker.getServerAddress()))
               .toList())) {
               RenderUtils.drawScaledWorldText(
                  event.getMatrices(),
                  waypointManager.getName() + this.formatWaypointText(waypointManager.getVec()),
                  waypointManager.getVec().x,
                  waypointManager.getVec().y,
                  waypointManager.getVec().z,
                  this.scale.getValue().intValue(),
                  true,
                  this.textColor.getColor()
               );
            }
         }
      }
   }

   public void parseRallyCommand(String[] strings) {
      Vec3d vec = new Vec3d(Integer.parseInt(strings[0]), Integer.parseInt(strings[1]), Integer.parseInt(strings[2]));
      this.waypoint = new Waypoint("Rally", vec, strings[3], strings[4]);
   }

   @EventHandler
   public void onPlayerDeath(PlayerDeathEvent event) {
      if (event.getPlayer() == mc.player) {
         this.playerWaypoint = new PlayerWaypoint(this, event.getPlayer());
      }
   }

   @Generated
   public ArrayList getPlayerWaypoints() {
      return this.playerWaypoints;
   }

   private String formatPlayerWaypoint(PlayerWaypoint playerWaypoint) {
      if (this.textMode.getValue().equals("Coordinates")) {
         return " (" + (int)playerWaypoint.vec.x + ", " + (int)playerWaypoint.vec.z + ")";
      } else {
         return this.textMode.getValue().equals("Distance") ? " (" + (int)Math.sqrt(mc.player.squaredDistanceTo(playerWaypoint.vec)) + "m)" : "";
      }
   }

   @Override
   public void onDisable() {
      this.playerWaypoints.clear();
      this.playerWaypoint = null;
      this.waypoint = null;
   }

   private boolean isSameDimensionAndServer(Object obj) {
      return (PlayerWaypoint)obj == null
         ? false
         : WorldUtils.getDimensionName().equals(((PlayerWaypoint)obj).dimension) && GGBoyClient.serverTracker.getServerAddress().equals(((PlayerWaypoint)obj).serverAddress);
   }

   @Generated
   public void setLastRallyTime(long l) {
      this.lastRallyTime = l;
   }

   @EventHandler
   public void onPlayerRemove(PlayerRemoveEvent event) {
      if (!this.isOutOfWorld()) {
         synchronized (this.playerWaypoints) {
            PlayerEntity player2 = mc.world.getPlayerByUuid(event.getUuid());
            if (player2 != null) {
               PlayerWaypoint playerWaypoint = new PlayerWaypoint(this, player2);
               this.playerWaypoints.add(playerWaypoint);
               if (this.notification.getValue()) {
                  GGBoyClient.chatManager
                     .sendMessage(
                        ChatColors.getPrimaryColor()
                           + playerWaypoint.playerName
                           + ChatColors.getSecondaryColor()
                           + " has logged out at "
                           + ChatColors.getPrimaryColor()
                           + "["
                           + (int)playerWaypoint.vec.x
                           + ", "
                           + (int)playerWaypoint.vec.y
                           + ", "
                           + (int)playerWaypoint.vec.z
                           + "]"
                           + ChatColors.getSecondaryColor()
                           + ".",
                        "waypoints-" + playerWaypoint.playerName
                     );
               }
            }
         }
      }
   }

   public Waypoints() {
      super("Waypoints", "Renders waypoints on different locations.", ModuleCategory.VISUALS);
      this.setDescription("路径点");
   }

   @EventHandler
   public void onPlayerAdd(PlayerAddEvent event) {
      if (!this.isOutOfWorld()) {
         synchronized (this.playerWaypoints) {
            PlayerWaypoint playerWaypoint = (PlayerWaypoint)this.playerWaypoints.stream().filter(arg -> arg.uuid.equals(event.getUuid())).findFirst().orElse(null);
            if (playerWaypoint != null) {
               this.playerWaypoints.remove(playerWaypoint);
               boolean flag = this.notification.getValue();
               if (flag) {
                  GGBoyClient.chatManager
                     .sendMessage(
                        ChatColors.getPrimaryColor()
                           + playerWaypoint.playerName
                           + ChatColors.getSecondaryColor()
                           + " has logged in at "
                           + ChatColors.getPrimaryColor()
                           + "["
                           + (int)playerWaypoint.vec.x
                           + ", "
                           + (int)playerWaypoint.vec.y
                           + ", "
                           + (int)playerWaypoint.vec.z
                           + "]"
                           + ChatColors.getSecondaryColor()
                           + ".",
                        "waypoints-" + playerWaypoint.playerName
                     );
               }
            }
         }
      }
   }

   private String formatWaypointText(Vec3d vec) {
      if (this.textMode.getValue().equals("Coordinates")) {
         return " (" + (int)vec.x + ", " + (int)vec.z + ")";
      } else {
         return this.textMode.getValue().equals("Distance") ? " (" + (int)Math.sqrt(mc.player.squaredDistanceTo(vec)) + "m)" : "";
      }
   }
}
