package me.ggboy.events.impl;

import me.ggboy.events.Event;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Hand;
public class RenderFirstPersonItemEvent extends Event {
   private static final RenderFirstPersonItemEvent renderFirstPersonItemEvent = new RenderFirstPersonItemEvent();
   public Hand hand;
   public MatrixStack matrices;

   public static RenderFirstPersonItemEvent create(Hand hand, MatrixStack matrices) {
      renderFirstPersonItemEvent.hand = hand;
      renderFirstPersonItemEvent.matrices = matrices;
      return renderFirstPersonItemEvent;
   }
}
