package club.s1ant.pixelmontokenrewards;

import me.realized.tokenmanager.api.TokenManager;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.configuration.Configuration;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class Rewards {

    private static JavaPlugin plugin;
    private static TokenManager tm;
    private static final List<RewardItem> tiers = new ArrayList<>();
    private static char colorChar;
    public static boolean debug;
    public static boolean noMessage;
    public static boolean enabled;
    private static String defaultMessage;

    // Method to reload the configuration file
    public static boolean reload(JavaPlugin pl, TokenManager tokenManager) {
        tm = tokenManager;
        plugin = pl;

        pl.reloadConfig();
        Configuration config = plugin.getConfig();

        // Check all individual config methods
        if(config.isSet("default_message")) defaultMessage = config.getString("default_message");
        else if(config.isSet("rewards.default_message")) defaultMessage = config.getString("rewards.default_message");

        if(config.getString("colorCodeChar", "&").length() != 1) {
            plugin.getLogger().warning("colorCodeChar is longer than 1 character! Defaulting to '&'");
            colorChar = '&';
        } else colorChar = config.getString("colorCodeChar", "&").charAt(0);

        debug = config.getBoolean("debug", false);
        if(debug) plugin.getLogger().info("Debug is set to true");

        noMessage = config.getBoolean("noMessage", false);
        if(noMessage) plugin.getLogger().info("No message is set to true, no messages will be sent to players.");

        enabled = config.getBoolean("enabled", true);
        if(!enabled) plugin.getLogger().info("Plugin is currently disabled in config.yml.");

        // Check all the tiers
        tiers.clear();
        ConfigurationSection sec = config.getConfigurationSection("rewards");

        if(sec == null) {
            plugin.getLogger().warning("Configuration file is missing 'rewards' section!");
            return false;
        }


        double tot = 0.0;
        for(String key : sec.getKeys(false)) {
            double chance = sec.getDouble(key + ".chance", 0);
            long tokens = sec.getLong(key + ".tokens", 0);
            String message = sec.getString(key + ".message", "");

            if(chance <= 0) {
                plugin.getLogger().warning("Skipping " + key + ". Chance is << 0.");
                continue;
            }
            if(message.equals("") && defaultMessage == null && !noMessage) {
                plugin.getLogger().warning("Skipping " + key + ". Message not defined (per reward or default_message");
            }

            tot += chance;
            tiers.add(new RewardItem(key, chance, tokens, message));
        }

        if(tot > 100) {
            plugin.getLogger().severe("Your combined rarity chances add up to more than 100! (" + tot + ") Some rarities will be inaccessible!");
        }

        if(tiers.isEmpty()) {
            plugin.getLogger().severe("Could not find any rewards! (in config.yml)");
            return false;
        }

        Collections.sort(tiers);

        return true;
    }

    public static void reload() {
        reload(plugin, tm);
    }

    public static void setEnabled(boolean en) {
        enabled = en;
        plugin.getConfig().set("enabled", enabled);
        plugin.saveConfig();
    }

    public static boolean isEnabled() {
        return enabled;
    }

    public static List<RewardItem> getRewards() {
        return tiers;
    }

    public static void rollTheDice(Player player) {
        if(tiers.isEmpty()) {
            System.out.println("Tiers are not loaded!");
            return;
        }

        double roll = ThreadLocalRandom.current().nextDouble(0.0, 100.0);

        for(RewardItem tier : tiers) {
            if(roll <= tier.chance){

                tm.addTokens(player, tier.tokens); // add Tokens

                String msg = tier.message;
                if(msg.isEmpty()) msg = defaultMessage;

                if(!noMessage) player.sendMessage(ChatColor.translateAlternateColorCodes(colorChar,
                        msg.replaceAll("%player%", player.getName())
                                .replaceAll("%tokens%", String.valueOf(tier.tokens))
                                .replaceAll("%rarity%", tier.id)
                                .replaceAll("%chance%", String.valueOf(tier.chance))));

                if(debug) Bukkit.getLogger().info("PixelmonTokenRewards>> Player " + player.getName() + " has defeated a pokemon and rolled: " + roll + " which has given him " + tier.tokens + " tokens.");

                return;
            }
        }

        if(debug) Bukkit.getLogger().info("PixelmonTokenRewards>> Player " + player.getName() + " has defeated a pokemon and rolled: " + roll + ", he has not won any tokens :(");
    }

    public static class RewardItem implements Comparable<RewardItem> {
        String id, message;
        double chance;
        long tokens;

        public RewardItem(String id, double chance, long tokens, String message) {
            this.id = id;
            this.chance = chance;
            this.tokens = tokens;
            this.message = message;
        }

        @Override
        public int compareTo(@NotNull Rewards.RewardItem o) {
            return Double.compare(this.chance, o.chance);
        }
    }

}
