package me.ggboy.modules.misc;

import java.util.Objects;
import java.util.concurrent.ConcurrentLinkedQueue;
import me.ggboy.GGBoyClient;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.BreakBlockEvent;
import me.ggboy.events.impl.ChatMessageSendEvent;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.events.impl.ConsumeItemEvent;
import me.ggboy.events.impl.PacketSendEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.ModeSetting;
import me.ggboy.settings.NumberSetting;
import me.ggboy.settings.StringSetting;
import me.ggboy.utils.math.MathUtils;
import me.ggboy.utils.math.MillisTimer;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.component.ComponentType;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;
public class Announcer extends Module {
   public StringSetting watermark = new StringSetting("Watermark", "The client name that will be used in the announcer.", "GGBOY");
   public ModeSetting language = new ModeSetting(
      "Language",
      "The language that will be used for the announcer.",
      "English",
      new String[]{
         "English",
         "German",
         "French",
         "Japanese",
         "Finnish",
         "Russian",
         "Spanish",
         "Swedish",
         "Turkish",
         "Dutch",
         "Greek",
         "Chinese",
         "Italian",
         "Norwegian",
         "Romanian",
         "Czech",
         "Portuguese",
         "Slovenian",
         "Polish",
         "Korean",
         "Lithuanian",
         "Indonesian",
         "Hungarian",
         "Random"
      }
   );
   public NumberSetting delay = new NumberSetting("Delay", "The delay for the announcer.", 5, 0, 30);
   public BooleanSetting clientside = new BooleanSetting("Clientside", "Sends the messages only on your side.", false);
   public BooleanSetting greenText = new BooleanSetting("GreenText", "Makes your message green.", false);
   public BooleanSetting distance = new BooleanSetting("Distance", "Announces your distance travelled in chat.", true);
   public BooleanSetting blocksMined = new BooleanSetting("BlocksMined", "Announces blocks mined in chat.", true);
   public BooleanSetting blocksPlaced = new BooleanSetting("BlocksPlaced", "Announces blocks placed in chat.", true);
   public BooleanSetting eating = new BooleanSetting("Eating", "Announces when you eat in chat.", true);
   private final ConcurrentLinkedQueue<String> queue = new ConcurrentLinkedQueue<>();
   private final MillisTimer millisTimer = new MillisTimer();
   private final MillisTimer distanceTimer = new MillisTimer();
   private Vec3d vec;
   private int minedBlockCount;
   private int placedBlockCount;
   private int eatenItemCount;

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      if (!this.isOutOfWorld()) {
         if (this.millisTimer.hasElapsed(this.delay.getValue().intValue() * 1000) && !this.queue.isEmpty()) {
            String poll = (String)this.queue.poll();
            if (this.clientside.getValue()) {
               GGBoyClient.chatManager.sendMessage(poll);
            } else {
               mc.player.networkHandler.sendChatMessage((this.greenText.getValue() ? "> " : "") + poll);
            }

            this.millisTimer.reset();
         }

         if (this.vec == null) {
            this.vec = new Vec3d(mc.player.lastRenderX, mc.player.lastRenderY, mc.player.lastRenderZ);
         }

         double d2 = Math.abs(this.vec.x - mc.player.lastRenderX)
            + Math.abs(this.vec.y - mc.player.lastRenderY)
            + Math.abs(this.vec.z - mc.player.lastRenderZ);
         if (this.distance.getValue() && d2 > 1.0 && this.distanceTimer.hasElapsed(10000) && this.queue.size() <= 5) {
            this.queue.add(this.formatFlewMessage(MathUtils.round(d2, 1) + ""));
            this.vec = new Vec3d(mc.player.lastRenderX, mc.player.lastRenderY, mc.player.lastRenderZ);
            this.distanceTimer.reset();
         }
      }
   }

   public Announcer() {
      super("Announcer", "Announces your actions in chat.", ModuleCategory.MISCELLANEOUS);
   }

   @EventHandler
   public void onChatMessageSend(ChatMessageSendEvent event) {
      if (!this.isOutOfWorld()) {
         this.millisTimer.reset();
      }
   }

   private String formatPlacedMessage(Object obj) {
      String[] strings = new String[]{
         "I just placed " + (String)obj + " blocks thanks to " + this.watermark.getValue() + "!",
         "Ich habe gerade " + (String)obj + " Blöcke dank " + this.watermark.getValue() + " platziert!",
         "Je viens de placer " + (String)obj + " blocs grâce à " + this.watermark.getValue() + "!",
         this.watermark.getValue() + "のおかげで" + (String)obj + "個のブロックを置いたところだ!",
         "Sijoitin juuri " + (String)obj + " lohkoa " + this.watermark.getValue() + " ansiosta!",
         "Я только что разместил " + (String)obj + " блоков благодаря " + this.watermark.getValue() + "!",
         "¡Acabo de colocar " + (String)obj + " bloques gracias a " + this.watermark.getValue() + "!",
         "Jag har precis placerat " + (String)obj + " block tack vare " + this.watermark.getValue() + "!",
         "Az önce " + this.watermark.getValue() + " sayesinde " + (String)obj + " blok yerleştirdim!",
         "Ik heb net " + (String)obj + " blokken geplaatst dankzij " + this.watermark.getValue() + "!",
         "Μόλις τοποθέτησα " + (String)obj + " μπλοκ χάρη στο " + this.watermark.getValue() + "!",
         "多亏了 " + this.watermark.getValue() + "，我刚刚放了 " + (String)obj + " 块!",
         "Ho appena piazzato " + (String)obj + " blocchi grazie a " + this.watermark.getValue() + "!",
         "Jeg har nettopp plassert " + (String)obj + " blokker takket være " + this.watermark.getValue() + "!",
         "Tocmai am plasat " + (String)obj + " blocuri datorită lui " + this.watermark.getValue() + "!",
         "Právě jsem umístil " + (String)obj + " bloků díky " + this.watermark.getValue() + "!",
         "Acabei de colocar " + (String)obj + " blocos graças ao " + this.watermark.getValue() + "!",
         "Pravkar sem postavil " + (String)obj + " blokov zahvaljujoč " + this.watermark.getValue() + "!",
         "Właśnie umieściłem " + (String)obj + " bloków dzięki " + this.watermark.getValue() + "!",
         this.watermark.getValue() + " 덕분에 방금 XXX 블록을 배치했습니다!",
         "Ką tik įdėjau " + (String)obj + " blokų dėka " + this.watermark.getValue() + "!",
         "Saya baru saja menempatkan blok " + (String)obj + " berkat " + this.watermark.getValue() + "!",
         "Most helyeztem el " + (String)obj + " blokkot a " + this.watermark.getValue() + "-nek köszönhetően!"
      };
      return strings[this.getLanguageIndex()];
   }

   private String formatFlewMessage(Object obj) {
      String[] strings = new String[]{
         "I just flew " + (String)obj + " meters thanks to " + this.watermark.getValue() + "!",
         "Ich bin gerade " + (String)obj + " Meter weit geflogen, dank " + this.watermark.getValue() + "!",
         "Je viens de voler " + (String)obj + " mètres grâce à " + this.watermark.getValue() + "!",
         this.watermark.getValue() + "のおかげで" + (String)obj + "メートル飛んだよ！",
         "Lensin juuri " + (String)obj + " metriä " + this.watermark.getValue() + " ansiosta!",
         "Я только что пролетел " + (String)obj + " метров благодаря " + this.watermark.getValue() + "!",
         "Acabo de volar " + (String)obj + " metros gracias a " + this.watermark.getValue() + "!",
         "Jag flög just " + (String)obj + " meter tack vare " + this.watermark.getValue() + "!",
         this.watermark.getValue() + " sayesinde " + (String)obj + " metre uçtum!",
         "Ik heb net " + (String)obj + " meter gevlogen dankzij " + this.watermark.getValue() + "!",
         "Μόλις πέταξα " + (String)obj + " μέτρα χάρη στην " + this.watermark.getValue() + "!",
         "我刚刚飞了" + (String)obj + "米，多亏了" + this.watermark.getValue() + "!",
         "Ho appena volato per " + (String)obj + " metri grazie ad " + this.watermark.getValue() + "!",
         "Jeg fløy nettopp " + (String)obj + " meter takket være " + this.watermark.getValue() + "!",
         "Tocmai am zburat " + (String)obj + " de metri datorită lui " + this.watermark.getValue() + "!",
         "Díky " + this.watermark.getValue() + " jsem právě uletěl " + (String)obj + " metrů!",
         "Acabei de voar " + (String)obj + " metros graças ao " + this.watermark.getValue() + "!",
         "Z " + this.watermark.getValue() + " sem pravkar preletel " + (String)obj + " metrov!",
         "Właśnie przeleciałem " + (String)obj + " metrów dzięki " + this.watermark.getValue() + "!",
         this.watermark.getValue() + " 덕분에 방금 " + (String)obj + "를 비행했습니다!",
         this.watermark.getValue() + " dėka ką tik nuskridau " + (String)obj + " metrus!",
         "Saya baru saja terbang sejauh " + (String)obj + " meter berkat " + this.watermark.getValue() + "!",
         (String)obj + " métert repültem az " + this.watermark.getValue() + " köszönhetően!"
      };
      return strings[this.getLanguageIndex()];
   }

   @EventHandler
   public void onConsumeItem(ConsumeItemEvent event) {
      if (!this.isOutOfWorld()) {
         ItemStack stack = event.getStack();
         ComponentType FOOD = DataComponentTypes.FOOD;
         if (stack.get(FOOD) != null) {
            this.eatenItemCount++;
            if (this.eating.getValue() && this.eatenItemCount >= MathUtils.randomBetween(6.0, 1.0) && this.queue.size() <= 5) {
               ConcurrentLinkedQueue queue = this.queue;
               String string = this.eatenItemCount + " " + event.getStack().getName().getString();
               queue.add(this.formatAteMessage(string));
               this.eatenItemCount = 0;
            }

            return;
         }
      }
   }

   @Override
   public void onEnable() {
      this.queue.clear();
      this.millisTimer.reset();
      this.distanceTimer.reset();
      this.vec = null;
      this.minedBlockCount = 0;
      this.placedBlockCount = 0;
      this.eatenItemCount = 0;
   }

   private String formatAteMessage(Object obj) {
      String[] strings = new String[]{
         "I just ate " + (String)obj + " thanks to " + this.watermark.getValue() + "!",
         "Ich habe gerade " + (String)obj + " gegessen, dank " + this.watermark.getValue() + "!",
         "Je viens de manger " + (String)obj + " grâce à " + this.watermark.getValue() + " !",
         this.watermark.getValue() + "のおかげで" + (String)obj + "を食べたよ!",
         "Söin juuri " + (String)obj + " kiitos " + this.watermark.getValue() + "!",
         "Я только что съел " + (String)obj + " благодаря " + this.watermark.getValue() + "!",
         "¡Acabo de comer " + (String)obj + " gracias a " + this.watermark.getValue() + "!",
         "Jag åt just " + (String)obj + " tack vare " + this.watermark.getValue() + "!",
         "Az önce " + this.watermark.getValue() + " sayesinde " + (String)obj + " yedim!",
         "Ik heb net " + (String)obj + " gegeten dankzij " + this.watermark.getValue() + "!",
         "Μόλις έφαγα " + (String)obj + " χάρη στο " + this.watermark.getValue() + "!",
         "我刚吃了 " + (String)obj + "，多亏了 " + this.watermark.getValue() + "!",
         "Ho appena mangiato " + (String)obj + " grazie a " + this.watermark.getValue() + "!",
         "Jeg spiste nettopp " + (String)obj + " takket være " + this.watermark.getValue() + "!",
         "Právě jsem snědl " + (String)obj + " díky " + this.watermark.getValue() + "!",
         "Acabei de comer " + (String)obj + " graças a " + this.watermark.getValue() + "!",
         "Pravkar sem pojedel " + (String)obj + " zaradi " + this.watermark.getValue() + "!",
         "Właśnie zjadłem " + (String)obj + " dzięki " + this.watermark.getValue() + "!",
         "방금 " + this.watermark.getValue() + " 덕분에 " + (String)obj + "를 먹었어요!",
         "Ką tik suvalgiau " + (String)obj + " dėl " + this.watermark.getValue() + "!",
         "Saya baru saja makan " + (String)obj + " berkat " + this.watermark.getValue() + "!",
         "Most ettem " + (String)obj + "-t, hála " + this.watermark.getValue() + "-nek!"
      };
      return strings[this.getLanguageIndex()];
   }

   private String formatMinedMessage(Object obj) {
      String[] strings = new String[]{
         "I just mined " + (String)obj + " blocks thanks to " + this.watermark.getValue() + "!",
         "Ich habe gerade " + (String)obj + " Blöcke abgebaut, dank " + this.watermark.getValue() + "!",
         "Je viens d'extraire " + (String)obj + " blocs grâce à " + this.watermark.getValue() + "!",
         this.watermark.getValue() + "のおかげで" + (String)obj + "ブロック採掘したところです！",
         "Louhin juuri " + (String)obj + " lohkoa " + this.watermark.getValue() + " ansiosta!",
         "Я только что добыл " + (String)obj + " блоков благодаря " + this.watermark.getValue() + "!",
         "¡Acabo de minar " + (String)obj + " bloques gracias a " + this.watermark.getValue() + "!",
         "Jag har precis tagit fram " + (String)obj + " block tack vare " + this.watermark.getValue() + "!",
         this.watermark.getValue() + " sayesinde az önce " + (String)obj + " blok kazdım!",
         "Ik heb net " + (String)obj + " blokken gedolven dankzij " + this.watermark.getValue() + "!",
         "Μόλις εξόρυξα " + (String)obj + " μπλοκ χάρη στην " + this.watermark.getValue() + "!",
         "我刚刚开采了" + (String)obj + "个区块，感谢" + this.watermark.getValue() + "!",
         "Ho appena estratto " + (String)obj + " blocchi grazie ad " + this.watermark.getValue() + "!",
         "Jeg har nettopp utvunnet " + (String)obj + " blokker takket være " + this.watermark.getValue() + "!",
         "Tocmai am minat " + (String)obj + " de blocuri datorită lui " + this.watermark.getValue() + "!",
         "Právě jsem vytěžil " + (String)obj + " bloků díky " + this.watermark.getValue() + "!",
         "Acabei de extrair " + (String)obj + " blocos graças ao " + this.watermark.getValue() + "!",
         "Zahvaljujoč " + this.watermark.getValue() + " sem pravkar izkopal " + (String)obj + " blokov!",
         "Właśnie wydobyłem " + (String)obj + " bloków dzięki " + this.watermark.getValue() + "!",
         "방금 " + this.watermark.getValue() + " 덕분에 " + (String)obj + " 블록을 채굴했습니다!",
         this.watermark.getValue() + " dėka ką tik iškasiau " + (String)obj + " blokus!",
         "Saya baru saja menambang " + (String)obj + " blok berkat " + this.watermark.getValue() + "!",
         "Most bányásztam " + (String)obj + " blokkot az " + this.watermark.getValue() + " köszönhetően!"
      };
      return strings[this.getLanguageIndex()];
   }

   @EventHandler
   public void onPacketSend(PacketSendEvent event) {
      if (!this.isOutOfWorld()) {
         if (event.getPacket() instanceof PlayerInteractBlockC2SPacket playerInteractBlockC2SPacket) {
            ClientPlayerEntity player = mc.player;
            Hand hand = playerInteractBlockC2SPacket.getHand();
            if (player.getStackInHand(hand).getItem() instanceof BlockItem) {
               this.placedBlockCount++;
               if (this.blocksPlaced.getValue() && this.placedBlockCount >= MathUtils.randomBetween(6.0, 1.0) && this.queue.size() <= 5) {
                  this.queue.add(this.formatPlacedMessage(this.placedBlockCount + ""));
                  this.placedBlockCount = 0;
               }
            }
         }
      }
   }

   @EventHandler
   public void onBreakBlock(BreakBlockEvent event) {
      if (!this.isOutOfWorld()) {
         this.minedBlockCount++;
         if (this.blocksMined.getValue() && this.minedBlockCount >= MathUtils.randomBetween(6.0, 1.0) && this.queue.size() <= 5) {
            String s = this.minedBlockCount + "";
            this.queue.add(this.formatMinedMessage(s));
            this.minedBlockCount = 0;
         }
      }
   }

   private int getLanguageIndex() {
      String value = this.language.getValue();
      switch (value) {
         case "Korean":
               return 19;
            
         case "Polish":
               return 18;
            
         case "Chinese":
               return 11;
            
         case "Random":
               return (int)MathUtils.randomBetween(22.0, 0.0);
            
         case "Norwegian":
               return 13;
            
         case "Hungarian":
               return 22;
            
         case "Indonesian":
               return 21;
            
         case "Slovenian":
               return 17;
            
         case "Portuguese":
               return 16;
            
         case "Lithuanian":
               return 20;
            
         case "Russian":
               return 5;
            
         case "Japanese":
               return 3;
            
         case "Italian":
               return 12;
            
         case "Spanish":
               return 6;
            
         case "Romanian":
               return 14;
            
         case "Swedish":
               return 7;
            
         case "Czech":
               return 15;
            
         case "Dutch":
               return 9;
            
         case "Greek":
               return 10;
            
         case "Turkish":
               return 8;
            
         case "Finnish":
               return 4;
            
         case "French":
               return 2;
            
         case "German":
               return 1;
            
      }

      return 0;
   }
}
