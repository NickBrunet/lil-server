package com.k9lil.core.utils;

import org.bukkit.ChatColor;

import java.util.ArrayList;
import java.util.List;

public class ColorUtil {

    /**
     * Translates '&' color codes into Minecraft color codes (§).
     * Example: "&aHello" -> "§aHello"
     *
     * @param input The input string with '&' codes
     * @return The formatted string with Minecraft color codes
     */

    public static String format(String input) {
        if (input == null) return "";
        return input.replace("&", "§");
    }

    public static List<String> format(List<String> input) {
        List<String> formattedList = new ArrayList<>();
        for (String s : input) {
            formattedList.add(format(s));
        }
        return formattedList;
    }

    @SuppressWarnings("deprecated")
    public static ChatColor getLastColor(String formattedPrefix) {
        // Ensure &-style codes are converted first
        String colored = ChatColor.translateAlternateColorCodes('&', formattedPrefix);

        for (int i = colored.length() - 2; i >= 0; i--) {
            if (colored.charAt(i) == '§') {
                char code = colored.charAt(i + 1);
                ChatColor color = ChatColor.getByChar(code);
                if (color != null && color.isColor()) {
                    return color;
                }
            }
        }
        return ChatColor.WHITE;
    }

    public static String stripColorCodes(String input) {
        return input.replaceAll("(?i)&[0-9a-frk-o]", "");
    }

    public static String getLastColors(String input) {
        String color = "";
        StringBuilder formats = new StringBuilder();

        for (int i = input.length() - 2; i >= 0; i--) {
            if (input.charAt(i) == '&') {
                char code = Character.toLowerCase(input.charAt(i + 1));

                if ("0123456789abcdef".indexOf(code) != -1) {
                    if (color.isEmpty()) color = "&" + code;
                } else if ("klmno".indexOf(code) != -1) {
                    if (!formats.toString().contains("&" + code)) {
                        formats.insert(0, "&" + code); // insert in reverse order
                    }
                } else if (code == 'r') {
                    break; // reset cancels all styling before it
                }
            }
        }

        return color + formats;
    }

    public static List<String> splitLine(String line, int maxVisibleChars) {
        List<String> result = new ArrayList<>();
        if (line == null || line.isEmpty()) return result;

        StringBuilder currentLine = new StringBuilder();
        StringBuilder visible = new StringBuilder();
        String lastColors = "";

        String[] words = line.split(" ");
        for (int i = 0; i < words.length; i++) {
            String word = words[i];
            String segment = (visible.length() > 0 ? " " : "") + word;
            String plain = stripColorCodes(segment);

            if (visible.length() + plain.length() > maxVisibleChars) {
                result.add(currentLine.toString());
                lastColors = getLastColors(currentLine.toString());

                currentLine = new StringBuilder(lastColors + word);
                visible = new StringBuilder(stripColorCodes(word));
            } else {
                currentLine.append(segment);
                visible.append(plain);
            }
        }

        if (currentLine.length() > 0) {
            result.add(currentLine.toString());
        }

        return result;
    }

    private static boolean isColorOrFormatCode(char code) {
        return "0123456789AaBbCcDdEeFfKkLlMmNnOoRr".indexOf(code) != -1;
    }

}
