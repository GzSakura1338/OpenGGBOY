package me.ggboy.mixins.gui;

import java.awt.Color;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map.Entry;
import java.util.Objects;
import me.ggboy.GGBoyClient;
import me.ggboy.api.MinecraftAccess;
import me.ggboy.api.ducks.ClientMessageAccess;
import me.ggboy.events.impl.ChatMessageAddEvent;
import me.ggboy.modules.core.Commands;
import me.ggboy.modules.core.HUD;
import me.ggboy.modules.misc.BetterChat;
import me.ggboy.render.anim.AnimationUtils;
import me.ggboy.render.color.ColorUtil;
import me.ggboy.render.color.CustomColorFormat;
import me.ggboy.utils.misc.TextStyleUtils;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.client.gui.hud.ChatHudLine.Visible;
import net.minecraft.client.gui.hud.ChatHudLine;
import net.minecraft.client.gui.hud.MessageIndicator.Icon;
import net.minecraft.client.gui.hud.MessageIndicator;
import net.minecraft.network.message.MessageSignatureData;
import net.minecraft.text.MutableText;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.text.TextColor;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.profiler.Profilers;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;
@Mixin(value = ChatHud.class, priority = 999)
public abstract class ChatHudMixin<E> implements MinecraftAccess {
   @Shadow
   @Final
   public List<Visible> visibleMessages;
   @Shadow
   @Final
   private MinecraftClient client;
   @Shadow
   private int scrolledLines;
   @Shadow
   private boolean hasUnreadNewMessages;
   @Unique
   private boolean skipOnAddMessage;
   @Shadow
   @Final
   private List<ChatHudLine> messages;

   @Shadow
   protected abstract boolean isChatHidden();

   @Shadow
   public abstract int getVisibleLineCount();

   @Shadow
   public abstract double getChatScale();

   @Shadow
   public abstract int getWidth();

   @Shadow
   protected abstract int getMessageIndex(double d2, double d3);

   @Shadow
   protected abstract double toChatLineX(double d2);

   @Shadow
   protected abstract double toChatLineY(double d2);

   @Shadow
   protected abstract int getLineHeight();

   @Shadow
   private static double getMessageOpacityMultiplier(int age) {
      return 0.0;
   }

   @Shadow
   protected abstract int getIndicatorX(Visible visible2);

   @Shadow
   protected abstract void drawIndicatorIcon(DrawContext context2, int i2, int i3, Icon icon);

   @Overwrite
   public void render(DrawContext context, int currentTick, int mouseX, int mouseY, boolean focused) {
      BetterChat module = (BetterChat)GGBoyClient.moduleManager.getModule(BetterChat.class);
      if (!this.isChatHidden()) {
         int i = this.getVisibleLineCount();
         int j = this.visibleMessages.size();
         if (j > 0) {
            Profilers.get().push("chat");
            float f = (float)this.getChatScale();
            int k = MathHelper.ceil(this.getWidth() / f);
            int l = context.getScaledWindowHeight();
            context.getMatrices().push();
            context.getMatrices().scale(f, f, 1.0F);
            context.getMatrices().translate(4.0F, 0.0F, 0.0F);
            int m = MathHelper.floor((l - 40) / f);
            int n = this.getMessageIndex(this.toChatLineX(mouseX), this.toChatLineY(mouseY));
            double d = this.client.options.getChatOpacity().getValue() * 0.9F + 0.1F;
            double e = this.client.options.getTextBackgroundOpacity().getValue();
            double g = this.client.options.getChatLineSpacing().getValue();
            int o = this.getLineHeight();
            int p = (int)Math.round(-8.0 * (g + 1.0) + 4.0 * g);
            int q = 0;

            for (int r = 0; r + this.scrolledLines < this.visibleMessages.size() && r < i; r++) {
               context.getMatrices().push();
               context.getMatrices().translate((float)module.offset.getValue().intValue(), 0.0F, 0.0F);
               int s = r + this.scrolledLines;
               Visible visible = (Visible)this.visibleMessages.get(s);
               if (visible != null) {
                  int t = currentTick - visible.addedTime();
                  if (t < 200 || focused) {
                     double h = focused ? 1.0 : getMessageOpacityMultiplier(t);
                     int u = (int)(255.0 * h * (module.isEnabled() ? module.textAlpha.getValue().intValue() / 255.0F : d));
                     int v = (int)(
                        255.0
                           * h
                           * (
                              module.isEnabled() && !module.background.getValue().equals("Default")
                                 ? (module.background.getValue().equals("Clear") ? 0.0F : module.color.getAlpha() / 255.0F)
                                 : e
                           )
                     );
                     q++;
                     if (u > 3) {
                        int x = m - r * o;
                        int y = x + p;
                        context.fill(
                           -4,
                           x - o,
                           0 + k + 4 + 4,
                           x,
                           module.isEnabled() && module.background.getValue().equals("Custom") ? module.color.getColor().getRGB() : v << 24
                        );
                        MessageIndicator messageIndicator = visible.indicator();
                        if ((!module.isEnabled() || !module.noIndicators.getValue()) && messageIndicator != null) {
                           int z = ((ClientMessageAccess)(Object)visible).sydney$isClientMessage()
                              ? ColorUtil.getClientColor().getRGB()
                              : messageIndicator.indicatorColor() | u << 24;
                           context.fill(-4, x - o, -2, x, z);
                           if (s == n && messageIndicator.icon() != null) {
                              int aa = this.getIndicatorX(visible);
                              Objects.requireNonNull(this.client.textRenderer);
                              int ab = y + 9;
                              this.drawIndicatorIcon(context, aa, ab, messageIndicator.icon());
                           }
                        }

                        context.getMatrices().push();
                        float scale = module.getMap().containsKey(visible)
                           ? 1.0F - AnimationUtils.getProgress((Long)module.getMap().get(visible), module.delay.getValue().intValue())
                           : 0.0F;
                        context.getMatrices().translate(-mc.textRenderer.getWidth(visible.content()) * scale, 0.0F, 50.0F);
                        context.drawTextWithShadow(this.client.textRenderer, this.processOrderedText(visible.content()), 0, y, 16777215 + (u << 24));
                        context.getMatrices().pop();
                     }
                  }
               }

               context.getMatrices().pop();
            }

            if (module.isEnabled() && module.animation.getValue()) {
               module.getMap().entrySet().removeIf(entry -> System.currentTimeMillis() - (Long)((Entry) entry).getValue() > module.delay.getValue().intValue());
            }

            long ac = this.client.getMessageHandler().getUnprocessedMessageCount();
            if (ac > 0L) {
               int ad = (int)(128.0 * d);
               int t = (int)(255.0 * e);
               context.getMatrices().push();
               context.getMatrices().translate(0.0F, (float)m, 0.0F);
               context.fill(-2, 0, k + 4, 9, t << 24);
               context.getMatrices().translate(0.0F, 0.0F, 50.0F);
               context.drawTextWithShadow(this.client.textRenderer, Text.translatable("chat.queue", ac), 0, 1, 16777215 + (ad << 24));
               context.getMatrices().pop();
            }

            if (focused) {
               int ad = this.getLineHeight();
               int t = j * ad;
               int ae = q * ad;
               int af = this.scrolledLines * ae / j - m;
               int u = ae * ae / t;
               if (t != ae) {
                  int v = af > 0 ? 170 : 96;
                  int w = this.hasUnreadNewMessages ? 13382451 : 3355562;
                  int x = k + 4;
                  context.fill(x, -af, x + 2, -af - u, 100, w + (v << 24));
                  context.fill(x + 2, -af, x + 1, -af - u, 100, 13421772 + (v << 24));
               }
            }

            context.getMatrices().pop();
            Profilers.get().pop();
         }
      }
   }

   @Unique
   private OrderedText processOrderedText(OrderedText orderedText) {
      MutableText builder = Text.empty();
      int[] i = new int[]{0};
      orderedText.accept(
         (index, style, codePoint) -> {
            MutableText text = Text.empty();
            if (style.getColor() != null
               && (
                  style.getColor().toString().toLowerCase().equals(CustomColorFormat.CLIENT.toLowerName())
                     || style.getColor().toString().toLowerCase().equals(CustomColorFormat.RAINBOW.toLowerName())
               )) {
               if (style.getColor().toString().toLowerCase().equals(CustomColorFormat.CLIENT.toLowerName())) {
                  text.append(
                     Text.literal(String.valueOf(Character.toChars(codePoint)))
                        .setStyle(Style.EMPTY.withColor(TextColor.fromRgb(ColorUtil.getClientColor().getRGB())))
                  );
               }

               if (style.getColor().toString().toLowerCase().equals(CustomColorFormat.RAINBOW.toLowerName())) {
                  long index1 = i[0] * ((HUD)GGBoyClient.moduleManager.getModule(HUD.class)).rainbowOffset.getValue().longValue() * 5L;
                  Color color = ColorUtil.rainbowOpaque(index1);
                  text.append(Text.literal(String.valueOf(Character.toChars(codePoint))).setStyle(Style.EMPTY.withColor(TextColor.fromRgb(color.getRGB()))));
               }
            } else {
               text.append(Text.literal(String.valueOf(Character.toChars(codePoint))).setStyle(style));
            }

            builder.append(text);
            i[0]++;
            return true;
         }
      );
      return builder.asOrderedText();
   }

   @Redirect(method = "addVisibleMessage", at = @At(value = "INVOKE", target = "Ljava/util/List;add(ILjava/lang/Object;)V"))
   private void addVisibleMessage(List<E> instance, int i, E e) {
      Visible visible = (Visible)e;
      if (((BetterChat)GGBoyClient.moduleManager.getModule(BetterChat.class)).isEnabled()
         && ((BetterChat)GGBoyClient.moduleManager.getModule(BetterChat.class)).animation.getValue()) {
         ((BetterChat)GGBoyClient.moduleManager.getModule(BetterChat.class)).getMap().put(visible, System.currentTimeMillis());
      }

      instance.add(i, e);
   }

   @ModifyArgs(
      method = "addMessage(Lnet/minecraft/text/Text;Lnet/minecraft/network/message/MessageSignatureData;Lnet/minecraft/client/gui/hud/MessageIndicator;)V",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/hud/ChatHudLine;<init>(ILnet/minecraft/text/Text;Lnet/minecraft/network/message/MessageSignatureData;Lnet/minecraft/client/gui/hud/MessageIndicator;)V"
      )
   )
   private void addMessage(Args args, Text message, MessageSignatureData signature, MessageIndicator indicator) {
      BetterChat module = (BetterChat)GGBoyClient.moduleManager.getModule(BetterChat.class);
      if (module.isEnabled() && module.timestamps.getValue()) {
         args.set(
            1,
            Text.literal("")
               .append(
                  Text.literal(
                     TextStyleUtils.parseFormatting(((Commands)GGBoyClient.moduleManager.getModule(Commands.class)).secondaryWatermarkColor.getValue())
                        + module.opening.getValue()
                        + TextStyleUtils.parseFormatting(((Commands)GGBoyClient.moduleManager.getModule(Commands.class)).primaryWatermarkColor.getValue())
                        + new SimpleDateFormat("HH:mm").format(new Date())
                        + TextStyleUtils.parseFormatting(((Commands)GGBoyClient.moduleManager.getModule(Commands.class)).secondaryWatermarkColor.getValue())
                        + module.closing.getValue()
                        + Formatting.RESET
                        + " "
                  )
               )
               .append(message)
         );
      }
   }

   @Inject(
      at = @At("HEAD"),
      method = "addMessage(Lnet/minecraft/text/Text;Lnet/minecraft/network/message/MessageSignatureData;Lnet/minecraft/client/gui/hud/MessageIndicator;)V",
      cancellable = true
   )
   private void onAddMessage(Text message, MessageSignatureData signatureData, MessageIndicator indicator, CallbackInfo ci) {
      if (!this.skipOnAddMessage) {
         ChatMessageAddEvent event = ChatMessageAddEvent.create(message, indicator);
         GGBoyClient.EVENT_BUS.post(event);
         if (event.isCancelled()) {
            ci.cancel();
         }
      }
   }

   @Redirect(method = "addVisibleMessage", at = @At(value = "INVOKE", target = "Ljava/util/List;size()I", ordinal = 2, remap = false), require = 0)
   public int chatLinesSize(List<Visible> list) {
      return ((BetterChat)GGBoyClient.moduleManager.getModule(BetterChat.class)).isEnabled()
            && ((BetterChat)GGBoyClient.moduleManager.getModule(BetterChat.class)).nolimit.getValue()
         ? -1
         : list.size();
   }
}
