package me.ggboy.events.impl;

import me.ggboy.events.Event;
import net.minecraft.client.gui.hud.MessageIndicator;
import net.minecraft.text.Text;
public class ChatMessageAddEvent extends Event {
   private static final ChatMessageAddEvent chatMessageAddEvent = new ChatMessageAddEvent();
   private Text text;
   private MessageIndicator indicator;
   private boolean modified;

   public void setText(Text text) {
      this.text = text;
      this.modified = true;
   }

   public Text getText() {
      return this.text;
   }

   public boolean isModified() {
      return this.modified;
   }

   public void setIndicator(MessageIndicator messageIndicator) {
      this.indicator = messageIndicator;
      this.modified = true;
   }

   public static ChatMessageAddEvent create(Text text, MessageIndicator messageIndicator) {
      chatMessageAddEvent.setCancelled(false);
      chatMessageAddEvent.text = text;
      chatMessageAddEvent.indicator = messageIndicator;
      chatMessageAddEvent.modified = false;
      return chatMessageAddEvent;
   }

   public MessageIndicator getIndicator() {
      return this.indicator;
   }
}
