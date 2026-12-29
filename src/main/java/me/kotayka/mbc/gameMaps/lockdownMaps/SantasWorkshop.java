package me.kotayka.mbc.gameMaps.lockdownMaps;

import me.kotayka.mbc.MBC;
import me.kotayka.mbc.Participant;
import me.kotayka.mbc.MBCTeam;
import me.kotayka.mbc.games.Lockdown;
import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.block.BrewingStand;
import org.bukkit.block.Chest;
import org.bukkit.block.Container;
import org.bukkit.block.Skull;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class SantasWorkshop extends LockdownMap {
    private final Location CENTER = new Location(getWorld(), -1063, 100, 1063);
    private final Location[] SPAWNS = {
        new Location(getWorld(), 44, 3, -34), // (0,2)
        new Location(getWorld(), 161, 3, -34), // (0,5) (corner)
        new Location(getWorld(), 161, 3, 83), // (3,5)
        new Location(getWorld(), 83, 3, 161), // (5,3)
        new Location(getWorld(), -34, 3, 161), // (5,0) (corner)
        new Location(getWorld(), -34, 3, 44), // (2,0)
    };

    private MBCTeam[] teamSpawns = new MBCTeam[6];

    public SantasWorkshop(Lockdown lockdown) {
        super(lockdown);
        super.mapName = "Santa's Workshop";
        super.creatorName = "bigkirbypuff_, Pengu1n__, CodedWatermelon";
        Location[][] w = new Location[6][6];

        int x = -34;
        int z = -34;
        for (int i = 0; i <6; i++) {
            for (int j = 0; j < 6; j++) {
                if ((i == 0 && j == 0) || (i == 5 && j == 5) || (i == 2 && j == 0) || (i == 0 && j == 2) || (i == 3 && j == 5) || (i == 5 && j == 3)) w[i][j] = new Location(Bukkit.getWorld("Lockdown"), x, 2, z);
                else if ((i == 4 && j == 0) || (i == 0 && j == 4) || (i == 5 && j == 1) || (i == 1 && j == 5)) w[i][j] = new Location(Bukkit.getWorld("Lockdown"), x, 3, z);
                else if ((i == 1 && j == 0) || (i == 0 && j == 1) || (i == 5 && j == 4) || (i == 4 && j == 5) || (i == 1 && j == 3) || (i == 3 && j == 1) || (i == 2 && j == 4) || (i == 4 && j == 2)) w[i][j] = new Location(Bukkit.getWorld("Lockdown"), x, 5, z);
                else w[i][j] = new Location(Bukkit.getWorld("Lockdown"), x, 1, z);
                x+=39;
            }
            z+=39;
            x= -34;
        }
        // (0, 3) and (3, 0) and (5, 2) and (2, 5) and (0, 5) and (5, 0) and (1, 1) and (4, 4) and (2, 1) and (1, 2) and (3, 4) and (4, 3) and (1, 4) and (4, 1): y =1
        // (0, 0) and (5, 5) and (0, 2) and (2, 0) and (3, 5) and (5, 3): y=2
        // (0, 4) and (4, 0) and (5, 1) and (1, 5): y=3
        // (1, 0) and (0, 1) and (5, 4) and (4, 5) and (1, 3) and (3, 1) and (2, 4) and (4, 2): y=5
        

        loadWorld(CENTER, w) ;
    }

    /**
     * Resets map to default state using a copy of the map stored elsewhere in the world.
     * O(3million) ~ O(1) trust (not really actually this takes like a second)
     * there is also probably a better way to do this but nah
     */
    public void resetMap() {
        LOCKDOWN.resetMaps();

        // reset world (center @ -1063, 100, 1063)
        int x = -1180;
        int y = 97;
        int z = 946;
        World world = getWorld(); // convenience
        for (int mapX = -53; mapX <= 189; mapX++) {
            for (int mapY = 0; mapY <= 45; mapY++) {
                for (int mapZ = -53; mapZ <= 189; mapZ++) {
                    Block originalBlock = world.getBlockAt(x, y, z);
                    Block possiblyChangedBlock = world.getBlockAt(mapX, mapY, mapZ);
                    if (!(originalBlock.getType().name().equals(possiblyChangedBlock.getType().name()))) {
                        possiblyChangedBlock.setType(originalBlock.getType());
                        possiblyChangedBlock.setBlockData(originalBlock.getBlockData());
                    }

                    BlockState sourceState = originalBlock.getState();
                    BlockState targetState = possiblyChangedBlock.getState();
                    targetState.setType(sourceState.getType());
                    targetState.setBlockData(sourceState.getBlockData());

                    if(sourceState instanceof Skull && targetState instanceof Skull) {
                    Skull sourceSkull = (Skull) sourceState;
                    Skull targetSkull = (Skull) targetState;
            
                    if (sourceSkull.getOwnerProfile() != null) targetSkull.setOwnerProfile(sourceSkull.getOwnerProfile());
                    
                    targetSkull.setBlockData(sourceSkull.getBlockData());
                    targetSkull.update();
                    }
                    
                    z++;
                }
                z = 946;
                y++;
            }
            y = 97;
            x++;
        }
        removeEntities();
        //backup at 500 0 500
    }


    public MBCTeam[] teamSpawnLocations() {
        return teamSpawns;
    }

    public void resetTeamSpawnLocations() {
        MBCTeam[] spawns = new MBCTeam[6];
        teamSpawns = spawns;
    }

    public void spawnPlayers(int roundNum) {
        ArrayList<Location> indexSpawns = new ArrayList<>(SPAWNS.length);
        indexSpawns.addAll(Arrays.asList(SPAWNS));

        resetTeamSpawnLocations();

        ArrayList<MBCTeam> teamList = roundNumToList(roundNum);
        for (int i = 0; i < teamList.size(); i++) {
            MBCTeam t = teamList.get(i);
            if (t == null) continue;
            for (Participant p : t.teamPlayers) {
                Location spawn = indexSpawns.get(i);
                p.getPlayer().teleport(spawn);
                p.getPlayer().setGameMode(GameMode.ADVENTURE);
            }

            int spawnIndex = indexSpawns.indexOf(indexSpawns.get(i));
            teamSpawns[spawnIndex] = t;
        }
    }

    public ArrayList<MBCTeam> roundNumToList(int i) {
        switch(i) {
            case 2: return roundTwoSpawns();
            case 3: return roundThreeSpawns();
            case 1: return roundOneSpawns();
            default: return roundOneSpawns();
        }
    }

    @Override
    public void removeBarriers() {
        for (Location l : SPAWNS) {
            for (int x_offset = -2; x_offset <= 2; x_offset++) {
                for (int y_offset = 0; y_offset <= 3; y_offset++) {
                    for (int z_offset = -2; z_offset <= 2; z_offset++) {
                        if (getWorld().getBlockAt(l.getBlockX() + x_offset, l.getBlockY() + y_offset, l.getBlockZ() + z_offset).getType().equals(Material.BARRIER)) {
                            getWorld().getBlockAt(l.getBlockX() + x_offset, l.getBlockY() + y_offset, l.getBlockZ() + z_offset).setType(Material.AIR);
                        }
                    }
                }
            }
        }
    }

    @Override
    public void addBarriers() {
        for (Location l : SPAWNS) {
            for (int x_offset = -2; x_offset <= 2; x_offset++) {
                for (int y_offset = 0; y_offset <= 3; y_offset++) {
                    for (int z_offset = -2; z_offset <= 2; z_offset++) {
                        if (x_offset == -2 || x_offset== 2 || z_offset==-2|| z_offset == 2) {
                            if (getWorld().getBlockAt(l.getBlockX() + x_offset, l.getBlockY() + y_offset, l.getBlockZ() + z_offset).getType().equals(Material.AIR)) {
                                getWorld().getBlockAt(l.getBlockX() + x_offset, l.getBlockY() + y_offset, l.getBlockZ() + z_offset).setType(Material.BARRIER);
                            }
                        }
                        
                    }
                }
            }
        }
    }

    @Override
    public ArrayList<MBCTeam> roundOneSpawns() {
        ArrayList<MBCTeam> teamList = new ArrayList<>(SPAWNS.length);
        for (MBCTeam t : MBC.getInstance().getValidTeams()) {
            teamList.add(t);
        }

        Collections.shuffle(teamList);

        MBCTeam[] originalTeamOrder = new MBCTeam[6];
        
        for (int i = 0; i < originalTeamOrder.length; i++) {
            if (i == teamList.size()) break;
            originalTeamOrder[i] = teamList.get(i);
        }

        setTeamOrder(originalTeamOrder);

        return teamList;
    }

    @Override
    public ArrayList<MBCTeam> roundTwoSpawns() {
        ArrayList<MBCTeam> teamList = new ArrayList<>(SPAWNS.length);
        MBCTeam[] originalTeamOrder = getTeamOrder();

        teamList.add(originalTeamOrder[3]);
        teamList.add(originalTeamOrder[0]);
        teamList.add(originalTeamOrder[4]);
        teamList.add(originalTeamOrder[2]);
        teamList.add(originalTeamOrder[5]);
        teamList.add(originalTeamOrder[1]);

        return teamList;
    }

    @Override
    public ArrayList<MBCTeam> roundThreeSpawns() {
        ArrayList<MBCTeam> teamList = new ArrayList<>(SPAWNS.length);
        MBCTeam[] originalTeamOrder = getTeamOrder();

        teamList.add(originalTeamOrder[1]);
        teamList.add(originalTeamOrder[2]);
        teamList.add(originalTeamOrder[0]);
        teamList.add(originalTeamOrder[5]);
        teamList.add(originalTeamOrder[3]);
        teamList.add(originalTeamOrder[4]);

        return teamList;
    }

    @Override
    public void spawnPlayers() {
        spawnPlayers(1);
    }

}
