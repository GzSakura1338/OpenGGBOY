package me.ggboy.render.anim;

import java.util.Optional;
public record KineticWeapon(
   int contactCooldownTicks,
   int delayTicks,
   float forwardMovement,
   float damageMultiplier,
   Optional<KineticCondition> dismountConditions,
   Optional<KineticCondition> knockbackConditions,
   Optional<KineticCondition> damageConditions
) {
}
