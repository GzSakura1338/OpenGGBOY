package me.ggboy.modules.misc;

import java.io.IOException;
import java.util.Objects;
import lombok.Generated;
import me.ggboy.GGBoyClient;
import me.ggboy.auth.SocketBroadcaster;
import me.ggboy.auth.SocketServer;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.events.impl.KeyEvent;
import me.ggboy.events.impl.ModuleToggleEvent;
import me.ggboy.events.impl.MouseButtonEvent;
import me.ggboy.events.impl.PlayerMoveEvent;
import me.ggboy.events.impl.SetPitchEvent;
import me.ggboy.events.impl.SetYawEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.modules.movement.HitboxDesync;
import me.ggboy.modules.movement.HoleSnap;
import me.ggboy.settings.ModeSetting;
import me.ggboy.settings.StringSetting;
import me.ggboy.utils.player.MovementUtils;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
public class SydneyRobotics extends Module {
   public ModeSetting side = new ModeSetting("Side", "The side that this Minecraft instance is on.", "Client", new String[]{"Client", "Server"});
   public StringSetting port = new StringSetting("Port", "The port that will be used for communication.", "4311");
   private String targetName = "";
   private final SocketBroadcaster socketBroadcaster = new SocketBroadcaster();
   private final SocketServer socketServer = new SocketServer();

   public SydneyRobotics() {
      super("SydneyRobotics", "Very cool robots", ModuleCategory.MISCELLANEOUS);
   }

   private PlayerEntity findTargetPlayer() {
      if (this.targetName.isEmpty()) {
         return null;
      } else {
         for (PlayerEntity player : mc.world.getPlayers()) {
            if (player != mc.player && player.getName().getString().equals(this.targetName)) {
               return player;
            }
         }

         return null;
      }
   }

   @EventHandler
   @Override
   public void onEnable() {
      if (Objects.equals("Client".toUpperCase(), this.side.getValue().toUpperCase())) {
         try {
            if (mc.player == null || mc.world == null) {
               if (this.socketBroadcaster.getSocket() != null) {
                  this.socketBroadcaster.close();
               }

               return;
            }

            this.socketBroadcaster.connect("127.0.0.1", Integer.parseInt(this.port.getValue()));
         } catch (IOException e) {
            GGBoyClient.LOGGER.error("An exception has been thrown by clientside Sydney Robotics!", (Throwable)e);
            GGBoyClient.chatManager.sendError("Failed to establish a connection to the SydneyRobotics server.");
            this.setEnabled(false);
         }
      } else {
         try {
            if (mc.player == null || mc.world == null) {
               if (this.socketServer.getServerSocket() != null) {
                  this.socketServer.close();
               }

               return;
            }

            new Thread(() -> {
               SydneyRobotics sydneyRobotics = this;

               try {
                  sydneyRobotics.socketServer.listen(Integer.parseInt(this.port.getValue()));
               } catch (IOException e2) {
                  throw new RuntimeException(e2);
               }
            }).start();
         } catch (IOException e3) {
            GGBoyClient.LOGGER.error("An exception has been thrown by serverside Sydney Robotics!", (Throwable)e3);
            GGBoyClient.chatManager.sendError("Failed to start the SydneyRobotics server.");
            this.setEnabled(false);
         }
      }
   }

   @EventHandler
   public void onMouseButton(MouseButtonEvent event) {
      if (!Objects.equals("Server".toUpperCase(), this.side.getValue().toUpperCase())
         && this.socketBroadcaster.getSocket() != null
         && this.socketBroadcaster.getSocket().isConnected()) {
         SydneyRobotics sydneyRobotics = this;

         try {
            sydneyRobotics.socketBroadcaster.broadcast("mouse;" + event.getButton() + ";" + event.getAction() + ";" + event.getMods());
         } catch (IOException e) {
            GGBoyClient.LOGGER.error("An exception has been thrown by clientside Sydney Robotics!", (Throwable)e);
         }
      }
   }

   public boolean isTargetAvailable() {
      if (!this.isEnabled()) {
         return false;
      } else {
         PlayerEntity findTargetPlayer2 = this.findTargetPlayer();
         if (findTargetPlayer2 == null) {
            return false;
         } else if (mc.player.squaredDistanceTo(findTargetPlayer2.getPos()) <= 0.25) {
            return false;
         } else {
            ClientPlayerEntity player = mc.player;
            Vec3d pos = findTargetPlayer2.getPos();
            return !(player.squaredDistanceTo(pos) <= MathHelper.square(1.5))
               || !mc.options.forwardKey.isPressed()
                  && !mc.options.backKey.isPressed()
                  && !mc.options.leftKey.isPressed()
                  && !mc.options.rightKey.isPressed();
         }
      }
   }

   @Generated
   public void setTargetName(String s) {
      this.targetName = s;
   }

   @EventHandler
   public void onKey(KeyEvent event) {
      String value = this.side.getValue();
      if (!Objects.equals("Server".toUpperCase(), value.toUpperCase()) && this.socketBroadcaster.getSocket() != null && this.socketBroadcaster.getSocket().isConnected()) {
         SydneyRobotics sydneyRobotics = this;

         try {
            sydneyRobotics.socketBroadcaster.broadcast("key;" + event.getKey() + ";" + event.getScancode() + ";" + event.getAction() + ";" + event.getModifiers());
         } catch (IOException e) {
            GGBoyClient.LOGGER.error("An exception has been thrown by clientside Sydney Robotics!", (Throwable)e);
         }
      }
   }

   @EventHandler
   public void onModuleToggle(ModuleToggleEvent event) {
      if (!Objects.equals("Server".toUpperCase(), this.side.getValue().toUpperCase())
         && this.socketBroadcaster.getSocket() != null
         && this.socketBroadcaster.getSocket().isConnected()) {
         SydneyRobotics sydneyRobotics = this;

         try {
            sydneyRobotics.socketBroadcaster.broadcast("module;" + event.getModule().getName() + ";" + event.getModule().isEnabled());
         } catch (IOException e) {
            GGBoyClient.LOGGER.error("An exception has been thrown by clientside Sydney Robotics!", (Throwable)e);
         }
      }
   }

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      if (mc.player != null && mc.world != null) {
         if (!Objects.equals("Server".toUpperCase(), this.side.getValue().toUpperCase())
            && this.socketBroadcaster.getSocket() != null
            && this.socketBroadcaster.getSocket().isConnected()) {
            SydneyRobotics sydneyRobotics = this;

            try {
               sydneyRobotics.socketBroadcaster.broadcast("update;" + mc.player.getName().getString());
            } catch (IOException e) {
               GGBoyClient.LOGGER.error("An exception has been thrown by clientside Sydney Robotics!", (Throwable)e);
            }
         }
      }
   }

   @EventHandler
   public void onSetYaw(SetYawEvent event) {
      String value = this.side.getValue();
      if (!Objects.equals("Server".toUpperCase(), value.toUpperCase()) && this.socketBroadcaster.getSocket() != null && this.socketBroadcaster.getSocket().isConnected()) {
         SydneyRobotics sydneyRobotics = this;

         try {
            sydneyRobotics.socketBroadcaster.broadcast("yaw;" + event.getYaw());
         } catch (IOException e) {
            GGBoyClient.LOGGER.error("An exception has been thrown by clientside Sydney Robotics!", (Throwable)e);
         }
      }
   }

   @EventHandler
   public void onSetPitch(SetPitchEvent event) {
      if (!Objects.equals("Server".toUpperCase(), this.side.getValue().toUpperCase())
         && this.socketBroadcaster.getSocket() != null
         && this.socketBroadcaster.getSocket().isConnected()) {
         SydneyRobotics sydneyRobotics = this;

         try {
            SocketBroadcaster socketBroadcaster = sydneyRobotics.socketBroadcaster;
            String pitch2 = "pitch;" + event.getPitch();
            socketBroadcaster.broadcast(pitch2);
         } catch (IOException e) {
            String s = "An exception has been thrown by clientside Sydney Robotics!";
            GGBoyClient.LOGGER.error(s, (Throwable)e);
         }
      }
   }

   @EventHandler
   public void onPlayerMove(PlayerMoveEvent event) {
      if (!this.isOutOfWorld() && !(mc.player.fallDistance >= 5.0F)) {
         if (!Objects.equals("Client".toUpperCase(), this.side.getValue().toUpperCase())) {
            PlayerEntity findTargetPlayer2 = this.findTargetPlayer();
            if (findTargetPlayer2 != null) {
               if (!(mc.player.squaredDistanceTo(findTargetPlayer2.getPos()) <= 0.25)) {
                  if (!(mc.player.squaredDistanceTo(findTargetPlayer2.getPos()) <= MathHelper.square(1.5))
                     || !mc.options.forwardKey.isPressed()
                        && !mc.options.backKey.isPressed()
                        && !mc.options.leftKey.isPressed()
                        && !mc.options.rightKey.isPressed()) {
                     if (!((HoleSnap)GGBoyClient.moduleManager.getModule(HoleSnap.class)).isEnabled()) {
                        if (!((HitboxDesync)GGBoyClient.moduleManager.getModule(HitboxDesync.class)).isEnabled()) {
                           MovementUtils.moveTowards(event, Vec3d.ofCenter(findTargetPlayer2.getBlockPos(), 0.0), MovementUtils.applySpeedEffects(0.2873));
                        }
                     }
                  }
               }
            }
         }
      }
   }
}
