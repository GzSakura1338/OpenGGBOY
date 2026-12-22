package me.ggboy.commands.impl;

import java.awt.Color;
import java.util.Arrays;
import java.util.Objects;
import java.util.function.Predicate;
import java.util.stream.Stream;
import me.ggboy.GGBoyClient;
import me.ggboy.api.CommandInfo;
import me.ggboy.commands.Command;
import me.ggboy.managers.ChatManager;
import me.ggboy.modules.Module;
import me.ggboy.render.color.ChatColors;
import me.ggboy.render.color.ColorUtil;
import me.ggboy.settings.BindSetting;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.ColorSetting;
import me.ggboy.settings.GroupSetting;
import me.ggboy.settings.KeyCodes;
import me.ggboy.settings.ModeSetting;
import me.ggboy.settings.NumberSetting;
import me.ggboy.settings.RegistryKind;
import me.ggboy.settings.RegistryListSetting;
import me.ggboy.settings.Setting;
import me.ggboy.settings.StringSetting;
import me.ggboy.utils.misc.ListUtils;
import me.ggboy.utils.misc.RegistryUtils;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.util.StringIdentifiable;
@CommandInfo(
   name = "module",
   tag = "Module",
   description = "Allows you to view and change this module's settings.",
   syntax = "<[setting]> <[...]> | <list|reset>"
)
public class ModuleCommand extends Command {
   private final Module targetModule;

   public ModuleCommand(Module module2) {
      this.targetModule = module2;
      this.setName(module2.getName().toLowerCase());
      this.setTag(module2.getName());
   }

   @Override
   public void execute(String[] strings) {
      ChatManager chatManager;
      String s2;
      String s3;
      ModuleCommand moduleCommand;
      label442: {
         label520: {
            label440: {
               label521: {
                  label303:
                  if (strings.length >= 1) {
                     if (Objects.equals("list".toUpperCase(), strings[0].toUpperCase())) {
                        if (this.targetModule.getSettings().isEmpty()) {
                           GGBoyClient.chatManager
                              .sendTaggedMessage(
                                 "This module currently has no registered settings.", this.targetModule.getName(), "module-cmd-" + this.getName() + "-list"
                              );
                        } else {
                           StringBuilder sb = new StringBuilder();
                           int i = 0;

                           for (Setting setting2 : (Iterable<Setting>) (this.targetModule.getSettings())) {
                              if (!(setting2 instanceof GroupSetting)) {
                                 sb.append(ChatColors.getSecondaryColor())
                                    .append(setting2.getId())
                                    .append(ChatColors.getPrimaryColor())
                                    .append(" [")
                                    .append(ChatColors.getSecondaryColor());
                                 if (setting2 instanceof BooleanSetting) {
                                    sb.append(((BooleanSetting)setting2).getValue());
                                 }

                                 if (setting2 instanceof NumberSetting) {
                                    sb.append(((NumberSetting)setting2).getValue());
                                 }

                                 if (setting2 instanceof ModeSetting) {
                                    sb.append(((ModeSetting)setting2).getValue());
                                 }

                                 if (setting2 instanceof StringSetting) {
                                    sb.append(((StringSetting)setting2).getValue());
                                 }

                                 if (setting2 instanceof BindSetting) {
                                    String toUpperCase = KeyCodes.getKeyName(((BindSetting)setting2).getKey()).toUpperCase();
                                    sb.append(toUpperCase);
                                 }

                                 if (setting2 instanceof RegistryListSetting) {
                                    sb.append("...");
                                 }

                                 if (setting2 instanceof ColorSetting) {
                                    StringBuilder sb2 = sb.append("RGBA(")
                                       .append(((ColorSetting)setting2).getColor().getRed())
                                       .append(ChatColors.getPrimaryColor())
                                       .append(", ")
                                       .append(ChatColors.getSecondaryColor())
                                       .append(((ColorSetting)setting2).getColor().getGreen())
                                       .append(ChatColors.getPrimaryColor())
                                       .append(", ")
                                       .append(ChatColors.getSecondaryColor())
                                       .append(((ColorSetting)setting2).getColor().getBlue())
                                       .append(ChatColors.getPrimaryColor())
                                       .append(", ")
                                       .append(ChatColors.getSecondaryColor());
                                    int i2 = ((ColorSetting)setting2).getColor().getAlpha();
                                    sb2.append(i2)
                                       .append(")")
                                       .append(ChatColors.getPrimaryColor())
                                       .append(",")
                                       .append(ChatColors.getSecondaryColor())
                                       .append(" SyRa(")
                                       .append(((ColorSetting)setting2).isSyncWithClientColor())
                                       .append(ChatColors.getPrimaryColor())
                                       .append(", ")
                                       .append(ChatColors.getSecondaryColor())
                                       .append(((ColorSetting)setting2).isRainbow())
                                       .append(")");
                                 }

                                 StringBuilder sb3 = sb.append(ChatColors.getPrimaryColor()).append("]").append(ChatColors.getSecondaryColor());
                                 int i3 = i + 1;
                                 int i4 = this.targetModule.getSettings().size();
                                 int i5 = i3;
                                 StringBuilder sb4 = sb3;
                                 StringBuilder sb5;
                                 if (i5 == i4) {
                                    s2 = "";
                                    sb5 = sb4;
                                 } else {
                                    s2 = ", ";
                                    sb5 = sb4;
                                 }

                                 sb5.append(s2);
                                 i++;
                              }
                           }

                           GGBoyClient.chatManager
                              .sendMessage(
                                 ChatColors.getSecondaryColor()
                                    + this.targetModule.getName()
                                    + " "
                                    + ChatColors.getPrimaryColor()
                                    + "["
                                    + ChatColors.getSecondaryColor()
                                    + this.targetModule.getSettings().size()
                                    + ChatColors.getPrimaryColor()
                                    + "]: "
                                    + ChatColors.getSecondaryColor()
                                    + sb,
                                 "module-cmd-" + this.getName() + "-list"
                              );
                        }

                        return;
                     }

                     if (Objects.equals("reset".toUpperCase(), strings[0].toUpperCase())) {
                        this.targetModule.resetSettings();
                        s2 = "Successfully reset all of the module's settings.";
                        chatManager = GGBoyClient.chatManager;
                     } else {
                        label474: {
                           Setting setting3 = this.targetModule.getSetting(strings[0]);
                           if (setting3 == null) {
                              s2 = "Could not find the setting specified.";
                              chatManager = GGBoyClient.chatManager;
                              break label521;
                           }

                           label432: {
                              label522: {
                                 strings = (String[])Arrays.copyOfRange(strings, 1, strings.length);
                                 Objects.requireNonNull(setting3);
                                 switch (setting3) {
                                    case BooleanSetting booleanSetting:
                                       if (booleanSetting == this.targetModule.chatNotify) {
                                          ChatManager chatManager2 = GGBoyClient.chatManager;
                                          s2 = "This setting is the module's main ChatNotify setting. Please use the "
                                             + ChatColors.getPrimaryColor()
                                             + "chatnotify"
                                             + ChatColors.getSecondaryColor()
                                             + " command instead.";
                                          chatManager = chatManager2;
                                          break label520;
                                       }

                                       if (booleanSetting == this.targetModule.drawn) {
                                          ChatManager chatManager3 = GGBoyClient.chatManager;
                                          s2 = "This setting is the module's main Drawn setting. Please use the "
                                             + ChatColors.getPrimaryColor()
                                             + "drawn"
                                             + ChatColors.getSecondaryColor()
                                             + " command instead.";
                                          chatManager = chatManager3;
                                          break label520;
                                       }

                                       if (strings.length == 1) {
                                          String s4 = strings[0];
                                          if (!Objects.equals("reset".toUpperCase(), s4.toUpperCase())) {
                                             boolean flag = Boolean.parseBoolean(strings[0]);
                                             booleanSetting.setValue(flag);
                                             ChatManager chatManager4 = GGBoyClient.chatManager;
                                             String s5 = "Successfully set "
                                                + ChatColors.getPrimaryColor()
                                                + booleanSetting.getId()
                                                + ChatColors.getSecondaryColor()
                                                + " to "
                                                + ChatColors.getPrimaryColor()
                                                + booleanSetting.getValue()
                                                + ChatColors.getSecondaryColor()
                                                + ".";
                                             String name2 = this.targetModule.getName();
                                             String name3 = "module-cmd-" + this.getName();
                                             String s6 = name2;
                                             String s7 = s5;
                                             chatManager4.sendTaggedMessage(s7, s6, name3);
                                             return;
                                          }

                                          booleanSetting.reset();
                                          ChatManager chatManager5 = GGBoyClient.chatManager;
                                          String s8 = String.valueOf(ChatColors.getPrimaryColor());
                                          s3 = booleanSetting.getId();
                                          s2 = s8;
                                          chatManager = chatManager5;
                                          break label522;
                                       }

                                       ChatManager chatManager6 = GGBoyClient.chatManager;
                                       String toLowerCase = this.targetModule.getName().toLowerCase();
                                       s3 = booleanSetting.getId();
                                       s2 = toLowerCase;
                                       chatManager = chatManager6;
                                       break;
                                    case NumberSetting numberSetting:
                                       if (strings.length != 1) {
                                          ChatManager chatManager7 = GGBoyClient.chatManager;
                                          String s9 = this.targetModule.getName().toLowerCase() + " " + numberSetting.getId().toLowerCase() + " <[value]|reset>";
                                          chatManager7.sendHelp(s9);
                                          return;
                                       }

                                       if (!Objects.equals("reset".toUpperCase(), strings[0].toUpperCase())) {
                                          try {
                                             switch (numberSetting.getNumberType()) {
                                                case LONG:
                                                   byte b = 0;
                                                   numberSetting.setValue(Long.parseLong(strings[b]));
                                                   break;
                                                case DOUBLE:
                                                   byte b2 = 0;
                                                   numberSetting.setValue(Double.parseDouble(strings[b2]));
                                                   break;
                                                case FLOAT:
                                                   byte b3 = 0;
                                                   numberSetting.setValue(Float.parseFloat(strings[b3]));
                                                   break;
                                                default:
                                                   byte b4 = 0;
                                                   numberSetting.setValue(Integer.parseInt(strings[b4]));
                                             }

                                             GGBoyClient.chatManager
                                                .sendTaggedMessage(
                                                   "Successfully set "
                                                      + ChatColors.getPrimaryColor()
                                                      + numberSetting.getId()
                                                      + ChatColors.getSecondaryColor()
                                                      + " to "
                                                      + ChatColors.getPrimaryColor()
                                                      + numberSetting.getValue()
                                                      + ChatColors.getSecondaryColor()
                                                      + ".",
                                                   this.targetModule.getName(),
                                                   "module-cmd-" + this.getName()
                                                );
                                             return;
                                          } catch (NumberFormatException e) {
                                             ChatManager chatManager8 = GGBoyClient.chatManager;
                                             s2 = "Please input a valid "
                                                + ChatColors.getPrimaryColor()
                                                + numberSetting.getNumberType().name().toLowerCase()
                                                + ChatColors.getSecondaryColor()
                                                + " number.";
                                             chatManager = chatManager8;
                                             break label474;
                                          }
                                       }

                                       numberSetting.reset();
                                       ChatManager chatManager9 = GGBoyClient.chatManager;
                                       String s10 = String.valueOf(ChatColors.getPrimaryColor());
                                       s3 = numberSetting.getId();
                                       s2 = s10;
                                       chatManager = chatManager9;
                                       break label522;
                                    case ModeSetting modeSetting:
                                       if (strings.length < 1) {
                                          GGBoyClient.chatManager
                                             .sendHelp(
                                                this.targetModule.getName().toLowerCase() + " " + modeSetting.getId().toLowerCase() + " <[value]|reset|list>"
                                             );
                                          return;
                                       }

                                       if ((
                                             !Objects.equals("reset".toUpperCase(), strings[0].toUpperCase())
                                                || !modeSetting.getModes().stream().noneMatch(refArg -> "reset".equalsIgnoreCase((String) refArg))
                                          )
                                          && !Objects.equals("force-reset".toUpperCase(), strings[0].toUpperCase())) {
                                          label321: {
                                             if (Objects.equals("list".toUpperCase(), strings[0].toUpperCase())) {
                                                Stream stream = modeSetting.getModes().stream();
                                                Predicate predicate = refArg -> "list".equalsIgnoreCase((String) refArg);
                                                if (stream.noneMatch(predicate)) {
                                                   break label321;
                                                }
                                             }

                                             if (!Objects.equals("force-list".toUpperCase(), strings[0].toUpperCase())) {
                                                if (Objects.equals("reset".toUpperCase(), strings[0].toUpperCase())
                                                   && modeSetting.getModes().stream().anyMatch(refArg -> "reset".equalsIgnoreCase((String) refArg))) {
                                                   GGBoyClient.chatManager
                                                      .sendHelp(
                                                         "If you would like to reset this setting's value, write \""
                                                            + ChatColors.getPrimaryColor()
                                                            + "force-reset"
                                                            + ChatColors.getSecondaryColor()
                                                            + "\" instead."
                                                      );
                                                }

                                                if (Objects.equals("list".toUpperCase(), strings[0].toUpperCase())
                                                   && modeSetting.getModes().stream().anyMatch(refArg -> "list".equalsIgnoreCase((String) refArg))) {
                                                   ChatManager chatManager10 = GGBoyClient.chatManager;
                                                   String s11 = "If you would like to view a list of valid values for this setting, write \""
                                                      + ChatColors.getPrimaryColor()
                                                      + "force-list"
                                                      + ChatColors.getSecondaryColor()
                                                      + "\" instead.";
                                                   chatManager10.sendHelp(s11);
                                                }

                                                StringBuilder sb6 = new StringBuilder();
                                                int i6 = 0;

                                                for (String s12 : strings) {
                                                   StringBuilder sb7 = sb6.append(s12);
                                                   int i7 = i6 + 1;
                                                   int i8 = strings.length;
                                                   int i9 = i7;
                                                   StringBuilder sb8 = sb7;
                                                   StringBuilder sb9;
                                                   if (i9 == i8) {
                                                      s2 = "";
                                                      sb9 = sb8;
                                                   } else {
                                                      s2 = " ";
                                                      sb9 = sb8;
                                                   }

                                                   sb9.append(s2);
                                                   i6++;
                                                }

                                                Stream stream2 = modeSetting.getModes().stream();
                                                Predicate predicate2 = refArg -> sb6.toString().equalsIgnoreCase((String) refArg);
                                                if (stream2.anyMatch(predicate2)) {
                                                   modeSetting.setValue((String)modeSetting.getModes().get(ListUtils.indexOfIgnoreCase(modeSetting.getModes(), sb6.toString())));
                                                   ChatManager chatManager11 = GGBoyClient.chatManager;
                                                   String s13 = "Successfully set "
                                                      + ChatColors.getPrimaryColor()
                                                      + modeSetting.getId()
                                                      + ChatColors.getSecondaryColor()
                                                      + " to "
                                                      + ChatColors.getPrimaryColor()
                                                      + modeSetting.getValue()
                                                      + ChatColors.getSecondaryColor()
                                                      + ".";
                                                   String name4 = this.targetModule.getName();
                                                   String name5 = "module-cmd-" + this.getName();
                                                   String s14 = name4;
                                                   String s15 = s13;
                                                   chatManager11.sendTaggedMessage(s15, s14, name5);
                                                } else {
                                                   ChatManager chatManager12 = GGBoyClient.chatManager;
                                                   String name6 = this.targetModule.getName();
                                                   String name7 = "module-cmd-" + this.getName();
                                                   String s16 = name6;
                                                   chatManager12.sendTaggedMessage("Please input a valid value for this setting.", s16, name7);
                                                }

                                                return;
                                             }
                                          }

                                          if (modeSetting.getModes().isEmpty()) {
                                             ChatManager chatManager13 = GGBoyClient.chatManager;
                                             s2 = ChatColors.getPrimaryColor()
                                                + modeSetting.getId()
                                                + ChatColors.getSecondaryColor()
                                                + " currently has no values registered.";
                                             chatManager = chatManager13;
                                          } else {
                                             StringBuilder sb10 = new StringBuilder();
                                             int i10 = 0;

                                             for (String s17 : (Iterable<String>) (modeSetting.getModes())) {
                                                StringIdentifiable secondaryColor = ChatColors.getSecondaryColor();
                                                StringBuilder sb11 = sb10.append(secondaryColor).append(s17);
                                                int i11 = i10 + 1;
                                                int i12 = modeSetting.getModes().size();
                                                int i13 = i11;
                                                StringBuilder sb12 = sb11;
                                                StringBuilder sb13;
                                                if (i13 == i12) {
                                                   s2 = "";
                                                   sb13 = sb12;
                                                } else {
                                                   s2 = ", ";
                                                   sb13 = sb12;
                                                }

                                                sb13.append(s2);
                                                i10++;
                                             }

                                             ChatManager chatManager14 = GGBoyClient.chatManager;
                                             s2 = ChatColors.getSecondaryColor()
                                                + modeSetting.getId()
                                                + " "
                                                + ChatColors.getPrimaryColor()
                                                + "["
                                                + ChatColors.getSecondaryColor()
                                                + modeSetting.getModes().size()
                                                + ChatColors.getPrimaryColor()
                                                + "]: "
                                                + ChatColors.getSecondaryColor()
                                                + sb10;
                                             chatManager = chatManager14;
                                          }
                                          break label474;
                                       }

                                       modeSetting.reset();
                                       ChatManager chatManager15 = GGBoyClient.chatManager;
                                       String s18 = String.valueOf(ChatColors.getPrimaryColor());
                                       s3 = modeSetting.getId();
                                       s2 = s18;
                                       chatManager = chatManager15;
                                       break label522;
                                    case StringSetting stringSetting:
                                       if (strings.length >= 1) {
                                          if (!Objects.equals("force-reset".toUpperCase(), strings[0].toUpperCase())) {
                                             if (Objects.equals("reset".toUpperCase(), strings[0].toUpperCase())) {
                                                GGBoyClient.chatManager
                                                   .sendHelp(
                                                      "If you would like to reset this setting's value, write \""
                                                         + ChatColors.getPrimaryColor()
                                                         + "force-reset"
                                                         + ChatColors.getSecondaryColor()
                                                         + "\" instead."
                                                   );
                                             }

                                             StringBuilder sb14 = new StringBuilder();
                                             int i14 = 0;

                                             for (String s19 : strings) {
                                                StringBuilder sb15 = sb14.append(s19);
                                                int i15 = i14 + 1;
                                                int i16 = strings.length;
                                                int i17 = i15;
                                                StringBuilder sb16 = sb15;
                                                StringBuilder sb17;
                                                if (i17 == i16) {
                                                   s2 = "";
                                                   sb17 = sb16;
                                                } else {
                                                   s2 = " ";
                                                   sb17 = sb16;
                                                }

                                                sb17.append(s2);
                                                i14++;
                                             }

                                             stringSetting.setValue(sb14.toString());
                                             ChatManager chatManager16 = GGBoyClient.chatManager;
                                             s2 = "Successfully set "
                                                + ChatColors.getPrimaryColor()
                                                + stringSetting.getId()
                                                + ChatColors.getSecondaryColor()
                                                + " to "
                                                + ChatColors.getPrimaryColor()
                                                + stringSetting.getValue()
                                                + ChatColors.getSecondaryColor()
                                                + ".";
                                             chatManager = chatManager16;
                                             break label474;
                                          }

                                          stringSetting.setValue(stringSetting.getDefaultValue());
                                          ChatManager chatManager17 = GGBoyClient.chatManager;
                                          String s20 = String.valueOf(ChatColors.getPrimaryColor());
                                          s3 = stringSetting.getId();
                                          s2 = s20;
                                          chatManager = chatManager17;
                                          break label522;
                                       }

                                       ChatManager chatManager18 = GGBoyClient.chatManager;
                                       String toLowerCase2 = this.targetModule.getName().toLowerCase();
                                       s3 = stringSetting.getId();
                                       s2 = toLowerCase2;
                                       chatManager = chatManager18;
                                       break;
                                    case BindSetting bindSetting:
                                       if (setting3 == this.targetModule.bind) {
                                          ChatManager chatManager19 = GGBoyClient.chatManager;
                                          String s21 = "This setting is the module's main toggle keybind. Please use the "
                                             + ChatColors.getPrimaryColor()
                                             + "bind"
                                             + ChatColors.getSecondaryColor()
                                             + " command instead.";
                                          String name8 = this.targetModule.getName();
                                          moduleCommand = this;
                                          s3 = name8;
                                          s2 = s21;
                                          chatManager = chatManager19;
                                          break label442;
                                       }

                                       if (strings.length == 1) {
                                          if (!Objects.equals("reset".toUpperCase(), strings[0].toUpperCase())) {
                                             int i18 = 0;
                                             byte b5 = 0;
                                             String[] strings2 = strings;

                                             label308: {
                                                int i19;
                                                try {
                                                   i19 = KeyCodes.getKeyCode(strings2[b5]);
                                                } catch (IllegalArgumentException e2) {
                                                   break label308;
                                                }

                                                i18 = i19;
                                             }

                                             bindSetting.setKey(i18);
                                             ChatManager chatManager20 = GGBoyClient.chatManager;
                                             s2 = "Successfully set "
                                                + ChatColors.getPrimaryColor()
                                                + bindSetting.getId()
                                                + ChatColors.getSecondaryColor()
                                                + " to "
                                                + ChatColors.getPrimaryColor()
                                                + KeyCodes.getKeyName(bindSetting.getKey()).toUpperCase()
                                                + ChatColors.getSecondaryColor()
                                                + ".";
                                             chatManager = chatManager20;
                                             break label432;
                                          }

                                          bindSetting.reset();
                                          ChatManager chatManager21 = GGBoyClient.chatManager;
                                          String s22 = String.valueOf(ChatColors.getPrimaryColor());
                                          s3 = bindSetting.getId();
                                          s2 = s22;
                                          chatManager = chatManager21;
                                          break label522;
                                       }

                                       ChatManager chatManager22 = GGBoyClient.chatManager;
                                       String toLowerCase3 = this.targetModule.getName().toLowerCase();
                                       s3 = bindSetting.getId();
                                       s2 = toLowerCase3;
                                       chatManager = chatManager22;
                                       break;
                                    case ColorSetting colorSetting:
                                       if (strings.length == 2) {
                                          int i20 = 0;
                                          if (Objects.equals("red".toUpperCase(), strings[0].toUpperCase())
                                             || Objects.equals("green".toUpperCase(), strings[0].toUpperCase())
                                             || Objects.equals("blue".toUpperCase(), strings[0].toUpperCase())
                                             || Objects.equals("alpha".toUpperCase(), strings[0].toUpperCase())) {
                                             byte b6 = 1;
                                             String[] strings3 = strings;

                                             int i21;
                                             try {
                                                i21 = Math.clamp(Integer.parseInt(strings3[b6]), 0, 255);
                                             } catch (NumberFormatException e3) {
                                                ChatManager chatManager23 = GGBoyClient.chatManager;
                                                String s23 = "Please input a valid number for the "
                                                   + ChatColors.getPrimaryColor()
                                                   + strings[0].toLowerCase()
                                                   + ChatColors.getSecondaryColor()
                                                   + " value.";
                                                String name9 = this.targetModule.getName();
                                                String s24 = s23;
                                                chatManager23.addTaggedMessage(s24, name9);
                                                return;
                                             }

                                             i20 = i21;
                                          }

                                          String s25 = "";
                                          String s26 = "";
                                          if (Objects.equals("red".toUpperCase(), strings[0].toUpperCase())) {
                                             Color color2 = new Color(
                                                i20,
                                                colorSetting.getColorValue().getColor().getGreen(),
                                                colorSetting.getColorValue().getColor().getBlue(),
                                                colorSetting.getColorValue().getColor().getAlpha()
                                             );
                                             colorSetting.setColor(color2);
                                             s25 = "red";
                                             s26 = String.valueOf(colorSetting.getColorValue().getColor().getRed());
                                          } else {
                                             String s27 = strings[0];
                                             if (Objects.equals("green".toUpperCase(), s27.toUpperCase())) {
                                                colorSetting.setColor(
                                                   new Color(
                                                      colorSetting.getColorValue().getColor().getRed(),
                                                      i20,
                                                      colorSetting.getColorValue().getColor().getBlue(),
                                                      colorSetting.getColorValue().getColor().getAlpha()
                                                   )
                                                );
                                                s25 = "green";
                                                s26 = String.valueOf(colorSetting.getColorValue().getColor().getGreen());
                                             } else if (Objects.equals("blue".toUpperCase(), strings[0].toUpperCase())) {
                                                colorSetting.setColor(
                                                   new Color(
                                                      colorSetting.getColorValue().getColor().getRed(),
                                                      colorSetting.getColorValue().getColor().getGreen(),
                                                      i20,
                                                      colorSetting.getColorValue().getColor().getAlpha()
                                                   )
                                                );
                                                s25 = "blue";
                                                s26 = String.valueOf(colorSetting.getColorValue().getColor().getBlue());
                                             } else if (Objects.equals("alpha".toUpperCase(), strings[0].toUpperCase())) {
                                                colorSetting.setColor(
                                                   new Color(
                                                      colorSetting.getColorValue().getColor().getRed(),
                                                      colorSetting.getColorValue().getColor().getGreen(),
                                                      colorSetting.getColorValue().getColor().getBlue(),
                                                      i20
                                                   )
                                                );
                                                s25 = "alpha";
                                                s26 = String.valueOf(colorSetting.getColorValue().getColor().getAlpha());
                                             } else if (Objects.equals("sync".toUpperCase(), strings[0].toUpperCase())) {
                                                colorSetting.setSyncWithClientColor(Boolean.parseBoolean(strings[1]));
                                                s25 = "sync";
                                                s26 = String.valueOf(colorSetting.isSyncWithClientColor());
                                             } else if (Objects.equals("rainbow".toUpperCase(), strings[0].toUpperCase())) {
                                                colorSetting.setRainbow(Boolean.parseBoolean(strings[1]));
                                                s25 = "rainbow";
                                                s26 = String.valueOf(colorSetting.isRainbow());
                                             } else if (!Objects.equals("code".toUpperCase(), strings[0].toUpperCase())) {
                                                GGBoyClient.chatManager
                                                   .sendHelp(
                                                      this.targetModule.getName().toLowerCase()
                                                         + " "
                                                         + colorSetting.getId().toLowerCase()
                                                         + " <red|green|blue|alpha|sync|rainbow|code> <[input]> | <reset>"
                                                   );
                                             } else {
                                                label481: {
                                                   label393:
                                                   if (ColorUtil.isValidHexColor(strings[1])) {
                                                      byte b7 = 1;
                                                      String[] strings4 = strings;
                                                      String s28;

                                                      label390: {
                                                         try {
                                                            boolean flag2 = strings4[b7].startsWith("#");
                                                            if (flag2) {
                                                               String s29 = "";
                                                               s28 = s29;
                                                               break label390;
                                                            }
                                                         } catch (NumberFormatException e4) {
                                                            break label393;
                                                         }

                                                         s28 = "#";
                                                      }

                                                      try {
                                                         byte b8 = 1;
                                                         Color color3 = Color.decode(s28 + strings[b8]);
                                                         colorSetting.setColor(new Color(color3.getRed(), color3.getGreen(), color3.getBlue()));
                                                      } catch (NumberFormatException e5) {
                                                         break label393;
                                                      }

                                                      s25 = "color";
                                                      s26 = "rgba("
                                                         + colorSetting.getColorValue().getColor().getRed()
                                                         + ", "
                                                         + colorSetting.getColorValue().getColor().getGreen()
                                                         + ", "
                                                         + colorSetting.getColorValue().getColor().getBlue()
                                                         + ", "
                                                         + colorSetting.getColorValue().getColor().getAlpha()
                                                         + ")";
                                                      break label481;
                                                   }

                                                   s2 = "Please input a valid color code.";
                                                   chatManager = GGBoyClient.chatManager;
                                                   break label521;
                                                }
                                             }
                                          }

                                          ChatManager chatManager24 = GGBoyClient.chatManager;
                                          s2 = "Successfully set the "
                                             + ChatColors.getPrimaryColor()
                                             + s25
                                             + ChatColors.getSecondaryColor()
                                             + " value to "
                                             + ChatColors.getPrimaryColor()
                                             + s26
                                             + ChatColors.getSecondaryColor()
                                             + ".";
                                          chatManager = chatManager24;
                                          break label432;
                                       }

                                       if (strings.length == 1 && Objects.equals("reset".toUpperCase(), strings[0].toUpperCase())) {
                                          colorSetting.reset();
                                          ChatManager chatManager25 = GGBoyClient.chatManager;
                                          String s30 = String.valueOf(ChatColors.getPrimaryColor());
                                          s3 = colorSetting.getId();
                                          s2 = s30;
                                          chatManager = chatManager25;
                                          break label522;
                                       }

                                       GGBoyClient.chatManager
                                          .sendHelp(
                                             this.targetModule.getName().toLowerCase()
                                                + " "
                                                + colorSetting.getId().toLowerCase()
                                                + " <red|green|blue|alpha|sync|rainbow|code> <[input]> | <reset>"
                                          );
                                       return;
                                    case RegistryListSetting registryListSetting:
                                       if (strings.length == 2) {
                                          if (!Objects.equals("add".toUpperCase(), strings[0].toUpperCase())) {
                                             if (!Objects.equals("del".toUpperCase(), strings[0].toUpperCase())) {
                                                GGBoyClient.chatManager
                                                   .sendHelp(
                                                      this.targetModule.getName().toLowerCase()
                                                         + " "
                                                         + registryListSetting.getId().toLowerCase()
                                                         + " <add|del> <[id]> | <list|clear>"
                                                   );
                                                return;
                                             }

                                             Item item2;
                                             if (registryListSetting.getRegistryKind() == RegistryKind.ITEMS
                                                && (item2 = RegistryUtils.getItem(strings[1])) != null
                                                && registryListSetting.contains(item2)) {
                                                registryListSetting.removeEntry(item2);
                                                ChatManager chatManager26 = GGBoyClient.chatManager;
                                                s2 = "Successfully removed "
                                                   + ChatColors.getPrimaryColor()
                                                   + item2.getName().getString()
                                                   + ChatColors.getSecondaryColor()
                                                   + " from the whitelist.";
                                                chatManager = chatManager26;
                                             } else {
                                                Block block2;
                                                if (registryListSetting.getRegistryKind() == RegistryKind.BLOCKS
                                                   && (block2 = RegistryUtils.getBlock(strings[1])) != null
                                                   && registryListSetting.contains(block2)) {
                                                   registryListSetting.removeEntry(block2);
                                                   ChatManager chatManager27 = GGBoyClient.chatManager;
                                                   String s31 = "Successfully removed "
                                                      + ChatColors.getPrimaryColor()
                                                      + block2.getName().getString()
                                                      + ChatColors.getSecondaryColor()
                                                      + " from the whitelist.";
                                                   String name10 = this.targetModule.getName();
                                                   String name11 = "module-cmd-" + this.getName();
                                                   String s32 = name10;
                                                   String s33 = s31;
                                                   chatManager27.sendTaggedMessage(s33, s32, name11);
                                                   return;
                                                }

                                                ChatManager chatManager28 = GGBoyClient.chatManager;
                                                s2 = ChatColors.getPrimaryColor() + strings[1] + ChatColors.getSecondaryColor() + " is not on the whitelist.";
                                                chatManager = chatManager28;
                                             }
                                             break label474;
                                          }

                                          label359: {
                                             if (registryListSetting.getRegistryKind() == RegistryKind.ITEMS) {
                                                Item item3 = RegistryUtils.getItem(strings[1]);
                                                if (item3 == null) {
                                                   s2 = "Please input a valid item ID.";
                                                   chatManager = GGBoyClient.chatManager;
                                                   break label521;
                                                }

                                                if (registryListSetting.contains(item3)) {
                                                   ChatManager chatManager29 = GGBoyClient.chatManager;
                                                   String s34 = String.valueOf(ChatColors.getPrimaryColor());
                                                   s3 = item3.getName().getString();
                                                   s2 = s34;
                                                   chatManager = chatManager29;
                                                   break label359;
                                                }

                                                registryListSetting.addEntry(item3);
                                                ChatManager chatManager30 = GGBoyClient.chatManager;
                                                String s35 = String.valueOf(ChatColors.getPrimaryColor());
                                                s3 = item3.getName().getString();
                                                s2 = s35;
                                                chatManager = chatManager30;
                                             } else {
                                                if (registryListSetting.getRegistryKind() != RegistryKind.BLOCKS) {
                                                   GGBoyClient.chatManager.sendError("Something went wrong while detecting the setting's type.");
                                                   return;
                                                }

                                                Block block3 = RegistryUtils.getBlock(strings[1]);
                                                if (block3 == null) {
                                                   ChatManager chatManager31 = GGBoyClient.chatManager;
                                                   String name12 = this.targetModule.getName();
                                                   String name13 = "module-cmd-" + this.getName();
                                                   String s36 = name12;
                                                   chatManager31.sendTaggedMessage("Please input a valid block ID.", s36, name13);
                                                   return;
                                                }

                                                if (registryListSetting.contains(block3)) {
                                                   ChatManager chatManager32 = GGBoyClient.chatManager;
                                                   String s37 = String.valueOf(ChatColors.getPrimaryColor());
                                                   s3 = block3.getName().getString();
                                                   s2 = s37;
                                                   chatManager = chatManager32;
                                                   break label359;
                                                }

                                                registryListSetting.addEntry(block3);
                                                ChatManager chatManager33 = GGBoyClient.chatManager;
                                                String s38 = String.valueOf(ChatColors.getPrimaryColor());
                                                s3 = block3.getName().getString();
                                                s2 = s38;
                                                chatManager = chatManager33;
                                             }

                                             s2 = "Successfully added " + s2 + s3 + ChatColors.getSecondaryColor() + " to the whitelist.";
                                             break label474;
                                          }

                                          s2 = s2 + s3 + ChatColors.getSecondaryColor() + " is already on the whitelist.";
                                          break label474;
                                       }

                                       if (strings.length == 1) {
                                          if (Objects.equals("clear".toUpperCase(), strings[0].toUpperCase())) {
                                             registryListSetting.getEntries().clear();
                                             ChatManager chatManager34 = GGBoyClient.chatManager;
                                             s2 = "Successfully cleared the "
                                                + ChatColors.getPrimaryColor()
                                                + registryListSetting.getId()
                                                + ChatColors.getSecondaryColor()
                                                + " whitelist.";
                                             chatManager = chatManager34;
                                             break label474;
                                          }

                                          if (Objects.equals("list".toUpperCase(), strings[0].toUpperCase())) {
                                             if (!registryListSetting.getEntries().isEmpty()) {
                                                StringBuilder sb18 = new StringBuilder();
                                                int i22 = 0;

                                                for (Object obj : registryListSetting.getEntries()) {
                                                   sb18.append(ChatColors.getSecondaryColor());
                                                   Objects.requireNonNull(obj);
                                                   switch (obj) {
                                                      case Block block4:
                                                         sb18.append(block4.getName().getString());
                                                         break;
                                                      case Item item4:
                                                         sb18.append(item4.getName().getString());
                                                         break;
                                                      default:
                                                         sb18.append("Invalid");
                                                   }

                                                   StringBuilder sb19 = sb18.append(ChatColors.getPrimaryColor());
                                                   int i23 = i22 + 1;
                                                   int i24 = registryListSetting.getEntries().size();
                                                   int i25 = i23;
                                                   StringBuilder sb20 = sb19;
                                                   StringBuilder sb21;
                                                   if (i25 == i24) {
                                                      s2 = "";
                                                      sb21 = sb20;
                                                   } else {
                                                      s2 = ", ";
                                                      sb21 = sb20;
                                                   }

                                                   sb21.append(s2);
                                                   i22++;
                                                }

                                                GGBoyClient.chatManager
                                                   .sendMessage(
                                                      ChatColors.getSecondaryColor()
                                                         + registryListSetting.getId()
                                                         + " "
                                                         + ChatColors.getPrimaryColor()
                                                         + "["
                                                         + ChatColors.getSecondaryColor()
                                                         + registryListSetting.getEntries().size()
                                                         + ChatColors.getPrimaryColor()
                                                         + "]: "
                                                         + ChatColors.getSecondaryColor()
                                                         + sb18,
                                                      "module-cmd-" + this.getName()
                                                   );
                                                return;
                                             }

                                             ChatManager chatManager35 = GGBoyClient.chatManager;
                                             RegistryKind registryKind = registryListSetting.getRegistryKind();
                                             RegistryKind ITEMS = RegistryKind.ITEMS;
                                             RegistryKind registryKind2 = registryKind;
                                             chatManager = chatManager35;
                                             if (registryKind2 == ITEMS) {
                                                s2 = "items";
                                             } else {
                                                s2 = "blocks";
                                             }

                                             s2 = "There are currently no " + s2 + " on the whitelist.";
                                             break label474;
                                          }
                                       }

                                       GGBoyClient.chatManager
                                          .sendHelp(
                                             this.targetModule.getName().toLowerCase()
                                                + " "
                                                + registryListSetting.getId().toLowerCase()
                                                + " <add|del> <[id]> | <clear|list>"
                                          );
                                       return;
                                    default:
                                       break label303;
                                 }

                                 chatManager.sendHelp(s2 + " " + s3.toLowerCase() + " <[value]|reset>");
                                 return;
                              }

                              s2 = "Successfully reset the " + s2 + s3 + ChatColors.getSecondaryColor() + " setting.";
                              break label474;
                           }

                           String name14 = this.targetModule.getName();
                           moduleCommand = this;
                           s3 = name14;
                           break label440;
                        }
                     }

                     String name15 = this.targetModule.getName();
                     moduleCommand = this;
                     s3 = name15;
                     break label440;
                  }

                  this.printSyntax();
                  return;
               }

               String name16 = this.targetModule.getName();
               moduleCommand = this;
               s3 = name16;
               break label442;
            }

            chatManager.sendTaggedMessage(s2, s3, "module-cmd-" + moduleCommand.getName());
            return;
         }

         chatManager.sendTaggedMessage(s2, this.targetModule.getName(), this.getName());
         return;
      }

      chatManager.sendTaggedMessage(s2, s3, "module-cmd-" + moduleCommand.getName());
   }
}
