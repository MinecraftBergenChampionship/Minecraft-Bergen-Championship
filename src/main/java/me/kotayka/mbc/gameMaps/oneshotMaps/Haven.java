package me.kotayka.mbc.gameMaps.oneshotMaps;

import me.kotayka.mbc.partygames.OneShot;
import org.bukkit.Bukkit;
import org.bukkit.Location;

public class Haven extends OneShotMap {
    public Haven(OneShot oneshot) {
        super(oneshot);
        super.mapName = "Haven";
        super.creatorName = "Ommo";
        spawnpoints = new Location[31];
        addSpawnpoints();
        DEATH_Y = -20;
    }

    private void addSpawnpoints() {
        //attackers spawn
        spawnpoints[0] = new Location(Bukkit.getWorld("Party"), 5008, 0, -5000);
        spawnpoints[1] = new Location(Bukkit.getWorld("Party"), 4986, -2, -5004);
        spawnpoints[2] = new Location(Bukkit.getWorld("Party"), 4990, -2, -5020);
        spawnpoints[3] = new Location(Bukkit.getWorld("Party"), 4969, -2, -5019);
        spawnpoints[4] = new Location(Bukkit.getWorld("Party"), 5016, 0, -5023);


        //attackers a
        spawnpoints[5] = new Location(Bukkit.getWorld("Party"), 5027, 0, -5049);
        spawnpoints[6] = new Location(Bukkit.getWorld("Party"), 5026, -3, -5067);
        spawnpoints[7] = new Location(Bukkit.getWorld("Party"), 5062, -2, -5056);

        //attackers b
        spawnpoints[8] = new Location(Bukkit.getWorld("Party"), 5000, 0, -5043);
        spawnpoints[9] = new Location(Bukkit.getWorld("Party"), 4981, -2, -5032);
        spawnpoints[10] = new Location(Bukkit.getWorld("Party"), 4998, 0, -5060);

        //attackers c
        spawnpoints[11] = new Location(Bukkit.getWorld("Party"), 4961, -2, -5032);
        spawnpoints[12] = new Location(Bukkit.getWorld("Party"), 4961, -1, -5049);


        //defenders spawn
        spawnpoints[13] = new Location(Bukkit.getWorld("Party"), 5022, 0, -5125);
        spawnpoints[14] = new Location(Bukkit.getWorld("Party"), 5028, 0, -5102);
        spawnpoints[15] = new Location(Bukkit.getWorld("Party"), 5006, 0, -5101);
        spawnpoints[16] = new Location(Bukkit.getWorld("Party"), 4980, 0, -5082);
        spawnpoints[17] = new Location(Bukkit.getWorld("Party"), 5034, 0, -5082);
        
        //a site
        spawnpoints[18] = new Location(Bukkit.getWorld("Party"), 5054, 0, -5061);
        spawnpoints[19] = new Location(Bukkit.getWorld("Party"), 5041, 0, -5074);
        spawnpoints[20] = new Location(Bukkit.getWorld("Party"), 5060, 0, -5093);
        spawnpoints[21] = new Location(Bukkit.getWorld("Party"), 5063, 8, -5089);

        //b site and garage
        spawnpoints[22] = new Location(Bukkit.getWorld("Party"), 5006, 0, -5093);
        spawnpoints[23] = new Location(Bukkit.getWorld("Party"), 5002, 0, -5073);
        spawnpoints[24] = new Location(Bukkit.getWorld("Party"), 5011, 0, -5073);
        spawnpoints[25] = new Location(Bukkit.getWorld("Party"), 4989, 0, -5073);
        spawnpoints[26] = new Location(Bukkit.getWorld("Party"), 4978, -2, -5056);


        //c site
        spawnpoints[27] = new Location(Bukkit.getWorld("Party"), 4966, -1, -5062);
        spawnpoints[28] = new Location(Bukkit.getWorld("Party"), 4969, 2, -5076);
        spawnpoints[29] = new Location(Bukkit.getWorld("Party"), 4949, -1, -5087);
        spawnpoints[30] = new Location(Bukkit.getWorld("Party"), 4969, -1, -5092);
        
        
    }
}
