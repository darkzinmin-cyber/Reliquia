package com.reliquias;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.PluginCommand;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.List;

public final class ReliquiasPlugin extends JavaPlugin implements TabExecutor {

    @Override
    public void onEnable() {
        getServer().getPluginManager().registerEvents(new RelicListener(this), this);
        getServer().getPluginManager().registerEvents(new MenuListener(), this);
        PluginCommand cmd = getCommand("reliquia");
        if (cmd != null) {
            cmd.setExecutor(this);
            cmd.setTabCompleter(this);
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("reliquias.admin")) {
            sender.sendMessage(Component.text("Sem permissão.", NamedTextColor.RED));
            return true;
        }
        if (args.length == 0 || args[0].equalsIgnoreCase("menu")) {
            if (sender instanceof Player player) {
                RelicMenu.open(player);
            } else {
                sender.sendMessage(Component.text("Só jogadores abrem o menu. Use /reliquia lista", NamedTextColor.RED));
            }
            return true;
        }
        if (args[0].equalsIgnoreCase("lista")) {
            StringBuilder sb = new StringBuilder("Relíquias: ");
            for (Relic r : Relic.values()) sb.append(r.id).append(", ");
            sender.sendMessage(Component.text(sb.substring(0, sb.length() - 2), NamedTextColor.YELLOW));
            sender.sendMessage(Component.text("Use: /reliquia dar <id> [jogador]", NamedTextColor.GRAY));
            return true;
        }
        if (args[0].equalsIgnoreCase("dar") && args.length >= 2) {
            Relic relic = Relic.byId(args[1]);
            if (relic == null) {
                sender.sendMessage(Component.text("Relíquia não existe. Use /reliquia lista", NamedTextColor.RED));
                return true;
            }
            final Player target;
            if (args.length >= 3) {
                target = Bukkit.getPlayerExact(args[2]);
            } else if (sender instanceof Player p) {
                target = p;
            } else {
                target = null;
            }
            if (target == null) {
                sender.sendMessage(Component.text("Jogador não encontrado.", NamedTextColor.RED));
                return true;
            }
            for (ItemStack left : target.getInventory().addItem(relic.create()).values()) {
                target.getWorld().dropItemNaturally(target.getLocation(), left);
            }
            sender.sendMessage(Component.text("Relíquia " + relic.id + " entregue a " + target.getName() + ".", NamedTextColor.GREEN));
            return true;
        }
        sender.sendMessage(Component.text("Use: /reliquia [menu|lista|dar <id> [jogador]]", NamedTextColor.GRAY));
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> out = new ArrayList<>();
        if (args.length == 1) {
            out.add("menu");
            out.add("dar");
            out.add("lista");
        } else if (args.length == 2 && args[0].equalsIgnoreCase("dar")) {
            for (Relic r : Relic.values()) out.add(r.id);
        } else if (args.length == 3 && args[0].equalsIgnoreCase("dar")) {
            for (Player p : Bukkit.getOnlinePlayers()) out.add(p.getName());
        }
        String last = args[args.length - 1].toLowerCase();
        out.removeIf(s -> !s.toLowerCase().startsWith(last));
        return out;
    }
}
