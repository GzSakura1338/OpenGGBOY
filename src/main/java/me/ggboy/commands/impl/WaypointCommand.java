package me.ggboy.commands.impl;

import java.util.ArrayList;
import java.util.Objects;
import me.ggboy.GGBoyClient;
import me.ggboy.api.CommandInfo;
import me.ggboy.commands.Command;
import me.ggboy.render.color.ChatColors;
import me.ggboy.utils.world.Waypoint;
import net.minecraft.util.math.Vec3d;
@CommandInfo(
   name = "waypoint",
   tag = "Waypoint",
   description = "Allows you to manage the client's custom waypoints.",
   syntax = "<add|del> <[x, y, z]|[x, z]> | <clear|list>",
   aliases = "w"
)
public class WaypointCommand extends Command {
   @Override
   public void execute(String[] strings) {
      if (strings.length == 1) {
         if (Objects.equals("clear".toUpperCase(), strings[0].toUpperCase())) {
            GGBoyClient.waypointManager.clearWaypoints();
            GGBoyClient.chatManager.sendTaggedMessage("Successfully cleared your custom waypoints.", this.getTag(), this.getName() + "-list");
         } else if (Objects.equals("list".toUpperCase(), strings[0].toUpperCase())) {
            ArrayList waypoints2 = GGBoyClient.waypointManager.getWaypoints();
            if (waypoints2.isEmpty()) {
               GGBoyClient.chatManager.addTaggedMessage("You currently have no custom waypoints set.", this.getTag());
            } else {
               StringBuilder sb = new StringBuilder();
               int i = 0;

               for (Waypoint waypoint2 : (Iterable<Waypoint>) (waypoints2)) {
                  i++;
                  sb.append(ChatColors.getSecondaryColor()).append(waypoint2.getName()).append(i == waypoints2.size() ? "" : ", ");
               }

               GGBoyClient.chatManager
                  .sendMessage(
                     "Custom waypoints "
                        + ChatColors.getPrimaryColor()
                        + "["
                        + ChatColors.getSecondaryColor()
                        + waypoints2.size()
                        + ChatColors.getPrimaryColor()
                        + "]: "
                        + ChatColors.getSecondaryColor()
                        + sb,
                     this.getName() + "-list"
                  );
            }
         } else {
            this.printSyntax();
         }
      } else if (strings.length != 2 && strings.length != 4 && strings.length != 5) {
         this.printSyntax();
      } else {
         String[] strings2 = strings;

         try {
            int i2 = strings2.length == 2 ? (int)mc.player.getX() : Integer.parseInt(strings[2]);
            int i3 = strings.length != 2 && strings.length != 4 ? Integer.parseInt(strings[3]) : (int)mc.player.getY() + 1;
            int i4 = strings.length == 2 ? (int)mc.player.getZ() : (strings.length == 4 ? Integer.parseInt(strings[3]) : Integer.parseInt(strings[4]));
            Vec3d vec = new Vec3d(i2, i3, i4);
            if (Objects.equals("add".toUpperCase(), strings[0].toUpperCase())) {
               String s2 = strings[1];
               GGBoyClient.waypointManager.addWaypoint(s2, vec);
               GGBoyClient.chatManager
                  .sendTaggedMessage(
                     "Successfully added "
                        + ChatColors.getPrimaryColor()
                        + strings[1]
                        + " ["
                        + (int)vec.x
                        + ", "
                        + (int)vec.y
                        + ", "
                        + (int)vec.z
                        + "]"
                        + ChatColors.getSecondaryColor()
                        + " to your custom waypoints.",
                     this.getTag(),
                     this.getName()
                  );
            } else if (Objects.equals("del".toUpperCase(), strings[0].toUpperCase())) {
               GGBoyClient.waypointManager.removeWaypoint(strings[1]);
               GGBoyClient.chatManager
                  .sendTaggedMessage(
                     "Successfully removed " + ChatColors.getPrimaryColor() + strings[1] + ChatColors.getSecondaryColor() + " to your custom waypoints.",
                     this.getTag(),
                     this.getName()
                  );
            } else {
               this.printSyntax();
            }
         } catch (NumberFormatException e) {
            GGBoyClient.chatManager
               .sendTaggedMessage(
                  "Please input valid " + ChatColors.getPrimaryColor() + "integer" + ChatColors.getSecondaryColor() + " numbers for the coordinates.",
                  this.getTag(),
                  this.getName()
               );
         }
      }
   }
}
