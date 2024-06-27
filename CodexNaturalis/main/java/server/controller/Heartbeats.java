package main.java.server.controller;

import main.java.Exceptions.GameAlreadyStartedException;
import main.java.server.controller.TCP.TCPhandler;
import main.java.server.model.game.GameManager;
import main.java.server.model.player.Player;

import java.io.Serializable;
import java.rmi.RemoteException;
import java.util.Map;
import java.util.concurrent.*;

/**
 * The Heartbeats class checks at regular intervals if clients are still connected to the server.
 * It monitors client activity by tracking the last received heartbeat and performs actions
 * based on the client's connection status.
 */
public class Heartbeats implements Serializable {
    private final GameManager gameManager;
    private final Map<String, Long> lastHeartbeatMap = new ConcurrentHashMap<>();
    private transient final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
    private final long heartbeatInterval;
    private final long timeout;
    private transient final Map<String, ScheduledFuture<?>> heartbeatTasks = new ConcurrentHashMap<>();
    private static final long ENDED_STATE_DISCONNECT_TIME = 60000; // 1 minute

    public Heartbeats(GameManager gameManager, long heartbeatInterval, long timeout) {
        this.gameManager = gameManager;
        this.heartbeatInterval = heartbeatInterval;
        this.timeout = timeout;
    }

    public void startHeartbeatMonitoring(String clientId) {
        try {
            lastHeartbeatMap.put(clientId, System.currentTimeMillis());
            ScheduledFuture<?> task = scheduler.scheduleWithFixedDelay(() -> {
                long lastHeartbeatTime = lastHeartbeatMap.getOrDefault(clientId, 0L);
                Player player = gameManager.findPlayerByNickname(clientId);

                if (System.currentTimeMillis() - lastHeartbeatTime > timeout) {
                    handleClientDisconnection(clientId, player);
                } else if (player.isCrashed()) {
                    System.out.println("Client " + clientId + " reconnected");
                    gameManager.getCrashedPlayers().remove(player);
                    player.setCrashed(false);
                }
            }, heartbeatInterval, heartbeatInterval, TimeUnit.MILLISECONDS);
            heartbeatTasks.put(clientId, task);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void handleClientDisconnection(String clientId, Player player) {
        if (!player.isCrashed()) {
            System.out.println("Client " + clientId + " disconnected");
            player.setCrashed(true);
            gameManager.getCrashedPlayers().add(player);

            switch (player.getGameState()) {
                case MIDTURN:
                    proceedToNextTurn(clientId, player);
                    break;
                case LOBBY:
                    handleLobbyDisconnection(clientId, player);
                    break;
                case OBJECTIVE:
                case STARTERCARD:
                    handleObjectiveOrStarterCardDisconnection(clientId, player);
                    break;
            }
        }
        if (player.getGameState().equals(Player.GameState.ENDED)){
            handleEndedStateDisconnection(clientId, player, lastHeartbeatMap.get(clientId));
        }
    }

    private void proceedToNextTurn(String clientId, Player player) {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.submit(() -> {
            try {
                gameManager.getSelectedGame(player).getGameNotifier().Turn();
            } catch (InterruptedException e) {
                e.printStackTrace();
                throw new RuntimeException(e);
            } finally {
                executor.shutdown();
            }
        });
        player.setGameState(Player.GameState.MAINGAME);
    }

    private void handleLobbyDisconnection(String clientId, Player player) {
        if (gameManager.getSelectedGame(player) != null) {
            try {
                gameManager.getWaitingPlayers().remove(player);
                gameManager.exitGame(gameManager.getSelectedGame(player), player);
            } catch (GameAlreadyStartedException | RemoteException e) {
                assignColorIfNull(player);
                throw new RuntimeException(e);
            }
        }
    }

    private void handleObjectiveOrStarterCardDisconnection(String clientId, Player player) {
        assignColorIfNull(player);
        if (gameManager.getSelectedGame(player).getGameNotifier().checkReadyPlayers()) {
            ExecutorService executor = Executors.newSingleThreadExecutor();
            executor.submit(() -> {
                try {
                    gameManager.getSelectedGame(player).getGameNotifier().Turn();
                    gameManager.getSelectedGame(player).getGameNotifier().setMaingame(true);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                    throw new RuntimeException(e);
                } finally {
                    executor.shutdown();
                }
            });
        }
    }

    private void handleEndedStateDisconnection(String clientId, Player player, long lastHeartbeatTime) {
       // if (System.currentTimeMillis() - lastHeartbeatTime > ENDED_STATE_DISCONNECT_TIME) {
            if (gameManager.getSelectedGame(player) != null) {
                try {
                    gameManager.exitGame(gameManager.getSelectedGame(player), player);
                    gameManager.getCrashedPlayers().remove(player);
                    gameManager.getAllPlayers().remove(player);
                    stopHeartbeatMonitoring(clientId);
                } catch (GameAlreadyStartedException | RemoteException e) {
                    throw new RuntimeException(e);
                }
            }
        //}
    }

    private void assignColorIfNull(Player player) {
        if (player.getColor() == null) {
            player.setColor(gameManager.getSelectedGame(player).getAvailableColors().getFirst());
        }
    }

    public void clientHeartbeat(String clientId) {
        lastHeartbeatMap.put(clientId, System.currentTimeMillis());
    }

    public void stopHeartbeatMonitoring(String clientId) {
        ScheduledFuture<?> task = heartbeatTasks.get(clientId);
        if (task != null) {
            task.cancel(true);
            heartbeatTasks.remove(clientId);
        }
    }
}
