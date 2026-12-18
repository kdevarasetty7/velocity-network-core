package dev.network.commands;

import com.velocitypowered.api.command.SimpleCommand;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ProxyServer;
import com.velocitypowered.api.proxy.server.RegisteredServer;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

import java.util.Optional;

/** Sends the executing player to a fixed backend server. */
public final class ServerCommand implements SimpleCommand {

    private final ProxyServer proxy;
    private final String serverName;

    public ServerCommand(ProxyServer proxy, String serverName) {
        this.proxy = proxy;
        this.serverName = serverName;
    }

    @Override
    public void execute(Invocation invocation) {
        if (!(invocation.source() instanceof Player player)) {
            invocation.source().sendMessage(Component.text("Only players can use this command.", NamedTextColor.RED));
            return;
        }

        Optional<RegisteredServer> target = proxy.getServer(serverName);
        if (target.isEmpty()) {
            player.sendMessage(Component.text("Server '" + serverName + "' is not available.", NamedTextColor.RED));
            return;
        }

        boolean alreadyThere = player.getCurrentServer()
                .map(s -> s.getServerInfo().getName().equalsIgnoreCase(serverName))
                .orElse(false);
        if (alreadyThere) {
            player.sendMessage(Component.text("You are already connected to " + serverName + ".", NamedTextColor.YELLOW));
            return;
        }

        player.sendMessage(Component.text("Connecting to " + serverName + "...", NamedTextColor.GREEN));
        player.createConnectionRequest(target.get()).connect().thenAccept(result -> {
            if (!result.isSuccessful()) {
                player.sendMessage(Component.text("Could not connect to " + serverName + ".", NamedTextColor.RED));
            }
        });
    }
}
