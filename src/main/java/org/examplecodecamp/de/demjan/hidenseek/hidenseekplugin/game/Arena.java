package org.examplecodecamp.de.demjan.hidenseek.hidenseekplugin.game;

import org.examplecodecamp.de.demjan.hidenseek.hidenseekplugin.HideNSeekPlugin;
import org.examplecodecamp.de.demjan.hidenseek.hidenseekplugin.systems.ConfigManager;
import org.examplecodecamp.de.demjan.hidenseek.hidenseekplugin.tasks.*;
import org.examplecodecamp.de.demjan.hidenseek.hidenseekplugin.utils.ChatUtils;
import org.examplecodecamp.de.demjan.hidenseek.hidenseekplugin.utils.ItemBuilder;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ArmorMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;

import java.util.*;
import java.util.stream.Collectors;

public class Arena {

    private final HideNSeekPlugin plugin;
    private GameState state;
    private final Map<UUID, GamePlayer> players = new HashMap<>();
    private final BossBar bossBar;
    private final Scoreboard scoreboard;
    private final Objective objective;
    private final List<UUID> hiders = new ArrayList<>();
    private final List<UUID> seekers = new ArrayList<>();
    private GameTimerTask gameTimerTask;
    private PowerUpSpawnTask powerUpSpawnTask;

    public Arena(HideNSeekPlugin plugin) {
        this.plugin = plugin;
        this.state = GameState.LOBBY;
        this.bossBar = Bukkit.createBossBar("Waiting for players...", BarColor.GREEN, BarStyle.SOLID);
        this.scoreboard = Bukkit.getScoreboardManager().getNewScoreboard();
        this.objective = scoreboard.registerNewObjective("hns_sidebar", "dummy", "§b§lHide and Seek");
        this.objective.setDisplaySlot(DisplaySlot.SIDEBAR);
    }

    public void addPlayer(Player player) {
        if (state != GameState.LOBBY || players.size() >= Bukkit.getMaxPlayers()) {
            player.sendMessage(ChatUtils.format("Das Spiel läuft bereits oder ist voll."));
            return;
        }
        GamePlayer gamePlayer = new GamePlayer(player);
        players.put(player.getUniqueId(), gamePlayer);
        player.setScoreboard(scoreboard);
        bossBar.addPlayer(player);
        updateLobbyState();
        ChatUtils.broadcast(String.format("§e%s ist dem Spiel beigetreten! (§b%d§7/§b%d§e)",
                player.getName(), players.size(), Bukkit.getMaxPlayers()));
    }

    public void removePlayer(Player player) {
        GamePlayer gamePlayer = players.get(player.getUniqueId());
        if (gamePlayer == null) return;

        if (state != GameState.LOBBY) {
            handlePlayerDeath(player, "hat das Spiel verlassen", false);
        }

        players.remove(player.getUniqueId());
        hiders.remove(player.getUniqueId());
        seekers.remove(player.getUniqueId());
        bossBar.removePlayer(player);
        player.setScoreboard(Bukkit.getScoreboardManager().getMainScoreboard());

        if (state == GameState.LOBBY) {
            updateLobbyState();
            ChatUtils.broadcast(String.format("§e%s hat das Spiel verlassen!", player.getName()));
        } else {
            checkGameEnd();
        }
    }

    public void startGame() {
        ConfigManager cm = plugin.getConfigManager();
        if (state != GameState.LOBBY) {
            ChatUtils.broadcast("§cDas Spiel kann nicht gestartet werden, es läuft bereits.");
            return;
        }
        if (players.size() < cm.getMinPlayers()) {
            ChatUtils.broadcast(String.format("§cNicht genügend Spieler! Es werden mindestens %d benötigt.", cm.getMinPlayers()));
            return;
        }
        this.state = GameState.STARTING;
        new StartCountdownTask(plugin, this).runTaskTimer(plugin, 0L, 20L);
    }

    public void startHidingPhase() {
        this.state = GameState.HIDING;
        cleanUpWorld();
        assignRoles();
        preparePlayers();
        new HidingPhaseTask(plugin, this).runTaskTimer(plugin, 0L, 20L);
    }

    public void startHuntingPhase() {
        this.state = GameState.HUNTING;
        releaseSeekers();
        updateScoreboard();

        ConfigManager cm = plugin.getConfigManager();
        this.gameTimerTask = new GameTimerTask(plugin, this, cm.getHuntDurationMinutes() * 60);
        this.gameTimerTask.runTaskTimer(plugin, 0L, 20L);

        this.powerUpSpawnTask = new PowerUpSpawnTask(plugin, this);
        this.powerUpSpawnTask.runTaskTimer(plugin, cm.getPowerUpSpawnInterval() * 20L, cm.getPowerUpSpawnInterval() * 20L);
    }

    private void assignRoles() {
        ConfigManager cm = plugin.getConfigManager();
        List<Player> allPlayers = players.values().stream().map(GamePlayer::getPlayer).filter(Objects::nonNull).collect(Collectors.toList());
        Collections.shuffle(allPlayers);

        int seekerCount = (allPlayers.size() >= cm.getPlayersForTwoSeekers()) ? 2 : 1;

        for (int i = 0; i < allPlayers.size(); i++) {
            Player p = allPlayers.get(i);
            GamePlayer gp = getGamePlayer(p);
            if (i < seekerCount) {
                gp.setRole(Role.SEEKER);
                seekers.add(p.getUniqueId());
            } else {
                gp.setRole(Role.HIDER);
                hiders.add(p.getUniqueId());
            }
        }
    }

    private void preparePlayers() {
        players.values().forEach(gp -> {
            Player p = gp.getPlayer();
            if (p == null) return;
            p.setGameMode(GameMode.ADVENTURE);
            p.setHealth(p.getMaxHealth());
            p.setFoodLevel(20);
            p.getInventory().clear();
            p.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, PotionEffect.INFINITE_DURATION, 0, false, false));
            p.addPotionEffect(new PotionEffect(PotionEffectType.SATURATION, PotionEffect.INFINITE_DURATION, 0, false, false));

            // Give Grappling Hook
            p.getInventory().setItem(0, ItemBuilder.getGrapplingHook());

            switch (gp.getRole()) {
                case HIDER:
                    prepareHider(p);
                    break;
                case SEEKER:
                    prepareSeeker(p);
                    break;
            }
        });
    }

    private void prepareHider(Player player) {
        player.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, PotionEffect.INFINITE_DURATION, 0, false, false));
        player.addPotionEffect(new PotionEffect(PotionEffectType.NIGHT_VISION, PotionEffect.INFINITE_DURATION, 0, false, false));

        PlayerInventory inv = player.getInventory();
        PlayerCosmetics cosmetics = plugin.getCosmeticsManager().getPlayerCosmetics(player);

        // Shoes with Trim
        ItemStack boots = new ItemStack(Material.NETHERITE_BOOTS);
        ArmorMeta meta = (ArmorMeta) boots.getItemMeta();
        meta.setTrim(cosmetics.getArmorTrim());
        boots.setItemMeta(meta);
        inv.setBoots(boots);

        // Wool in Off-Hand
        inv.setItemInOffHand(new ItemStack(cosmetics.getWoolColor()));
    }

    private void prepareSeeker(Player player) {
        player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, PotionEffect.INFINITE_DURATION, 0, false, false));
        player.getInventory().setItem(1, ItemBuilder.getSeekerSword());

        // Lock seeker in place during hiding phase
        player.addPotionEffect(new PotionEffect(PotionEffectType.DARKNESS, plugin.getConfigManager().getHidingDuration() * 20, 0, false, false));
        player.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, plugin.getConfigManager().getHidingDuration() * 20, 4, false, false));
    }

    private void releaseSeekers() {
        seekers.stream().map(Bukkit::getPlayer).filter(Objects::nonNull).forEach(p -> {
            p.removePotionEffect(PotionEffectType.DARKNESS);
            p.removePotionEffect(PotionEffectType.SLOWNESS);
            p.sendTitle("§cDIE JAGD BEGINNT!", "§7Du bist frei!", 10, 70, 20);
        });
    }

    public void handlePlayerDeath(Player player, String reason, boolean awardPoints) {
        GamePlayer gp = getGamePlayer(player);
        if (gp == null || !gp.isAlive()) return;

        gp.setAlive(false);
        gp.setRole(Role.SPECTATOR);

        hiders.remove(player.getUniqueId());

        if (awardPoints && player.getKiller() != null) {
            Player killer = player.getKiller();
            GamePlayer killerGp = getGamePlayer(killer);
            if (killerGp != null && killerGp.getRole() == Role.SEEKER) {
                plugin.getStatsManager().addPoints(killer, plugin.getConfigManager().getPointsPerKill());
                killer.sendMessage(ChatUtils.format(String.format("§a+%d Punkte §7für das Finden von §e%s", plugin.getConfigManager().getPointsPerKill(), player.getName())));
            }
        }

        setupSpectator(player);
        updateSpectatorHotbars();

        ChatUtils.broadcast(String.format("§e%s §7wurde gefunden! (%s)", player.getName(), reason));

        checkGameEnd();
    }

    private void setupSpectator(Player player) {
        player.setGameMode(GameMode.CREATIVE);
        player.setAllowFlight(true);
        player.setFlying(true);
        player.getInventory().clear();
        player.getActivePotionEffects().forEach(effect -> player.removePotionEffect(effect.getType()));
        player.setInvisible(true); // Make spectators invisible to players
    }

    private void updateSpectatorHotbars() {
        List<ItemStack> heads = players.values().stream()
                .filter(GamePlayer::isAlive)
                .map(GamePlayer::getPlayer)
                .filter(Objects::nonNull)
                .map(p -> {
                    String roleName = getGamePlayer(p).getRole() == Role.SEEKER ? "§cSucher" : "§aVerstecker";
                    return new ItemBuilder(Material.PLAYER_HEAD)
                            .setDisplayName(roleName + ": §e" + p.getName())
                            .setLore("§7Klicke zum Zuschauen")
                            .setSkullOwner(p)
                            .build();
                })
                .collect(Collectors.toList());

        players.values().stream()
                .filter(gp -> gp.getRole() == Role.SPECTATOR)
                .map(GamePlayer::getPlayer)
                .filter(Objects::nonNull)
                .forEach(spectator -> {
                    spectator.getInventory().clear();
                    for (int i = 0; i < heads.size() && i < 9; i++) {
                        spectator.getInventory().setItem(i, heads.get(i));
                    }
                });
    }


    private void checkGameEnd() {
        if (state == GameState.HUNTING) {
            boolean seekersAlive = seekers.stream().anyMatch(uuid -> {
                GamePlayer gp = players.get(uuid);
                return gp != null && gp.isAlive();
            });

            if (hiders.isEmpty()) {
                endGame(Role.SEEKER, "Alle Verstecker wurden gefunden!");
            } else if (!seekersAlive) {
                endGame(Role.HIDER, "Der Sucher ist gestorben!");
            }
        }
    }

    public void endGame(Role winnerRole, String reason) {
        if (state == GameState.ENDING) return;
        this.state = GameState.ENDING;

        if (gameTimerTask != null) gameTimerTask.cancel();
        if (powerUpSpawnTask != null) powerUpSpawnTask.cancel();

        // Award win points
        players.values().stream()
                .filter(gp -> gp.getRole() == winnerRole)
                .map(GamePlayer::getPlayer)
                .filter(Objects::nonNull)
                .forEach(p -> {
                    plugin.getStatsManager().addWin(p);
                    plugin.getStatsManager().addPoints(p, plugin.getConfigManager().getPointsOnWin());
                    p.sendMessage(ChatUtils.format(String.format("§a+%d Punkte §7für den Sieg!", plugin.getConfigManager().getPointsOnWin())));
                });

        ChatUtils.broadcast("§8§m----------------------------------------------------");
        ChatUtils.broadcast("                   §b§lSpiel beendet!");
        ChatUtils.broadcast("§eGrund: §f" + reason);
        if (winnerRole == Role.SEEKER) {
            ChatUtils.broadcast("§c§lDie Sucher haben gewonnen!");
        } else {
            ChatUtils.broadcast("§a§lDie Verstecker haben gewonnen!");
        }
        ChatUtils.broadcast("§8§m----------------------------------------------------");

        Location center = plugin.getConfigManager().getArenaCenter();
        players.values().stream().map(GamePlayer::getPlayer).filter(Objects::nonNull).forEach(p -> {
            p.sendTitle(winnerRole == Role.SEEKER ? "§cSUCHER GEWINNEN" : "§aVERSTECKER GEWINNEN", reason, 10, 80, 20);
            p.teleport(center);
            resetPlayerState(p);
        });

        Bukkit.getWorld(center.getWorld().getName()).getWorldBorder().reset();
        bossBar.removeAll();
        objective.getScoreboard().clearSlot(DisplaySlot.SIDEBAR);

        // Reset arena for next game
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            this.state = GameState.LOBBY;
            this.players.clear();
            this.hiders.clear();
            this.seekers.clear();
            updateLobbyState();
        }, 200L); // 10 seconds delay
    }

    public void forceEndGame(String reason) {
        endGame(null, reason); // No winner
    }

    private void resetPlayerState(Player player) {
        player.setGameMode(GameMode.SURVIVAL);
        player.setHealth(player.getMaxHealth());
        player.setFoodLevel(20);
        player.getInventory().clear();
        player.getInventory().setArmorContents(null);
        player.setInvisible(false);
        player.getActivePotionEffects().forEach(effect -> player.removePotionEffect(effect.getType()));
        player.setScoreboard(Bukkit.getScoreboardManager().getMainScoreboard());
    }

    private void cleanUpWorld() {
        Location center = plugin.getConfigManager().getArenaCenter();
        center.getWorld().getEntities().forEach(entity -> {
            if (entity.getType() != EntityType.PLAYER) {
                entity.remove();
            }
        });
        center.getWorld().setGameRule(org.bukkit.GameRule.DO_MOB_SPAWNING, false);
        center.getWorld().setGameRule(org.bukkit.GameRule.DO_WEATHER_CYCLE, false);
        center.getWorld().setStorm(false);
        center.getWorld().setTime(6000);
    }

    public void updateLobbyState() {
        ConfigManager cm = plugin.getConfigManager();
        int current = players.size();
        int min = cm.getMinPlayers();

        if (current < min) {
            bossBar.setTitle("§cWarten auf Spieler...");
            bossBar.setColor(BarColor.RED);
            bossBar.setProgress((double) current / min);
        } else {
            bossBar.setTitle("§aBereit zum Starten!");
            bossBar.setColor(BarColor.GREEN);
            bossBar.setProgress(1.0);
        }
    }

    public void updateScoreboard() {
        for(String entry : scoreboard.getEntries()) {
            scoreboard.resetScores(entry);
        }

        objective.getScore("§7Verstecker übrig: §a" + hiders.size()).setScore(3);
        objective.getScore("§f").setScore(2);
        objective.getScore("§cSucher:").setScore(1);

        seekers.stream()
                .map(Bukkit::getPlayer)
                .filter(Objects::nonNull)
                .forEach(p -> objective.getScore("§7- " + p.getName()).setScore(0));
    }

    // Getters
    public GameState getState() { return state; }
    public BossBar getBossBar() { return bossBar; }
    public Map<UUID, GamePlayer> getPlayers() { return players; }
    public GamePlayer getGamePlayer(Player player) { return players.get(player.getUniqueId()); }
    public List<UUID> getHiders() { return hiders; }
    public List<UUID> getLivingHiders() {
        return hiders.stream().filter(uuid -> {
            GamePlayer gp = players.get(uuid);
            return gp != null && gp.isAlive();
        }).collect(Collectors.toList());
    }
}