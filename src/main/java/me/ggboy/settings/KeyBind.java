package me.ggboy.settings;

import java.util.Objects;
import me.ggboy.api.Copyable;
import me.ggboy.api.NbtSerializable;
import me.ggboy.utils.player.InputUtils;
import me.ggboy.utils.player.NameUtils;
import net.minecraft.nbt.NbtCompound;
public class KeyBind implements NbtSerializable, Copyable {
   private boolean isKey;
   private int value;
   private int modifiers;

   @Override
   public Copyable copy() {
      return this.copyKeyBind();
   }

   @Override
   public NbtCompound toTag() {
      NbtCompound nbtCompound = new NbtCompound();
      nbtCompound.putBoolean("isKey", this.isKey);
      nbtCompound.putInt("value", this.value);
      nbtCompound.putInt("modifiers", this.modifiers);
      return nbtCompound;
   }

   public KeyBind copyKeyBind() {
      return new KeyBind(this.isKey, this.value, this.modifiers);
   }

   @Override
   public Copyable copyFrom(Copyable copyable) {
      return this.setFrom((KeyBind)copyable);
   }

   public boolean isKey() {
      return this.isKey;
   }

   public boolean isValidBind(boolean flag, int i, int i2, boolean flag2) {
      if (flag) {
         return i2 != 0 && this.isModifierKey(i) ? false : i != -1 && i != 256;
      } else {
         return flag2 ? true : i != 0 && i != 1;
      }
   }

   public boolean matches(boolean flag, int i, int i2) {
      if (!this.isSet() || this.isKey != flag) {
         return false;
      } else {
         return !this.hasModifiers() ? this.value == i : this.value == i && this.modifiers == i2;
      }
   }

   public boolean equals(Object obj) {
      if (this == obj) {
         return true;
      } else if (obj != null && this.getClass() == obj.getClass()) {
         KeyBind keyBind = (KeyBind)obj;
         return this.isKey == keyBind.isKey && this.value == keyBind.value && this.modifiers == keyBind.modifiers;
      } else {
         return false;
      }
   }

   private KeyBind(boolean flag, int i, int i2) {
      this.set(flag, i, i2);
   }

   public static KeyBind createDefault() {
      return new KeyBind(true, -1, 0);
   }

   public boolean isPressed() {
      return this.isKey ? this.areModifiersPressed() && InputUtils.isKeyPressed(this.value) : InputUtils.isMousePressed(this.value);
   }

   public KeyBind fromTagKeyBind(NbtCompound nbtCompound) {
      this.isKey = nbtCompound.getBoolean("isKey");
      this.value = nbtCompound.getInt("value");
      this.modifiers = nbtCompound.getInt("modifiers");
      return this;
   }

   public KeyBind setFrom(KeyBind keyBind) {
      this.isKey = keyBind.isKey;
      this.value = keyBind.value;
      this.modifiers = keyBind.modifiers;
      return this;
   }

   public int hashCode() {
      return Objects.hash(this.isKey, this.value, this.modifiers);
   }

   private boolean areModifiersPressed() {
      if (!this.hasModifiers()) {
         return true;
      } else if (!this.isAnyKeyDown(2, 341, 345)) {
         return false;
      } else if (!this.isAnyKeyDown(8, 343, 347)) {
         return false;
      } else {
         return !this.isAnyKeyDown(4, 342, 346) ? false : this.isAnyKeyDown(1, 340, 344);
      }
   }

   public String toString() {
      if (!this.isSet()) {
         return "None";
      } else if (!this.isKey) {
         return NameUtils.getMouseButtonName(this.value);
      } else if (this.modifiers == 0) {
         return NameUtils.getKeyName(this.value);
      } else {
         StringBuilder sb = new StringBuilder();
         if ((this.modifiers & 2) != 0) {
            sb.append("Ctrl + ");
         }

         if ((this.modifiers & 8) != 0) {
            sb.append("Cmd + ");
         }

         if ((this.modifiers & 4) != 0) {
            sb.append("Alt + ");
         }

         if ((this.modifiers & 1) != 0) {
            sb.append("Shift + ");
         }

         if ((this.modifiers & 16) != 0) {
            sb.append("Caps Lock + ");
         }

         if ((this.modifiers & 32) != 0) {
            sb.append("Num Lock + ");
         }

         sb.append(NameUtils.getKeyName(this.value));
         return sb.toString();
      }
   }

   public boolean isSet() {
      return this.value != -1;
   }

   public void set(boolean flag, int i, int i2) {
      this.isKey = flag;
      this.value = i;
      this.modifiers = i2;
   }

   public static KeyBind fromKey(int i) {
      return new KeyBind(true, i, 0);
   }

   public boolean hasModifiers() {
      return this.isKey && this.modifiers != 0;
   }

   public int getValue() {
      return this.value;
   }

   private boolean isModifierKey(int i) {
      return i >= 340 && i <= 347;
   }

   private boolean isAnyKeyDown(int i, int... value) {
      if ((this.modifiers & i) == 0) {
         return true;
      } else {
         for (int i2 : value) {
            if (InputUtils.isKeyPressed(i2)) {
               return true;
            }
         }

         return false;
      }
   }

   public static KeyBind fromMouse(int i) {
      return new KeyBind(false, i, 0);
   }

   public void clear() {
      this.set(true, -1, 0);
   }

   @Override
   public Object fromTag(NbtCompound nbtCompound) {
      return this.fromTagKeyBind(nbtCompound);
   }

   public static KeyBind fromKeyAndModifiers(int i, int i2) {
      return new KeyBind(true, i, i2);
   }

   public boolean isValidInput(boolean flag, int i, int i2) {
      if (flag) {
         return i2 != 0 && this.isModifierKey(i) ? false : i != -1 && i != 256;
      } else {
         return i != 0 && i != 1;
      }
   }
}
