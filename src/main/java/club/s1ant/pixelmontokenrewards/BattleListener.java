package club.s1ant.pixelmontokenrewards;

import com.pixelmonmod.pixelmon.api.events.BeatWildPixelmonEvent;
import net.minecraftforge.eventbus.api.Event;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.UUID;

public class BattleListener {

    private PixelmonTokenRewards plugin;

    BattleListener(PixelmonTokenRewards plugin){
        this.plugin = plugin;
    }

    public void onBeatWildPokemon(BeatWildPixelmonEvent e) {
        // Use reflection to grab nms player's uuid
        if(Rewards.debug) plugin.getLogger().info("BeatWildPixelmonEvent fired.");

        Player p = getPlayer(e);
        if(p == null || !p.isOnline()) return;

        if(Rewards.isEnabled()) Rewards.rollTheDice(p);
    }

    // Get bukkit player from nms player thru reflection
    private Player getPlayer(Event e) {
        try {
            Field playerField = e.getClass().getField("player");

            Object nmsPlayer = playerField.get(e);

            UUID uuid;

            try {
                // Try the standard 1.16.5 name first
                Method getUUID = nmsPlayer.getClass().getMethod("getUUID");
                uuid = (UUID) getUUID.invoke(nmsPlayer);
            } catch (NoSuchMethodException exc) {
                // Fallback for older mapping names
                Method getUniqueID = nmsPlayer.getClass().getMethod("getUniqueID");
                uuid = (UUID) getUniqueID.invoke(nmsPlayer);
            }

            if (uuid != null) {
                return Bukkit.getPlayer(uuid);
            }
        } catch(Exception err) {
            err.printStackTrace();
            plugin.getLogger().severe("Could not resolve bukkit player from nms player");
        }
        return null;
    }

}
