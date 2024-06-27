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

    /**
     * Constructs a Heartbeats object.
     *
     * @param gameManager      the game manager instance
     * @param heartbeatInterval the interval between heartbeat checks from the executor, in milliseconds
     * @param timeout           the timeout duration in milliseconds to consider a client disconnected
     */
    public Heartbeats(GameManager gameManager, long heartbeatInterval, long timeout) {
        this.gameManager = gameManager;
        this.heartbeatInterval = heartbeatInterval;
        this.timeout = timeout;
    }

    /**
     * Starts monitoring heartbeats for a specific client.
     * Every heartbeat interval it checks if the time passed since the last signal from a client exceeds timeout, if so
     * it takes different actions based on the game state of the specific player.
     * Sets the player state to "crashed", updates game manager's players lists, if needed deletes the game.
     * If a ping from a crashed player is received, they return to an active status.
     * When a player reaches the game state "ENDED" heartbeat monitoring stops.
     *
     * @param clientId the identifier of the client to monitor, corresponds to the nickname
     */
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
    /**
     * Handles client disconnection logic.
     *
     * @param clientId the identifier of the client
     * @param player   the player object corresponding to the client
     */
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

    /**
     * Proceeds to the next turn when a player disconnects during their turn.
     *
     * @param clientId the identifier of the client
     * @param player   the player object corresponding to the client
     */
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
    /**
     * Handles disconnection logic for players in the lobby.
     *
     * @param clientId the identifier of the client
     * @param player   the player object corresponding to the client
     */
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
    /**
     * Handles disconnection logic for players selecting objectives or starter cards.
     *
     * @param clientId the identifier of the client
     * @param player   the player object corresponding to the client
     */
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
    /**
     * Handles disconnection logic for players in the ENDED state.
     *
     * @param clientId           the identifier of the client
     * @param player             the player object corresponding to the client
     * @param lastHeartbeatTime  the last recorded heartbeat time for the client
     */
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
    /**
     * Assigns a color to the player if not already assigned.
     *
     * @param player the player object
     */
    private void assignColorIfNull(Player player) {
        if (player.getColor() == null) {
            player.setColor(gameManager.getSelectedGame(player).getAvailableColors().getFirst());
        }
    }

    /**
     * Updates the last heartbeat time for a specific client.
     *
     * @param clientId the identifier of the client sending the heartbeat
     */
    public void clientHeartbeat(String clientId) {
        lastHeartbeatMap.put(clientId, System.currentTimeMillis());
    }

    /**
     * Stops monitoring heartbeats for a specific client.
     *
     * @param clientId the identifier of the client to stop monitoring
     */
    public void stopHeartbeatMonitoring(String clientId) {
        ScheduledFuture<?> task = heartbeatTasks.get(clientId);
        if (task != null) {
            task.cancel(true);
            heartbeatTasks.remove(clientId);
        }
    }
}
