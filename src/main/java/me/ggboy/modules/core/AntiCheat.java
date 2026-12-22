package me.ggboy.modules.core;

import java.util.Arrays;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.modules.modes.AntiCheatMode;
import me.ggboy.modules.modes.PlacementOriginMode;
import me.ggboy.modules.modes.SwingMode;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.BooleanVisibility;
import me.ggboy.settings.GroupExpandedVisibility;
import me.ggboy.settings.GroupSetting;
import me.ggboy.settings.ModeSetting;
import me.ggboy.settings.NumberSetting;
public class AntiCheat extends Module {
   public BooleanSetting grimV3 = new BooleanSetting("GrimV3", "grimV3", false);
   public ModeSetting sneakPlace = new ModeSetting(
      "sneakPlace",
      "潜行放置",
      new BooleanVisibility(this.grimV3, true),
      AntiCheatMode.Packet.name(),
      (String[])Arrays.stream(AntiCheatMode.values()).map(Enum::name).toArray(String[]::new)
   );
   public NumberSetting sneakTick = new NumberSetting("sneakTick", "下蹲tick数", new BooleanVisibility(this.grimV3, true), 1, 0, 20);
   public BooleanSetting noGMineSpeed = new BooleanSetting("NoGMineSpeed", "空中挖速调整", false);
   public BooleanSetting limitStopPacket = new BooleanSetting("LimitStopPacket", "防卡脚", false);
   public BooleanSetting packetPlace = new BooleanSetting("PacketPlace", "发包放置", false);
   public BooleanSetting noStackInfo = new BooleanSetting("NoStackInfo", "放置时由服务器处理快捷栏信息", false);
   public BooleanSetting noViaErr = new BooleanSetting("NoViaErr", "处理跨版本进入1.21.11+服务器时由长矛击杀导致的踢出服务器的问题", false);
   public BooleanSetting noServerSlot = new BooleanSetting("NoServerSlot", "防止快捷栏乱动", true);
   public BooleanSetting fakeName = new BooleanSetting("FakeName", "假名", false);
   public BooleanSetting showClickPoint = new BooleanSetting("ShowClickPoint", "显示点击点", false);
   public NumberSetting upPoint = new NumberSetting("UpPoint", "上点击点", 0.5F, 0.5F, 0.9F);
   public ModeSetting placeSwing = new ModeSetting(
      "PlaceSwing", "放置挥手", SwingMode.None.name(), (String[])Arrays.stream(SwingMode.values()).map(Enum::name).toArray(String[]::new)
   );
   public ModeSetting interactBlockSwing = new ModeSetting(
      "InteractBlockSwing", "交互方块挥手", SwingMode.All.name(), (String[])Arrays.stream(SwingMode.values()).map(Enum::name).toArray(String[]::new)
   );
   public ModeSetting placePoint = new ModeSetting(
      "PlacePoint", "放置点", PlacementOriginMode.CENTER.name(), (String[])Arrays.stream(PlacementOriginMode.values()).map(Enum::name).toArray(String[]::new)
   );
   public ModeSetting interactPoint = new ModeSetting(
      "InteractPoint", "交互点", PlacementOriginMode.CENTER.name(), (String[])Arrays.stream(PlacementOriginMode.values()).map(Enum::name).toArray(String[]::new)
   );
   public GroupSetting noPlaceScreen = new GroupSetting("noPlaceScreen", "放置时不打开窗口");
   public BooleanSetting noPlaceScreenEnable = new BooleanSetting("noPlaceScreenEnable", "Enable", "", new GroupExpandedVisibility(this.noPlaceScreen), true);
   public NumberSetting noOpenTime = new NumberSetting("noOpenTime", "", new GroupExpandedVisibility(this.noPlaceScreen), 5.0F, 0.0F, 20.0F);
   public GroupSetting placeForceFull = new GroupSetting("PlaceForceFull", "");
   public BooleanSetting placeForceFullEnable = new BooleanSetting("PlaceForceFullEnable", "Enable", "", new GroupExpandedVisibility(this.placeForceFull), false);
   public NumberSetting forceTime = new NumberSetting("ForceTime", "", new GroupExpandedVisibility(this.placeForceFull), 0, 0, 10);

   public AntiCheat() {
      super("AntiCheat", "反作弊相关", ModuleCategory.CORE, true, false, false, 0);
      this.setDescription("反作弊模块");
   }
}
