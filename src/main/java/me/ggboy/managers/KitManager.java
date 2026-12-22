package me.ggboy.managers;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import me.ggboy.GGBoyClient;
import me.ggboy.api.MinecraftAccess;
import me.ggboy.commands.args.KitNameArgumentType;
import me.ggboy.utils.misc.SoundFileUtils;
import me.ggboy.utils.player.InventoryUtils;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
public class KitManager implements MinecraftAccess {
   public static HashMap<String, Integer> map = new HashMap<>();
   public String kitDirectory = "GGBOY/Kits";

   public void loadActiveKit() {
      File file = new File(this.kitDirectory);
      String s = "";

      for (File file2 : file.listFiles()) {
         if (file2.isFile() && file2.getName().endsWith("-active.json")) {
            s = file2.getName().substring(0, file2.getName().lastIndexOf("-active.json"));
            break;
         }
      }

      if (map.isEmpty()) {
         GGBoyClient.chatManager.addMessage("===========当前Kit:" + s + "=========");
         GGBoyClient.chatManager.addMessage("[]");
         GGBoyClient.chatManager.addMessage("==========================");
      } else {
         Set keySet = map.keySet();
         GGBoyClient.chatManager.addMessage("===========当前Kit:" + s + "==========");

         for (String s2 : (Iterable<String>) (keySet)) {
            GGBoyClient.chatManager.addMessage(s2 + ": " + map.get(s2));
         }

         GGBoyClient.chatManager.addMessage("===========================");
      }
   }

   public HashMap parseCounts(JsonObject jsonObject) {
      Set keySet = jsonObject.keySet();
      HashMap map2 = new HashMap();

      for (String s : (Iterable<String>) (keySet)) {
         map2.put(s, jsonObject.get(s).getAsInt());
      }

      return map2;
   }

   public KitManager() {
      GGBoyClient.EVENT_BUS.subscribe(this);
      GGBoyClient.LOGGER.info("KitManager   -------start loading");
      this.reloadKits();
      GGBoyClient.LOGGER.info("KitManager   -------loaded");
   }

   public void deleteKit(String s) {
      File file = new File(this.kitDirectory + "/" + s + ".json");
      if (file.exists()) {
         file.delete();
         GGBoyClient.chatManager.addMessage("已删除kit:" + s);
      }

      File file2 = new File(this.kitDirectory + "/" + s + "-active.json");
      if (file2.exists()) {
         file2.delete();
         map.clear();
         GGBoyClient.chatManager.addMessage("已删除kit:" + s);
      }

      KitNameArgumentType.refreshKitNames();
   }

   public void saveKit(String s) {
      if (mc.player != null && mc.world != null && !s.equals("") && s != null) {
         HashMap map2;
         label118: {
            int i;
            Item item;
            ItemStack stack;
            label117: {
               
                  File file = new File(this.kitDirectory);
                  File[] listFiles = file.listFiles();
                  int i2 = listFiles.length;
                  int i3 = i2;

                  for (int i4 = 0; i4 < i3; i4++) {
                     File file2 = listFiles[i4];
                     boolean flag = file2.isFile();
                     if (flag && file2.getName().endsWith("-active.json")) {
                        String s2 = file2.getName().substring(0, file2.getName().lastIndexOf("-active.json")) + ".json";
                        flag = file2.renameTo(new File(this.kitDirectory + "/" + s2));
                     }
                  }

                  File file3 = new File(this.kitDirectory + "/" + s + ".json");
                  if (file3.exists()) {
                     file3.delete();
                  }

                  map2 = new HashMap();
                  i = 0;
                  stack = mc.player.getInventory().getStack(i);
                  item = stack.getItem();
                  Item AIR = Items.AIR;
                  if (item != AIR) {
                     break label117;
                  }

                  i++;
               

               while (true) {
                  Item item2;
                  Item item3;
                  
                     stack = mc.player.getInventory().getStack(i);
                     item = stack.getItem();
                     item3 = Items.AIR;
                     item2 = item;
                  

                  if (item2 != item3) {
                     break;
                  }

                  if (++i >= 36) {
                     break label118;
                  }
               }
            }

            
               outerLoop:
               while (true) {
                  String s3;
                  label129: {
                     s3 = item.getName().getString();
                     if (item != Items.POTION) {
                        Item SPLASH_POTION = Items.SPLASH_POTION;
                        if (item != SPLASH_POTION && item != Items.LINGERING_POTION) {
                           break label129;
                        }
                     }

                     List list = InventoryUtils.getPotionEffects(stack);
                     if (list.size() > 0) {
                        Iterator iterator = list.iterator();
                        Iterator iterator2 = iterator;

                        while (true) {
                           boolean flag2 = iterator2.hasNext();
                           if (!flag2) {
                              break;
                           }

                           StatusEffectInstance statusEffectInstance = (StatusEffectInstance)iterator2.next();
                           String s4 = s3 + "-" + statusEffectInstance.getEffectType().value().getName().getString() + "-" + (statusEffectInstance.getAmplifier() + 1);
                           s3 = s4;
                        }
                     }
                  }

                  boolean flag3 = map2.containsKey(s3);
                  if (flag3) {
                     map2.put(s3, (Integer)map2.get(s3) + stack.getCount());
                  } else {
                     Object obj = map2.put(s3, stack.getCount());
                  }

                  Item item4;
                  do {
                     if (++i >= 36) {
                        break outerLoop;
                     }

                     stack = mc.player.getInventory().getStack(i);
                     item = stack.getItem();
                     item4 = Items.AIR;
                  } while (item == item4);
               }
            
         }

         try {
            boolean flag4 = mc.player.getOffHandStack().isEmpty();
            if (!flag4) {
               ItemStack offHandStack = mc.player.getOffHandStack();
               Item item5 = offHandStack.getItem();
               String string = item5.getName().getString();
               Item POTION = Items.POTION;
               if (item5 == POTION || item5 == Items.SPLASH_POTION || item5 == Items.LINGERING_POTION) {
                  List list2 = InventoryUtils.getPotionEffects(offHandStack);
                  if (list2.size() > 0) {
                     Iterator iterator3 = list2.iterator();

                     while (true) {
                        flag4 = iterator3.hasNext();
                        if (!flag4) {
                           break;
                        }

                        StatusEffectInstance statusEffectInstance2 = (StatusEffectInstance)iterator3.next();
                        String s5 = string + "-" + statusEffectInstance2.getEffectType().value().getName().getString() + "-" + (statusEffectInstance2.getAmplifier() + 1);
                        string = s5;
                     }
                  }
               }

               if (map2.containsKey(string)) {
                  map2.put(string, (Integer)map2.get(string) + offHandStack.getCount());
               } else {
                  map2.put(string, offHandStack.getCount());
               }
            }

            FileWriter fileWriter = new FileWriter(this.kitDirectory + "\\" + s + "-active.json");
            String s6 = new GsonBuilder().setPrettyPrinting().create().toJson(JsonParser.parseString(map2.toString()));
            fileWriter.write(s6);
            fileWriter.close();
            map = map2;
            KitNameArgumentType.refreshKitNames();
            GGBoyClient.chatManager.addMessage("Kit保存成功!当前kit:" + s);
         } catch (IOException e) {
            throw new RuntimeException(e);
         }
      }
   }

   public void reloadKits() {
      KitManager kitManager = this;

      File[] files;
      int i;
      int i2;
      try {
         if (!SoundFileUtils.fileExists(kitManager.kitDirectory)) {
            SoundFileUtils.ensureDirectory(this.kitDirectory);
            GGBoyClient.LOGGER.info("KitManager   -------create kits folder");
            return;
         }

         File file = new File(this.kitDirectory);
         files = file.listFiles();
         i2 = files.length;
         i = 0;
      } catch (IOException e) {
         GGBoyClient.LOGGER.error("KitManager: kit信息初始化失败！！");
         e.printStackTrace();
         return;
      }

      while (true) {
         try {
            if (i >= i2) {
               break;
            }

            File file2 = files[i];
            if (file2.isFile() && file2.getName().endsWith("-active.json")) {
               InputStream inputStream = Files.newInputStream(file2.toPath());
               JsonElement jsonElement = JsonParser.parseReader(new InputStreamReader(inputStream));
               if (jsonElement != null && !jsonElement.isJsonNull()) {
                  map = this.parseCounts(jsonElement.getAsJsonObject());
                  GGBoyClient.LOGGER.info("KitManager   -------load kit " + file2.getName());
                  return;
               }

               return;
            }
         } catch (IOException e2) {
            GGBoyClient.LOGGER.error("KitManager: kit信息初始化失败！！");
            e2.printStackTrace();
            break;
         }

         i++;
      }
   }

   public void loadKit(String s) {
      if (mc.player != null && mc.world != null && !Objects.equals("", s) && s != null) {
         int i;
         int i2;
         File[] files;
         
            File file = new File(this.kitDirectory);

            for (File file2 : file.listFiles()) {
               if (file2.isFile() && file2.getName().endsWith("-active.json")) {
                  String s2 = file2.getName().substring(0, file2.getName().lastIndexOf("-active.json")) + ".json";
                  file2.renameTo(new File(this.kitDirectory + "/" + s2));
               }
            }

            files = file.listFiles();
            i2 = files.length;
            i = 0;
         

         while (true) {
            try {
               if (i >= i2) {
                  break;
               }

               File file3 = files[i];
               if (file3.isFile()) {
                  String name = file3.getName();
                  if (Objects.equals((s + ".json"), name)) {
                     String s3 = "";
                     FileReader fileReader = new FileReader(file3);
                     BufferedReader bufferedReader = new BufferedReader(fileReader);

                     String s4;
                     while ((s4 = bufferedReader.readLine()) != null) {
                        s3 = s3 + s4;
                     }

                     bufferedReader.close();
                     fileReader.close();
                     JsonObject asJsonObject = JsonParser.parseString(s3).getAsJsonObject();
                     if (asJsonObject != null && !asJsonObject.isJsonNull()) {
                        map = this.parseCounts(asJsonObject);
                        File file4 = new File(this.kitDirectory + "/" + s + "-active.json");
                        file3.renameTo(file4);
                        GGBoyClient.chatManager.addMessage("当前kit设定为：" + s);
                        KitNameArgumentType.refreshKitNames();
                        return;
                     }

                     return;
                  }
               }
            } catch (IOException e) {
               e.printStackTrace();
               GGBoyClient.chatManager.addMessage("Kit加载失败！");
               break;
            }

            i++;
         }
      }
   }
}
