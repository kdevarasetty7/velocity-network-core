package dev.network;

import com.google.inject.Inject;
import com.velocitypowered.api.command.CommandManager;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.proxy.ProxyInitializeEvent;
import com.velocitypowered.api.plugin.Plugin;
import com.velocitypowered.api.proxy.ProxyServer;
import dev.network.commands.ServerCommand;
import org.slf4j.Logger;

@Plugin(
        id = "velocitynetwork",
        name = "VelocityNetwork",
        version = "0.1.0",
        description = "Routes players between hub, survival and minigame servers.",
        authors = {"YourName"}
)
public final class NetworkPlugin {

    private final ProxyServer proxy;
    private final Logger logger;

    @Inject
    public NetworkPlugin(ProxyServer proxy, Logger logger) {
        this.proxy = proxy;
        this.logger = logger;
    }

    @Subscribe
    public void onProxyInitialization(ProxyInitializeEvent event) {
        registerCommands();
        logger.info("VelocityNetwork enabled.");
    }

    private void registerCommands() {
        CommandManager commands = proxy.getCommandManager();

        commands.register(
                commands.metaBuilder("hub").aliases("lobby", "l").plugin(this).build(),
                new ServerCommand(proxy, "hub"));

        commands.register(
                commands.metaBuilder("survival").aliases("smp").plugin(this).build(),
                new ServerCommand(proxy, "survival"));
    }
}
