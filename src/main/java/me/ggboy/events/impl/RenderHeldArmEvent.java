package me.ggboy.events.impl;

import me.ggboy.events.Event;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Hand;
public class RenderHeldArmEvent extends Event {
   public static RenderHeldArmEvent renderHeldArmEvent = new RenderHeldArmEvent();
   public MatrixStack matrices;
   public Hand hand;

   public static RenderHeldArmEvent create(Hand hand, MatrixStack matrices) {
      renderHeldArmEvent.matrices = matrices;
      renderHeldArmEvent.hand = hand;
      return renderHeldArmEvent;
   }
}
