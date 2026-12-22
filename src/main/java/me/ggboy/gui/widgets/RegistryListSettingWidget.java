package me.ggboy.gui.widgets;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Map.Entry;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import me.ggboy.GGBoyClient;
import me.ggboy.gui.CategoryPanel;
import me.ggboy.gui.ClickGuiScreen;
import me.ggboy.render.Render2DUtils;
import me.ggboy.render.color.NamedColor;
import me.ggboy.settings.RegistryKind;
import me.ggboy.settings.RegistryListSetting;
import me.ggboy.utils.math.IntPair;
import me.ggboy.utils.misc.RegistryUtils;
import net.minecraft.block.Block;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.InputUtil;
import net.minecraft.item.Item;
import net.minecraft.registry.DefaultedRegistry;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKey;
import net.minecraft.util.Formatting;
import org.apache.commons.lang3.StringUtils;
public class RegistryListSettingWidget extends GuiWidget {
   private final RegistryListSetting registryListSetting;
   private boolean expanded = false;
   private String searchText = "";
   private boolean showingSelected = false;
   private boolean searchFocused = false;
   private int cursorPos = 0;
   private String lastSearchText = "";
   private boolean draggingScrollbar = false;
   private int dragStartY = 0;
   private float dragStartScroll = 0.0F;
   private final List<String> list;
   private List<String> filteredEntries = new ArrayList<>();
   private final int visibleRows = 6;
   private float scrollOffset = 0.0F;
   private float targetScrollOffset = 0.0F;
   private final int headerHeight = 12;
   private final int rowHeight = 12;
   private final int itemPadding = 2;
   private final int scrollbarWidth = 5;
   private final int maxSearchLength = 15;

   private List mergeIntervals(Object obj) {
      if (((List)obj).isEmpty()) {
         return (List)obj;
      } else {
         ((List)obj).sort(Comparator.comparingInt(arg -> ((IntPair) arg).start));
         ArrayList list = new ArrayList();
         IntPair first = (IntPair)((List)obj).getFirst();

         for (int i2 = 1; i2 < ((List)obj).size(); i2++) {
            IntPair intPair = (IntPair)((List)obj).get(i2);
            if (intPair.start <= first.end) {
               first.end = Math.max(first.end, intPair.end);
            } else {
               list.add(first);
               first = intPair;
            }
         }

         list.add(first);
         return list;
      }
   }

   @Override
   public int getHeight() {
      int i2 = this.getPanel().getHeaderHeight();
      return !this.expanded ? i2 : i2 + 12 + 72;
   }

   @Override
   public boolean isMouseOver(double d, double d2) {
      return this.getX() + this.getPadding() <= d
         && this.getY() <= d2
         && this.getX() + this.getWidth() - this.getPadding() > d
         && this.getY() + this.getPanel().getHeaderHeight() > d2;
   }

   private boolean isMouseInListArea(double d, double d2) {
      int i2 = this.getY() + this.getPanel().getHeaderHeight();
      return d >= this.getX() + this.getPadding() + 1 + 2
         && d <= this.getX() + this.getWidth() - this.getPadding() - 1
         && d2 >= i2
         && d2 <= i2 + 84;
   }

   private List highlightMatches(Object obj, String[] strings, Object obj2, Object obj3) {
      if (strings.length == 0) {
         ArrayList list = new ArrayList();
         NamedColor namedColor = new NamedColor((String)obj, (Color)obj2);
         ((List)list).add(namedColor);
         return list;
      } else {
         String toLowerCase = ((String)obj).toLowerCase();
         ArrayList list2 = new ArrayList();

         for (String s5 : strings) {
            if (!s5.isEmpty()) {
               int i2 = 0;

               while (true) {
                  int i3 = toLowerCase.indexOf(s5, i2);
                  if (i3 == -1) {
                     break;
                  }

                  list2.add(new IntPair(i3, i3 + s5.length()));
                  i2 = i3 + s5.length();
               }
            }
         }

         List list3 = this.mergeIntervals(list2);
         ArrayList list4 = new ArrayList();
         int i4 = 0;

         for (IntPair intPair : (Iterable<IntPair>) (list3)) {
            if (intPair.start > i4) {
               list4.add(new NamedColor(((String)obj).substring(i4, intPair.start), (Color)obj2));
            }

            String s6 = (String)obj;
            int i5 = intPair.end;
            int i6 = intPair.start;
            list4.add(new NamedColor(s6.substring(i6, i5), (Color)obj3));
            i4 = intPair.end;
         }

         if (i4 < ((String)obj).length()) {
            list4.add(new NamedColor(((String)obj).substring(i4), (Color)obj2));
         }

         return list4;
      }
   }

   @Override
   public void mouseScrolled(double d, double d2, double d3, double d4) {
      if (this.expanded && this.isMouseInListArea(d, d2)) {
         this.targetScrollOffset -= (float)d4;
         this.clampScrollOffset();
      }
   }

   public boolean isMouseOverDropdown(double d, double d2) {
      return this.expanded && (this.isMouseInListArea(d, d2) || this.draggingScrollbar);
   }

   private List truncateHighlighted(Object obj, int i2) {
      ArrayList list = new ArrayList();
      int i3 = 0;

      for (NamedColor namedColor : (Iterable<NamedColor>) ((List)obj)) {
         int i4 = GGBoyClient.fontManager.getStringWidth(namedColor.name);
         if (i3 + i4 > i2) {
            int i5 = i2 - i3;
            if (i5 > 0) {
               StringBuilder sb = new StringBuilder();

               for (int i6 = 0; i6 < namedColor.name.length(); i6++) {
                  char c = namedColor.name.charAt(i6);
                  int i7 = GGBoyClient.fontManager.getStringWidth(String.valueOf(c));
                  if (i7 > i5 - GGBoyClient.fontManager.getStringWidth("…")) {
                     break;
                  }

                  sb.append(c);
                  i5 -= i7;
               }

               sb.append("…");
               list.add(new NamedColor(sb.toString(), namedColor.color));
            } else {
               list.add(new NamedColor("…", Color.GRAY));
            }
            break;
         }

         ((List)list).add(namedColor);
         i3 += i4;
      }

      return list;
   }

   private void clampScrollOffset() {
      int i2 = this.filteredEntries.size();
      int i3 = Math.max(0, i2 - 6);
      if (this.targetScrollOffset < 0.0F) {
         this.targetScrollOffset = 0.0F;
      }

      if (this.targetScrollOffset > i3) {
         this.targetScrollOffset = i3;
      }

      if (this.scrollOffset < 0.0F) {
         this.scrollOffset = 0.0F;
      }

      if (this.scrollOffset > i3) {
         this.scrollOffset = i3;
      }
   }

   private void refreshFilteredList() {
      List<String> strings;
      if (this.searchText.isEmpty()) {
         if (this.showingSelected) {
            strings = new ArrayList(this.list);
         } else {
            List entryIds = this.registryListSetting.getEntryIds();
            strings = (List)this.list.stream().filter(entryIds::contains).collect(Collectors.toList());
         }

         Comparator comparator = (arg, arg2) -> {
            int i2 = ((String) arg).compareToIgnoreCase(((String) ((String) arg2)));
            return i2 == 0 ? Integer.compare(((String) arg).length(), ((String) arg2).length()) : i2;
         };
         ((List)strings).sort(comparator);
      } else {
         String[] strings2 = this.searchText.toLowerCase().split(" ");
         strings = (List)this.list.stream().filter(arg3 -> {
            String toLowerCase = arg3.toLowerCase();

            for (String s5 : strings2) {
               if (this.registryListSetting.getRegistryKind() == RegistryKind.BLOCKS && RegistryUtils.getBlock(arg3).getName().getString().contains(s5)) {
                  return true;
               }

               if (this.registryListSetting.getRegistryKind() == RegistryKind.ITEMS && RegistryUtils.getItem(arg3).getName().getString().contains(s5)) {
                  return true;
               }

               if (!s5.isEmpty() && !toLowerCase.contains(s5)) {
                  return false;
               }
            }

            return true;
         }).collect(Collectors.toList());
         strings.sort((arg3, i2) -> {
            int s5 = this.compareMatchPosition(arg3, i2, strings2);
            if (s5 != 0) {
               return s5;
            } else {
               int i3 = arg3.compareToIgnoreCase(i2);
               return i3 == 0 ? Integer.compare(arg3.length(), i2.length()) : i3;
            }
         });
      }

      this.filteredEntries = (List<String>)strings;
   }

   @Override
   public void mouseClicked(double d, double d2, int i2) {
      if (this.isMouseOver(d, d2) && i2 == 1) {
         this.expanded = !this.expanded;
      }

      if (this.expanded) {
         if (i2 == 0) {
            int i3 = this.getY() + this.getPanel().getHeaderHeight();
            if (d >= this.getX() + this.getPadding() + 1 + 2
               && d <= this.getX() + this.getWidth() - this.getPadding() - 1
               && d2 >= i3
               && d2 <= i3 + 12) {
               this.showingSelected = true;
               this.searchFocused = false;
               this.cursorPos = this.searchText.length();
               return;
            }

            if (!this.isMouseInListArea(d, d2)) {
               this.showingSelected = false;
               this.searchFocused = false;
               this.searchText = "";
               this.cursorPos = 0;
            }

            if (this.filteredEntries.size() > 6 && this.isMouseInScrollbar(d, d2)) {
               this.draggingScrollbar = true;
               this.dragStartY = (int)d2;
               this.dragStartScroll = this.scrollOffset;
               return;
            }

            if (!this.isMouseInListArea(d, d2)) {
               return;
            }

            int i4 = this.getX() + this.getPadding() + 1 + 2;
            int i5 = this.getX() + this.getWidth() - this.getPadding() - 1;
            if (d < i4 || d > i5) {
               return;
            }

            int i6 = this.getY() + this.getPanel().getHeaderHeight();
            int i7 = i6 + 12;
            if (d2 >= i7 && d2 < i7 + 72) {
               int i8 = (int)(d2 - i7);
               int i9 = (int)this.scrollOffset + i8 / 12;
               if (i9 >= 0 && i9 < this.filteredEntries.size()) {
                  String s5 = (String)this.filteredEntries.get(i9);
                  int i10 = this.getX() + this.getWidth() - this.getPadding() - 5 - 1;
                  int i11 = i10 - 15 + 5;
                  int i12 = i7 + i8 / 12 * 12;
                  if (d >= i11 && d <= i11 + 15 && d2 >= i12 && d2 < i12 + 12) {
                     boolean flag = this.registryListSetting.getEntryIds().contains(s5);
                     if (flag) {
                        if (this.registryListSetting.getRegistryKind() == RegistryKind.BLOCKS) {
                           this.registryListSetting.removeEntry(RegistryUtils.getBlock(s5));
                        } else {
                           this.registryListSetting.removeEntry(RegistryUtils.getItem(s5));
                        }

                        this.registryListSetting.removeEntry(s5);
                     } else {
                        if (this.registryListSetting.whitelist) {
                           this.registryListSetting.clear();
                        }

                        if (this.registryListSetting.getRegistryKind() == RegistryKind.BLOCKS) {
                           this.registryListSetting.addEntry(RegistryUtils.getBlock(s5));
                        } else {
                           this.registryListSetting.addEntry(RegistryUtils.getItem(s5));
                        }
                     }
                  }
               }
            }
         }
      }
   }

   @Override
   public void mouseReleased(double d, double d2, int i2) {
      if (i2 == 0 && this.draggingScrollbar) {
         this.draggingScrollbar = false;
      }
   }

   private float getScrollRatio() {
      int i2 = this.filteredEntries.size();
      int i3 = Math.max(0, i2 - 6);
      return i3 == 0 ? 0.0F : this.scrollOffset / i3;
   }

   public RegistryListSettingWidget(RegistryListSetting registryListSetting, CategoryPanel categoryPanel, int i2) {
      super(registryListSetting, categoryPanel, i2, registryListSetting.getDescription());
      this.registryListSetting = registryListSetting;
      this.list = this.loadRegistryEntries();
   }

   private void setScrollRatio(float f) {
      int i2 = this.filteredEntries.size();
      int i3 = Math.max(0, i2 - 6);
      float f2 = f * i3;
      this.scrollOffset = f2;
      this.targetScrollOffset = f2;
   }

   private int compareMatchPosition(Object obj, Object obj2, String[] strings) {
      int i2 = this.getFirstMatchIndex((String)obj, strings);
      int i3 = this.getFirstMatchIndex((String)obj2, strings);
      return Integer.compare(i2, i3);
   }

   private boolean isMouseInScrollbar(double d, double d2) {
      if (this.expanded && this.filteredEntries.size() > 6) {
         int i2 = this.getY() + this.getPanel().getHeaderHeight();
         int i3 = i2 + 12;
         int i4 = this.getX() + this.getWidth() - this.getPadding() - 5 - 1;
         return d >= i4 && d <= i4 + 5 && d2 >= i3 && d2 <= i3 + 72;
      } else {
         return false;
      }
   }

   @Override
   public void keyPressed(int i2, int i3, int i4) {
      if (this.showingSelected) {
         long l = mc.getWindow().getHandle();
         boolean flag = InputUtil.isKeyPressed(l, MinecraftClient.IS_SYSTEM_MAC ? 343 : 341);
         if (i2 == 256) {
            this.showingSelected = false;
            this.searchFocused = false;
            this.searchText = "";
            this.cursorPos = 0;
         } else if (i2 == 257) {
            this.showingSelected = false;
            this.searchFocused = false;
            this.searchText = "";
            this.cursorPos = 0;
         } else if (i2 == 259) {
            if (this.searchFocused) {
               this.searchText = "";
               this.cursorPos = 0;
               this.searchFocused = false;
            } else if (this.cursorPos > 0) {
               this.searchText = this.searchText.substring(0, this.cursorPos - 1) + this.searchText.substring(this.cursorPos);
               this.cursorPos--;
            }
         } else if (i2 == 261) {
            if (this.cursorPos < this.searchText.length()) {
               this.searchText = this.searchText.substring(0, this.cursorPos) + this.searchText.substring(this.cursorPos + 1);
            }
         } else if (i2 == 263) {
            if (this.cursorPos > 0) {
               this.cursorPos--;
            }
         } else if (i2 == 262) {
            if (this.cursorPos < this.searchText.length()) {
               this.cursorPos++;
            }
         } else if (flag) {
            if (i2 == 86) {
               try {
                  String clipboard2 = mc.keyboard.getClipboard();
                  if (clipboard2 != null) {
                     String s5 = this.searchText.substring(0, this.cursorPos);
                     int i5 = this.cursorPos;
                     this.searchText = s5 + clipboard2 + this.searchText.substring(i5);
                     this.cursorPos = this.cursorPos + clipboard2.length();
                  }
               } catch (Exception e) {
                  GGBoyClient.LOGGER.error("{}: Failed to process clipboard paste", e.getClass().getName(), e);
               }
            } else if (i2 == 67 && this.searchFocused) {
               try {
                  mc.keyboard.setClipboard(this.searchText);
               } catch (Exception e2) {
                  GGBoyClient.LOGGER.error("{}: Failed to process clipboard change", e2.getClass().getName(), e2);
               }
            } else if (i2 == 65) {
               this.searchFocused = true;
               this.cursorPos = this.searchText.length();
            }
         }
      }
   }

   @Override
   public void mouseDragged(double d, double d2, int i2, double d3, double d4) {
      if (this.draggingScrollbar && this.filteredEntries.size() > 6) {
         float f = Math.max(0, this.filteredEntries.size() - 6);
         float f2 = (float)(d2 - this.dragStartY);
         float f3 = f2 / 72.0F;
         this.targetScrollOffset = this.dragStartScroll + f * f3;
         this.clampScrollOffset();
      }
   }

   private int getFirstMatchIndex(Object obj, String[] strings) {
      int i2 = ((String)obj).length();
      String toLowerCase = ((String)obj).toLowerCase();

      for (String s5 : strings) {
         if (!s5.isEmpty() && toLowerCase.contains(s5.toLowerCase())) {
            int i3 = toLowerCase.split(s5.toLowerCase())[0].length();
            if (i3 < i2) {
               i2 = i3;
            }
         }
      }

      return i2;
   }

   @Override
   public void charTyped(char c, int i2) {
      if (this.showingSelected && !Character.isISOControl(c)) {
         if (this.searchFocused) {
            this.searchText = String.valueOf(c);
            this.searchFocused = false;
            this.cursorPos = 1;
         } else {
            this.searchText = this.searchText.substring(0, this.cursorPos) + c + this.searchText.substring(this.cursorPos);
            this.cursorPos++;
         }
      }
   }

   @Override
    public void render(final DrawContext drawContext, final int n, final int n2, final float n3) {
        if (!this.searchText.equals(this.lastSearchText)) {
            this.lastSearchText = this.searchText;
            final float getScrollRatio = this.getScrollRatio();
            this.refreshFilteredList();
            this.clampScrollOffset();
            this.setScrollRatio(getScrollRatio);
            this.clampScrollOffset();
        }
        else {
            this.lastSearchText = this.searchText;
            this.refreshFilteredList();
            this.clampScrollOffset();
        }
        this.scrollOffset += (this.targetScrollOffset - this.scrollOffset) * 0.5f;
        Render2DUtils.fillRect(drawContext.getMatrices(), (float)(this.getX() + this.getPadding() + 1), (float)this.getY(), (float)(this.getX() + this.getWidth() - this.getPadding() - 1), (float)(this.getY() + 13 - 1), ClickGuiScreen.getThemeColor(this.getY(), 100));
        Render2DUtils.fillRect(drawContext.getMatrices(), (float)(this.getX() + this.getPadding() + 1), (float)this.getY(), (float)(this.getX() + this.getPadding() + 2), (float)(this.getY() + this.getHeight() - 1), ClickGuiScreen.getThemeColor(this.getY(), 30));
        GGBoyClient.fontManager.drawString(drawContext, StringUtils.capitalize(this.registryListSetting.getDisplayName()), this.getX() + this.getMargin() + 1, this.getY() + 2, Color.WHITE);
        GGBoyClient.fontManager.drawString(drawContext, String.valueOf(Formatting.GRAY) + this.registryListSetting.getEntries().size(), this.getX() + this.getWidth() - this.getMargin() - 1 - GGBoyClient.fontManager.getStringWidth("" + this.registryListSetting.getEntries().size()), this.getY() + 2, Color.WHITE);
        if (this.expanded) {
            final int n4 = this.getY() + this.getPanel().getHeaderHeight();
            Render2DUtils.fillRect(drawContext.getMatrices(), (float)(this.getX() + this.getPadding() + 1 + 2), (float)n4, (float)(this.getX() + this.getWidth() - this.getPadding() - 1), (float)(n4 + 12), ClickGuiScreen.getThemeColor(this.getY(), 30));
            String searchText = this.searchText;
            if (this.showingSelected) {
                final String s = GGBoyClient.clickGui.isOpen() ? "|" : " ";
                if (this.cursorPos <= searchText.length()) {
                    searchText = searchText.substring(0, this.cursorPos) + s + searchText.substring(this.cursorPos);
                }
            }
            else {
                searchText = "Search...";
            }
            GGBoyClient.fontManager.drawString(drawContext, searchText, this.getX() + this.getMargin() + 2 + 2, n4 + 6 - GGBoyClient.fontManager.getFontHeight() / 2, this.showingSelected ? (this.searchFocused ? ClickGuiScreen.getThemeColor(this.getY(), 255) : Color.WHITE) : Color.GRAY);
            final int n5 = n4 + 12;
            final int min = Math.min(this.filteredEntries.size(), 6);
            final int n6 = this.getX() + this.getWidth() - this.getPadding() - 5 - 1;
            final List loadRegistryEntries = this.registryListSetting.getEntryIds();
            final String[] array = this.searchText.isEmpty() ? new String[0] : this.searchText.toLowerCase().split(" ");
        outerLoop:
            for (int i = 0; i < min; ++i) {
                final int n7 = (int)(i + this.scrollOffset);
                if (n7 >= 0 && n7 < this.filteredEntries.size()) {
                    final String s2 = this.filteredEntries.get(n7);
                    final boolean contains = loadRegistryEntries.contains(s2);
                    String s3 = s2;
                    if (this.registryListSetting.getRegistryKind() == RegistryKind.ITEMS) {
                        s3 = RegistryUtils.getItem(s2).getName().getString();
                    }
                    else if (this.registryListSetting.getRegistryKind() == RegistryKind.BLOCKS) {
                        s3 = RegistryUtils.getBlock(s2).getName().getString();
                    }
                    final Color color = contains ? Color.WHITE : Color.GRAY;
                    final Color color2 = contains ? Color.YELLOW : Color.LIGHT_GRAY;
                    final int n8 = n5 + i * 12;
                    Render2DUtils.fillRect(drawContext.getMatrices(), (float)(this.getX() + this.getPadding() + 1 + 2), (float)n8, (float)(this.getX() + this.getWidth() - this.getPadding() - 1), (float)(n8 + 12), ClickGuiScreen.getThemeColor(this.getY(), 30));
                    final int n9 = this.getX() + this.getMargin() + 2 + 2;
                    final int n10 = n6 - 15 + 5;
                    List setScrollRatio = null;
                    Label_0929: {
                        List list;
                        if (n >= n9 && n <= n10 && n2 >= n8 && n2 < n8 + 12) {
                            list = this.highlightMatches(s3, array, color, color2);
                            int n11 = 0;
                            final Iterator iterator = list.iterator();
                            while (iterator.hasNext()) {
                                n11 += GGBoyClient.fontManager.getStringWidth(((NamedColor)iterator.next()).name);
                            }
                        }
                        else {
                            list = this.highlightMatches(s3, array, color, color2);
                            int n12 = 0;
                            final Iterator iterator2 = list.iterator();
                            while (iterator2.hasNext()) {
                                n12 += GGBoyClient.fontManager.getStringWidth(((NamedColor)iterator2.next()).name);
                            }
                            final int n13 = n10 - n9;
                            if (n12 > n13) {
                                setScrollRatio = this.truncateHighlighted(list, n13);
                                break Label_0929;
                            }
                        }
                        setScrollRatio = list;
                    }
                    int n14 = n9;
                    for (final NamedColor namedColor : (Iterable<NamedColor>) (setScrollRatio)) {
                        GGBoyClient.fontManager.drawString(drawContext, namedColor.name, n14, n8 + 2, namedColor.color);
                        n14 += GGBoyClient.fontManager.getStringWidth(namedColor.name);
                    }
                    final String s4 = (!this.showingSelected || contains) ? "-" : "+";
                    final int n15 = n6 - 15 + 5;
                    while (true) {
                        Color white = null;
                        Label_1148: {
                            Color white2;
                            if (n >= n15 && n <= n15 + 15 && n2 >= n8 && n2 < n8 + 12) {
                                if (!s4.equals("+")) {
                                    white = new Color(255, 0, 0);
                                    break Label_1148;
                                }
                                white2 = new Color(0, 255, 0);
                            }
                            else {
                                if (!s4.equals("+")) {
                                    white = Color.WHITE;
                                    break Label_1148;
                                }
                                white2 = Color.WHITE;
                            }
                            final Color color3 = white2;
                            GGBoyClient.fontManager.drawString(drawContext, s4, n15, n8 + 2, color3);
                            continue outerLoop;
                        }
                        final Color color3 = white;
                        continue;
                    }
                }
            }
            if (this.filteredEntries.size() > 6) {
                final float n16 = (float)Math.max(0, this.filteredEntries.size() - 6);
                final float n17 = (n16 == 0.0f) ? 0.0f : (this.scrollOffset / n16);
                int n18 = (int)(72.0f * (6.0f / this.filteredEntries.size()));
                if (n18 < 20) {
                    n18 = 20;
                }
                final int n19 = (int)((72 - n18) * n17);
                Render2DUtils.fillRect(drawContext.getMatrices(), (float)n6, (float)n5, (float)(n6 + 5), (float)(n5 + 72), ClickGuiScreen.getThemeColor(this.getY(), 40));
                Render2DUtils.fillRect(drawContext.getMatrices(), (float)n6, (float)(n5 + n19), (float)(n6 + 5), (float)(n5 + n19 + n18), ClickGuiScreen.getThemeColor(this.getY(), 200));
            }
        }
    }

   private List loadRegistryEntries() {
      ArrayList list = new ArrayList();
      if (this.registryListSetting.getRegistryKind() == RegistryKind.BLOCKS) {
         Set entrySet = Registries.BLOCK.getEntrySet();
         Consumer consumer = arg -> {
            String s5 = Registries.BLOCK.getId((Block)((Entry) arg).getValue()).toString();
            list.add(s5);
         };
         entrySet.forEach(consumer);
      } else {
         Registries.ITEM.getEntrySet().forEach(arg -> {
            DefaultedRegistry ITEM = Registries.ITEM;
            Item value = (Item)arg.getValue();
            String s5 = ITEM.getId(value).toString();
            list.add(s5);
         });
      }

      list.sort((arg2, arg) -> {
         int value = ((String) arg2).compareToIgnoreCase(((String) ((String) arg)));
         return value == 0 ? Integer.compare(((String) arg2).length(), ((String) arg).length()) : value;
      });
      return list;
   }
}
