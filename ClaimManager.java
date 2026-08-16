package fr.serveur.claims.model;

import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;

import java.util.UUID;

/**
 * Représente un claim appartenant à un joueur.
 * La protection réelle est déléguée à WorldGuard via une région portant l'id {@link #regionId}.
 * Cette classe ne stocke que les métadonnées utiles côté plugin (nom, tp, bornes...).
 */
public class Claim {

    private final UUID id;
    private final UUID owner;
    private String name;
    private final String world;
    private int minX;
    private int minZ;
    private int maxX;
    private int maxZ;
    private double teleX;
    private double teleY;
    private double teleZ;
    private float teleYaw;
    private float telePitch;
    private final String regionId;

    public Claim(UUID id, UUID owner, String name, String world,
                 int minX, int minZ, int maxX, int maxZ,
                 Location teleport, String regionId) {
        this.id = id;
        this.owner = owner;
        this.name = name;
        this.world = world;
        this.minX = minX;
        this.minZ = minZ;
        this.maxX = maxX;
        this.maxZ = maxZ;
        this.teleX = teleport.getX();
        this.teleY = teleport.getY();
        this.teleZ = teleport.getZ();
        this.teleYaw = teleport.getYaw();
        this.telePitch = teleport.getPitch();
        this.regionId = regionId;
    }

    // Constructeur utilisé par ClaimStorage lors du chargement depuis le YAML
    public Claim(UUID id, UUID owner, String name, String world,
                 int minX, int minZ, int maxX, int maxZ,
                 double teleX, double teleY, double teleZ, float teleYaw, float telePitch,
                 String regionId) {
        this.id = id;
        this.owner = owner;
        this.name = name;
        this.world = world;
        this.minX = minX;
        this.minZ = minZ;
        this.maxX = maxX;
        this.maxZ = maxZ;
        this.teleX = teleX;
        this.teleY = teleY;
        this.teleZ = teleZ;
        this.teleYaw = teleYaw;
        this.telePitch = telePitch;
        this.regionId = regionId;
    }

    public UUID getId() { return id; }
    public UUID getOwner() { return owner; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getWorld() { return world; }
    public int getMinX() { return minX; }
    public int getMinZ() { return minZ; }
    public int getMaxX() { return maxX; }
    public int getMaxZ() { return maxZ; }
    public String getRegionId() { return regionId; }

    public int getWidthX() { return (maxX - minX) + 1; }
    public int getWidthZ() { return (maxZ - minZ) + 1; }

    public void expandTo(int newMinX, int newMinZ, int newMaxX, int newMaxZ) {
        this.minX = newMinX;
        this.minZ = newMinZ;
        this.maxX = newMaxX;
        this.maxZ = newMaxZ;
    }

    public Location getTeleportLocation(World w) {
        return new Location(w, teleX, teleY, teleZ, teleYaw, telePitch);
    }

    public void setTeleport(Location loc) {
        this.teleX = loc.getX();
        this.teleY = loc.getY();
        this.teleZ = loc.getZ();
        this.teleYaw = loc.getYaw();
        this.telePitch = loc.getPitch();
    }

    /** Est-ce que ce claim contient le point (x,z) ? */
    public boolean contains(int x, int z) {
        return x >= minX && x <= maxX && z >= minZ && z <= maxZ;
    }

    /** Est-ce que ce claim chevauche un autre rectangle (avec une marge de sécurité) ? */
    public boolean overlaps(String otherWorld, int oMinX, int oMinZ, int oMaxX, int oMaxZ, int margin) {
        if (!this.world.equals(otherWorld)) return false;
        return !(oMaxX + margin < this.minX - margin ||
                 oMinX - margin > this.maxX + margin ||
                 oMaxZ + margin < this.minZ - margin ||
                 oMinZ - margin > this.maxZ + margin);
    }

    public void saveTo(ConfigurationSection section) {
        section.set("owner", owner.toString());
        section.set("name", name);
        section.set("world", world);
        section.set("minX", minX);
        section.set("minZ", minZ);
        section.set("maxX", maxX);
        section.set("maxZ", maxZ);
        section.set("teleX", teleX);
        section.set("teleY", teleY);
        section.set("teleZ", teleZ);
        section.set("teleYaw", teleYaw);
        section.set("telePitch", telePitch);
        section.set("regionId", regionId);
    }

    public static Claim loadFrom(UUID id, ConfigurationSection section) {
        return new Claim(
                id,
                UUID.fromString(section.getString("owner")),
                section.getString("name"),
                section.getString("world"),
                section.getInt("minX"),
                section.getInt("minZ"),
                section.getInt("maxX"),
                section.getInt("maxZ"),
                section.getDouble("teleX"),
                section.getDouble("teleY"),
                section.getDouble("teleZ"),
                (float) section.getDouble("teleYaw"),
                (float) section.getDouble("telePitch"),
                section.getString("regionId")
        );
    }
}
