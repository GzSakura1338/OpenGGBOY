package me.ggboy.modules.misc;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.NumberSetting;
import me.ggboy.settings.StringSetting;
import me.ggboy.utils.math.MathUtils;
import me.ggboy.utils.math.MillisTimer;
import me.ggboy.utils.misc.SoundFileUtils;
public class Spammer extends Module {
   public StringSetting fileName = new StringSetting("FileName", "The name of the spammer text file.", "spammer.txt");
   public NumberSetting delay = new NumberSetting("Delay", "The delay for the announcer.", 5, 0, 30);
   public BooleanSetting greenText = new BooleanSetting("GreenText", "Makes your message green.", false);
   public BooleanSetting shuffled = new BooleanSetting("Shuffled", "Sends the spammer messages out of order.", false);
   private final MillisTimer millisTimer = new MillisTimer();
   private List<String> list = new ArrayList<>();
   private int messageIndex;

   public Spammer() {
      super("Spammer", "Spams messages in chat from a text file.", ModuleCategory.MISCELLANEOUS);
      this.setDescription("消息光环");
   }

   @Override
   public void onEnable() {
      this.messageIndex = 0;
   }

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      if (!this.isOutOfWorld()) {
         File file2 = new File("GGBOY/Client/" + this.fileName.getValue());
         this.list = SoundFileUtils.readLines(file2);
         if (!this.list.isEmpty() && this.millisTimer.hasElapsed(this.delay.getValue().intValue() * 1000)) {
            if (this.messageIndex >= this.list.size()) {
               this.messageIndex = 0;
            }

            String s = this.shuffled.getValue()
               ? (String)this.list.get((int)MathUtils.randomBetween(this.list.size(), 0.0))
               : (String)this.list.get(this.messageIndex);
            mc.player.networkHandler.sendChatMessage((this.greenText.getValue() ? "> " : "") + s);
            this.messageIndex++;
            this.millisTimer.reset();
         }
      }
   }
}
