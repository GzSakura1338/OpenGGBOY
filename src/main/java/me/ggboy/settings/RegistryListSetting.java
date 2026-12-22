package me.ggboy.settings;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import lombok.Generated;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
public class RegistryListSetting extends Setting {
   private final RegistryKind registryKind;
   private final Set entries = new HashSet();
   public boolean whitelist = false;

   @Generated
   public Set getEntries() {
      return this.entries;
   }

   public void addEntry(Object obj) {
      this.entries.add(obj);
   }

   @Generated
   public RegistryKind getRegistryKind() {
      return this.registryKind;
   }

   public RegistryListSetting(String s, String s2, SettingVisibility settingVisibility, RegistryKind registryKind) {
      super(s, s, s2, settingVisibility);
      this.registryKind = registryKind;
   }

   public void clear() {
      this.entries.clear();
   }

   public List getEntryIds() {
      return this.entries.stream().map(arg -> {
         if (arg instanceof Item item) {
            return Registries.ITEM.getId(item).toString();
         } else {
            return arg instanceof Block arg2 ? Registries.BLOCK.getId(arg2).toString() : null;
         }
      }).toList();
   }

   public RegistryListSetting(String s, String s2, String s3, SettingVisibility settingVisibility, RegistryKind registryKind) {
      super(s, s2, s3, settingVisibility);
      this.registryKind = registryKind;
   }

   public RegistryListSetting(String s, String s2, RegistryKind registryKind) {
      super(s, s, s2, new SettingVisibility());
      this.registryKind = registryKind;
   }

   public RegistryListSetting(String s, String s2, String s3, RegistryKind registryKind) {
      super(s, s2, s3, new SettingVisibility());
      this.registryKind = registryKind;
   }

   public RegistryListSetting setWhitelist(boolean flag) {
      this.whitelist = flag;
      return this;
   }

   public void removeEntry(Object obj) {
      this.entries.remove(obj);
   }

   public boolean contains(Object obj) {
      return this.entries.contains(obj);
   }

   @Generated
   public boolean isWhitelist() {
      return this.whitelist;
   }
}
