package gg.mbc.event.games.tgttos;

import gg.mbc.EventPlugin;
import gg.mbc.event.games.Game;
import gg.mbc.event.games.GameState;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;


public class TGTTOS extends Game {
    // ---- [ FIELDS ] ----
    enum TGTTOSGameState {
        TUTORIAL, ROUND_START, ACTIVE, ROUND_END, GAME_END
    }
    private EventPlugin plugin;
    private List<String> maps;
    private int NUM_ROUNDS = 6;
    private int currentRounds = 0;
    private List<String> deathMessages = new ArrayList<>();
    private TGTTOSGameState state;

    // Customization
    private static final String DEATH_MESSAGES_FILENAME = "tgttos_death_messages.txt";
    static List<String> MAP_NAMES =
        List.of("BOATS", "CLIFFS", "ELYTRA", "GLIDE", "MEATBALL",
                "PIT", "SKYDIVE", "SQUIDGAME", "TRIDENT", "WALLS"
        );
    boolean repeatMaps = false;

    // TODO
    // ---- [ GAME STATES ] ----
    class TGTTOSRoundStartState extends GameState {
        final static TGTTOSGameState STATE = TGTTOSGameState.ROUND_START;
        final TGTTOSMapData map;

        TGTTOSRoundStartState(TGTTOSMapData map) {
            this.map = map;
        }

        @Override
        public void onStart() {
            map.setBarriers(true);
        }

        public void handleTransition() {
            map.setBarriers(false);
        }
    }

    // ---- [ TGTTOS DEFINITION ] ----

    public TGTTOS(EventPlugin plugin) {
        this.plugin = plugin;
        this.maps = loadMaps();
        if (NUM_ROUNDS > MAP_NAMES.size() && repeatMaps) {
            NUM_ROUNDS = MAP_NAMES.size();
        }
    }

    @Override
    public void onStart() {
        loadDeathMessages();
        state = TGTTOSGameState.TUTORIAL;
    }

    @Override
    public void update(int timeLeft) {
        switch (state) {
            case ROUND_START -> {

            }
            case ROUND_END -> {

            }
        }
    }


    @Override
    public void onEnd() {

    }

    @Override
    public void onCancel() {

    }

    /**
     * Randomly select `NUM_ROUNDS` amount of maps to be played.
     * @return List of all the map names to be played.
     */
    private List<String> loadMaps() {
        List<String> maps = new ArrayList<>();
        if (repeatMaps) {
            for (int i = 0; i < NUM_ROUNDS; i++) {
                maps.add(MAP_NAMES.get((int)(Math.random()*MAP_NAMES.size())));
            }
        } else {
            Collections.shuffle(MAP_NAMES);
            maps = MAP_NAMES.subList(0, Math.min(MAP_NAMES.size(), NUM_ROUNDS));
        }
        return maps;
    }

    /**
     * Routine to load custom death messages into the game context from its local storage.
     * DEATH_MESSAGES_FILENAME can be either stored server side or in the `resources` folder.
     */
    private void loadDeathMessages() {
        try {
            InputStream inputStream = Thread.currentThread().getContextClassLoader().getResourceAsStream(DEATH_MESSAGES_FILENAME);
            if (inputStream == null) {
                // If not found locally, attempt to fetch from server
                FileReader fr = new FileReader(DEATH_MESSAGES_FILENAME);
                BufferedReader br = new BufferedReader(fr);
                String line = null;
                while ((line = br.readLine()) != null) {
                    deathMessages.add(line);
                }
                br.close();
                fr.close();
            } else {
                InputStreamReader streamReader = new InputStreamReader(inputStream, StandardCharsets.UTF_8);
                BufferedReader reader = new BufferedReader(streamReader);
                for (String line; (line = reader.readLine()) != null; ) {
                    deathMessages.add(line);
                }
                reader.close();
                streamReader.close();
                inputStream.close();
            }
        } catch (Exception e) {
            Bukkit.broadcast(Component.text("Error: " + e.getMessage(), NamedTextColor.RED));
        }
    }

}
