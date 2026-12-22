package gg.mbc.event.games.tgttos;

import gg.mbc.util.MBCUtils;
import gg.mbc.world.MapData;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.Location;
import org.bukkit.entity.EntityType;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.Objects;
import java.util.function.Consumer;

public class TGTTOSMapData {
    @NotNull static final World world = Objects.requireNonNull(Bukkit.getWorld(MBCUtils.TGTTOS_WORLD_NAME));
    private final MapData data;
    private final Location[] spawnLocations;
    private final Location[] endLocations;
    @Nullable private ItemStack[] items = null;
    private final int deathY;
    private final Consumer<Boolean> barrierFunction;

    TGTTOSMapData(MapData data, Location[] spawnLocations,
                  Location[] endLocations, @Nullable ItemStack[] items, int deathY, Consumer<Boolean> setBarriers) {
        this.data = data;
        this.spawnLocations = spawnLocations;
        this.items = items;
        this.endLocations = endLocations;
        this.deathY = deathY;
        this.barrierFunction = setBarriers;
    }

    public static TGTTOSMapData loadMap(String map) {
        return TGTTOSMapFactory.createMap(map);
    }

    public void spawnChickens(int count) {
        for (int i = 0; i < count; i++) {
            world.spawnEntity(getEndLocation(), EntityType.CHICKEN);
        }
    }

    public Location getEndLocation() {
        if (endLocations.length < 2) {
            return endLocations[0];
        }

        double x1 = Math.min(endLocations[0].getX(), endLocations[1].getX());
        double y1 = Math.min(endLocations[0].getY(), endLocations[1].getY());
        double z1 = Math.min(endLocations[0].getZ(), endLocations[1].getZ());

        double x2 = Math.max(endLocations[0].getX(), endLocations[1].getX());
        double y2 = Math.max(endLocations[0].getY(), endLocations[1].getY());
        double z2 = Math.max(endLocations[0].getZ(), endLocations[1].getZ());

        return new Location(world, Math.random()*(x2-x1)+x1, Math.random()*(y2-y1)+y1, Math.random()*(z2-z1)+z1);
    }

    /**
     * Sets map b. True enables b, False disables them.
     * @param barriersEnabled Whether to raise b. True enables b, False disables them.
     */
    public void setBarriers(boolean barriersEnabled) {
        this.barrierFunction.accept(barriersEnabled);
    }


    @Override
    public int hashCode() {
        return data.MAP_NAME().hashCode();
    }

}

/**
 * Handles loading map data for a given TGTTOSMap.
 */
class TGTTOSMapFactory {
    private static World world = TGTTOSMapData.world;
    static TGTTOSMapData createMap(String name) {
        name = name.toUpperCase();
        switch (name) {
            case "BOATS":
                return new TGTTOSMapData(new MapData("Boats", MapData.MCC_CREDIT_STRING),
                        new Location[]{new Location(world, 300, 70, -305, -90, 0), new Location(world, 300, 70, -303, -90, 0), new Location(world, 300, 70, -301, -90, 0), new Location(world, 300, 70, -299, -90, 0), new Location(world, 300, 70, -297, -90, 0), new Location(world, 300, 70, -295, -90, 0)},
                        new Location[]{new Location(world, 462, 65, -262), new Location(world, 467, 65, -269)},
                        new ItemStack[]{new ItemStack(Material.OAK_BOAT), new ItemStack(Material.SNOWBALL, 10)},
                        55,
                        (b) -> {
                            Material block = (b) ? Material.BARRIER : Material.AIR;
                            for (int y = 71; y <= 73; y++) {
                                for (int x = -106; x <= -93; x++) {
                                    world.getBlockAt(x, y, -102).setType(block);
                                }
                            }
                        }
                );
            case "ELYTRA":
                return new TGTTOSMapData(new MapData("Elytra", "bigkirbypuff_"),
                        new Location[]{new Location(world, 300, 66, 0)},
                        new Location[]{new Location(world, 448, 33, -2), new Location(world, 452, 33, 2)},
                        new ItemStack[]{new ItemStack(Material.ELYTRA), new ItemStack(Material.LEATHER_BOOTS)},
                        10,
                        (b) -> {
                            Material block = (b) ? Material.BARRIER : Material.AIR;
                            for (int z = -3; z <= 3; z++) {
                                for (int y = 65; y <= 68; y++) {
                                    world.getBlockAt(308, y, z).setType(block);
                                }
                                if (z >= -2 && z <= 2) {
                                    world.getBlockAt(308, 69, z).setType(block);
                                }
                                if (z >= -1 && z < 1) {
                                    world.getBlockAt(308, 70, z).setType(block);
                                }
                            }
                        }
                );
            case "GLIDE":
                return new TGTTOSMapData(new MapData("Glide", MapData.MCC_CREDIT_STRING),
                        new Location[]{new Location(world, 204, 70, 200), new Location(world, 202, 70, 200), new Location(world, 200, 70, 200), new Location(world, 198, 70, 200), new Location(world, 196, 70, 200), new Location(world, 194, 70, 200)},
                        new Location[]{new Location(world, 193, 87, 277), new Location(world, 203, 87, 272)},
                        new ItemStack[]{new ItemStack(Material.WHITE_WOOL), new ItemStack(Material.ELYTRA), new ItemStack(Material.SHEARS), new ItemStack(Material.SNOWBALL, 6), new ItemStack(Material.LEATHER_BOOTS)},
                        60,
                        (b) -> {
                            Material block = (b) ? Material.BARRIER : Material.AIR;
                            for (int y = 70; y <= 73; y++) {
                                if (y == 73) {
                                    // set roof to prevent elytra hopping
                                    for (int x = 193; x <= 204; x++) {
                                        for (int z = 196; z <= 201; z++) {
                                            world.getBlockAt(x, y, z).setType(block);
                                        }
                                    }
                                } else {
                                    for (int x = 193; x <= 204; x++) {
                                        world.getBlockAt(x, y, 201).setType(block);
                                    }

                                    for (int z = 196; z <= 201; z++) {
                                        world.getBlockAt(205, y, z).setType(block);
                                        world.getBlockAt(192, y, z).setType(block);
                                    }
                                }
                            }
                        }
                );
            case "MEATBALL":
                return new TGTTOSMapData(new MapData("Meatball", "iDrg & Grassy311"),
                        new Location[]{new Location(world, -106, 70, 100), new Location(world, -103, 70, 94), new Location(world, -97, 70, 94), new Location(world, -94, 70, 100), new Location(world, -97, 70, 106), new Location(world, -103, 70, 106)},
                        new Location[]{new Location(world, -105, 144, 104), new Location(world, -107, 144, 102)},
                        new ItemStack[]{new ItemStack(Material.WHITE_WOOL), new ItemStack(Material.SHEARS), new ItemStack(Material.FEATHER)},
                        64,
                        (b) -> {
                            Material block = (b) ? Material.BARRIER : Material.AIR;
                            for (int y = 70; y <= 72; y++) {
                                for (int z = 93; z <= 107; z++) {
                                    world.getBlockAt(-108, y, z).setType(block);
                                    world.getBlockAt(-92, y, z).setType(block);
                                }

                                for (int x = -107; x <= -93; x++) {
                                    world.getBlockAt(x, y, 108).setType(block);
                                    world.getBlockAt(x, y, 92).setType(block);
                                }
                            }
                        }
                );
            case "PIT":
                return new TGTTOSMapData(new MapData("Pit", MapData.MCC_CREDIT_STRING),
                        new Location[]{new Location(world, 100, 70, 96, -90, 0), new Location(world, 100, 70, 98, -90, 0), new Location(world, 100, 70, 100, -90, 0), new Location(world, 100, 70, 102, -90, 0), new Location(world, 100, 70, 104, -90, 0), new Location(world, 100, 70, 106, -90, 0)}, 
                        new Location[]{new Location(world, 151, 59, 104), new Location(world, 145, 59, 104)},
                        new ItemStack[]{new ItemStack(Material.WHITE_WOOL), new ItemStack(Material.SHEARS), new ItemStack(Material.SNOWBALL, 6), new ItemStack(Material.LEATHER_BOOTS)},
                        50,
                        (b) -> {
                            Material block = (b) ? Material.BARRIER : Material.AIR;
                            for (int y = 70; y <= 72; y++) {
                                for (int z = 94; z <= 107; z++) {
                                    world.getBlockAt(103, y, z).setType(block);
                                }
                            }
                        }
                );
            case "SKYDIVE":
                return new TGTTOSMapData(new MapData("Skydive", MapData.MCC_CREDIT_STRING),
                        new Location[]{new Location(world, -300, 120, 295, 90, 0), new Location(world, -300, 120, 297, 90, 0), new Location(world, -300, 120, 299, 90, 0), new Location(world, -300, 120, 300, 90, 0), new Location(world, -300, 120, 302, 90, 0), new Location(world, -300, 120, 304, 90, 0)}, 
                        new Location[]{new Location(world, -399, 50, 297), new Location(world, -394, 50, 302)},
                        new ItemStack[]{new ItemStack(Material.WHITE_WOOL), new ItemStack(Material.SHEARS), new ItemStack(Material.SNOWBALL, 6), new ItemStack(Material.LEATHER_BOOTS)},
                        45,
                        (b) -> {
                            Material block = (b) ? Material.BARRIER : Material.AIR;
                            for (int y = 120; y <= 123; y++) {
                                for (int z = 293; z <= 306; z++) {
                                    world.getBlockAt(-302, y, z).setType(block);
                                }
                            }
                        }
                );
            case "SQUIDGAME":
                return new TGTTOSMapData(new MapData("SquidGame", "iDrg & bigkirbypuff_"),
                        new Location[]{new Location(world, 499, 60, 499, 180, 0), new Location(world, 503, 60, 499, 180, 0), new Location(world, 507, 60, 499, 180, 0), new Location(world, 511, 60, 499, 180, 0),new Location(world, 515, 60, 499, 180, 0), new Location(world, 519, 60, 499, 180, 0)},
                        new Location[]{new Location(world, 531, 56, 438), new Location(world, 522, 56, 438), new Location(world, 513, 56, 438), new Location(world, 504, 56, 438), new Location(world, 495, 56, 438), new Location(world, 486, 56, 438)},
                        new ItemStack[]{new ItemStack(Material.SNOWBALL, 2), new ItemStack(Material.LEATHER_BOOTS)},
                        10,
                        (b) -> {
                            Material block = (b) ? Material.BARRIER : Material.AIR;
                            for (int y = 60; y <= 63; y++) {
                                for (int z = 496; z <= 500; z++) {
                                    world.getBlockAt(496, y, z).setType(block);
                                    world.getBlockAt(521, y, z).setType(block);
                                }
                                for (int x = 496; x <= 521; x++) {
                                    world.getBlockAt(x, y, 496).setType(block);
                                    world.getBlockAt(x, y, 496).setType(block);
                                }
                            }
                        }
                );
            case "TRIDENT":
                return new TGTTOSMapData(new MapData("Trident", MapData.MCC_CREDIT_STRING),
                        new Location[]{new Location(world, -490, 65, 503), new Location(world, -494, 65, 503), new Location(world, -498, 65, 503), new Location(world, -502, 65, 503), new Location(world, -506, 65, 503), new Location(world, -510, 65, 503)}, 
                        new Location[]{new Location(world, -508, 65, 668), new Location(world, -493, 65, 668)},
                        new ItemStack[]{new ItemStack(Material.LEATHER_BOOTS), new ItemStack(Material.TRIDENT)},
                        55,
                        (b) -> {
                            Material block = (b) ? Material.BARRIER : Material.AIR;
                            for (int y = 65; y <= 67; y++) {
                                for (int x = -513; x <= -488; x++) {
                                    world.getBlockAt(x, y, 505).setType(block);
                                    world.getBlockAt(x, y, 500).setType(block);
                                }
                                for (int z = 500; z <= 505; z++) {
                                    world.getBlockAt(-488, y, z).setType(block);
                                    world.getBlockAt(-513, y, z).setType(block);
                                }
                            }
                        }
                );
            case "WALLS":
                return new TGTTOSMapData(new MapData("Walls", MapData.MCC_CREDIT_STRING),
                        new Location[]{new Location(world, 93, 72, -98, 180, 0), new Location(world, 96, 72, -98, 180, 0), new Location(world, 99, 72, -98, 180, 0), new Location(world, 102, 72, -98, 180, 0), new Location(world, 105, 72, -98, 180, 0), new Location(world, 108, 72, -98, 180, 0)}, 
                        new Location[]{new Location(world, 94, 83, -182), new Location(world, 108, 83, -186)},
                        new ItemStack[]{new ItemStack(Material.WHITE_WOOL), new ItemStack(Material.SHEARS), new ItemStack(Material.SNOWBALL, 6), new ItemStack(Material.LEATHER_BOOTS)},
                        57,
                        (b) -> {
                            Material block = (b) ? Material.BARRIER : Material.AIR;
                            for (int y = 71; y <= 73; y++) {
                                for (int x = 91; x <= 110; x++) {
                                    world.getBlockAt(x, y, -101).setType(block);
                                }
                            }
                        }
                );
            default:
                return new TGTTOSMapData(new MapData("Cliffs", MapData.MCC_CREDIT_STRING),
                        new Location[]{new Location(world, -104, 71, -100, 180, 0), new Location(world, -102, 71, -100, 180, 0), new Location(world, -100, 71, -100, 180, 0), new Location(world, -98, 71, -100, 180, 0), new Location(world, -96, 71, -100, 180, 0), new Location(world, -94, 71, -100, 180, 0)},
                        new Location[]{new Location(world, -113, 75, -212), new Location(world, -110, 75, -208)},
                        null,
                        60,
                        (b) -> {
                            Material block = (b) ? Material.BARRIER : Material.AIR;
                            for (int y = 71; y <= 73; y++) {
                                for (int x = -106; x <= -93; x++) {
                                    world.getBlockAt(x, y, -102).setType(block);
                                }
                            }
                        }
                );
        }
    }
}
