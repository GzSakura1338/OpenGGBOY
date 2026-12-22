package me.ggboy.events;

import lombok.Generated;
public class Event {
   private boolean cancelled;

   @Generated
   public void setCancelled(boolean flag) {
      this.cancelled = flag;
   }

   @Generated
   public boolean equals(Object obj) {
      if (obj == this) {
         return true;
      } else if (!(obj instanceof Event event)) {
         return false;
      } else {
         return !event.canEqual(this) ? false : this.isCancelled() == event.isCancelled();
      }
   }

   @Generated
   public boolean isCancelled() {
      return this.cancelled;
   }

   @Generated
   protected boolean canEqual(Object obj) {
      return obj instanceof Event;
   }

   @Generated
   public String toString() {
      return "Event(cancelled=" + this.isCancelled() + ")";
   }

   @Generated
   public int hashCode() {
      return 59 + (this.isCancelled() ? 79 : 97);
   }
}
