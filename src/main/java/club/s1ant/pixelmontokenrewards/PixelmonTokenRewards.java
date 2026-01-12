package club.s1ant.pixelmontokenrewards;

import com.pixelmonmod.pixelmon.Pixelmon;
import com.pixelmonmod.pixelmon.api.events.BeatWildPixelmonEvent;
import me.realized.tokenmanager.api.TokenManager;
import net.minecraftforge.eventbus.api.EventPriority;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;


public class PixelmonTokenRewards extends JavaPlugin {

    private BattleListener battleListener;
    private TokenManager tokenManager;

    @Override
    public void onEnable() {

        // Get tm plugin & check to make sure it was gotten
        Plugin pl = Bukkit.getPluginManager().getPlugin("TokenManager");

        // Add event listener for BeatWildPokemonEvent
        this.battleListener = new BattleListener(this);

        Pixelmon.EVENT_BUS.addListener(EventPriority.NORMAL, false, BeatWildPixelmonEvent.class, e -> this.battleListener.onBeatWildPokemon(e));

        saveDefaultConfig();

        if(!(pl instanceof TokenManager)) {
            getLogger().severe("Failed to find TokenManager plugin! Shutting down.");
            this.getPluginLoader().disablePlugin(this);
        } else this.tokenManager = (TokenManager) pl;

        if(!Rewards.reload(this, tokenManager)) {
            getLogger().severe("Failed to load config.");
        }

        this.getCommand("pixelmontokenrewards").setExecutor(new PTRCommand());

        getLogger().info("Enabled!");
    }
}
