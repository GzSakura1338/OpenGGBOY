package me.ggboy.events.impl;

import me.ggboy.events.Event;
import net.minecraft.util.hit.HitResult;
public class CrosshairTargetEvent extends Event {
   private static final CrosshairTargetEvent crosshairTargetEvent = new CrosshairTargetEvent();
   public HitResult hitResult;

   public static CrosshairTargetEvent create(HitResult hitResult) {
      crosshairTargetEvent.hitResult = hitResult;
      return crosshairTargetEvent;
   }
}
