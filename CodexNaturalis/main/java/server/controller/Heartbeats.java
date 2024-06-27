package main.java.server.controller;

import main.java.Exceptions.GameAlreadyStartedException;
import main.java.server.controller.TCP.TCPhandler;
import main.java.server.model.game.GameManager;
import main.java.server.model.player.Player;

import java.io.IOException;
import java.io.Serializable;
import java.net.ServerSocket;
import java.net.Socket;
import java.rmi.RemoteException;
import java.util.Map;
import java.util.concurrent.*;

/**
 * The Heartbeats class checks at regular intervals if clients are still connected to the server.
 * It monitors client activity by tracking the last received heartbeat and performs actions
 * based on the client's connection status.
 */

public class Heartbeats implements Serializable {
    /**
     * The game manager associated
     * */
    private final GameManager gameManager;
    /**
     * A map that associate unity of time to the client
     * */
    private final Map<String, Long> lastHeartbeatMap = new ConcurrentHashMap<>();
    /**
     * threads
     * */
    private transient final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
    /**
     * Interval of heartbeat in milliseconds
     * */
    private final long heartbeatInterval;
    /**
     * Timeout to consider a disconnected client
     * */
    private final long timeout;
    /**
     * A map that associate a task to a client
     * */
    private transient final Map<String, ScheduledFuture<?>> heartbeatTasks = new ConcurrentHashMap<>();

    /**
     * Constructs a Heartbeats object.
     *
     * @param gameManager      the game manager instance
     * @param heartbeatInterval the interval between heartbeats checks from the executor, in milliseconds
     * @param timeout           the timeout duration in milliseconds to consider a client disconnected
     */

    public Heartbeats(GameManager gameManager, long heartbeatInterval, long timeout) {
        this.gameManager = gameManager;
        this.heartbeatInterval = heartbeatInterval;
        this.timeout = timeout;

    }

    /**
     * Starts monitoring heartbeats for a specific client.
     * Every heartbeat interval it checks if the time passed since le last signal from a client exceeds timeout, if so
     * it takes different action based on the game state of the specific player.
     * Set the player state to "crashed", update game manager's players lists, if needed delete the game.
     * If a ping from a crashed player is received he returns to an active-status.
     * When a player reaches the game state "ENDED" heartbeat monitoring stops.
     *
     * @param clientId the identifier of the client to monitor, corresponds to the nickname
     */

    public void startHeartbeatMonitoring(String clientId) {
        try {
            lastHeartbeatMap.put(clientId, System.currentTimeMillis());
            ScheduledFuture<?> task = scheduler.scheduleWithFixedDelay(() -> {
                //System.out.println("Client " + clientId + " controllo");
                long lastHeartbeatTime = lastHeartbeatMap.getOrDefault(clientId, 0L);
                if (System.currentTimeMillis() - lastHeartbeatTime > timeout) {
                    if (!gameManager.findPlayerByNickname(clientId).isCrashed()) {
                        System.out.println("Client " + clientId + " disconnesso");
                        gameManager.getCrashedPlayers().add(gameManager.findPlayerByNickname(clientId));
                        gameManager.findPlayerByNickname(clientId).setCrashed(true);

                        if (gameManager.findPlayerByNickname(clientId).getGameState() == Player.GameState.MIDTURN) {
                            ExecutorService executor = Executors.newSingleThreadExecutor();
                            executor.submit(() -> {
                                try {
                                    gameManager.getSelectedGame(gameManager.findPlayerByNickname(clientId)).getGameNotifier().Turn();
                                } catch (InterruptedException e) {
                                    e.printStackTrace();
                                    throw new RuntimeException(e);

                                }
                            });

                            stopHeartbeatMonitoring(clientId);
                            // Assicurati di chiudere l'ExecutorService quando non è più necessario

                            gameManager.findPlayerByNickname(clientId).setGameState(Player.GameState.MAINGAME);

                        }
                        if (gameManager.findPlayerByNickname(clientId).getGameState() == Player.GameState.LOBBY) {
                            if (gameManager.getSelectedGame(gameManager.findPlayerByNickname(clientId)) != null) {
                                try {
                                    gameManager.getWaitingPlayers().remove(gameManager.findPlayerByNickname(clientId));
                                    gameManager.exitGame(gameManager.getSelectedGame(gameManager.findPlayerByNickname(clientId)), gameManager.findPlayerByNickname(clientId));
                                } catch (GameAlreadyStartedException e) {
                                    //if color was never choosen we assing one to avoid null pointer exception in the scoreboard
                                    if(gameManager.findPlayerByNickname(clientId).getColor()==null)gameManager.findPlayerByNickname(clientId).setColor(gameManager.getSelectedGame(gameManager.findPlayerByNickname(clientId)).getAvailableColors().getFirst());
                                    throw new RuntimeException(e);
                                } catch (RemoteException e) {
                                    throw new RuntimeException(e);
                                }
                            }
                        }
                        if (gameManager.findPlayerByNickname(clientId).getGameState() == Player.GameState.OBJECTIVE || gameManager.findPlayerByNickname(clientId).getGameState() == Player.GameState.STARTERCARD ) {
                            if(gameManager.findPlayerByNickname(clientId).getColor()==null)gameManager.findPlayerByNickname(clientId).setColor(gameManager.getSelectedGame(gameManager.findPlayerByNickname(clientId)).getAvailableColors().getFirst());
                            if (gameManager.getSelectedGame(gameManager.findPlayerByNickname(clientId)).getGameNotifier().checkReadyPlayers()) {

                                    ExecutorService executor = Executors.newSingleThreadExecutor();
                                    executor.submit(() -> {
                                        try {

                                            gameManager.getSelectedGame(gameManager.findPlayerByNickname(clientId)).getGameNotifier().Turn();
                                            gameManager.getSelectedGame(gameManager.findPlayerByNickname(clientId)).getGameNotifier().setMaingame(true);

                                        } catch (InterruptedException e) {
                                            e.printStackTrace();
                                            throw new RuntimeException(e);
                                        }
                                    });
                            }
                        }
                        if (gameManager.findPlayerByNickname(clientId).getGameState() == Player.GameState.ENDED && System.currentTimeMillis() - lastHeartbeatTime > 60000) {
                            if (gameManager.getSelectedGame(gameManager.findPlayerByNickname(clientId)) != null) {
                                try {
                                    gameManager.exitGame(gameManager.getSelectedGame(gameManager.findPlayerByNickname(clientId)), gameManager.findPlayerByNickname(clientId));
                                    gameManager.getCrashedPlayers().remove(gameManager.findPlayerByNickname(clientId));
                                    gameManager.getAllPlayers().remove(gameManager.findPlayerByNickname(clientId));

                                    stopHeartbeatMonitoring(clientId);
                                } catch (GameAlreadyStartedException e) {
                                    throw new RuntimeException(e);
                                } catch (RemoteException e) {
                                    throw new RuntimeException(e);
                                }
                            }
                        }
                    }else if (gameManager.findPlayerByNickname(clientId).getGameState() == Player.GameState.ENDED && System.currentTimeMillis() - lastHeartbeatTime > 60000){
                        if (gameManager.getSelectedGame(gameManager.findPlayerByNickname(clientId)) != null) {
                            try {
                                gameManager.exitGame(gameManager.getSelectedGame(gameManager.findPlayerByNickname(clientId)), gameManager.findPlayerByNickname(clientId));
                                gameManager.getCrashedPlayers().remove(gameManager.findPlayerByNickname(clientId));
                                gameManager.getAllPlayers().remove(gameManager.findPlayerByNickname(clientId));
                                stopHeartbeatMonitoring(clientId);
                            } catch (GameAlreadyStartedException e) {
                                throw new RuntimeException(e);
                            } catch (RemoteException e) {
                                throw new RuntimeException(e);
                            }
                        }

                    }

                } else if (gameManager.findPlayerByNickname(clientId).isCrashed()) {
                    System.out.println("Client " + clientId + " riconnesso");
                    gameManager.getCrashedPlayers().remove(gameManager.findPlayerByNickname(clientId));
                    gameManager.findPlayerByNickname(clientId).setCrashed(false);
                }
            }, heartbeatInterval, heartbeatInterval, TimeUnit.MILLISECONDS);
            heartbeatTasks.put(clientId, task);
        }catch(Exception e){
            e.printStackTrace();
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
            task.cancel(true); // Set to true if you want to interrupt the running task
            heartbeatTasks.remove(clientId);
        }
    }


}



