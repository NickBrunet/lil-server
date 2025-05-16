package com.k9lil.core.utils;

import org.bukkit.ChatColor;

public class ColorText {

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
}
