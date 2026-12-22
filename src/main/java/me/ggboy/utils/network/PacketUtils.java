package me.ggboy.utils.network;

import me.ggboy.api.MinecraftAccess;
import me.ggboy.mixins.accessors.ClientWorldAccessor;
import net.minecraft.client.network.PendingUpdateManager;
import net.minecraft.client.network.SequencedPacketCreator;
import net.minecraft.network.packet.Packet;
public class PacketUtils implements MinecraftAccess {
   public static void sendPacket(Packet packet) {
      mc.getNetworkHandler().getConnection().send(packet, null, true);
   }

   public static void sendSequencedPacket(SequencedPacketCreator sequencedPacketCreator) {
      PendingUpdateManager incrementSequence = ((ClientWorldAccessor)mc.world).invokeGetPendingUpdateManager().incrementSequence();
      SequencedPacketCreator sequencedPacketCreator2 = sequencedPacketCreator;
      PendingUpdateManager pendingUpdateManager = incrementSequence;

      try {
         Packet packet = sequencedPacketCreator2.predict(pendingUpdateManager.getSequence());
         mc.getNetworkHandler().sendPacket(packet);
      } catch (Throwable e) {
         if (incrementSequence != null) {
            PendingUpdateManager pendingUpdateManager2 = incrementSequence;

            try {
               pendingUpdateManager2.close();
            } catch (Throwable e2) {
               e.addSuppressed(e2);
            }
         }

         throw e;
      }

      if (incrementSequence != null) {
         incrementSequence.close();
      }
   }
}
