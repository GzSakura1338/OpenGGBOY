package me.ggboy.modules.player;

import java.util.HashMap;
import java.util.Iterator;
import me.ggboy.GGBoyClient;
import me.ggboy.auth.AccountRole;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ChatMessageAddEvent;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.events.impl.KeyEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.settings.BindSetting;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.KeyAction;
import me.ggboy.settings.KeyBind;
import me.ggboy.settings.ModeSetting;
import me.ggboy.settings.ModeVisibility;
import me.ggboy.settings.NumberSetting;
import me.ggboy.settings.StringSetting;
import me.ggboy.utils.player.AngleUtils;
import me.ggboy.utils.player.InventoryUtils;
import me.ggboy.utils.player.Rotation;
import me.ggboy.utils.player.SlotResult;
import net.minecraft.block.TrapdoorBlock;
import net.minecraft.block.WallSignBlock;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.client.gui.screen.DownloadingTerrainScreen;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
public class DoubleAccountTP extends Module {
   public ModeSetting roleType = new ModeSetting("roleType", "角色", "Receiver", new String[]{"Receiver", "Sender"});
   public BooleanSetting dimensionCheck = new BooleanSetting("dimensionCheck", "维度检查", new ModeVisibility(this.roleType, AccountRole.Sender.displayName), true);
   public StringSetting msg = new StringSetting("msg", "msg", "114514");
   public NumberSetting totemCount = new NumberSetting("totemCount", "图腾低于这个值 向接收方发送拉珍珠请求", new ModeVisibility(this.roleType, AccountRole.Sender.displayName), 2, 0, 16);
   public StringSetting receiveName = new StringSetting("receiveName", "接收方名字", new ModeVisibility(this.roleType, AccountRole.Sender.displayName), "zhangsan");
   public BindSetting sendBind = new BindSetting("sendBind", "手动发送绑定键", new ModeVisibility(this.roleType, AccountRole.Sender.displayName), KeyBind.createDefault().getValue());
   public HashMap<String, BlockPos> positions = new HashMap<>();
   private boolean receiverReady = false;
   private boolean senderTriggered = false;

   public static void sendChatOrCommand(String s) {
      mc.inGameHud.getChatHud().addToMessageHistory(s);
      if (s.startsWith("/")) {
         ClientPlayNetworkHandler networkHandler = mc.player.networkHandler;
         String s2 = s.substring(1);
         networkHandler.sendChatCommand(s2);
      } else {
         mc.player.networkHandler.sendChatMessage(s);
      }
   }

   public DoubleAccountTP() {
      super("DoubleAccountTP", "双号珍珠超传", ModuleCategory.PLAYER);
      this.setDescription("双号TP");
   }

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      if (this.isInWorld()) {
         if (this.roleType.getValue().equals(AccountRole.Sender.displayName)) {
            if (mc.currentScreen instanceof DownloadingTerrainScreen) {
               return;
            }

            if (!mc.world.getDimension().bedWorks() && this.dimensionCheck.getValue()) {
               if (!this.senderTriggered) {
                  this.sendInfoMessage("末地和地狱无法使用珍珠超传，双号超传功能已失效！！！！");
                  this.senderTriggered = true;
               }

               return;
            }

            this.senderTriggered = false;
            SlotResult slotResult = InventoryUtils.findItems(Items.TOTEM_OF_UNDYING);
            if (slotResult.count() <= this.totemCount.getValue().intValue()) {
               String string = "/msg " + this.receiveName.getValue() + " " + this.msg.getValue() + "---" + mc.player.getName().getString();
               sendChatOrCommand(string);
               this.sendInfoMessage("图腾低于设定值，已发送拉珍珠信息。双号超传功能已关闭！！！！");
               this.setEnabled(false);
            }
         }

         if (this.roleType.getValue().equals(AccountRole.Receiver.displayName) && !this.receiverReady) {
            for (Direction direction : Direction.values()) {
               if (direction != Direction.UP && direction != Direction.DOWN) {
                  BlockPos pos = mc.player.getBlockPos().offset(direction);
                  if (mc.world.getBlockState(pos).getBlock() instanceof TrapdoorBlock
                     && mc.world.getBlockState(pos.up()).getBlock() instanceof WallSignBlock) {
                     SignBlockEntity signBlockEntity = (SignBlockEntity)mc.world.getBlockEntity(pos.up());
                     if (signBlockEntity != null) {
                        this.positions
                           .put(
                              signBlockEntity.getFrontText().getMessage(0, false).getString()
                                 + signBlockEntity.getFrontText().getMessage(1, false).getString()
                                 + signBlockEntity.getFrontText().getMessage(2, false).getString()
                                 + signBlockEntity.getFrontText().getMessage(3, false).getString(),
                              pos
                           );
                     }
                  }
               }
            }

            this.sendInfoMessage("获取到：" + this.positions.keySet().toString() + "的珍珠活版门位置");
            this.receiverReady = true;
         }
      }
   }

   @Override
   public void onDisable() {
      this.receiverReady = false;
      this.positions.clear();
   }

   @EventHandler
   public void onChatMessageAdd(ChatMessageAddEvent event) {
      if (this.roleType.getValue().equals(AccountRole.Receiver.displayName) && !this.positions.isEmpty()) {
         Iterator iterator = this.positions.keySet().iterator();

         while (iterator.hasNext()) {
            String s = (String)iterator.next();
            if (event.getText().getString().contains(this.msg.getValue() + "---" + s)) {
               GGBoyClient.rotationPacketSender
                  .sendRotation(
                     new Rotation(
                           (float)AngleUtils.getYawTo((BlockPos)this.positions.get(s)), (float)AngleUtils.getPitchTo((BlockPos)this.positions.get(s))
                        )
                        .setPriority(50)
                  );
               mc.interactionManager
                  .interactBlock(
                     mc.player,
                     Hand.MAIN_HAND,
                     new BlockHitResult(
                        new Vec3d(
                           ((BlockPos)this.positions.get(s)).getX() + 0.5,
                           ((BlockPos)this.positions.get(s)).getY() + 0.5,
                           ((BlockPos)this.positions.get(s)).getZ() + 0.5
                        ),
                        Direction.UP,
                        (BlockPos)this.positions.get(s),
                        true
                     )
                  );
               GGBoyClient.rotationPacketSender.syncRotation();
            }
         }
      }
   }

   @EventHandler
   public void onKey(KeyEvent event) {
      if (this.sendBind.getKey() != KeyBind.createDefault().getValue()) {
         if (event.getKey() == this.sendBind.getKey() && KeyAction.fromId(event.getAction()) == KeyAction.Press) {
            if (!mc.world.getDimension().bedWorks()) {
               if (!this.senderTriggered) {
                  this.sendInfoMessage("末地和地狱无法使用珍珠超传，双号超传功能已失效！！！！");
                  this.senderTriggered = true;
               }

               return;
            }

            String string = "/msg " + this.receiveName.getValue() + " " + this.msg.getValue() + "---" + mc.player.getName().getString();
            sendChatOrCommand(string);
         }
      }
   }

   @Override
   public void onEnable() {
      this.receiverReady = false;
      this.positions.clear();
   }
}
