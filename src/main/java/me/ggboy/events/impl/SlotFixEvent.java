package me.ggboy.events.impl;

import java.util.HashMap;
import lombok.Generated;
import me.ggboy.events.Event;
public class SlotFixEvent extends Event {
   private HashMap hotBarMsg = new HashMap();

   @Generated
   public void setHotBarMsg(HashMap map) {
      this.hotBarMsg = map;
   }

   @Generated
   @Override
   public int hashCode() {
      int i = super.hashCode();
      HashMap hotBarMsg = this.getHotBarMsg();
      return i * 59 + (hotBarMsg == null ? 43 : hotBarMsg.hashCode());
   }

   @Generated
   @Override
   protected boolean canEqual(Object obj) {
      return obj instanceof SlotFixEvent;
   }

   public SlotFixEvent(HashMap map) {
      this.hotBarMsg = map;
   }

   @Generated
   @Override
   public String toString() {
      return "SlotFixEvent(HotBarMsg=" + this.getHotBarMsg() + ")";
   }

   @Generated
   @Override
   public boolean equals(Object obj) {
      if (obj == this) {
         return true;
      } else if (!(obj instanceof SlotFixEvent event)) {
         return false;
      } else if (!event.canEqual(this)) {
         return false;
      } else if (!super.equals(obj)) {
         return false;
      } else {
         HashMap hotBarMsg = this.getHotBarMsg();
         HashMap hotBarMsg2 = event.getHotBarMsg();
         return hotBarMsg == null ? hotBarMsg2 == null : hotBarMsg.equals(hotBarMsg2);
      }
   }

   @Generated
   public HashMap getHotBarMsg() {
      return this.hotBarMsg;
   }
}
