package me.ggboy.utils.misc;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Paths;
import java.nio.file.attribute.FileAttribute;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.Control;
import javax.sound.sampled.FloatControl.Type;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.LineEvent;
public class SoundFileUtils {
   public static boolean fileExists(String s2) {
      return Files.exists(Paths.get(s2), new LinkOption[0]);
   }

   public static void playSoundFile(File file2, float f) {
      if (file2.exists()) {
         try {
            Clip clip = AudioSystem.getClip();
            clip.open(AudioSystem.getAudioInputStream(file2));
            ((FloatControl)clip.getControl(Type.MASTER_GAIN)).setValue(20.0F * (float)Math.log10(f));
            clip.start();
            clip.addLineListener(arg -> {
               if (arg.getType() == javax.sound.sampled.LineEvent.Type.STOP) {
                  clip.close();
               }
            });
         } catch (Exception e) {
            e.printStackTrace();
         }
      }
   }

   public static void ensureDirectory(String s2) throws IOException {
      if (!Files.exists(Paths.get(s2), new LinkOption[0])) {
         Files.createDirectories(Paths.get(s2));
      }
   }

    public static List readLines(final File file) {
        List<String> list = new ArrayList<String>();
        if (!file.exists()) {
            return list;
        }
        try (Stream<String> lines = Files.lines(Paths.get(file.getPath(), new String[0]))) {
            list = lines.filter(s -> !s.isEmpty()).toList();
            return list;
        }
        catch (final Exception stream) {
            return list;
        }
    }

   public static void recreateFile(String s2) throws IOException {
      if (Files.exists(Paths.get(s2), new LinkOption[0])) {
         new File(s2).delete();
      }

      Files.createFile(Paths.get(s2));
   }
}
