package me.ggboy.managers;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import lombok.Generated;
import me.ggboy.GGBoyClient;
import me.ggboy.modules.core.Friend;
public class FriendManager {
   private final ArrayList<String> list = new ArrayList<>();
   public static List<String> builtinFriends = Arrays.asList("GOMOG114", "ggboy");

   public void addFriend(String s) {
      if (!this.isFriend(s)) {
         this.list.add(s);
      }
   }

   public void removeFriendNotify(String s) {
      Class<Friend> classValue = Friend.class;
      ((Friend)GGBoyClient.moduleManager.getModule(classValue)).sendFriendMessage(s);
   }

   public Color getFriendColorWithAlpha(int i) {
      return new Color(85, 255, 255, i);
   }

   public void removeFriend(String s) {
      this.list.removeIf(s::equalsIgnoreCase);
   }

   public boolean isFriend(String s) {
      for (String s2 : builtinFriends) {
         if (Objects.equals(s2.toLowerCase().toUpperCase(), s.toUpperCase())) {
            return true;
         }
      }

      return this.isFriendlyFireAllowed() ? false : this.list.stream().anyMatch(s::equalsIgnoreCase);
   }

   public boolean isFriendlyFireAllowed() {
      return ((Friend)GGBoyClient.moduleManager.getModule(Friend.class)).friendlyFire.getValue();
   }

   @Generated
   public ArrayList getList() {
      return this.list;
   }

   public Color getFriendColor() {
      return this.getFriendColorWithAlpha(255);
   }

   public void clearFriends() {
      this.list.clear();
   }
}
