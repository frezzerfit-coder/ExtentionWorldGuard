package fr.serveur.claims;

import fr.serveur.claims.commands.ClaimsCommand;
import fr.serveur.claims.gui.MenuFactory;
import fr.serveur.claims.listeners.ChatInputListener;
import fr.serveur.claims.listeners.GUIListener;
import fr.serveur.claims.manager.ClaimManager;
import fr.serveur.claims.manager.ClaimStorage;
import fr.serveur.claims.manager.EconomyManager;
import org.bukkit.plugin.java.JavaPlugin;

public class ClaimsPlugin extends JavaPlugin {

    private ClaimStorage storage;
    private EconomyManager economyManager;
    private ClaimManager claimManager;
    private MenuFactory menuFactory;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        // Vérification des dépendances obligatoires
        if (getServer().getPluginManager().getPlugin("WorldGuard") == null
                || getServer().getPluginManager().getPlugin("WorldEdit") == null) {
            getLogger().severe("WorldGuard/WorldEdit introuvables. Désactivation du plugin.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        economyManager = new EconomyManager();
        if (!economyManager.setup(this)) {
            getLogger().severe("Vault/économie introuvable. Désactivation du plugin.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        storage = new ClaimStorage(this);
        storage.load();

        claimManager = new ClaimManager(this, storage, economyManager);
        menuFactory = new MenuFactory(claimManager);

        ChatInputListener chatInputListener = new ChatInputListener(this);
        getServer().getPluginManager().registerEvents(chatInputListener, this);
        getServer().getPluginManager().registerEvents(new GUIListener(this, chatInputListener), this);

        getCommand("claims").setExecutor(new ClaimsCommand(this));

        getLogger().info("ClaimsShop activé avec succès.");
    }

    @Override
    public void onDisable() {
        if (storage != null) storage.saveAll();
    }

    @Override
    public void reloadConfig() {
        super.reloadConfig();
        if (claimManager != null) claimManager.loadSizes();
    }

    public ClaimManager getClaimManager() { return claimManager; }
    public MenuFactory getMenuFactory() { return menuFactory; }
    public EconomyManager getEconomyManager() { return economyManager; }
}
