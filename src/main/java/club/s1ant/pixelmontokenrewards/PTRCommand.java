package club.s1ant.pixelmontokenrewards;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;

public class PTRCommand implements CommandExecutor {

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if(!sender.hasPermission("pixelmontokenrewards.admin")) return true;

        if(args.length == 1 && (args[0].equalsIgnoreCase("reload") || args[0].equalsIgnoreCase("rl"))) {
            sender.sendMessage(ChatColor.LIGHT_PURPLE + "PTR)" + ChatColor.GRAY + " Reloading from config.");
            Rewards.reload();
            return true;
        } else if(args.length == 1 && (args[0].equalsIgnoreCase("enable") || args[0].equalsIgnoreCase("disable"))) {
            Rewards.setEnabled(args[0].equalsIgnoreCase("enable"));
            sender.sendMessage(ChatColor.LIGHT_PURPLE + "PTR) " + ChatColor.GRAY + "Successfully " + args[0].toLowerCase() + "d.");
            return true;
        }

        boolean enabled = Rewards.isEnabled();

        sender.sendMessage(ChatColor.LIGHT_PURPLE + "PixelmonTokenRewards");
        sender.sendMessage(ChatColor.LIGHT_PURPLE + "Enabled: " +
                (enabled ? ChatColor.GREEN : ChatColor.RED) + enabled);
        sender.sendMessage(ChatColor.LIGHT_PURPLE + "Send Messages: " +
                (Rewards.noMessage ? ChatColor.RED : ChatColor.GREEN) + !(Rewards.noMessage));
        sender.sendMessage(ChatColor.LIGHT_PURPLE + "Rewards:");
        for(Rewards.RewardItem item : Rewards.getRewards()) {
            sender.sendMessage(ChatColor.LIGHT_PURPLE + "   " + item.id +
                    ChatColor.GRAY + " (" + item.chance + "%, " + item.tokens + " tokens)");
        }

        return true;
    }
}
