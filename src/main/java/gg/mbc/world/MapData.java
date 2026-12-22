package gg.mbc.world;

import java.util.function.Consumer;

/**
 * Data class for information representing an in-world map.
 * @param MAP_NAME Name of the map. Not necessarily unique.
 * @param CREATORS String representing primary map authors.
 *                 Displayed as "Created by: <CREATORS>"
 */
public record MapData(String MAP_NAME, String CREATORS) {
    public static final String MCC_CREDIT_STRING = "Noxcrew (MCC)";
}