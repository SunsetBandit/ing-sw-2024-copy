package main.java.server.controller.TCP;

import main.java.Exceptions.*;
import main.java.server.model.card.GoldCard;
import main.java.server.model.card.ObjectiveCard;
import main.java.server.model.card.ResourceCard;
import main.java.server.model.game.Game;
import main.java.server.model.game.GameManager;
import main.java.server.model.player.Player;
import main.java.server.model.player.playarea.PlayableCard;
import main.java.server.model.player.playarea.PlayableGrid;
import main.java.server.remoteInterfaces.GameControllerInterface;
import main.java.server.remoteInterfaces.GameManagerControllerInterface;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * The TCPhandler class handles TCP connections between TCP clients and the server.
 * It runs in a separate thread to manage client requests and server responses.
 */
public  class TCPhandler extends Thread {

    private Socket connection;
    private GameManagerControllerInterface server;

    /**
     * Constructs a TCPhandler object.
     *
     * @param connection the socket connection to the client
     * @param server the server interface for forwarding game management operations
     */

    public TCPhandler(Socket connection, GameManagerControllerInterface server) {
        this.connection = connection;
        this.server = server;

    }

    /**
     * Listens for client requests and responds accordingly.
     * Manages various game operations through the server interface.
     * An interaction always finished with an output for the client, even if the operation usually returns void.
     * This is important for exception handling: if an exception is thrown during an operation it is sent as an object to the client, who is listening waitng for an ack
     *
     * 
     */
    @Override

    public  void  run() {

        try (ObjectOutputStream out = new ObjectOutputStream(connection.getOutputStream());
             ObjectInputStream in = new ObjectInputStream(connection.getInputStream())) {

            // Send current date and time to the client
            out.writeObject(new Date());
            out.flush();
           // System.out.println("Data sent to client");


            // Read a line of input from the client
            String clientMessage = (String) in.readObject();
           // System.out.println("Received from client: " + clientMessage);

            while (!Thread.currentThread().isInterrupted()) {
                try {
                    out.flush();
                   try{
                       clientMessage = (String) in.readObject();
                   }catch (ClassCastException e){

                   }
                   // System.out.println("Received from client: " + clientMessage);

                    //IMPORTANT
                    //to manage exception is necessary to ALWAYS outputstream an object, if the method normally doesn't return anything
                    //is necessary to make it return a token "ok".

                    switch(clientMessage) {
                        case "setNickname":
                           // System.out.println("dentro set nickname");
                            server.setNickname((String) in.readObject(), null);

                            out.writeObject("ok");

                            break;
                        case "joinGame":
                            server.joinGame((int) in.readObject(),(String) in.readObject());
                            out.writeObject("ok");

                            break;
                        case "createGame":
                           out.writeObject(server.createGame((String) in.readObject()));
                            break;
                        case "getGameManager":
                            server.getGameManager();
                            break;
                        case "showGames":
                            server.showGames();
                            out.writeObject("ok");

                            break;
                        case "showColors":
                            out.writeObject(server.showColors((int) in.readObject()));
                            break;
                        case "setColor":
                            server.setColor((int) in.readObject(),(String) in.readObject(),(String) in.readObject());
                            Player player = server.getGameManager().findPlayerByNickname((String) in.readObject());
                           // System.out.println(player);

                            out.writeObject("ok");
                            break;
                        case "startGame":
                            server.startGame((String) in.readObject());
                            out.writeObject("ok");
                            break;
                        case "exitGame":
                            server.exitGame((int)in.readObject(),(String) in.readObject());
                            out.writeObject("ok");
                            break;
                        case "isHost":
                            out.writeObject(server.isHost((int) in.readObject(),(String)in.readObject()));
                            break;
                        case "sendConnectionSignal":
                            server.sendConnectionSignal((String)in.readObject());
                            break;
                        case "getGameIdFromNickname":
                            out.writeObject(server.getGameIdFromNickname((String)in.readObject()));
                            out.flush();
                            break;

                        case "findGameControllerByGameId":
                            out.writeObject(server.getGameManager().findGameControllerByGameId((int)in.readObject()));
                            out.flush();
                            break;

                        case "findPlayerByNickname":
                            Player player1 = server.getGameManager().findPlayerByNickname(((String)in.readObject()));
                            out.writeObject(player1.getColor());
                            out.writeObject(player1.getGameState());
                            PlayableGrid grid = player1.getPlayerArea().getGridOfCards();
                            for(int i=0; i<99;i++){
                                for(int j=0; j<99;j++){
                                    if(grid.getGrid()[i][j]!=null){
                                        out.writeObject(grid.getGrid()[i][j].getPlacement());
                                        out.writeObject(grid.getGrid()[i][j].getPlayingCard().isSide());
                                    }else{
                                        out.writeObject(null);
                                        out.writeObject(false);
                                    }
                                }
                            }

                            out.writeObject(player1.getPlayerArea().getGridOfCards().getGrid());

                            out.writeObject(player1.getPlayerArea().getGridOfCards().getOrigin());

                            out.writeObject(player1.getPlayerArea().getGridOfCards());

                            out.writeObject(player1.getPlayerArea());
                            out.writeObject(player1.getObjectHand().getCardsAsList().size());
                            for(Object o: player1.getObjectHand().getCardsAsList()){
                                out.writeObject(((PlayableCard)o).getPlayingCard().isSide());
                                out.writeObject(o);
                            }
                            out.writeObject(player1.getObjectObjectiveHand().getCardsAsList().size());
                            for(Object o: player1.getObjectObjectiveHand().getCardsAsList()) {
                                out.writeObject(o);
                            }
                            out.writeObject(player1.getCommonArea());
                            out.writeObject(player1.getScore());
                            out.writeObject(player1);
                            out.flush();

                            break;
                        case "findGameById":
                            Game game = server.getGameManager().findGameById((int)in.readObject());

                            out.writeObject(game.getCommonArea().getCommonResourceCardsAsList().size());
                            for(ResourceCard r : game.getCommonArea().getCommonResourceCardsAsList()){
                                out.writeObject(r);
                            }
                            out.writeObject(game.getCommonArea().getCommonGoldCardsAsList().size());
                            for(GoldCard g : game.getCommonArea().getCommonGoldCardsAsList()){
                                out.writeObject(g);
                            }
                            out.writeObject(game.getCommonArea().getCommonObjectiveCardsAsList().size());
                            for (ObjectiveCard o:game.getCommonArea().getCommonObjectiveCardsAsList()){
                                out.writeObject(o);
                            }



                            out.writeObject(game.getCommonArea());
                            out.writeObject(game);

                            out.writeObject(game.getPlayers().size());

                            for(Player p: game.getPlayers()){
                                out.writeObject(p.getNickname());
                            }

                            out.flush();

                            break;

                        case "isStarted":
                            out.writeObject(server.getGameManager().findGameById((int)in.readObject()).isStarted());
                            out.flush();

                            break;

                        case "send":
                            server.send((String) in.readObject());
                            break;

                        case "getGameManager1":
                            //System.out.println("dentro drawLobby");

                            GameManager gameManager1 = server.getGameManager();
                            Map<Player, Game> selectedGame1 = new HashMap<>();
                            Map<GameControllerInterface, Game> gameControllerGameMap1 = new HashMap<>();
                            ArrayList<Game> games1 = new ArrayList<>();
                            try{
                                games1=gameManager1.getGames();

                                out.writeObject(games1.size());
                                int allpsize = gameManager1.getAllPlayers().size();
                                out.writeObject(allpsize);
                                for(Player p: gameManager1.getAllPlayers()){
                                    out.writeObject(p);
                                }

                                selectedGame1 = gameManager1.getSelectedGame();
                                gameControllerGameMap1 = gameManager1.getGameControllerGameMap();
                                //gameManager.setCancelledGames(100); //test

                                for(Game g: games1){
                                    out.writeObject(g.getId());
                                }

                                out.writeObject(selectedGame1);
                                out.writeObject(gameControllerGameMap1);
                                out.writeObject(gameManager1);
                            }catch (NoGamesException e){
                                out.writeObject(games1.size());
                                int allpsize = gameManager1.getAllPlayers().size();
                                out.writeObject(allpsize);
                                for(Player p: gameManager1.getAllPlayers()){
                                    out.writeObject(p);
                                }
                            }

                            //out.writeObject(gameManager);
                            //if (!server.getGameManager().getGames().isEmpty()) System.out.println(server.getGameManager().getGames());

                            out.flush();
                            break;
                        case "drawLobby":
                            //System.out.println("dentro drawLobby");
                            GameManager gameManager= server.getGameManager();
                            Map<Player, Game> selectedGame = new HashMap<>();
                            Map<GameControllerInterface, Game> gameControllerGameMap = new HashMap<>();
                            ArrayList<Game> games = new ArrayList<>();
                            try{
                                games=gameManager.getGames();
                                out.writeObject(games.size());
                                selectedGame = gameManager.getSelectedGame();
                                gameControllerGameMap = gameManager.getGameControllerGameMap();
                                //gameManager.setCancelledGames(100); //test

                                for(Game g: games){
                                    out.writeObject(g.getId());
                                }

                                out.writeObject(selectedGame);
                                out.writeObject(gameControllerGameMap);
                                out.writeObject(gameManager);
                            }catch (NoGamesException e){
                                out.writeObject(games.size());
                                for(Game g: games){
                                    out.writeObject(g.getId());
                                }
                            }

                            //out.writeObject(gameManager);
                            //if (!server.getGameManager().getGames().isEmpty()) System.out.println(server.getGameManager().getGames());

                            out.flush();
                            break;

                        case "startercard":
                            server.getGameManager().findGameControllerByGameId((int) in.readObject()).
                                    placeStarterCard(0, (String) in.readObject(), (boolean) in.readObject());
                            out.writeObject("ok");
                            break;

                        case "drawStartingHand":
                            server.getGameManager().findGameControllerByGameId((int) in.readObject()).
                                    drawStartingHand((String) in.readObject());
                            out.writeObject("ok");

                            break;
                        case "placeCard":
                            server.getGameManager().findGameControllerByGameId((int) in.readObject()).
                                    placeCard((int)in.readObject(), (String) in.readObject(), (boolean) in.readObject(), (int) in.readObject(), (int) in.readObject());
                            out.writeObject("ok");

                            break;
                        case "drawCommonCard":
                            server.getGameManager().findGameControllerByGameId((int) in.readObject()).
                                    drawCommonCard((String)in.readObject(),(int)in.readObject(), (String) in.readObject());
                            out.writeObject("ok");
                            break;
                        case "drawDeckCard":
                            server.getGameManager().findGameControllerByGameId((int) in.readObject()).
                                    drawDeckCard((String)in.readObject(), (String) in.readObject());
                            out.writeObject("ok");
                            break;
                        case "chooseObjective":
                            server.getGameManager().findGameControllerByGameId((int) in.readObject()).
                                    chooseObjective((int)in.readObject(), (String) in.readObject());
                            out.writeObject("ok");
                            break;

                        case "messageToChat":
                            server.getGameManager().findGameControllerByGameId((int) in.readObject()).
                            messageToChat((String) in.readObject(), (String) in.readObject());
                            out.writeObject("ok");
                            break;
                        case "refreshChat":
                            server.getGameManager().findGameControllerByGameId((int) in.readObject()).
                                    refreshchatTCP(server.getGameManager().findPlayerByNickname((String) in.readObject()));

                            out.writeObject("ok");
                            break;


                        default:
                           // System.out.println("non valido il comando porcavacca: "+ clientMessage);


                    }
                } catch (RuntimeException | IOException | CrashedPlayerReturnException | AlreadyJoinedException |
                         GameAlreadyStartedException | NoGamesException | GameIsFullException |
                         PlayerUndefinedException | ColorAlreadyTakenException | BlackColorException |
                         NotTheHostException | NicknameAlreadyTakenException | NotEnoughPlayersException |NotPlaceableException|
                         NoPlayersInitializedException | GoldCostException| DeckIsFinishedException| InterruptedException e) {
                   // System.out.println("sent exception to client: " + e.getMessage());
                    out.writeObject(e);
                    out.flush();
                }
            }


        } catch (IOException e) {
            System.err.println("I/O error: " + e.getMessage());
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        } finally {
            try {
                connection.close();
            } catch (IOException e) {
                System.err.println("Failed to close connection: " + e.getMessage());
            }
        }
    }
}


//        }
//    }
