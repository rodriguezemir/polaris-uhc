package us.polarismc.polarisuhc.events.handlers;

import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.*;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import us.polarismc.polarisuhc.Main;
import us.polarismc.polarisuhc.managers.player.UHCPlayer;
import us.polarismc.polarisuhc.managers.team.UHCTeam;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class DeathHandler implements Listener {
    private final Main plugin;
    public DeathHandler(Main plugin) {
        this.plugin = plugin;
        Bukkit.getPluginManager().registerEvents(this, plugin);
    }

    List<UUID> NoCleanList = new ArrayList<>();

    @EventHandler
    public void onPlayerDeath (PlayerDeathEvent e){
        if (plugin.arena.isEnabled()) return;

        Player p = e.getEntity();
        /*if (plugin.uhc.getState() == UHCState.STARTED) {
            DeathTp.locs.put(p.getName(), p.getLocation());
            Revive.inventories.put(p.getName(), p.getInventory().getContents());
        }*/
        Player killer = p.getKiller();
        String deathMessage = "";

        UHCPlayer uhcPlayer = plugin.player.getUHCPlayer(p);
        plugin.uhc.getAlivePlayers().remove(uhcPlayer);
        if (e.deathMessage() != null) {
            deathMessage = PlainTextComponentSerializer.plainText().serialize(e.deathMessage()).replace(
                    p.getName(),
                    p.getName() + " &7[&c" + p.getStatistic(Statistic.PLAYER_KILLS) + "&7]&f"
            );
        }

        if (killer != null) {
            UHCTeam team = plugin.player.getUHCPlayer(killer).getTeam();
            if (team != null) {
                team.addKill();
            }
            deathMessage = deathMessage.replace(killer.getName(), killer.getName() + " &7[&c" + (killer.getStatistic(Statistic.PLAYER_KILLS) + 1) + "&7]&r");
        }

        e.deathMessage(null);
        plugin.utils.broadcast(net.kyori.adventure.sound.Sound.sound((b) ->
                b.type(Sound.BLOCK_BEACON_DEACTIVATE)), deathMessage);

        p.setGameMode(GameMode.SURVIVAL);
        if (!p.hasPermission("uhc.admin") && !p.hasPermission("uhc.spec")) {
            if (p.hasPermission("uhc.specmeetup") && plugin.uhc.hasMeetupStarted()) return;
            plugin.utils.delay(400, () ->
                    p.kick(MiniMessage.miniMessage().deserialize("<gold><b>TYFP!"))
            );
        }
    }
    @EventHandler
    public void onRespawn(PlayerRespawnEvent e){
        Player player = e.getPlayer();
        // TODO - Agregar que sea configurable el spawn al morir
        Location loc = plugin.uhc.world.getLobbyWorld().getSpawnLocation().clone();
        e.setRespawnLocation(loc);
        if (plugin.arena.isEnabled()) {
            // TODO - agregar esto cuando este listo el hubmanager
//            HubEvents.giveArenaItem(player);
//            HubEvents.giveUHCItem(player);
//            HubEvents.giveStatsItem(player);
//            HubEvents.giveScensItem(player);
//            return;
        }
        /*if (player.hasPermission("uhc.spec") || (plugin.meetup && player.hasPermission("uhc.specmeetup"))) {
            HubEvents.giveDiamSpec(player);
        } */
    }

    @EventHandler
    public void onDamage(EntityDamageByEntityEvent e) {
        if (e.getDamager() instanceof Player damager
        && e.getEntity() instanceof Player) {
            if (NoCleanList.contains(damager.getUniqueId())) {
                damager.setInvulnerable(false);
                plugin.utils.message(damager, "&c[Arena] You are not invulnerable.");
                NoCleanList.remove(damager.getUniqueId());
            }
        }

        if (e.getEntity() instanceof Player &&
            e.getDamager() instanceof Arrow arrow) {
            if (arrow.getShooter() instanceof Player p) {
                if (NoCleanList.contains(p.getUniqueId())) {
                    p.setInvulnerable(false);
                    plugin.utils.message(p, "&c[Arena] You are not invulnerable.");
                    NoCleanList.remove(p.getUniqueId());
                }
            }
        }
    }

    /*@EventHandler
    public void ghastdeath (EntityDeathEvent e){
        if (Toggle.ghastdrop) return;
        if (e.getEntityType().equals(EntityType.GHAST)) {
            ItemStack gold = new ItemStack(Material.GOLD_INGOT);
            e.getDrops().clear();
            e.getDrops().add(gold);
        }
    } */
}
