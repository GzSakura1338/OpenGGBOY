package me.ggboy.managers;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.alibaba.fastjson2.JSONWriter.Feature;
import java.awt.Color;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.Objects;
import java.util.StringJoiner;
import lombok.Generated;
import me.ggboy.GGBoyClient;
import me.ggboy.gui.CategoryPanel;
import me.ggboy.gui.widgets.ColorSettingWidget;
import me.ggboy.gui.widgets.GuiWidget;
import me.ggboy.gui.widgets.ModuleButton;
import me.ggboy.modules.Module;
import me.ggboy.modules.core.ClickGui;
import me.ggboy.modules.core.Font;
import me.ggboy.modules.core.Menu;
import me.ggboy.modules.misc.AutoLogin;
import me.ggboy.modules.misc.BaritoneHelper;
import me.ggboy.modules.movement.DirectFly;
import me.ggboy.modules.player.MapPrinter;
import me.ggboy.modules.player.PalletBuilder;
import me.ggboy.settings.BindSetting;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.ColorSetting;
import me.ggboy.settings.ModeSetting;
import me.ggboy.settings.NumberSetting;
import me.ggboy.settings.RegistryKind;
import me.ggboy.settings.RegistryListSetting;
import me.ggboy.settings.Setting;
import me.ggboy.settings.StringSetting;
import me.ggboy.utils.misc.RegistryUtils;
import me.ggboy.utils.misc.Sneaky;
import me.ggboy.utils.misc.SoundFileUtils;
import me.ggboy.utils.world.Waypoint;
import net.minecraft.util.math.Vec3d;
public class ConfigManager {
   private String configName = "default";
   private boolean loading = false;
   private static String[] unusedArgs;
   public static boolean initialized;

   public void saveConfig(String s2) throws IOException {
      if (!Files.exists(Paths.get("GGBOY/Configs/" + s2 + ".json"), new LinkOption[0])) {
         Files.createFile(Paths.get("GGBOY/Configs/" + s2 + ".json"));
      }

      JSONObject jSONObject = new JSONObject();
      jSONObject.put("Config", s2);
      JSONObject jSONObject2 = new JSONObject();

      for (Module module : (Iterable<Module>) (GGBoyClient.moduleManager.getList())) {
         JSONObject jSONObject3 = new JSONObject();
         jSONObject3.put("Status", module.isEnabled());
         JSONObject jSONObject4 = new JSONObject();

         for (Setting setting2 : (Iterable<Setting>) (module.getSettings())) {
            Objects.requireNonNull(setting2);
            int i;
            if ((i = settingTypeIndex(setting2)) == 0) {
               BooleanSetting booleanSetting = (BooleanSetting)setting2;
               jSONObject4.put(booleanSetting.getId(), booleanSetting.getValue());
            } else if (i == 1) {
               NumberSetting numberSetting = (NumberSetting)setting2;
               Number value = numberSetting.getValue();
               String s3 = numberSetting.getId();
               jSONObject4.put(s3, value);
            } else if (i == 2) {
               ModeSetting modeSetting = (ModeSetting)setting2;
               String value2 = modeSetting.getValue();
               String s4 = modeSetting.getId();
               jSONObject4.put(s4, value2);
            } else if (i == 3) {
               StringSetting stringSetting = (StringSetting)setting2;
               jSONObject4.put(stringSetting.getId(), stringSetting.getValue());
            } else if (i == 4) {
               BindSetting bindSetting = (BindSetting)setting2;
               jSONObject4.put(bindSetting.getId(), bindSetting.getKey());
            } else if (i == 5) {
               ColorSetting colorSetting = (ColorSetting)setting2;
               jSONObject4.put(
                  colorSetting.getId(),
                  colorSetting.getColorValue().getColor().getRed()
                     + ","
                     + colorSetting.getColorValue().getColor().getGreen()
                     + ","
                     + colorSetting.getColorValue().getColor().getBlue()
                     + ","
                     + colorSetting.getColorValue().getColor().getAlpha()
                     + ","
                     + colorSetting.isSyncWithClientColor()
                     + ","
                     + colorSetting.isRainbow()
               );
            } else if (i == 6) {
               RegistryListSetting registryListSetting = (RegistryListSetting)setting2;
               StringJoiner stringJoiner = new StringJoiner(",");

               for (String s5 : (Iterable<String>) (registryListSetting.getEntryIds())) {
                  stringJoiner.add(s5);
               }

               jSONObject4.put(registryListSetting.getId(), stringJoiner.toString());
            }
         }

         jSONObject3.put("Settings", jSONObject4);
         jSONObject2.put(module.getName(), jSONObject3);
      }

      jSONObject.put("Modules", jSONObject2);
      OutputStreamWriter outputStreamWriter = new OutputStreamWriter(new FileOutputStream("GGBOY/Configs/" + s2 + ".json"), StandardCharsets.UTF_8);
      OutputStreamWriter outputStreamWriter2 = outputStreamWriter;
      JSONObject jSONObject5 = jSONObject;
      byte b = 1;

      try {
         Feature[] features = new Feature[b];
         features[0] = Feature.PrettyFormat;
         outputStreamWriter2.write(jSONObject5.toJSONString(features));
         outputStreamWriter.close();
         this.configName = s2;
      } catch (Throwable e) {
         if (Collections.singletonList(outputStreamWriter).get(0) != null) {
            outputStreamWriter.close();
         }

         throw e;
      }

      if (Collections.singletonList(outputStreamWriter).get(0) != null) {
         outputStreamWriter.close();
      }
   }

   public ConfigManager() {
      this.loadAll();
   }

   public void loadConfig(String s2) throws IOException {
      Module module = null;
      Module module2 = null;
      Module module3 = null;
      Module module4 = null;
      Module module5 = null;
      Module module6 = null;
      boolean flag = false;
      Module module7 = null;
      Module module8 = null;
      Module module9 = null;
      Module module10 = null;
      Module module11 = null;
      IllegalStateException illegalStateException = null;
      JSONObject jSONObject = null;
   try {
      if (SoundFileUtils.fileExists("GGBOY/Configs/" + s2 + ".json")) {
         InputStream inputStream = Files.newInputStream(Paths.get("GGBOY/Configs/" + s2 + ".json"));
         Object obj = s2;

         label1395: {
            Throwable e;
            label1396: {
               label1306: {
                  label1314: {
                     Iterator iterator;
                     JSONObject jSONObject2;
                     label1304: {
                        try {
                           label1315: {
                              try {
                                 String s3 = Files.readString(Paths.get("GGBOY/Configs/" + obj + ".json"));
                                 jSONObject = JSON.parseObject(s3);
                              } catch (IllegalStateException e2) {
                                 illegalStateException = e2;
                                 break label1315;
                              }

                              if (jSONObject == null) {
                                 break label1314;
                              }

                              String s4 = "Modules";
                              boolean flag2 = jSONObject.containsKey(s4);
                              if (!flag2) {
                                 break label1306;
                              }

                              s4 = "Modules";
                              jSONObject2 = jSONObject.getJSONObject(s4);
                              Iterator iterator2 = GGBoyClient.moduleManager.getList().iterator();
                              iterator = iterator2;
                              break label1304;
                           }
                        } catch (Throwable e3) {
                           e = e3;
                           if (Collections.singletonList(inputStream).get(0) == null) {
                              throw e3;
                           }
                           break label1396;
                        }

                        try {
                           GGBoyClient.LOGGER.error("Failed to load the client's Module configuration!", (Throwable)illegalStateException);
                           GGBoyClient.chatManager
                              .queueMessage("The configuration for the Modules has not been loaded properly. Read the stacktrace for more information.");
                           break label1306;
                        } catch (Throwable e4) {
                           e = e4;
                           if (Collections.singletonList(inputStream).get(0) == null) {
                              throw e4;
                           }
                           break label1396;
                        }
                     }

                     label1360: {
                        Setting setting2;
                        Iterator iterator3;
                        JSONObject jSONObject3;
                        int i;
                        try {
                           boolean flag3 = iterator.hasNext();
                           int i2;
                           if (!flag3) {
                              break label1360;
                           }

                           Module module12 = (Module)iterator.next();
                           String name = module12.getName();
                           flag3 = jSONObject2.containsKey(name);

                           while (!flag3) {
                              module12.setEnabled(false);
                              module12.resetSettings();
                              flag3 = iterator.hasNext();
                              if (!flag3) {
                                 break label1360;
                              }

                              module12 = (Module)iterator.next();
                              name = module12.getName();
                              flag3 = jSONObject2.containsKey(name);
                           }

                           JSONObject jSONObject4;
                           boolean flag4;
                           label1246: {
                              jSONObject4 = jSONObject2.getJSONObject(module12.getName());
                              flag4 = jSONObject4.containsKey("Status");
                              Module module13;
                              if (!flag4) {
                                 module13 = module12;
                              } else {
                                 String s5 = "Status";
                                 flag4 = jSONObject4.getBoolean(s5);
                                 if (flag4) {
                                    flag4 = true;
                                    module11 = module12;
                                    break label1246;
                                 }

                                 module13 = module12;
                              }

                              flag4 = false;
                              module11 = module13;
                           }

                           module11.setEnabled(flag4, false);

                           for (flag3 = jSONObject4.containsKey("Settings"); !flag3; flag3 = jSONObject4.containsKey("Settings")) {
                              module12.resetSettings();

                              while (true) {
                                 flag3 = iterator.hasNext();
                                 if (!flag3) {
                                    break label1360;
                                 }

                                 module12 = (Module)iterator.next();
                                 name = module12.getName();
                                 flag3 = jSONObject2.containsKey(name);
                                 if (flag3) {
                                    label1257: {
                                       jSONObject4 = jSONObject2.getJSONObject(module12.getName());
                                       flag4 = jSONObject4.containsKey("Status");
                                       Module module14;
                                       if (!flag4) {
                                          module14 = module12;
                                       } else {
                                          String s6 = "Status";
                                          flag4 = jSONObject4.getBoolean(s6);
                                          if (flag4) {
                                             flag4 = true;
                                             module10 = module12;
                                             break label1257;
                                          }

                                          module14 = module12;
                                       }

                                       flag4 = false;
                                       module10 = module14;
                                    }

                                    module10.setEnabled(flag4, false);
                                    break;
                                 }

                                 module12.setEnabled(false);
                                 module12.resetSettings();
                              }
                           }

                           String s7 = "Settings";
                           jSONObject3 = jSONObject4.getJSONObject(s7);
                           Iterator iterator4 = module12.getSettings().iterator();
                           iterator3 = iterator4;
                           flag3 = iterator4.hasNext();

                           while (!flag3) {
                              while (true) {
                                 flag3 = iterator.hasNext();
                                 if (!flag3) {
                                    break label1360;
                                 }

                                 module12 = (Module)iterator.next();
                                 name = module12.getName();
                                 flag3 = jSONObject2.containsKey(name);
                                 if (flag3) {
                                    label1279: {
                                       jSONObject4 = jSONObject2.getJSONObject(module12.getName());
                                       flag4 = jSONObject4.containsKey("Status");
                                       Module module15;
                                       if (!flag4) {
                                          module15 = module12;
                                       } else {
                                          String s8 = "Status";
                                          flag4 = jSONObject4.getBoolean(s8);
                                          if (flag4) {
                                             flag4 = true;
                                             module9 = module12;
                                             break label1279;
                                          }

                                          module15 = module12;
                                       }

                                       flag4 = false;
                                       module9 = module15;
                                    }

                                    module9.setEnabled(flag4, false);
                                    flag3 = jSONObject4.containsKey("Settings");
                                    if (flag3) {
                                       s7 = "Settings";
                                       jSONObject3 = jSONObject4.getJSONObject(s7);
                                       Iterator iterator5 = module12.getSettings().iterator();
                                       iterator3 = iterator5;
                                       flag3 = iterator5.hasNext();
                                       break;
                                    }

                                    module12.resetSettings();
                                 } else {
                                    module12.setEnabled(false);
                                    module12.resetSettings();
                                 }
                              }
                           }

                           Setting setting3 = (Setting)iterator3.next();
                           obj = jSONObject3.get(setting3.getId());

                           while (obj == null) {
                              Objects.requireNonNull(setting3);
                              i2 = settingTypeIndex(setting3);
                              if (i2 != 0) {
                                 if (i2 != 1) {
                                    if (i2 != 2) {
                                       if (i2 != 3) {
                                          if (i2 != 4) {
                                             if (i2 != 5) {
                                                if (i2 == 6) {
                                                   RegistryListSetting registryListSetting = (RegistryListSetting)setting3;
                                                   registryListSetting.clear();
                                                }
                                             } else {
                                                ColorSetting colorSetting = (ColorSetting)setting3;
                                                colorSetting.reset();
                                             }
                                          } else {
                                             BindSetting bindSetting = (BindSetting)setting3;
                                             bindSetting.reset();
                                          }
                                       } else {
                                          StringSetting stringSetting = (StringSetting)setting3;
                                          stringSetting.reset();
                                       }
                                    } else {
                                       ModeSetting modeSetting = (ModeSetting)setting3;
                                       modeSetting.reset();
                                    }
                                 } else {
                                    NumberSetting numberSetting = (NumberSetting)setting3;
                                    numberSetting.reset();
                                 }
                              } else {
                                 BooleanSetting booleanSetting = (BooleanSetting)setting3;
                                 booleanSetting.reset();
                              }

                              while (true) {
                                 boolean flag5 = iterator3.hasNext();
                                 if (flag5) {
                                    setting3 = (Setting)iterator3.next();
                                    obj = jSONObject3.get(setting3.getId());
                                    break;
                                 }

                                 while (true) {
                                    flag5 = iterator.hasNext();
                                    if (!flag5) {
                                       break label1360;
                                    }

                                    module12 = (Module)iterator.next();
                                    name = module12.getName();
                                    flag5 = jSONObject2.containsKey(name);
                                    if (flag5) {
                                       label1226: {
                                          jSONObject4 = jSONObject2.getJSONObject(module12.getName());
                                          flag4 = jSONObject4.containsKey("Status");
                                          Module module16;
                                          if (!flag4) {
                                             module16 = module12;
                                          } else {
                                             String s9 = "Status";
                                             flag4 = jSONObject4.getBoolean(s9);
                                             if (flag4) {
                                                flag4 = true;
                                                module8 = module12;
                                                break label1226;
                                             }

                                             module16 = module12;
                                          }

                                          flag4 = false;
                                          module8 = module16;
                                       }

                                       module8.setEnabled(flag4, false);
                                       flag5 = jSONObject4.containsKey("Settings");
                                       if (flag5) {
                                          s7 = "Settings";
                                          jSONObject3 = jSONObject4.getJSONObject(s7);
                                          Iterator iterator6 = module12.getSettings().iterator();
                                          iterator3 = iterator6;
                                          break;
                                       }

                                       module12.resetSettings();
                                    } else {
                                       module12.setEnabled(false);
                                       module12.resetSettings();
                                    }
                                 }
                              }
                           }

                           Objects.requireNonNull(setting3);
                           setting2 = setting3;
                           i = settingTypeIndex(setting3);
                        } catch (Throwable e5) {
                           e = e5;
                           if (Collections.singletonList(inputStream).get(0) == null) {
                              throw e5;
                           }
                           break label1396;
                        }

                        int i3 = i;
                        if (i == 0) {
                           try {
                              outerLoop:
                              while (true) {
                                 BooleanSetting booleanSetting2 = (BooleanSetting)setting2;
                                 booleanSetting2.setValue(jSONObject3.getBoolean(booleanSetting2.getId()));

                                 while (true) {
                                    boolean flag6 = iterator3.hasNext();
                                    int i4;
                                    if (!flag6) {
                                       while (true) {
                                          flag6 = iterator.hasNext();
                                          if (!flag6) {
                                             break label1360;
                                          }

                                          Module module17 = (Module)iterator.next();
                                          String name2 = module17.getName();
                                          flag6 = jSONObject2.containsKey(name2);
                                          if (flag6) {
                                             JSONObject jSONObject5;
                                             boolean flag7;
                                             label1193: {
                                                jSONObject5 = jSONObject2.getJSONObject(module17.getName());
                                                flag7 = jSONObject5.containsKey("Status");
                                                Module module18;
                                                if (!flag7) {
                                                   module18 = module17;
                                                } else {
                                                   String s10 = "Status";
                                                   flag7 = jSONObject5.getBoolean(s10);
                                                   if (flag7) {
                                                      flag7 = true;
                                                      module7 = module17;
                                                      break label1193;
                                                   }

                                                   module18 = module17;
                                                }

                                                flag7 = false;
                                                module7 = module18;
                                             }

                                             module7.setEnabled(flag7, false);
                                             flag6 = jSONObject5.containsKey("Settings");
                                             if (flag6) {
                                                String s11 = "Settings";
                                                jSONObject3 = jSONObject5.getJSONObject(s11);
                                                Iterator iterator7 = module17.getSettings().iterator();
                                                iterator3 = iterator7;
                                                break;
                                             }

                                             module17.resetSettings();
                                          } else {
                                             module17.setEnabled(false);
                                             module17.resetSettings();
                                          }
                                       }
                                    } else {
                                       Setting setting4 = (Setting)iterator3.next();
                                       obj = jSONObject3.get(setting4.getId());
                                       if (obj != null) {
                                          Objects.requireNonNull(setting4);
                                          setting2 = setting4;
                                          i4 = settingTypeIndex(setting4);
                                          i3 = i4;
                                          if (i4 != 0) {
                                             break outerLoop;
                                          }
                                          break;
                                       }

                                       Objects.requireNonNull(setting4);
                                       i4 = settingTypeIndex(setting4);
                                       if (i4 != 0) {
                                          if (i4 != 1) {
                                             if (i4 != 2) {
                                                if (i4 != 3) {
                                                   if (i4 != 4) {
                                                      if (i4 != 5) {
                                                         if (i4 == 6) {
                                                            RegistryListSetting registryListSetting2 = (RegistryListSetting)setting4;
                                                            registryListSetting2.clear();
                                                         }
                                                      } else {
                                                         ColorSetting colorSetting2 = (ColorSetting)setting4;
                                                         colorSetting2.reset();
                                                      }
                                                   } else {
                                                      BindSetting bindSetting2 = (BindSetting)setting4;
                                                      bindSetting2.reset();
                                                   }
                                                } else {
                                                   StringSetting stringSetting2 = (StringSetting)setting4;
                                                   stringSetting2.reset();
                                                }
                                             } else {
                                                ModeSetting modeSetting2 = (ModeSetting)setting4;
                                                modeSetting2.reset();
                                             }
                                          } else {
                                             NumberSetting numberSetting2 = (NumberSetting)setting4;
                                             numberSetting2.reset();
                                          }
                                       } else {
                                          booleanSetting2 = (BooleanSetting)setting4;
                                          booleanSetting2.reset();
                                       }
                                    }
                                 }
                              }
                           } catch (Throwable e6) {
                              e = e6;
                              if (Collections.singletonList(inputStream).get(0) == null) {
                                 throw e6;
                              }
                              break label1396;
                           }
                        }

                        label1361: {
                           try {
                              if (i3 != 1) {
                                 break label1361;
                              }

                              NumberSetting numberSetting3 = (NumberSetting)setting2;
                              String s12 = numberSetting3.getId();
                              numberSetting3.setValue(jSONObject3.getDouble(s12));
                              flag = iterator3.hasNext();
                           } catch (Throwable e7) {
                              e = e7;
                              if (Collections.singletonList(inputStream).get(0) == null) {
                                 throw e7;
                              }
                              break label1396;
                           }

                           if (!flag) {
                              try {
                                 boolean flag8 = iterator.hasNext();
                                 if (!flag8) {
                                    break label1360;
                                 }

                                 Module module19 = (Module)iterator.next();
                                 String name3 = module19.getName();
                                 flag8 = jSONObject2.containsKey(name3);

                                 while (true) {
                                    if (!flag8) {
                                       module19.setEnabled(false);
                                       module19.resetSettings();
                                    } else {
                                       JSONObject jSONObject6;
                                       boolean flag9;
                                       label1158: {
                                          jSONObject6 = jSONObject2.getJSONObject(module19.getName());
                                          flag9 = jSONObject6.containsKey("Status");
                                          Module module20;
                                          if (!flag9) {
                                             module20 = module19;
                                          } else {
                                             String s13 = "Status";
                                             flag9 = jSONObject6.getBoolean(s13);
                                             if (flag9) {
                                                flag9 = true;
                                                module6 = module19;
                                                break label1158;
                                             }

                                             module20 = module19;
                                          }

                                          flag9 = false;
                                          module6 = module20;
                                       }

                                       module6.setEnabled(flag9, false);
                                       flag8 = jSONObject6.containsKey("Settings");
                                       if (flag8) {
                                          String s14 = "Settings";
                                          jSONObject3 = jSONObject6.getJSONObject(s14);
                                          Iterator iterator8 = module19.getSettings().iterator();
                                          iterator3 = iterator8;
                                          flag8 = iterator8.hasNext();
                                          if (flag8) {
                                             break;
                                          }
                                       } else {
                                          module19.resetSettings();
                                       }
                                    }

                                    flag8 = iterator.hasNext();
                                    if (!flag8) {
                                       break label1360;
                                    }

                                    module19 = (Module)iterator.next();
                                    name3 = module19.getName();
                                    flag8 = jSONObject2.containsKey(name3);
                                 }
                              } catch (Throwable e8) {
                                 e = e8;
                                 if (Collections.singletonList(inputStream).get(0) == null) {
                                    throw e8;
                                 }
                                 break label1396;
                              }
                           }

                           try {
                              Setting setting5 = (Setting)iterator3.next();
                              obj = jSONObject3.get(setting5.getId());

                              while (true) {
                                 if (obj != null) {
                                    Objects.requireNonNull(setting5);
                                    setting2 = setting5;
                                    i = settingTypeIndex(setting5);
                                    i3 = i;
                                    if (i != 0) {
                                       if (i != 1) {
                                          break;
                                       }

                                       NumberSetting numberSetting4 = (NumberSetting)setting5;
                                       String s15 = numberSetting4.getId();
                                       numberSetting4.setValue(jSONObject3.getDouble(s15));
                                    } else {
                                       BooleanSetting booleanSetting3 = (BooleanSetting)setting5;
                                       booleanSetting3.setValue(jSONObject3.getBoolean(booleanSetting3.getId()));
                                    }
                                 } else {
                                    Objects.requireNonNull(setting5);
                                    i = settingTypeIndex(setting5);
                                    if (i != 0) {
                                       if (i != 1) {
                                          if (i != 2) {
                                             if (i != 3) {
                                                if (i != 4) {
                                                   if (i != 5) {
                                                      if (i == 6) {
                                                         RegistryListSetting registryListSetting3 = (RegistryListSetting)setting5;
                                                         registryListSetting3.clear();
                                                      }
                                                   } else {
                                                      ColorSetting colorSetting3 = (ColorSetting)setting5;
                                                      colorSetting3.reset();
                                                   }
                                                } else {
                                                   BindSetting bindSetting3 = (BindSetting)setting5;
                                                   bindSetting3.reset();
                                                }
                                             } else {
                                                StringSetting stringSetting3 = (StringSetting)setting5;
                                                stringSetting3.reset();
                                             }
                                          } else {
                                             ModeSetting modeSetting3 = (ModeSetting)setting5;
                                             modeSetting3.reset();
                                          }
                                       } else {
                                          NumberSetting numberSetting5 = (NumberSetting)setting5;
                                          numberSetting5.reset();
                                       }
                                    } else {
                                       BooleanSetting booleanSetting4 = (BooleanSetting)setting5;
                                       booleanSetting4.reset();
                                    }
                                 }

                                 while (true) {
                                    boolean flag10 = iterator3.hasNext();
                                    if (flag10) {
                                       setting5 = (Setting)iterator3.next();
                                       obj = jSONObject3.get(setting5.getId());
                                       break;
                                    }

                                    while (true) {
                                       flag10 = iterator.hasNext();
                                       if (!flag10) {
                                          break label1360;
                                       }

                                       Module module21 = (Module)iterator.next();
                                       String name4 = module21.getName();
                                       flag10 = jSONObject2.containsKey(name4);
                                       if (flag10) {
                                          JSONObject jSONObject7;
                                          boolean flag11;
                                          label1135: {
                                             jSONObject7 = jSONObject2.getJSONObject(module21.getName());
                                             flag11 = jSONObject7.containsKey("Status");
                                             Module module22;
                                             if (!flag11) {
                                                module22 = module21;
                                             } else {
                                                String s16 = "Status";
                                                flag11 = jSONObject7.getBoolean(s16);
                                                if (flag11) {
                                                   flag11 = true;
                                                   module5 = module21;
                                                   break label1135;
                                                }

                                                module22 = module21;
                                             }

                                             flag11 = false;
                                             module5 = module22;
                                          }

                                          module5.setEnabled(flag11, false);
                                          flag10 = jSONObject7.containsKey("Settings");
                                          if (flag10) {
                                             String s17 = "Settings";
                                             jSONObject3 = jSONObject7.getJSONObject(s17);
                                             Iterator iterator9 = module21.getSettings().iterator();
                                             iterator3 = iterator9;
                                             break;
                                          }

                                          module21.resetSettings();
                                       } else {
                                          module21.setEnabled(false);
                                          module21.resetSettings();
                                       }
                                    }
                                 }
                              }
                           } catch (Throwable e9) {
                              e = e9;
                              if (Collections.singletonList(inputStream).get(0) == null) {
                                 throw e9;
                              }
                              break label1396;
                           }
                        }

                        try {
                           if (i3 == 2) {
                              ModeSetting modeSetting4 = (ModeSetting)setting2;
                              String s18 = jSONObject3.getString(modeSetting4.getId());
                              modeSetting4.setValue(s18);
                              boolean flag12 = iterator3.hasNext();
                              int i5;
                              if (!flag12) {
                                 flag12 = iterator.hasNext();
                                 if (!flag12) {
                                    break label1360;
                                 }

                                 Module module23 = (Module)iterator.next();
                                 String name5 = module23.getName();
                                 flag12 = jSONObject2.containsKey(name5);

                                 while (true) {
                                    if (!flag12) {
                                       module23.setEnabled(false);
                                       module23.resetSettings();
                                    } else {
                                       JSONObject jSONObject8;
                                       boolean flag13;
                                       label1054: {
                                          jSONObject8 = jSONObject2.getJSONObject(module23.getName());
                                          flag13 = jSONObject8.containsKey("Status");
                                          Module module24;
                                          if (!flag13) {
                                             module24 = module23;
                                          } else {
                                             String s19 = "Status";
                                             flag13 = jSONObject8.getBoolean(s19);
                                             if (flag13) {
                                                flag13 = true;
                                                module4 = module23;
                                                break label1054;
                                             }

                                             module24 = module23;
                                          }

                                          flag13 = false;
                                          module4 = module24;
                                       }

                                       module4.setEnabled(flag13, false);
                                       flag12 = jSONObject8.containsKey("Settings");
                                       if (flag12) {
                                          String s20 = "Settings";
                                          jSONObject3 = jSONObject8.getJSONObject(s20);
                                          Iterator iterator10 = module23.getSettings().iterator();
                                          iterator3 = iterator10;
                                          flag12 = iterator10.hasNext();
                                          if (flag12) {
                                             break;
                                          }
                                       } else {
                                          module23.resetSettings();
                                       }
                                    }

                                    flag12 = iterator.hasNext();
                                    if (!flag12) {
                                       break label1360;
                                    }

                                    module23 = (Module)iterator.next();
                                    name5 = module23.getName();
                                    flag12 = jSONObject2.containsKey(name5);
                                 }
                              }

                              Setting setting6 = (Setting)iterator3.next();
                              obj = jSONObject3.get(setting6.getId());

                              while (true) {
                                 if (obj != null) {
                                    Objects.requireNonNull(setting6);
                                    setting2 = setting6;
                                    i5 = settingTypeIndex(setting6);
                                    i3 = i5;
                                    if (i5 != 0) {
                                       if (i5 != 1) {
                                          if (i5 != 2) {
                                             break;
                                          }

                                          modeSetting4 = (ModeSetting)setting6;
                                          s18 = jSONObject3.getString(modeSetting4.getId());
                                          modeSetting4.setValue(s18);
                                       } else {
                                          NumberSetting numberSetting6 = (NumberSetting)setting6;
                                          String s21 = numberSetting6.getId();
                                          numberSetting6.setValue(jSONObject3.getDouble(s21));
                                       }
                                    } else {
                                       BooleanSetting booleanSetting5 = (BooleanSetting)setting6;
                                       booleanSetting5.setValue(jSONObject3.getBoolean(booleanSetting5.getId()));
                                    }
                                 } else {
                                    Objects.requireNonNull(setting6);
                                    i5 = settingTypeIndex(setting6);
                                    if (i5 != 0) {
                                       if (i5 != 1) {
                                          if (i5 != 2) {
                                             if (i5 != 3) {
                                                if (i5 != 4) {
                                                   if (i5 != 5) {
                                                      if (i5 == 6) {
                                                         RegistryListSetting registryListSetting4 = (RegistryListSetting)setting6;
                                                         registryListSetting4.clear();
                                                      }
                                                   } else {
                                                      ColorSetting colorSetting4 = (ColorSetting)setting6;
                                                      colorSetting4.reset();
                                                   }
                                                } else {
                                                   BindSetting bindSetting4 = (BindSetting)setting6;
                                                   bindSetting4.reset();
                                                }
                                             } else {
                                                StringSetting stringSetting4 = (StringSetting)setting6;
                                                stringSetting4.reset();
                                             }
                                          } else {
                                             modeSetting4 = (ModeSetting)setting6;
                                             modeSetting4.reset();
                                          }
                                       } else {
                                          NumberSetting numberSetting7 = (NumberSetting)setting6;
                                          numberSetting7.reset();
                                       }
                                    } else {
                                       BooleanSetting booleanSetting6 = (BooleanSetting)setting6;
                                       booleanSetting6.reset();
                                    }
                                 }

                                 while (true) {
                                    boolean flag14 = iterator3.hasNext();
                                    if (flag14) {
                                       setting6 = (Setting)iterator3.next();
                                       obj = jSONObject3.get(setting6.getId());
                                       break;
                                    }

                                    while (true) {
                                       flag14 = iterator.hasNext();
                                       if (!flag14) {
                                          break label1360;
                                       }

                                       Module module25 = (Module)iterator.next();
                                       String name6 = module25.getName();
                                       flag14 = jSONObject2.containsKey(name6);
                                       if (flag14) {
                                          JSONObject jSONObject9;
                                          boolean flag15;
                                          label1035: {
                                             jSONObject9 = jSONObject2.getJSONObject(module25.getName());
                                             flag15 = jSONObject9.containsKey("Status");
                                             Module module26;
                                             if (!flag15) {
                                                module26 = module25;
                                             } else {
                                                String s22 = "Status";
                                                flag15 = jSONObject9.getBoolean(s22);
                                                if (flag15) {
                                                   flag15 = true;
                                                   module3 = module25;
                                                   break label1035;
                                                }

                                                module26 = module25;
                                             }

                                             flag15 = false;
                                             module3 = module26;
                                          }

                                          module3.setEnabled(flag15, false);
                                          flag14 = jSONObject9.containsKey("Settings");
                                          if (flag14) {
                                             String s23 = "Settings";
                                             jSONObject3 = jSONObject9.getJSONObject(s23);
                                             Iterator iterator11 = module25.getSettings().iterator();
                                             iterator3 = iterator11;
                                             break;
                                          }

                                          module25.resetSettings();
                                       } else {
                                          module25.setEnabled(false);
                                          module25.resetSettings();
                                       }
                                    }
                                 }
                              }
                           }

                           while (true) {
                              if (i3 != 3) {
                                 if (i3 != 4) {
                                    if (i3 == 5) {
                                       break;
                                    }

                                    if (i3 == 6) {
                                       RegistryListSetting registryListSetting5 = (RegistryListSetting)setting2;
                                       String[] strings = jSONObject3.getString(registryListSetting5.getId()).split(",");
                                       i = strings.length;
                                       if (i != 0) {
                                          String[] strings2 = strings;
                                          i = strings.length;
                                          int i6 = i;

                                          for (int i7 = 0; i7 < i6; i7++) {
                                             String s24 = strings2[i7];
                                             boolean flag16 = registryListSetting5.contains(s24);
                                             if (!flag16) {
                                                Object obj2;
                                                RegistryKind registryKind = registryListSetting5.getRegistryKind();
                                                RegistryKind ITEMS = RegistryKind.ITEMS;
                                                RegistryKind registryKind2 = registryKind;
                                                if (registryKind2 != ITEMS) {
                                                   registryKind = registryListSetting5.getRegistryKind();
                                                   ITEMS = RegistryKind.BLOCKS;
                                                   RegistryKind registryKind3 = registryKind;
                                                   if (registryKind3 != ITEMS) {
                                                      continue;
                                                   }

                                                   obj2 = RegistryUtils.getBlock(s24);
                                                } else {
                                                   obj2 = RegistryUtils.getItem(s24);
                                                }

                                                if (obj2 != null) {
                                                   registryListSetting5.addEntry(obj2);
                                                }
                                             }
                                          }
                                       }
                                    }
                                 } else {
                                    BindSetting bindSetting5 = (BindSetting)setting2;
                                    bindSetting5.setKey(jSONObject3.getIntValue(bindSetting5.getId()));
                                 }
                              } else {
                                 StringSetting stringSetting5 = (StringSetting)setting2;
                                 String s25 = stringSetting5.getId();
                                 String s26 = jSONObject3.getString(s25);
                                 stringSetting5.setValue(s26);
                              }

                              while (true) {
                                 boolean flag17 = iterator3.hasNext();
                                 int i8;
                                 if (!flag17) {
                                    while (true) {
                                       flag17 = iterator.hasNext();
                                       if (!flag17) {
                                          break label1360;
                                       }

                                       Module module27 = (Module)iterator.next();
                                       String name7 = module27.getName();
                                       flag17 = jSONObject2.containsKey(name7);
                                       if (flag17) {
                                          JSONObject jSONObject10;
                                          boolean flag18;
                                          label1083: {
                                             jSONObject10 = jSONObject2.getJSONObject(module27.getName());
                                             flag18 = jSONObject10.containsKey("Status");
                                             Module module28;
                                             if (!flag18) {
                                                module28 = module27;
                                             } else {
                                                String s27 = "Status";
                                                flag18 = jSONObject10.getBoolean(s27);
                                                if (flag18) {
                                                   flag18 = true;
                                                   module2 = module27;
                                                   break label1083;
                                                }

                                                module28 = module27;
                                             }

                                             flag18 = false;
                                             module2 = module28;
                                          }

                                          module2.setEnabled(flag18, false);
                                          flag17 = jSONObject10.containsKey("Settings");
                                          if (flag17) {
                                             String s28 = "Settings";
                                             jSONObject3 = jSONObject10.getJSONObject(s28);
                                             Iterator iterator12 = module27.getSettings().iterator();
                                             iterator3 = iterator12;
                                             break;
                                          }

                                          module27.resetSettings();
                                       } else {
                                          module27.setEnabled(false);
                                          module27.resetSettings();
                                       }
                                    }
                                 } else {
                                    Setting setting7 = (Setting)iterator3.next();
                                    obj = jSONObject3.get(setting7.getId());
                                    if (obj != null) {
                                       Objects.requireNonNull(setting7);
                                       setting2 = setting7;
                                       i8 = settingTypeIndex(setting7);
                                       i3 = i8;
                                       if (i8 != 0) {
                                          if (i8 != 1) {
                                             if (i8 != 2) {
                                                break;
                                             }

                                             ModeSetting modeSetting5 = (ModeSetting)setting7;
                                             String s29 = jSONObject3.getString(modeSetting5.getId());
                                             modeSetting5.setValue(s29);
                                          } else {
                                             NumberSetting numberSetting8 = (NumberSetting)setting7;
                                             String s30 = numberSetting8.getId();
                                             numberSetting8.setValue(jSONObject3.getDouble(s30));
                                          }
                                       } else {
                                          BooleanSetting booleanSetting7 = (BooleanSetting)setting7;
                                          booleanSetting7.setValue(jSONObject3.getBoolean(booleanSetting7.getId()));
                                       }
                                    } else {
                                       Objects.requireNonNull(setting7);
                                       i8 = settingTypeIndex(setting7);
                                       if (i8 != 0) {
                                          if (i8 != 1) {
                                             if (i8 != 2) {
                                                if (i8 != 3) {
                                                   if (i8 != 4) {
                                                      if (i8 != 5) {
                                                         if (i8 == 6) {
                                                            RegistryListSetting registryListSetting6 = (RegistryListSetting)setting7;
                                                            registryListSetting6.clear();
                                                         }
                                                      } else {
                                                         ColorSetting colorSetting5 = (ColorSetting)setting7;
                                                         colorSetting5.reset();
                                                      }
                                                   } else {
                                                      BindSetting bindSetting6 = (BindSetting)setting7;
                                                      bindSetting6.reset();
                                                   }
                                                } else {
                                                   StringSetting stringSetting6 = (StringSetting)setting7;
                                                   stringSetting6.reset();
                                                }
                                             } else {
                                                ModeSetting modeSetting6 = (ModeSetting)setting7;
                                                modeSetting6.reset();
                                             }
                                          } else {
                                             NumberSetting numberSetting9 = (NumberSetting)setting7;
                                             numberSetting9.reset();
                                          }
                                       } else {
                                          BooleanSetting booleanSetting8 = (BooleanSetting)setting7;
                                          booleanSetting8.reset();
                                       }
                                    }
                                 }
                              }
                           }
                        } catch (Throwable e10) {
                           e = e10;
                           if (Collections.singletonList(inputStream).get(0) == null) {
                              throw e10;
                           }
                           break label1396;
                        }

                        outerLoop2:
                        while (true) {
                           try {
                              ColorSetting colorSetting6 = (ColorSetting)setting2;
                              String[] strings3 = jSONObject3.getString(colorSetting6.getId()).split(",");
                              i = strings3.length;
                              if (i == 6) {
                                 colorSetting6.setColor(
                                    new Color(
                                       Math.clamp(Integer.parseInt(strings3[0]), 0, 255),
                                       Math.clamp(Integer.parseInt(strings3[1]), 0, 255),
                                       Math.clamp(Integer.parseInt(strings3[2]), 0, 255),
                                       Math.clamp(Integer.parseInt(strings3[3]), 0, 255)
                                    )
                                 );
                                 colorSetting6.setSyncWithClientColor(Boolean.parseBoolean(strings3[4]));
                                 boolean flag19 = Boolean.parseBoolean(strings3[5]);
                                 colorSetting6.setRainbow(flag19);
                              }
                           } catch (Throwable e11) {
                              e = e11;
                              if (Collections.singletonList(inputStream).get(0) == null) {
                                 throw e11;
                              }
                              break label1396;
                           }

                           while (true) {
                              try {
                                 while (true) {
                                    boolean flag20 = iterator3.hasNext();
                                    int i9;
                                    if (!flag20) {
                                       break;
                                    }

                                    Setting setting8 = (Setting)iterator3.next();
                                    obj = jSONObject3.get(setting8.getId());
                                    if (obj == null) {
                                       Objects.requireNonNull(setting8);
                                       i9 = settingTypeIndex(setting8);
                                       if (i9 != 0) {
                                          if (i9 != 1) {
                                             if (i9 != 2) {
                                                if (i9 != 3) {
                                                   if (i9 != 4) {
                                                      if (i9 != 5) {
                                                         if (i9 == 6) {
                                                            RegistryListSetting registryListSetting7 = (RegistryListSetting)setting8;
                                                            registryListSetting7.clear();
                                                         }
                                                      } else {
                                                         ColorSetting colorSetting7 = (ColorSetting)setting8;
                                                         colorSetting7.reset();
                                                      }
                                                   } else {
                                                      BindSetting bindSetting7 = (BindSetting)setting8;
                                                      bindSetting7.reset();
                                                   }
                                                } else {
                                                   StringSetting stringSetting7 = (StringSetting)setting8;
                                                   stringSetting7.reset();
                                                }
                                             } else {
                                                ModeSetting modeSetting7 = (ModeSetting)setting8;
                                                modeSetting7.reset();
                                             }
                                          } else {
                                             NumberSetting numberSetting10 = (NumberSetting)setting8;
                                             numberSetting10.reset();
                                          }
                                       } else {
                                          BooleanSetting booleanSetting9 = (BooleanSetting)setting8;
                                          booleanSetting9.reset();
                                       }
                                    } else {
                                       Objects.requireNonNull(setting8);
                                       setting2 = setting8;
                                       i9 = settingTypeIndex(setting8);
                                       if (i9 == 0) {
                                          BooleanSetting booleanSetting10 = (BooleanSetting)setting8;
                                          booleanSetting10.setValue(jSONObject3.getBoolean(booleanSetting10.getId()));
                                       } else if (i9 == 1) {
                                          NumberSetting numberSetting11 = (NumberSetting)setting8;
                                          String s31 = numberSetting11.getId();
                                          numberSetting11.setValue(jSONObject3.getDouble(s31));
                                       } else if (i9 == 2) {
                                          ModeSetting modeSetting8 = (ModeSetting)setting8;
                                          String s32 = jSONObject3.getString(modeSetting8.getId());
                                          modeSetting8.setValue(s32);
                                       } else if (i9 == 3) {
                                          StringSetting stringSetting8 = (StringSetting)setting8;
                                          String s33 = stringSetting8.getId();
                                          String s34 = jSONObject3.getString(s33);
                                          stringSetting8.setValue(s34);
                                       } else if (i9 == 4) {
                                          BindSetting bindSetting8 = (BindSetting)setting8;
                                          bindSetting8.setKey(jSONObject3.getIntValue(bindSetting8.getId()));
                                       } else {
                                          if (i9 == 5) {
                                             continue outerLoop2;
                                          }

                                          if (i9 == 6) {
                                             RegistryListSetting registryListSetting8 = (RegistryListSetting)setting8;
                                             String[] strings4 = jSONObject3.getString(registryListSetting8.getId()).split(",");
                                             i9 = strings4.length;
                                             if (i9 != 0) {
                                                String[] strings5 = strings4;
                                                i9 = strings4.length;
                                                int i10 = i9;

                                                for (int j = 0; j < i10; j++) {
                                                   String s35 = strings5[j];
                                                   boolean flag21 = registryListSetting8.contains(s35);
                                                   if (!flag21) {
                                                      Object obj2;
                                                      RegistryKind registryKind4 = registryListSetting8.getRegistryKind();
                                                      RegistryKind ITEMS2 = RegistryKind.ITEMS;
                                                      RegistryKind registryKind5 = registryKind4;
                                                      if (registryKind5 != ITEMS2) {
                                                         registryKind4 = registryListSetting8.getRegistryKind();
                                                         ITEMS2 = RegistryKind.BLOCKS;
                                                         RegistryKind registryKind6 = registryKind4;
                                                         if (registryKind6 != ITEMS2) {
                                                            continue;
                                                         }

                                                         obj2 = RegistryUtils.getBlock(s35);
                                                      } else {
                                                         obj2 = RegistryUtils.getItem(s35);
                                                      }

                                                      if (obj2 != null) {
                                                         registryListSetting8.addEntry(obj2);
                                                      }
                                                   }
                                                }
                                             }
                                          }
                                       }
                                    }
                                 }
                              } catch (Throwable e12) {
                                 e = e12;
                                 if (Collections.singletonList(inputStream).get(0) == null) {
                                    throw e12;
                                 }
                                 break label1396;
                              }

                              while (true) {
                                 try {
                                    boolean flag22 = iterator.hasNext();
                                    if (!flag22) {
                                       break outerLoop2;
                                    }
                                 } catch (Throwable e13) {
                                    e = e13;
                                    if (Collections.singletonList(inputStream).get(0) == null) {
                                       throw e13;
                                    }
                                    break label1396;
                                 }

                                 try {
                                    Module module29 = (Module)iterator.next();
                                    String name8 = module29.getName();
                                    boolean flag23 = jSONObject2.containsKey(name8);
                                    if (flag23) {
                                       JSONObject jSONObject11;
                                       boolean flag24;
                                       label1009: {
                                          jSONObject11 = jSONObject2.getJSONObject(module29.getName());
                                          flag24 = jSONObject11.containsKey("Status");
                                          Module module30;
                                          if (!flag24) {
                                             module30 = module29;
                                          } else {
                                             String s36 = "Status";
                                             flag24 = jSONObject11.getBoolean(s36);
                                             if (flag24) {
                                                flag24 = true;
                                                module = module29;
                                                break label1009;
                                             }

                                             module30 = module29;
                                          }

                                          flag24 = false;
                                          module = module30;
                                       }

                                       module.setEnabled(flag24, false);
                                       flag23 = jSONObject11.containsKey("Settings");
                                       if (flag23) {
                                          String s37 = "Settings";
                                          jSONObject3 = jSONObject11.getJSONObject(s37);
                                          Iterator iterator13 = module29.getSettings().iterator();
                                          iterator3 = iterator13;
                                          break;
                                       }

                                       module29.resetSettings();
                                    } else {
                                       module29.setEnabled(false);
                                       module29.resetSettings();
                                    }
                                 } catch (Throwable e14) {
                                    e = e14;
                                    if (Collections.singletonList(inputStream).get(0) == null) {
                                       throw e14;
                                    }
                                    break label1396;
                                 }
                              }
                           }
                        }
                     }

                     label1346: {
                        try {
                           this.configName = s2;
                           boolean flag25 = this.loading;
                           if (!flag25) {
                              break label1346;
                           }
                        } catch (Throwable e15) {
                           e = e15;
                           if (Collections.singletonList(inputStream).get(0) == null) {
                              throw e15;
                           }
                           break label1396;
                        }

                        ConfigManager configManager = this;

                        try {
                           configManager.saveClickGuiLayout();
                        } catch (Throwable e16) {
                           e = e16;
                           if (Collections.singletonList(inputStream).get(0) == null) {
                              throw e16;
                           }
                           break label1396;
                        }
                     }

                     try {
                        boolean flag26 = true;
                        this.loading = flag26;
                     } catch (Throwable e17) {
                        e = e17;
                        if (Collections.singletonList(inputStream).get(0) == null) {
                           throw e17;
                        }
                        break label1396;
                     }

                     if (Collections.singletonList(inputStream).get(0) == null) {
                        return;
                     }
                     break label1395;
                  }

                  if (Collections.singletonList(inputStream).get(0) == null) {
                     return;
                  }
                  break label1395;
               }

               if (Collections.singletonList(inputStream).get(0) != null) {
                  inputStream.close();
               }

               return;
            }

            inputStream.close();
            throw e;
         }

         inputStream.close();
      }
   } catch (Throwable unreportedEx) { throw Sneaky.<RuntimeException>rethrow(unreportedEx); }
   }

   @Generated
   public void setLoading(boolean flag) {
      this.loading = flag;
   }

   public void saveGeneral() throws IOException {
      if (!Files.exists(Paths.get("GGBOY/General.json"), new LinkOption[0])) {
         new RuntimeException();
         Files.createFile(Paths.get("GGBOY/General.json"));
      }

      JSONObject jSONObject = new JSONObject();
      String configName = this.configName;
      jSONObject.put("Config", configName);
      JSONArray jSONArray = new JSONArray();
      GGBoyClient.friendManager.getList().forEach(jSONArray::add);
      jSONObject.put("Friends", jSONArray);
      JSONArray jSONArray2 = new JSONArray();
      GGBoyClient.macroManager.getMap().forEach((arg, arg2) -> jSONArray2.add(arg2 + ":" + arg));
      jSONObject.put("Macros", jSONArray2);
      OutputStreamWriter outputStreamWriter = new OutputStreamWriter(new FileOutputStream("GGBOY/General.json"), StandardCharsets.UTF_8);
      OutputStreamWriter outputStreamWriter2 = outputStreamWriter;
      JSONObject jSONObject2 = jSONObject;
      byte b = 1;

      try {
         Feature[] features = new Feature[b];
         features[0] = Feature.PrettyFormat;
         Feature[] features2 = features;
         outputStreamWriter2.write(jSONObject2.toJSONString(features2));
         outputStreamWriter.close();
      } catch (Throwable e) {
         if (Collections.singletonList(outputStreamWriter).get(0) != null) {
            outputStreamWriter.close();
         }

         throw e;
      }

      if (Collections.singletonList(outputStreamWriter).get(0) != null) {
         outputStreamWriter.close();
      }
   }

   public void saveConfigStrict(String s2) throws IOException {
      SoundFileUtils.recreateFile("GGBOY/Configs/" + s2 + ".json");
      JSONObject jSONObject = new JSONObject();
      jSONObject.put("Config", s2);
      JSONObject jSONObject2 = new JSONObject();
      Iterator iterator = GGBoyClient.moduleManager.getList().iterator();

      while (iterator.hasNext()) {
         Module module = (Module)iterator.next();
         JSONObject jSONObject3 = new JSONObject();
         jSONObject3.put("Status", module.isEnabled());
         JSONObject jSONObject4 = new JSONObject();

         for (Setting setting2 : (Iterable<Setting>) (module.getSettings())) {
            Objects.requireNonNull(setting2);
            int i;
            if ((i = settingTypeIndex(setting2)) == 0) {
               BooleanSetting booleanSetting = (BooleanSetting)setting2;
               Boolean value = booleanSetting.getValue();
               String s3 = booleanSetting.getId();
               jSONObject4.put(s3, value);
            } else if (i == 1) {
               NumberSetting numberSetting = (NumberSetting)setting2;
               if (!module.equals(GGBoyClient.moduleManager.getModule(MapPrinter.class))
                  && !module.equals(GGBoyClient.moduleManager.getModule(PalletBuilder.class))
                  && !module.equals(GGBoyClient.moduleManager.getModule(DirectFly.class))
                  && !module.equals(GGBoyClient.moduleManager.getModule(BaritoneHelper.class))) {
                  jSONObject4.put(numberSetting.getId(), numberSetting.getValue());
               } else {
                  jSONObject4.put(numberSetting.getId(), numberSetting.getDefaultValue());
               }
            } else if (i == 2) {
               ModeSetting modeSetting = (ModeSetting)setting2;
               jSONObject4.put(modeSetting.getId(), modeSetting.getValue());
            } else if (i == 3) {
               StringSetting stringSetting = (StringSetting)setting2;
               Class<AutoLogin> classValue = AutoLogin.class;
               if (!module.equals(GGBoyClient.moduleManager.getModule(classValue))) {
                  jSONObject4.put(stringSetting.getId(), stringSetting.getValue());
               } else {
                  jSONObject4.put(stringSetting.getId(), "");
               }
            } else if (i == 4) {
               BindSetting bindSetting = (BindSetting)setting2;
               jSONObject4.put(bindSetting.getId(), bindSetting.getKey());
            } else if (i == 5) {
               ColorSetting colorSetting = (ColorSetting)setting2;
               jSONObject4.put(
                  colorSetting.getId(),
                  colorSetting.getColorValue().getColor().getRed()
                     + ","
                     + colorSetting.getColorValue().getColor().getGreen()
                     + ","
                     + colorSetting.getColorValue().getColor().getBlue()
                     + ","
                     + colorSetting.getColorValue().getColor().getAlpha()
                     + ","
                     + colorSetting.isSyncWithClientColor()
                     + ","
                     + colorSetting.isRainbow()
               );
            } else if (i == 6) {
               RegistryListSetting registryListSetting = (RegistryListSetting)setting2;
               StringJoiner stringJoiner = new StringJoiner(",");

               for (String s4 : (Iterable<String>) (registryListSetting.getEntryIds())) {
                  stringJoiner.add(s4);
               }

               jSONObject4.put(registryListSetting.getId(), stringJoiner.toString());
            }
         }

         jSONObject3.put("Settings", jSONObject4);
         jSONObject2.put(module.getName(), jSONObject3);
      }

      jSONObject.put("Modules", jSONObject2);
      OutputStreamWriter outputStreamWriter = new OutputStreamWriter(new FileOutputStream("GGBOY/Configs/" + s2 + ".json"), StandardCharsets.UTF_8);
      OutputStreamWriter outputStreamWriter2 = outputStreamWriter;
      JSONObject jSONObject5 = jSONObject;
      byte b = 1;

      try {
         Feature[] features = new Feature[b];
         features[0] = Feature.PrettyFormat;
         outputStreamWriter2.write(jSONObject5.toJSONString(features));
         outputStreamWriter.close();
         this.configName = s2;
      } catch (Throwable e) {
         if (Collections.singletonList(outputStreamWriter).get(0) != null) {
            outputStreamWriter.close();
         }

         throw e;
      }

      if (Collections.singletonList(outputStreamWriter).get(0) != null) {
         outputStreamWriter.close();
      }
   }

   public void loadGeneral() throws IOException {
      if (SoundFileUtils.fileExists("GGBOY/General.json")) {
         String s2 = "GGBOY/General.json";
         byte b = 0;
         JSONObject jSONObject;

         try {
            String s3 = Files.readString(Paths.get(s2));
            jSONObject = JSON.parseObject(s3);
         } catch (IllegalStateException e) {
            GGBoyClient.LOGGER.error("Failed to load the client's General configuration!", (Throwable)e);
            GGBoyClient.chatManager.queueMessage("The General configuration has not been loaded properly. Read the stacktrace for more information.");
            return;
         }

         JSONObject jSONObject2 = jSONObject;
         if (jSONObject2 != null) {
            if (jSONObject2.containsKey("Config")) {
               this.configName = jSONObject2.get("Config").toString();
            }

            if (jSONObject2.containsKey("Friends")) {
               for (Object obj : jSONObject2.getJSONArray("Friends")) {
                  if (!GGBoyClient.friendManager.isFriend(obj.toString())) {
                     GGBoyClient.friendManager.addFriend(obj.toString());
                  }
               }
            }

            if (jSONObject2.containsKey("Macros")) {
               Iterator iterator = jSONObject2.getJSONArray("Macros").iterator();

               while (iterator.hasNext()) {
                  Object obj2 = iterator.next();
                  s2 = (String)obj2;

                  try {
                     String[] strings = s2.toString().split(":", 2);
                     if (strings.length > 1) {
                        int i = Integer.parseInt(strings[0]);
                        String s4 = strings[1];
                        GGBoyClient.macroManager.putMacro(s4, i);
                     }
                  } catch (NumberFormatException e2) {
                     GGBoyClient.LOGGER.error("Failed to load the " + obj2 + " macro!", (Throwable)e2);
                     GGBoyClient.chatManager.queueMessage("The " + obj2 + " macro has failed to load. Read the stacktrace for more information.");
                  }
               }
            }
         }
      }
   }

   public void saveClickGuiLayout() {
      if (GGBoyClient.clickGui != null) {
         int i = ((ClickGui)GGBoyClient.moduleManager.getModule(ClickGui.class)).width.getValue().intValue();
         int i2 = ((ClickGui)GGBoyClient.moduleManager.getModule(ClickGui.class)).height.getValue().intValue();
         ArrayList categoryPanels = GGBoyClient.clickGui.getCategoryPanels();
         Iterator iterator = categoryPanels.iterator();

         while (iterator.hasNext()) {
            Object obj = iterator.next();
            ((CategoryPanel)obj).setWidth(i);
            ArrayList guiWidgets = ((CategoryPanel)obj).getGuiWidgets();
            Iterator iterator2 = guiWidgets.iterator();

            while (iterator2.hasNext()) {
               Object obj2 = iterator2.next();
               ModuleButton moduleButton = (ModuleButton)obj2;

               for (GuiWidget guiWidget : (Iterable<GuiWidget>) (moduleButton.getGuiWidgets())) {
                  if (guiWidget instanceof ColorSettingWidget colorSettingWidget) {
                     colorSettingWidget.setPickerSize(Math.max(10, i - 16));
                  }
               }
            }
         }

         for (CategoryPanel categoryPanel : (Iterable<CategoryPanel>) (categoryPanels)) {
            categoryPanel.setHeaderHeight(i2);

            for (GuiWidget guiWidget2 : (Iterable<GuiWidget>) (categoryPanel.getGuiWidgets())) {
               guiWidget2.setHeight(i2);
               ModuleButton moduleButton2 = (ModuleButton)guiWidget2;
               ArrayList guiWidgets2 = moduleButton2.getGuiWidgets();
               Iterator iterator3 = guiWidgets2.iterator();

               while (iterator3.hasNext()) {
                  Object obj3 = iterator3.next();
                  ((GuiWidget)obj3).setHeight(i2);
               }
            }
         }
      }
   }

   @Generated
   public boolean isLoading() {
      return this.loading;
   }

   public void saveConfigWithMeta(String s2) throws IOException {
      SoundFileUtils.recreateFile("GGBOY/Configs/" + s2 + ".json");
      JSONObject jSONObject = new JSONObject();
      jSONObject.put("Config", s2);
      JSONObject jSONObject2 = new JSONObject();

      for (Module module : (Iterable<Module>) (GGBoyClient.moduleManager.getList())) {
         JSONObject jSONObject3 = new JSONObject();
         jSONObject3.put("Status", module.isEnabled());
         JSONObject jSONObject4 = new JSONObject();

         for (Setting setting2 : (Iterable<Setting>) (module.getSettings())) {
            Objects.requireNonNull(setting2);
            int i;
            if ((i = settingTypeIndex(setting2)) == 0) {
               BooleanSetting booleanSetting = (BooleanSetting)setting2;
               jSONObject4.put(booleanSetting.getId(), booleanSetting.getValue());
            } else if (i == 1) {
               NumberSetting numberSetting = (NumberSetting)setting2;
               Class<MapPrinter> classValue = MapPrinter.class;
               if (!module.equals(GGBoyClient.moduleManager.getModule(classValue))) {
                  Class<PalletBuilder> classValue2 = PalletBuilder.class;
                  if (!module.equals(GGBoyClient.moduleManager.getModule(classValue2))
                     && !module.equals(GGBoyClient.moduleManager.getModule(DirectFly.class))
                     && !module.equals(GGBoyClient.moduleManager.getModule(BaritoneHelper.class))) {
                     Number value = numberSetting.getValue();
                     String s3 = numberSetting.getId();
                     jSONObject4.put(s3, value);
                     continue;
                  }
               }

               jSONObject4.put(numberSetting.getId(), numberSetting.getDefaultValue());
            } else if (i == 2) {
               ModeSetting modeSetting = (ModeSetting)setting2;
               jSONObject4.put(modeSetting.getId(), modeSetting.getValue());
            } else if (i == 3) {
               StringSetting stringSetting = (StringSetting)setting2;
               if (!module.equals(GGBoyClient.moduleManager.getModule(AutoLogin.class))) {
                  jSONObject4.put(stringSetting.getId(), stringSetting.getValue());
               } else {
                  String s4 = stringSetting.getId();
                  jSONObject4.put(s4, "");
               }
            } else if (i == 4) {
               BindSetting bindSetting = (BindSetting)setting2;
               jSONObject4.put(bindSetting.getId(), bindSetting.getDefaultValue());
            } else if (i == 5) {
               ColorSetting colorSetting = (ColorSetting)setting2;
               jSONObject4.put(
                  colorSetting.getId(),
                  colorSetting.getColorValue().getColor().getRed()
                     + ","
                     + colorSetting.getColorValue().getColor().getGreen()
                     + ","
                     + colorSetting.getColorValue().getColor().getBlue()
                     + ","
                     + colorSetting.getColorValue().getColor().getAlpha()
                     + ","
                     + colorSetting.isSyncWithClientColor()
                     + ","
                     + colorSetting.isRainbow()
               );
            } else if (i == 6) {
               RegistryListSetting registryListSetting = (RegistryListSetting)setting2;
               StringJoiner stringJoiner = new StringJoiner(",");

               for (String s5 : (Iterable<String>) (registryListSetting.getEntryIds())) {
                  stringJoiner.add(s5);
               }

               jSONObject4.put(registryListSetting.getId(), stringJoiner.toString());
            }
         }

         jSONObject3.put("Settings", jSONObject4);
         String name = module.getName();
         jSONObject2.put(name, jSONObject3);
      }

      jSONObject.put("Modules", jSONObject2);
      OutputStreamWriter outputStreamWriter = new OutputStreamWriter(new FileOutputStream("GGBOY/Configs/" + s2 + ".json"), StandardCharsets.UTF_8);
      OutputStreamWriter outputStreamWriter2 = outputStreamWriter;
      JSONObject jSONObject5 = jSONObject;
      byte b = 1;

      try {
         Feature[] features = new Feature[b];
         features[0] = Feature.PrettyFormat;
         String s6 = jSONObject5.toJSONString(features);
         outputStreamWriter2.write(s6);
         outputStreamWriter.close();
         this.configName = s2;
      } catch (Throwable e) {
         if (Collections.singletonList(outputStreamWriter).get(0) != null) {
            outputStreamWriter.close();
         }

         throw e;
      }

      if (Collections.singletonList(outputStreamWriter).get(0) != null) {
         outputStreamWriter.close();
      }
   }

   @Generated
   public String getConfigName() {
      return this.configName;
   }

   public void loadWaypoints() throws IOException {
      if (SoundFileUtils.fileExists("GGBOY/Waypoints.json")) {
         String s2 = "GGBOY/Waypoints.json";
         byte b = 0;
         JSONObject jSONObject;

         try {
            String s3 = Files.readString(Paths.get(s2));
            jSONObject = JSON.parseObject(s3);
         } catch (IllegalStateException e) {
            GGBoyClient.LOGGER.error("Failed to load the client's Waypoint configuration!", (Throwable)e);
            GGBoyClient.chatManager.queueMessage("The Waypoint configuration has not been loaded properly. Read the stacktrace for more information.");
            return;
         }

         JSONObject jSONObject2 = jSONObject;
         if (jSONObject2 != null && jSONObject2.containsKey("Waypoints")) {
            for (Object obj : jSONObject2.getJSONArray("Waypoints")) {
               String[] strings = obj.toString().split(":");
               if (!GGBoyClient.waypointManager.hasWaypoint(strings[0])) {
                  GGBoyClient.waypointManager
                     .addWaypointWithContext(strings[0], new Vec3d(Integer.parseInt(strings[1]), Integer.parseInt(strings[2]), Integer.parseInt(strings[3])), strings[4], strings[5]);
               }
            }
         }
      }
   }

   public void saveAll() {
      String s2 = "GGBOY";

      try {
         SoundFileUtils.ensureDirectory(s2);
         SoundFileUtils.ensureDirectory("GGBOY/Configs");
         SoundFileUtils.ensureDirectory("GGBOY/Client");
         this.saveGeneral();
         this.saveWaypoints();
         String configName = this.configName;
         this.saveConfig(configName);
      } catch (IOException e) {
         GGBoyClient.LOGGER.error("Failed to save the client's configuration!", (Throwable)e);
      }
   }

   public void loadAll() {
      String s2 = "GGBOY";

      try {
         SoundFileUtils.ensureDirectory(s2);
         SoundFileUtils.ensureDirectory("GGBOY/Configs");
         SoundFileUtils.ensureDirectory("GGBOY/Client");
         this.loadGeneral();
         this.loadWaypoints();
         this.loadConfig(this.configName);
      } catch (IOException e) {
         GGBoyClient.LOGGER.error("Failed to load the client's configuration!", (Throwable)e);
         GGBoyClient.chatManager.queueMessage("The configuration has not been loaded properly. Read the stacktrace for more information.");
      }
   }

   public void resetDefaults() throws IOException {
   try {
      String s2;
      Iterator iterator;
      boolean flag;
      Iterator iterator2;
      boolean flag2;
      int i;
      this.saveConfig(this.configName);
      SoundFileUtils.recreateFile("GGBOY/Configs/defaults.json");
      JSONObject jSONObject = new JSONObject();
      jSONObject.put("Config", "defaults");
      JSONObject jSONObject2 = new JSONObject();

      for (Module module : (Iterable<Module>) (GGBoyClient.moduleManager.getList())) {
         JSONObject jSONObject3 = new JSONObject();
         jSONObject3.put("Status", 0);
         JSONObject jSONObject4 = new JSONObject();

         for (Setting setting2 : (Iterable<Setting>) (module.getSettings())) {
            Objects.requireNonNull(setting2);
            int i2;
            if ((i2 = settingTypeIndex(setting2)) != 0) {
               if (i2 != 1) {
                  if (i2 != 2) {
                     if (i2 != 3) {
                        if (i2 != 4) {
                           if (i2 != 5) {
                              if (i2 == 6) {
                                 RegistryListSetting registryListSetting = (RegistryListSetting)setting2;
                                 StringJoiner stringJoiner = new StringJoiner(",");
                                 jSONObject4.put(registryListSetting.getId(), stringJoiner.toString());
                              }
                           } else {
                              ColorSetting colorSetting = (ColorSetting)setting2;
                              jSONObject4.put(
                                 colorSetting.getId(),
                                 colorSetting.getDefaultColorValue().getColor().getRed()
                                    + ","
                                    + colorSetting.getDefaultColorValue().getColor().getGreen()
                                    + ","
                                    + colorSetting.getDefaultColorValue().getColor().getBlue()
                                    + ","
                                    + colorSetting.getDefaultColorValue().getColor().getAlpha()
                                    + ","
                                    + colorSetting.isSyncWithClientColor()
                                    + ","
                                    + colorSetting.isRainbow()
                              );
                           }
                        } else {
                           BindSetting bindSetting = (BindSetting)setting2;
                           jSONObject4.put(bindSetting.getId(), bindSetting.getDefaultValue());
                        }
                     } else {
                        StringSetting stringSetting = (StringSetting)setting2;
                        jSONObject4.put(stringSetting.getId(), stringSetting.getDefaultValue());
                     }
                  } else {
                     ModeSetting modeSetting = (ModeSetting)setting2;
                     String defaultValue = modeSetting.getDefaultValue();
                     String s3 = modeSetting.getId();
                     jSONObject4.put(s3, defaultValue);
                  }
               } else {
                  NumberSetting numberSetting = (NumberSetting)setting2;
                  jSONObject4.put(numberSetting.getId(), numberSetting.getDefaultValue());
               }
            } else {
               BooleanSetting booleanSetting = (BooleanSetting)setting2;
               jSONObject4.put(booleanSetting.getId(), booleanSetting.getDefaultValue());
            }
         }

         jSONObject3.put("Settings", jSONObject4);
         String name = module.getName();
         jSONObject2.put(name, jSONObject3);
      }

      jSONObject.put("Modules", jSONObject2);
      OutputStreamWriter outputStreamWriter = new OutputStreamWriter(new FileOutputStream("GGBOY/Configs/defaults.json"), StandardCharsets.UTF_8);
      OutputStreamWriter outputStreamWriter2 = outputStreamWriter;
      JSONObject jSONObject5 = jSONObject;
      byte b = 1;

      label260: {
         Throwable e;
         label232: {
            try {
               Feature[] features = new Feature[b];
               long l = 0L;
               features[0] = Feature.PrettyFormat;
               Feature[] features2 = features;
               s2 = jSONObject5.toJSONString(features2);
            } catch (Throwable e2) {
               e = e2;
               if (Collections.singletonList(outputStreamWriter).get(0) == null) {
                  throw e2;
               }
               break label232;
            }

            try {
               String s4 = s2;
               outputStreamWriter2.write(s4);
               outputStreamWriter.close();
            } catch (Throwable e3) {
               e = e3;
               if (Collections.singletonList(outputStreamWriter).get(0) == null) {
                  throw e3;
               }
               break label232;
            }

            try {
               this.configName = "defaults";
               iterator = GGBoyClient.moduleManager.getList().iterator();
            } catch (Throwable e4) {
               e = e4;
               if (Collections.singletonList(outputStreamWriter).get(0) == null) {
                  throw e4;
               }
               break label232;
            }

            Iterator iterator3 = iterator;

            outerLoop3:
            while (true) {
               Iterator iterator4 = iterator3;

               try {
                  flag = iterator4.hasNext();
               } catch (Throwable e5) {
                  e = e5;
                  if (Collections.singletonList(outputStreamWriter).get(0) == null) {
                     throw e5;
                  }
                  break;
               }

               if (!flag) {
                  ConfigManager configManager = this;

                  try {
                     configManager.saveClickGuiLayout();
                     break label260;
                  } catch (Throwable e6) {
                     e = e6;
                     if (Collections.singletonList(outputStreamWriter).get(0) == null) {
                        throw e6;
                     }
                     break;
                  }
               }

               Iterator iterator5 = iterator3;

               try {
                  outputStreamWriter2 = (OutputStreamWriter)iterator5.next();
               } catch (Throwable e7) {
                  e = e7;
                  if (Collections.singletonList(outputStreamWriter).get(0) == null) {
                     throw e7;
                  }
                  break;
               }

               Module module2 = (Module)(Object)outputStreamWriter2;
               if (!(module2 instanceof Font) && !(module2 instanceof Menu)) {
                  Module module3 = module2;
                  boolean flag3 = false;

                  try {
                     module3.setEnabled(flag3);
                  } catch (Throwable e8) {
                     e = e8;
                     if (Collections.singletonList(outputStreamWriter).get(0) == null) {
                        throw e8;
                     }
                     break;
                  }
               } else {
                  Module module4 = module2;
                  boolean flag4 = true;

                  try {
                     module4.setEnabled(flag4);
                  } catch (Throwable e9) {
                     e = e9;
                     if (Collections.singletonList(outputStreamWriter).get(0) == null) {
                        throw e9;
                     }
                     break;
                  }
               }

               Module module5 = module2;

               try {
                  iterator2 = module5.getSettings().iterator();
               } catch (Throwable e10) {
                  e = e10;
                  if (Collections.singletonList(outputStreamWriter).get(0) == null) {
                     throw e10;
                  }
                  break;
               }

               Iterator iterator6 = iterator2;

               while (true) {
                  Iterator iterator7 = iterator6;

                  try {
                     flag2 = iterator7.hasNext();
                  } catch (Throwable e11) {
                     e = e11;
                     if (Collections.singletonList(outputStreamWriter).get(0) == null) {
                        throw e11;
                     }
                     break outerLoop3;
                  }

                  if (!flag2) {
                     break;
                  }

                  Iterator iterator8 = iterator6;

                  Setting setting3;
                  try {
                     Setting setting4 = (Setting)iterator8.next();
                     Objects.requireNonNull(setting4);
                     setting3 = setting4;
                     i = settingTypeIndex(setting4);
                  } catch (Throwable e12) {
                     e = e12;
                     if (Collections.singletonList(outputStreamWriter).get(0) == null) {
                        throw e12;
                     }
                     break outerLoop3;
                  }

                  int i3 = i;
                  if (i != 0) {
                     if (i3 != 1) {
                        if (i3 != 2) {
                           if (i3 != 3) {
                              if (i3 != 4) {
                                 if (i3 != 5) {
                                    if (i3 == 6) {
                                       RegistryListSetting registryListSetting2 = (RegistryListSetting)setting3;
                                       RegistryListSetting registryListSetting3 = registryListSetting2;

                                       try {
                                          registryListSetting3.clear();
                                       } catch (Throwable e13) {
                                          e = e13;
                                          if (Collections.singletonList(outputStreamWriter).get(0) == null) {
                                             throw e13;
                                          }
                                          break outerLoop3;
                                       }
                                    }
                                 } else {
                                    ColorSetting colorSetting2 = (ColorSetting)setting3;
                                    ColorSetting colorSetting3 = colorSetting2;

                                    try {
                                       colorSetting3.reset();
                                    } catch (Throwable e14) {
                                       e = e14;
                                       if (Collections.singletonList(outputStreamWriter).get(0) == null) {
                                          throw e14;
                                       }
                                       break outerLoop3;
                                    }
                                 }
                              } else {
                                 BindSetting bindSetting2 = (BindSetting)setting3;
                                 BindSetting bindSetting3 = bindSetting2;
                                 BindSetting bindSetting4 = bindSetting2;

                                 try {
                                    bindSetting3.setKey(bindSetting4.getDefaultValue());
                                 } catch (Throwable e15) {
                                    e = e15;
                                    if (Collections.singletonList(outputStreamWriter).get(0) == null) {
                                       throw e15;
                                    }
                                    break outerLoop3;
                                 }
                              }
                           } else {
                              StringSetting stringSetting2 = (StringSetting)setting3;
                              StringSetting stringSetting3 = stringSetting2;
                              StringSetting stringSetting4 = stringSetting2;

                              try {
                                 stringSetting3.setValue(stringSetting4.getDefaultValue());
                              } catch (Throwable e16) {
                                 e = e16;
                                 if (Collections.singletonList(outputStreamWriter).get(0) == null) {
                                    throw e16;
                                 }
                                 break outerLoop3;
                              }
                           }
                        } else {
                           ModeSetting modeSetting2 = (ModeSetting)setting3;
                           ModeSetting modeSetting3 = modeSetting2;
                           ModeSetting modeSetting4 = modeSetting2;

                           try {
                              modeSetting3.setValue(modeSetting4.getDefaultValue());
                           } catch (Throwable e17) {
                              e = e17;
                              if (Collections.singletonList(outputStreamWriter).get(0) == null) {
                                 throw e17;
                              }
                              break outerLoop3;
                           }
                        }
                     } else {
                        NumberSetting numberSetting2 = (NumberSetting)setting3;
                        NumberSetting numberSetting3 = numberSetting2;
                        NumberSetting numberSetting4 = numberSetting2;

                        try {
                           numberSetting3.setValue(numberSetting4.getDefaultValue());
                        } catch (Throwable e18) {
                           e = e18;
                           if (Collections.singletonList(outputStreamWriter).get(0) == null) {
                              throw e18;
                           }
                           break outerLoop3;
                        }
                     }
                  } else {
                     BooleanSetting booleanSetting2 = (BooleanSetting)setting3;
                     BooleanSetting booleanSetting3 = booleanSetting2;
                     BooleanSetting booleanSetting4 = booleanSetting2;

                     try {
                        booleanSetting3.setValue(booleanSetting4.getDefaultValue());
                     } catch (Throwable e19) {
                        e = e19;
                        if (Collections.singletonList(outputStreamWriter).get(0) == null) {
                           throw e19;
                        }
                        break outerLoop3;
                     }
                  }
               }
            }
         }

         outputStreamWriter.close();
         throw e;
      }

      if (Collections.singletonList(outputStreamWriter).get(0) != null) {
         outputStreamWriter.close();
      }
   } catch (Throwable unreportedEx) { throw Sneaky.<RuntimeException>rethrow(unreportedEx); }
   }

   @Generated
   public void setConfigName(String s2) {
      this.configName = s2;
   }

   public void saveWaypoints() throws IOException {
      if (!Files.exists(Paths.get("GGBOY/Waypoints.json"), new LinkOption[0])) {
         Files.createFile(Paths.get("GGBOY/Waypoints.json"));
      }

      JSONObject jSONObject = new JSONObject();
      JSONArray jSONArray = new JSONArray();

      for (Waypoint waypoint : (Iterable<Waypoint>) (GGBoyClient.waypointManager.getWaypoints())) {
         JSONArray jSONArray2 = jSONArray;
         String s2 = waypoint.getName()
            + ":"
            + (int)waypoint.getVec().x
            + ":"
            + (int)waypoint.getVec().y
            + ":"
            + (int)waypoint.getVec().z
            + ":"
            + waypoint.getDimension()
            + ":"
            + waypoint.getServerAddress();

         try {
            jSONArray2.add(s2);
         } catch (RuntimeException e) {
         }
      }

      jSONObject.put("Waypoints", jSONArray);
      OutputStreamWriter outputStreamWriter = new OutputStreamWriter(new FileOutputStream("GGBOY/Waypoints.json"), StandardCharsets.UTF_8);
      OutputStreamWriter outputStreamWriter2 = outputStreamWriter;
      JSONObject jSONObject2 = jSONObject;
      byte b = 1;

      try {
         Feature[] features = new Feature[b];
         long l = 0L;
         features[0] = Feature.PrettyFormat;
         outputStreamWriter2.write(jSONObject2.toJSONString(features));
         outputStreamWriter.close();
      } catch (Throwable e2) {
         if (Collections.singletonList(outputStreamWriter).get(0) != null) {
            outputStreamWriter.close();
         }

         throw e2;
      }

      if (Collections.singletonList(outputStreamWriter).get(0) != null) {
         outputStreamWriter.close();
      }
   }

   private static int settingTypeIndex(Object setting) {
      if (setting instanceof BooleanSetting) return 0;
      if (setting instanceof NumberSetting) return 1;
      if (setting instanceof ModeSetting) return 2;
      if (setting instanceof StringSetting) return 3;
      if (setting instanceof BindSetting) return 4;
      if (setting instanceof ColorSetting) return 5;
      if (setting instanceof RegistryListSetting) return 6;
      return -1;
   }
}
