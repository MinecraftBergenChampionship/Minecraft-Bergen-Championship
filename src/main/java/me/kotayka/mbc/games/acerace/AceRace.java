package me.kotayka.mbc.games.acerace;

import me.kotayka.mbc.Game;
import me.kotayka.mbc.GameState;
import me.kotayka.mbc.MBC;
import me.kotayka.mbc.Participant;
import me.kotayka.mbc.gameMaps.aceRaceMap.AceRaceMap;
import me.kotayka.mbc.gameMaps.aceRaceMap.QueakiesGoldMine;
import me.kotayka.mbc.gamePlayers.AceRacePlayer;

import net.royawesome.jlibnoise.module.combiner.Power;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.type.TNT;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.AreaEffectCloudApplyEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.*;
import org.bukkit.event.vehicle.VehicleBlockCollisionEvent;
import org.bukkit.event.vehicle.VehicleEntityCollisionEvent;
import org.bukkit.event.vehicle.VehicleUpdateEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.projectiles.ProjectileSource;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scoreboard.Team;
import org.bukkit.util.Vector;

import java.text.SimpleDateFormat;
import java.util.*;

public class AceRace extends Game {
    public AceRaceMap map = new QueakiesGoldMine();
    public static World world = Bukkit.getWorld("AceRace");
    public Map<UUID, AceRacePlayer> aceRacePlayerMap = new HashMap<>();
    public short[] finishedPlayersByLap = {0, 0, 0};
    public AceRacePlayer[][] lapOne;
    public AceRacePlayer[][] lapTwo;
    public AceRacePlayer[][] lapThree;
    public ArrayList<AceRacePlayer> currentPlacements = new ArrayList<>();
    public long startingTime;

    private final List<Minecart> activeMinecarts = new ArrayList<>();
    private final Map<UUID, Long> minecartSpawnTimes = new HashMap<>();
    private BukkitRunnable minecartSpawnTask;
    private BukkitRunnable minecartTickTask;

    private static final double MINECART_SPEED = 0.4;
    private static final long GRACE_PERIOD_MS = 600;
    private static final List<Location> TRACK_SPAWN_LOCATIONS = new ArrayList<>();
    private final Map<Location, Long> spawnLocationCooldowns = new HashMap<>();

    static final ItemStack SPECTATOR_ITEM = new ItemStack(Material.ENDER_EYE);
    private static final int SPECTATOR_TIME_TICKS = 200; // 10 seconds

    public SortedMap<Long, List<String>> fastestLaps = new TreeMap<>();

    public static final int FINISH_RACE_POINTS_18 = 12;
    public static final int FINISH_RACE_POINTS_24 = 18;
    public static final int FINISH_RACE_POINTS = FINISH_RACE_POINTS_24;

    public static final int PLACEMENT_LAP_POINTS_18 = 1;
    public static final int PLACEMENT_LAP_POINTS_24 = 1;
    public static final int PLACEMENT_LAP_POINTS = PLACEMENT_LAP_POINTS_24;

    public static final int LAP_COMPLETION_POINTS_18 = 1;
    public static final int LAP_COMPLETION_POINTS_24 = 2;
    public static final int LAP_COMPLETION_POINTS = LAP_COMPLETION_POINTS_24;

    public static final int PLACEMENT_FINAL_LAP_POINTS_18 = 3;
    public static final int PLACEMENT_FINAL_LAP_POINTS_24 = 3;
    public static final int PLACEMENT_FINAL_LAP_POINTS = PLACEMENT_FINAL_LAP_POINTS_24;

    public static final int[] PLACEMENT_BONUSES = {20, 15, 15, 10, 10, 5, 5, 5, 5, 5};
    public static final int TUTORIAL_TIME = 240;

    private boolean finishedIntro = false;

    public AceRace() {
        super("Ace Race",
                new String[] {
                        "⑭ Complete the race as fast as you can!\n\n" +
                                "⑭ The " + ChatColor.BOLD + "practice time" + ChatColor.RESET + " has started.",
                        "⑭ Red jump pads will boost you, orange jump pads will launch you higher, and green pads will give you a jump boost.\n\n" +
                                "⑭ Orange tiles with arrows will give you a speed boost.",
                        "⑭ Hold right click with a trident to get a boost in water.\n" +
                                "⑭ Soar with an elytra by pressing space midair!\n" +
                                "⑭ Checkpoints will be given across the map.",
                        ChatColor.BOLD + "Scoring:\n" + ChatColor.RESET +
                                "⑭ +2 points for completing a lap\n" +
                                "⑭ +1 point for every player beaten on a lap\n" +
                                "⑭ +18 points for finishing the course\n" +
                                "⑭ +3 points for every player beaten on the final lap\n" +
                                "⑭ Top 8 Bonuses- 1st:+20, 2nd,3rd:+15, 4th,5th:+10, 6th-10th:+5"
                });

        // With powerups, set PVP to TRUE so players with a Star powerup are able to stun players.
        // Normally, players will be unable to attack since they will be given weakness when loadPlayers()
        // is called.
        if (map.powerups)
            setPVP(true);

        World aceRaceWorld = Bukkit.getWorld("acerace");
        stopMinecartSystem();
        if (aceRaceWorld != null) {
//            TRACK_SPAWN_LOCATIONS.add(new Location(aceRaceWorld, -1074.30, 108.00, 910.68));
//            TRACK_SPAWN_LOCATIONS.add(new Location(aceRaceWorld, -1076.30, 107.00, 912.30));
//            TRACK_SPAWN_LOCATIONS.add(new Location(aceRaceWorld, -1079.30, 106.00, 915.30));
//            TRACK_SPAWN_LOCATIONS.add(new Location(aceRaceWorld, -1080.30, 106.00, 918.70));
//            TRACK_SPAWN_LOCATIONS.add(new Location(aceRaceWorld, -1082.30, 106.00, 920.68));
//            TRACK_SPAWN_LOCATIONS.add(new Location(aceRaceWorld, -1081.30, 106.00, 922.30));
//            TRACK_SPAWN_LOCATIONS.add(new Location(aceRaceWorld, -1081.30, 105.00, 924.30));
//            TRACK_SPAWN_LOCATIONS.add(new Location(aceRaceWorld, -1084.30, 105.00, 926.70));
//            TRACK_SPAWN_LOCATIONS.add(new Location(aceRaceWorld, -1085.62, 106.00, 928.70));
//            TRACK_SPAWN_LOCATIONS.add(new Location(aceRaceWorld, -1090.30, 104.00, 932.48));
//            TRACK_SPAWN_LOCATIONS.add(new Location(aceRaceWorld, -1089.30, 103.00, 934.70));
//            TRACK_SPAWN_LOCATIONS.add(new Location(aceRaceWorld, -1094.30, 103.00, 939.60));
//            TRACK_SPAWN_LOCATIONS.add(new Location(aceRaceWorld, -1097.30, 102.00, 946.54));
//            TRACK_SPAWN_LOCATIONS.add(new Location(aceRaceWorld, -1099.30, 101.00, 948.56));
//            TRACK_SPAWN_LOCATIONS.add(new Location(aceRaceWorld, -1098.30, 102.00, 952.36));
//            TRACK_SPAWN_LOCATIONS.add(new Location(aceRaceWorld, -1116.70, 101.00, 946.30));
//            TRACK_SPAWN_LOCATIONS.add(new Location(aceRaceWorld, -1114.70, 101.00, 941.30));
//            TRACK_SPAWN_LOCATIONS.add(new Location(aceRaceWorld, -1106.70, 103.00, 931.30));
//            TRACK_SPAWN_LOCATIONS.add(new Location(aceRaceWorld, -1105.70, 103.00, 930.10));
//            TRACK_SPAWN_LOCATIONS.add(new Location(aceRaceWorld, -1104.70, 104.00, 928.55));
//            TRACK_SPAWN_LOCATIONS.add(new Location(aceRaceWorld, -1102.70, 104.00, 925.30));
//            TRACK_SPAWN_LOCATIONS.add(new Location(aceRaceWorld, -1098.70, 104.00, 922.30));
//            TRACK_SPAWN_LOCATIONS.add(new Location(aceRaceWorld, -1095.70, 105.00, 918.30));
//            TRACK_SPAWN_LOCATIONS.add(new Location(aceRaceWorld, -1095.70, 105.00, 916.30));
//            TRACK_SPAWN_LOCATIONS.add(new Location(aceRaceWorld, -1090.70, 106.00, 912.30));
//            TRACK_SPAWN_LOCATIONS.add(new Location(aceRaceWorld, -1087.70, 106.00, 910.24));
            double[] widths = {18, 12, 8, 4};
            int[] counts = {34, 23, 15, 8};

            for (int section = 0; section < 4; section++) {
                for (int i = 0; i < counts[section]; i++) {

                    double t = (section + (i + Math.random()) / counts[section]) / 4.0;

                    double z = 951.0 - 42.0 * t;

                    double centerX = -1107.90 + t * (-12.25 + t *
                            (180.14 + t * (-281.14 + 145.21 * t)));

                    double x = centerX + (Math.random() * 2 - 1) * widths[section];

                    double y = 110.20
                            + 3.78 * Math.max(0, Math.min(1, (937.49 - z) / 2.54))
                            + 1.87 * Math.max(0, Math.min(1, (934.95 - z) / 3.06))
                            + 1.12 * Math.max(0, Math.min(1, (928.03 - z) / 3.93));

                    TRACK_SPAWN_LOCATIONS.add(new Location(aceRaceWorld, x, y, z));
                }
            }
        }
    }

    private void startMinecartSystem() {
        int minecartCount = 0;

        if (world == null) return;

        for (Entity entity : world.getEntities()) {
            if (entity instanceof Minecart) {
                minecartCount++;
            }
        }

        if (minecartCount > 200) {
            stopMinecartSystem();
        }

        if (minecartSpawnTask != null) return;

        minecartSpawnTask = new BukkitRunnable() {
            @Override
            public void run() {
                if (!getState().equals(GameState.ACTIVE) && !getState().equals(GameState.TUTORIAL)) return;
                if (TRACK_SPAWN_LOCATIONS.isEmpty()) return;

                Location spawnLoc = TRACK_SPAWN_LOCATIONS
                        .get(new Random().nextInt(TRACK_SPAWN_LOCATIONS.size()));

                long now = System.currentTimeMillis();

                Long lastSpawn = spawnLocationCooldowns.get(spawnLoc);
                if (lastSpawn != null && (now - lastSpawn) < GRACE_PERIOD_MS) {
                    return;
                }

                spawnLocationCooldowns.put(spawnLoc, now);

                BlockData goldBlock = Bukkit.createBlockData(Material.GOLD_BLOCK);
                Minecart cart = spawnLoc.getWorld().spawn(spawnLoc, Minecart.class);
                cart.setDisplayBlockData(goldBlock);
                cart.setDisplayBlockOffset(6);
//                cart.setFlyingVelocityMod(new Vector(0.95, 0.75, 0.95));

                cart.setMaxSpeed(MINECART_SPEED);
                cart.setSlowWhenEmpty(false);

                activeMinecarts.add(cart);
                minecartSpawnTimes.put(cart.getUniqueId(), now);
            }
        };

        minecartSpawnTask.runTaskTimer(MBC.getInstance().getPlugin(), 0L, 4L);
    }

    @EventHandler
    public void onVehicleBlockCollision(VehicleBlockCollisionEvent event) {
        if (getState() != GameState.ACTIVE
                && getState() != GameState.TUTORIAL) return;

        if (!(event.getVehicle() instanceof Minecart cart)) return;
        if (!activeMinecarts.contains(cart)) return;

        explodeMinecart(cart, false, null);
    }

    @EventHandler
    public void onVehicleEntityCollision(VehicleEntityCollisionEvent event) {
        if (getState() != GameState.ACTIVE
                && getState() != GameState.TUTORIAL) return;

        if (!(event.getVehicle() instanceof Minecart cart)) return;
        if (!activeMinecarts.contains(cart)) return;

        Entity entity = event.getEntity();

        if (!(entity instanceof Player)
                && !(entity instanceof Minecart)) return;

        if (entity instanceof Minecart other
                && !activeMinecarts.contains(other)) return;

        event.setCancelled(true);

        long now = System.currentTimeMillis();
        long spawnTime = minecartSpawnTimes.getOrDefault(
                cart.getUniqueId(), now
        );

        if (now - spawnTime < GRACE_PERIOD_MS) return;

        if (entity instanceof Player player) {
            explodeMinecart(cart, true, player);

        } else if (entity instanceof Minecart other) {
            if (cart.equals(other)) return;

            long otherSpawnTime = minecartSpawnTimes.getOrDefault(
                    other.getUniqueId(), now
            );

            if (now - otherSpawnTime < GRACE_PERIOD_MS) return;

            activeMinecarts.remove(other);
            minecartSpawnTimes.remove(other.getUniqueId());
            other.remove();

            explodeMinecart(cart, true, null);
        }
    }

    @EventHandler
    public void onVehicleUpdate(VehicleUpdateEvent event) {
        if (getState() != GameState.ACTIVE
                && getState() != GameState.TUTORIAL) return;

        if (!(event.getVehicle() instanceof Minecart cart)) return;
        if (!activeMinecarts.contains(cart)) return;

        long now = System.currentTimeMillis();
        long spawnTime = minecartSpawnTimes.getOrDefault(
                cart.getUniqueId(), now
        );

        // Check for nearby players after the grace period
        if (now - spawnTime >= GRACE_PERIOD_MS) {
            for (Entity nearby : cart.getNearbyEntities(2, 2, 2)) {
                if (!(nearby instanceof Player player)) continue;
                if (getGamePlayer(player) == null) continue;

                explodeMinecart(cart, true, player);
                return;
            }
        }

        // Explode when hitting the ground
        if (cart.isOnGround()) {
            explodeMinecart(cart, false, null);
        }
    }

    private void explodeMinecart(
            Minecart cart, boolean isCollision, Player hitPlayer) {

        if (!activeMinecarts.remove(cart)) return;

        minecartSpawnTimes.remove(cart.getUniqueId());

        try {
            triggerMinecartExplosion(cart, isCollision, hitPlayer);
        } finally {
            cart.remove();
        }
    }

    private void triggerMinecartExplosion(
            Minecart cart, boolean isCollision, Player hitPlayer) {

        Location loc = cart.getLocation();
        World w = loc.getWorld();

        if (w == null) return;

        w.spawnParticle(Particle.EXPLOSION, loc, 3, 0.3, 0.3, 0.3, 0);
        w.spawnParticle(Particle.FLAME, loc, 20, 0.5, 0.5, 0.5, 0.05);
        w.spawnParticle(Particle.SMOKE, loc, 15, 0.4, 0.4, 0.4, 0.02);
        w.playSound(loc, Sound.ENTITY_GENERIC_EXPLODE, 1.0f, 1.0f);

        if (!isCollision) return;

        for (Participant p : MBC.getInstance().getPlayers()) {
            Player player = p.getPlayer();

            if (player == null || !player.isOnline()) continue;
            if (!player.getWorld().equals(w)) continue;

            // Directly hit players bypass the explosion radius check.
            if (!player.equals(hitPlayer)
                    && player.getLocation().distanceSquared(loc) > 12.0) {
                continue;
            }

            AceRacePlayer acePlayer = getGamePlayer(player);

            if (acePlayer == null) continue;

            int checkpoint = acePlayer.checkpoint;

            player.teleport(map.getRespawns().get(
                    checkpoint == 0 ? map.mapLength - 1 : checkpoint - 1
            ));

            player.removePotionEffect(PotionEffectType.SPEED);
            player.setFireTicks(0);
        }
    }

    // The access modifier has temporarily been changed to public
    // so that it is accessible by Plugin.java.
    // A better system will be planned in the future.
    public void stopMinecartSystem() {
        if (minecartSpawnTask != null) {
            minecartSpawnTask.cancel();
            minecartSpawnTask = null;
        }
        if (minecartTickTask != null) {
            minecartTickTask.cancel();
            minecartTickTask = null;
        }

        for (Minecart cart : activeMinecarts) {
            if (cart != null && cart.isValid()) cart.remove();
        }
        activeMinecarts.clear();
        minecartSpawnTimes.clear();

        if (world != null) {
            for (Entity entity : world.getEntities()) {
                if (entity instanceof Minecart) {
                    entity.remove();
                }
            }
        }
    }

    public void createScoreboard(Participant p) {
        createLine(19, ChatColor.RESET.toString(), p);
        createLine(7, " ", p);
        createLine(4, ChatColor.RESET.toString() + ChatColor.RESET, p);

        updateInGameTeamScoreboard();
        updatePlayerCurrentScoreDisplay(p);
    }

    public void start() {
        super.start();
        setGameState(GameState.TUTORIAL);

        for (AceRacePlayer p : aceRacePlayerMap.values()) {
            p.getPlayer().teleport(map.getIntroLocation());
            p.reset();
        }

        lapOne = new AceRacePlayer[map.checkpoints.size()+1][aceRacePlayerMap.size()];
        lapTwo = new AceRacePlayer[map.checkpoints.size()+1][aceRacePlayerMap.size()];
        lapThree = new AceRacePlayer[map.checkpoints.size()+1][aceRacePlayerMap.size()];

        setTimer(TUTORIAL_TIME);
        startMinecartSystem();
    }

    @Override
    public void onRestart() {
        for (AceRacePlayer p : aceRacePlayerMap.values()) {
            p.reset();
        }
        stopMinecartSystem();
    }

    @EventHandler
    public void onEntityExplode(EntityExplodeEvent event) {
        Entity explodingEntity = event.getEntity();
        boolean isFireball = explodingEntity instanceof Fireball;
        boolean isTNT = explodingEntity instanceof TNT || explodingEntity instanceof TNTPrimed;

        if (!isFireball && !isTNT) return;
        Location center = event.getLocation();
        double radius = isTNT ? 4.0 : 3.0;

        List<Player> players = center.getWorld().getPlayers();

        if (isTNT) {
            Entity tnt = event.getEntity();
            Participant powerupUser = PowerupHandler.getTNTMap().get(tnt);
            if (powerupUser == null) return;
            for (Player p : players) {
                if (p.getLocation().distance(center) <= radius) {
                    AceRacePlayer acePlayer = getGamePlayer(p);
                    if (acePlayer != null && !PowerupHandler.getStarPlayers().contains(p) && !(powerupUser.getTeam().equals(acePlayer.getParticipant().getTeam()))) {
                        int checkpoint = acePlayer.checkpoint;
                        p.teleport(map.getRespawns().get((checkpoint == 0) ? map.mapLength - 1 : checkpoint - 1));
                        p.removePotionEffect(PotionEffectType.SPEED);
                        p.setFireTicks(0);

                        p.sendMessage(ChatColor.RED + "You were blown up by " + powerupUser.getFormattedName() + ChatColor.RESET + ChatColor.RED + "!");
                    }
                }
            }
        } else {
            Fireball fireball = (Fireball) event.getEntity();
            Participant powerupUser = Participant.getParticipant((Player) fireball.getShooter());
            if (powerupUser == null) return;
            for (Player p : players) {
                if (p.getLocation().distance(center) <= radius) {
                    AceRacePlayer acePlayer = getGamePlayer(p);
                    if (acePlayer != null && !PowerupHandler.getStarPlayers().contains(p) && !(powerupUser.getTeam().equals(acePlayer.getParticipant().getTeam()))) {
                        PowerupHandler.stunPlayer(p);
                        p.removePotionEffect(PotionEffectType.SPEED);
                        p.setFireTicks(0);

                        p.sendMessage(ChatColor.RED + "You were blown up by " + powerupUser.getFormattedName() + ChatColor.RESET + ChatColor.RED + "!");
                    }
                }
            }
        }

        event.blockList().clear();
    }

    public void events() {
        if (getState().equals(GameState.TUTORIAL)) {
            if (timeRemaining == 0) {
                Bukkit.broadcastMessage(ChatColor.BOLD + "" + ChatColor.YELLOW + "Practice Over!");
                for (AceRacePlayer p : aceRacePlayerMap.values()) {
                    for (Material m : PowerupHandler.getPowerupMaterials()) {
                        p.getPlayer().getInventory().remove(m);
                    }

                    p.getPlayer().setVelocity(new Vector(0,0,0));
                    p.getPlayer().removePotionEffect(PotionEffectType.SPEED);
                    p.getPlayer().sendTitle(ChatColor.RED + "" + ChatColor.BOLD + "Practice Over!", "", 0, 60, 20);
                    p.getPlayer().getInventory().remove(SPECTATOR_ITEM);
                    p.getPlayer().getInventory().remove(Material.RED_DYE);
                    p.getPlayer().getInventory().remove(Material.YELLOW_DYE);
                    p.getPlayer().getInventory().remove(Material.LIME_DYE);
                    p.getPlayer().getInventory().remove(Material.PURPLE_DYE);

                    createLine(6, ChatColor.GREEN.toString()+ChatColor.BOLD+"Lap: " + ChatColor.RESET+"1/3", p.getParticipant());
                }
                setGameState(GameState.END_ROUND);
                timeRemaining = 5;
            } else if (!finishedIntro && timeRemaining > 0 && timeRemaining % 7 == 0 && timeRemaining != TUTORIAL_TIME-30) {
                Introduction();
            } else if (!finishedIntro && timeRemaining == TUTORIAL_TIME-30){
                MBC.getInstance().sendMutedMessages();
                finishedIntro = true;
            } else if (timeRemaining == 60) {
                Bukkit.broadcastMessage(ChatColor.RED + "" + ChatColor.BOLD + "One minute left of practice!");
                for (AceRacePlayer p : aceRacePlayerMap.values()) {
                    for (Material m : PowerupHandler.getPowerupMaterials()) {
                        p.getPlayer().getInventory().remove(m);
                    }
                    p.getPlayer().getInventory().remove(Material.PURPLE_DYE);
                    p.getPlayer().getInventory().remove(SPECTATOR_ITEM.getType());
                }
            }
        } else if (getState().equals(GameState.END_ROUND)) {
            if (timeRemaining <= 0) {
                map.setBarriers(true);
                for (AceRacePlayer p : aceRacePlayerMap.values()) {
                    p.getPlayer().teleport(map.getIntroLocation());
                    p.checkpoint = 0;
                }
                setGameState(GameState.STARTING);
                timeRemaining = 20;
            }
        } else if (getState().equals(GameState.STARTING)) {
            if (timeRemaining > 0) {
                startingCountdown();
                mapCreator(map.mapName, map.creatorName);
                if (timeRemaining == 11) {
                    for (Player p : Bukkit.getOnlinePlayers()) {
                        p.playSound(p, "sfx.ace_race_starting", SoundCategory.RECORDS, 0.75f, 1);
                    }
                }
            } else {
                setGameState(GameState.ACTIVE);
                map.setBarriers(false);
                timeRemaining = 720;
                startingTime = System.currentTimeMillis();
                for (Player p : Bukkit.getOnlinePlayers()) {
                    p.playSound(p, "sfx.started_ring", SoundCategory.RECORDS, 0.75f, 1);
                    p.playSound(p, "igm.ace_race", SoundCategory.RECORDS, 1, 1);
                }
            }
        } else if (getState().equals(GameState.ACTIVE)) {
            if (timeRemaining == 30) {
                Bukkit.broadcastMessage(ChatColor.RED + "" + ChatColor.BOLD + "30 seconds remaining!");
            } else if (timeRemaining <= 0) {
                stopMinecartSystem();
                gameOverGraphics();
                for (Player p : Bukkit.getOnlinePlayers()) {
                    p.stopSound("igm.ace_race", SoundCategory.RECORDS);
                }
                for (AceRacePlayer p : aceRacePlayerMap.values()) {
                    if (!(p.getPlayer().getGameMode().equals(GameMode.SPECTATOR))) {
                        flightEffects(p.getParticipant());
                        p.getPlayer().sendMessage(ChatColor.RED + "Better luck next time!");
                    }
                }
                setGameState(GameState.END_GAME);
                timeRemaining = 42;
            }
            else if (timeRemaining % 157 == 92) {
                for (Player p : Bukkit.getOnlinePlayers()) {
                    p.stopSound("igm.ace_race", SoundCategory.RECORDS);
                    p.playSound(p, "igm.ace_race", SoundCategory.RECORDS, 1, 1);
                }
            }
        } else if (getState().equals(GameState.END_GAME)) {
            if (timeRemaining == 41) {
                for (Participant p : MBC.getInstance().getPlayers()) {
                    MBC.getInstance().showPlayers(p);
                }
            }
            if (timeRemaining == 40) {
                Bukkit.broadcastMessage(ChatColor.AQUA + "" + ChatColor.BOLD + "Fastest Laps: ");
            } else if (timeRemaining == 36) {
                topLaps();
            } else if (timeRemaining < 34){
                gameEndEvents();
            }
        }
    }

    //*
    //  Move player to newPlace on currentPlacements leaderboard in manner which makes logical sense. Returns number of other players passed if any were passed, or 0 otherwise.
    // */
    public int placementListChange(int newPlace, AceRacePlayer p) {
        int oldPlace = currentPlacements.indexOf(p);
        if (oldPlace == -1) {
            currentPlacements.set(newPlace-1, p); 
            // if this is the first checkpoint that AceRacePlayer is passing, then the spot they get is the first time anyone is getting that spot. Thus they just get it.
            return 0;
        } 
        else if (oldPlace > newPlace) { 
            for (int i = oldPlace-1; i > newPlace-1; i--) {
                AceRacePlayer old = currentPlacements.get(i-1);
                currentPlacements.set(i, old);
            }
            currentPlacements.set(newPlace-1, p);
            // in this scenario a player is currently at position newPlace-1, moving UP. so all players from newplace to oldplace move down. 
            return oldPlace-newPlace;
        }
        else if (oldPlace == newPlace) {
            // nothing happens. this will either happen if you dont move your spot and neither do the people around u, or if someone passes you.
            return 0;
        }
        else {
            // i dont think this will ever happen but if it does i have a failsafe
            Bukkit.broadcastMessage("this isn't supposed to happen i think");
            return -1;
        }
    }

    public void loadPlayers() {
        ItemStack trident = new ItemStack(Material.TRIDENT);
        ItemMeta itemMeta = trident.getItemMeta();
        itemMeta.setUnbreakable(true);
        trident.setItemMeta(itemMeta);
        trident.addEnchantment(Enchantment.RIPTIDE, 1);

        ItemStack leatherBoots = new ItemStack(Material.LEATHER_BOOTS);
        leatherBoots.addEnchantment(Enchantment.DEPTH_STRIDER, 1);

        ItemStack redDye = new ItemStack(Material.RED_DYE);
        ItemMeta redMeta = redDye.getItemMeta();
        redMeta.setDisplayName(ChatColor.BOLD + "" + ChatColor.RED + "Return To Start");
        redDye.setItemMeta(redMeta);

        ItemStack yellowDye = new ItemStack(Material.YELLOW_DYE);
        ItemMeta yellowMeta = redDye.getItemMeta();
        yellowMeta.setDisplayName(ChatColor.BOLD + "" + ChatColor.YELLOW + "Last Checkpoint");
        yellowDye.setItemMeta(yellowMeta);

        ItemStack limeDye = new ItemStack(Material.LIME_DYE);
        ItemMeta limeMeta = limeDye.getItemMeta();
        limeMeta.setDisplayName(ChatColor.BOLD + "" + ChatColor.GREEN + "Next Checkpoint");
        limeDye.setItemMeta(limeMeta);

        ItemStack practicePowerup = new ItemStack(Material.PURPLE_DYE);
        ItemMeta purpleMeta = practicePowerup.getItemMeta();
        purpleMeta.setDisplayName(ChatColor.BOLD + "" + ChatColor.DARK_PURPLE + "Practice Powerup");
        practicePowerup.setItemMeta(purpleMeta);

        for (Participant p : MBC.getInstance().getPlayers()) {
            p.getInventory().clear();
            p.getInventory().addItem(redDye);
            p.getInventory().addItem(yellowDye);
            p.getInventory().addItem(limeDye);
            p.getInventory().addItem(practicePowerup);
            p.getInventory().setItem(8, SPECTATOR_ITEM);
            p.getInventory().setBoots(p.getTeam().getColoredLeatherArmor(leatherBoots));

            p.getPlayer().addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, PotionEffect.INFINITE_DURATION, 10, false, false));
            p.getPlayer().addPotionEffect(new PotionEffect(PotionEffectType.WEAKNESS, PotionEffect.INFINITE_DURATION, 10, false, false));
            p.getPlayer().addPotionEffect(new PotionEffect(PotionEffectType.SATURATION, PotionEffect.INFINITE_DURATION, 10, false, false));
            p.getPlayer().addPotionEffect(new PotionEffect(PotionEffectType.DOLPHINS_GRACE, PotionEffect.INFINITE_DURATION, 1, false, false));
            p.getPlayer().addPotionEffect(new PotionEffect(PotionEffectType.NIGHT_VISION, PotionEffect.INFINITE_DURATION, 1, false, false));
            p.board.getTeam(p.getTeam().getTeamFullName()).setOption(Team.Option.COLLISION_RULE, Team.OptionStatus.NEVER);

            aceRacePlayerMap.put(p.getPlayer().getUniqueId(), new AceRacePlayer(p, this));
        }
    }

    @EventHandler
    public void onMove(PlayerMoveEvent e) {
        if (e.getPlayer().getGameMode() == GameMode.SPECTATOR && map.checkDeath(e.getPlayer().getLocation())) {
            e.getPlayer().teleport(map.respawns.getFirst());
            return;
        }

        if (e.getPlayer().getGameMode() != GameMode.SPECTATOR) {
            Player mover = e.getPlayer();
            for (Participant p : MBC.getInstance().getPlayers()) {
                Player player = p.getPlayer();
                AceRacePlayer checker = getGamePlayer(player);
                if (mover != player && player.getGameMode() != GameMode.SPECTATOR && (getState().equals(GameState.TUTORIAL) || getState().equals(GameState.ACTIVE))) {
                    double diffX = player.getX() - mover.getX();
                    double diffY = player.getY() - mover.getY();
                    double diffZ = player.getZ() - mover.getZ();
                    if (Math.sqrt(diffX*diffX + diffY*diffY + diffZ*diffZ) <= 5) {
                    }
                    else if(checker.checkHiddenPlayer(mover) && Math.sqrt(diffX*diffX + diffY*diffY + diffZ*diffZ) <= 10) {
                    }
                    else {
                    }
                }
            }
        }

        Player p = e.getPlayer();
        AceRacePlayer player = getGamePlayer(p);
        if (player == null) return;

        if (map.checkDeath(p.getLocation())) {
            int checkpoint = player.checkpoint;
            p.teleport(map.getRespawns().get((checkpoint == 0) ? map.mapLength-1 : checkpoint-1));
            p.removePotionEffect(PotionEffectType.SPEED);
            p.setFireTicks(0);
        }

        // Attempt to set a checkpoint when a player lands on a special block.
        Material landingBlock = e.getTo().getBlock().getRelative(BlockFace.DOWN).getType();
        if (landingBlock == MBC.MEGA_BOOST_PAD || landingBlock == MBC.JUMP_PAD || landingBlock == MBC.BOOST_PAD) {
            player.setCheckpoint(false);
            return;
        }

        // Attempt to set a checkpoint whenever a carpet block is reached.
        // If powerups are enabled, provide a powerup on black carpet.
        Material block = e.getTo().getBlock().getType();
        player.setCheckpoint(map.powerups && getState() == GameState.ACTIVE);
    }

    public AceRacePlayer getGamePlayer(Player p) {
        return aceRacePlayerMap.get(p.getUniqueId());
    }

    public int checkpointPlacement(AceRacePlayer p, int lap, int checkpoint) {
        if (checkpoint != map.checkpoints.size()) {
            checkpoint = checkpoint % map.checkpoints.size();
        }
        switch(lap) {
            case 1:
                for (int i = 0; i < lapOne[checkpoint].length; i++) {
                    if (lapOne[checkpoint][i] == p) {
                        return -1;
                    }
                    if (lapOne[checkpoint][i] == null) {
                        lapOne[checkpoint][i] = p;
                        return (i+1);
                    }
                }
                return -1;
            case 2:
                for (int i = 0; i < lapTwo[checkpoint].length; i++) {
                    if (lapTwo[checkpoint][i] == p) {
                        return -1;
                    }
                    if (lapTwo[checkpoint][i] == null) {
                        lapTwo[checkpoint][i] = p;
                        return (i+1);
                    }
                }
                return -1;
            case 3:
                for (int i = 0; i < lapThree[checkpoint].length; i++) {
                    if (lapThree[checkpoint][i] == p) {
                        return -1;
                    }
                    if (lapThree[checkpoint][i] == null) {
                        lapThree[checkpoint][i] = p;
                        return (i+1);
                    }
                }
                return -1;
            default:
                return -1;
        }
    }

    public void lastCheckpoint(Player p) {
        AceRacePlayer player = getGamePlayer(p);
        int checkpoint = player.checkpoint;
        player.checkpointSetter(checkpoint-1);
        p.teleport(map.getRespawns().get((checkpoint == 0) ? map.mapLength-1 : checkpoint-1));
        p.removePotionEffect(PotionEffectType.SPEED);
        p.setFireTicks(0);
    }

    public void nextCheckpoint(Player p) {
        AceRacePlayer player = getGamePlayer(p);
        int checkpoint = player.checkpoint;
        player.checkpointSetter(checkpoint+1);
        p.teleport(map.getRespawns().get(checkpoint));
        p.removePotionEffect(PotionEffectType.SPEED);
        p.setFireTicks(0);
    }

    public void firstCheckpoint(Player p) {
        AceRacePlayer player = getGamePlayer(p);
        player.checkpointSetter(0);
        p.teleport(map.getRespawns().get(0));
        p.removePotionEffect(PotionEffectType.SPEED);
        p.setFireTicks(0);
    }

    public void topLaps() {
        StringBuilder topFive = new StringBuilder();
        int counter = 0;

        for (Long l : fastestLaps.keySet()) {
            for (int i = 0; i < fastestLaps.get(l).size(); i++) {
                topFive.append(String.format((counter+1) + ". %-18s %-9s\n", fastestLaps.get(l).get(i), new SimpleDateFormat("m:ss.S").format(new Date(l))));
            }
            counter++;
        }
        Bukkit.broadcastMessage(topFive.toString());
    }

    @EventHandler
    public void onDrop(PlayerDropItemEvent e) {
        if (!e.getPlayer().getLocation().getWorld().equals(map.getWorld())) return;
        e.setCancelled(true);
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent e) {
        Material i = e.getCurrentItem().getType();
        if (i == null) e.setCancelled(true);
        if (i.equals(Material.LEATHER_BOOTS)) e.setCancelled(true);

        if (!(e.getWhoClicked() instanceof Player player)) return;

        int slot = e.getSlot();

        if (slot == 8) {
            e.setCancelled(true);
        }
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent e) {
        if (e.getPlayer().getGameMode() == GameMode.SPECTATOR) return;
        if (e.getAction() == Action.RIGHT_CLICK_BLOCK || e.getAction() == Action.RIGHT_CLICK_AIR) {
            AceRacePlayer p = getGamePlayer(e.getPlayer());
            Material playerItem = e.getPlayer().getInventory().getItemInMainHand().getType();
            if (playerItem == Material.RED_DYE || playerItem == Material.YELLOW_DYE || playerItem == Material.LIME_DYE) {
                int time = p.cooldownTimer;
                if (time < timeRemaining) {
                    p.getPlayer().sendMessage(ChatColor.RED + "Please wait a moment before using an item again!");
                    e.setCancelled(true);
                    return;
                } else {
                    p.cooldownTimer = timeRemaining - 2;
                }
                if (playerItem == Material.RED_DYE) firstCheckpoint(e.getPlayer());
                else if (playerItem == Material.YELLOW_DYE) lastCheckpoint(e.getPlayer());
                else nextCheckpoint(e.getPlayer());
            } else if (playerItem == Material.PURPLE_DYE) {
                if (getState() == GameState.TUTORIAL && timeRemaining > 60) {
                    e.getPlayer().sendMessage(ChatColor.YELLOW + "Powerups will be disabled with 1 minute remaining!");
                    PowerupHandler.givePowerupTutorial(p, e.getPlayer().getInventory().getHeldItemSlot());
                } else {
                    e.getPlayer().sendMessage(ChatColor.RED + "Powerups have been disabled!");
                    for (Material m : PowerupHandler.getPowerupMaterials()) {
                        e.getPlayer().getInventory().remove(m);
                    }
                    e.getPlayer().getInventory().remove(Material.PURPLE_DYE);
                    e.getPlayer().getInventory().remove(Material.ENDER_EYE);
                }
            } else if (playerItem == SPECTATOR_ITEM.getType()) {
                Player player = p.getPlayer();
                if (getState() == GameState.TUTORIAL && timeRemaining <= 60) {
                    for (Material m : PowerupHandler.getPowerupMaterials()) {
                        player.getInventory().remove(m);
                    }
                    player.getInventory().remove(Material.PURPLE_DYE);
                    player.getInventory().remove(Material.ENDER_EYE);
                }
                Location loc = player.getLocation();
                player.sendMessage(String.format(ChatColor.GREEN + "You've entered spectator view for %d seconds!", SPECTATOR_TIME_TICKS / 20));
                player.sendMessage(ChatColor.YELLOW + "This item will disappear with one minute remaining.");
                player.setGameMode(GameMode.SPECTATOR);
                Bukkit.getScheduler().scheduleSyncDelayedTask(MBC.getInstance().getPlugin(), () -> {
                    player.setGameMode(GameMode.ADVENTURE);
                    player.teleport(loc);
                }, SPECTATOR_TIME_TICKS);
            } else {
                Player player = p.getPlayer();
                // in all other cases, consider a powerup to be used.
                // PowerupHandler.usePowerup() will determine appropriate effects if a powerup is used.
                // if a powerup is not used, no additional effects will occur, and the event will not be cancelled.
                if (getState() == GameState.TUTORIAL && timeRemaining <= 60) {
                    player.sendMessage(ChatColor.RED + "Powerups have been disabled!");
                    for (Material m : PowerupHandler.getPowerupMaterials()) {
                        player.getInventory().remove(m);
                    }
                    player.getInventory().remove(Material.PURPLE_DYE);
                    player.getInventory().remove(Material.ENDER_EYE);
                } else {
                    Material m = player.getInventory().getItemInMainHand().getType();
                    if (!player.hasCooldown(m)) {
                        PowerupHandler.usePowerup(p, playerItem, e.getAction() == Action.RIGHT_CLICK_BLOCK, getState() == GameState.TUTORIAL && timeRemaining > 60);
                    }
                }
            }
        }

        if(e.getAction() == Action.RIGHT_CLICK_BLOCK) {
            Set<Material> trapdoorList = Set.of(Material.OAK_TRAPDOOR, Material.DARK_OAK_TRAPDOOR, Material.SPRUCE_TRAPDOOR, Material.BIRCH_TRAPDOOR,
                    Material.ACACIA_TRAPDOOR, Material.CHERRY_TRAPDOOR, Material.MANGROVE_TRAPDOOR, Material.JUNGLE_TRAPDOOR,
                    Material.CRIMSON_TRAPDOOR, Material.WARPED_TRAPDOOR);
            if(trapdoorList.contains(e.getClickedBlock().getType())) e.setCancelled(true);
        }
    }

    @EventHandler
    public void onSnowballHit(ProjectileHitEvent event) {
        if (!(event.getEntity() instanceof Snowball snowball)) return;
        Entity hitEntity = event.getHitEntity();
        if (!(hitEntity instanceof Player victim)) return;

        Participant victimEventPlayer = Participant.getParticipant(victim);
        if (victimEventPlayer == null || PowerupHandler.getStarPlayers().contains(victimEventPlayer.getPlayer())) return;

        ProjectileSource shooterSource = snowball.getShooter();
        if (!(shooterSource instanceof Player attacker)) {
            return;
        }
        Participant attackerEventPlayer = Participant.getParticipant(attacker);
        if (attackerEventPlayer == null || attackerEventPlayer.getTeam().equals(victimEventPlayer.getTeam())) return;
        String attackerName = attackerEventPlayer.getFormattedName();


        boolean success = PowerupHandler.stunPlayer(victim);
        if (success) {
            victim.sendMessage(ChatColor.RED + "You were slowed by " + attackerName + ChatColor.RESET + ChatColor.RED + "!");
        }
    }

    //@EventHandler
    //public void onSpearUse(PlayerItemDamageEvent event) {
        //Bukkit.broadcastMessage("checkeone");
        //if (event.getItem().getType().equals(Material.GOLDEN_SPEAR)) {
            //Bukkit.broadcastMessage("check two");
            //PowerupHandler.useGoldenLunge(event.getPlayer());
        //}
    //}

    @EventHandler
    private void onAttack(EntityDamageByEntityEvent e) {
        e.setCancelled(true);

        if (!(e.getEntity() instanceof Player) || !(e.getDamager() instanceof Player)) {
            return;
        }

        Participant damager = Participant.getParticipant((Player) e.getDamager());
        Participant victim = Participant.getParticipant((Player) e.getEntity());
        if (damager == null || victim == null) {
            return;
        }

        if (!PowerupHandler.getStarPlayers().contains(damager.getPlayer()) || damager.getTeam().equals(victim.getTeam())) {
            return;
        }

        boolean success = PowerupHandler.stunPlayer(victim.getPlayer());
        if (success) {
            victim.getPlayer().sendMessage(ChatColor.RED + "You were stunned by " + damager.getFormattedName() + ChatColor.RESET + ChatColor.RED + "!");
        }
    }

    /**
     * Handle filtering area cloud affected entities.
     * See the corresponding implementation in the PowerupHandler.java class.
     *
     * @see PowerupHandler handleAreaCloudEffect
     * @param e Standard event for area cloud effect application.
     */
    @EventHandler
    private void onAreaCloud(AreaEffectCloudApplyEvent e) {
        if (map.powerups)
            PowerupHandler.handleAreaCloudEffect(e.getEntity(), e.getAffectedEntities().iterator());
    }

    /**
     * Prevent inventory manipulation with offhand
     * @param e PlayerSwapHandItemsEvent
     */
    @EventHandler
    public void swapOffhand(PlayerSwapHandItemsEvent e) {
        e.setCancelled(true);
    }

    @EventHandler
    public void onReconnect(PlayerJoinEvent e) {
        AceRacePlayer p = getGamePlayer(e.getPlayer());
        if (p == null) return;
        p.setPlayer(e.getPlayer());
    }
}
