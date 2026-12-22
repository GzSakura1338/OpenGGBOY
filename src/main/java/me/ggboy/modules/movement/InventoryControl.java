package me.ggboy.modules.movement;

import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.ClientTickEvent;
import me.ggboy.mixins.accessors.CreativeInventoryScreenAccessor;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.settings.BooleanSetting;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.ingame.AnvilScreen;
import net.minecraft.client.gui.screen.ingame.BookEditScreen;
import net.minecraft.client.gui.screen.ingame.CreativeInventoryScreen;
import net.minecraft.client.gui.screen.ingame.JigsawBlockScreen;
import net.minecraft.client.gui.screen.ingame.SignEditScreen;
import net.minecraft.client.gui.screen.ingame.StructureBlockScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.item.ItemGroup.Type;
public class InventoryControl extends Module {
   public BooleanSetting movement = new BooleanSetting("Movement", "Allows you to control movement.", true);
   public BooleanSetting portals = new BooleanSetting("Portals", "Allows you to interact with GUIs while inside of a portal.", true);

   public InventoryControl() {
      super("InventoryControl", "Allows you to control things such as movement and your camera while a GUI is open.", ModuleCategory.MOVEMENT);
      this.setDescription("背包移动");
   }

   @EventHandler
   public void onClientTick(ClientTickEvent event) {
      if (mc.player != null) {
         if (this.movement.getValue()
            && mc.currentScreen != null
            && !(mc.currentScreen instanceof ChatScreen)
            && !(mc.currentScreen instanceof BookEditScreen)
            && !(mc.currentScreen instanceof SignEditScreen)
            && !(mc.currentScreen instanceof JigsawBlockScreen)
            && !(mc.currentScreen instanceof StructureBlockScreen)
            && !(mc.currentScreen instanceof AnvilScreen)
            && (!(mc.currentScreen instanceof CreativeInventoryScreen) || CreativeInventoryScreenAccessor.getSelectedTab().getType() != Type.SEARCH)) {
            for (KeyBinding keyBinding : new KeyBinding[]{
               mc.options.forwardKey,
               mc.options.backKey,
               mc.options.rightKey,
               mc.options.leftKey,
               mc.options.sprintKey,
               mc.options.sneakKey,
               mc.options.jumpKey
            }) {
               boolean flag = InputUtil.isKeyPressed(mc.getWindow().getHandle(), InputUtil.fromTranslationKey(keyBinding.getBoundKeyTranslationKey()).getCode());
               keyBinding.setPressed(flag);
            }
         }
      }
   }
}
