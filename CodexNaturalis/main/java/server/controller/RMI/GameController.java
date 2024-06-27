package main.java.server.controller.RMI;

import main.java.Exceptions.DeckIsFinishedException;
import main.java.Exceptions.GoldCostException;
import main.java.Exceptions.NotPlaceableException;
import main.java.Exceptions.PlayerUndefinedException;
import main.java.server.model.game.Game;
import main.java.server.model.player.Player;
import main.java.server.model.player.playarea.PlacementCard;
import main.java.server.model.player.playarea.PlayableCard;
import main.java.server.remoteInterfaces.GameControllerInterface;

import java.io.*;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.Objects;

/** The class GameController ensures the communication through client controller and server model, it contains the possible
 * actions that a player may take during a game
 * */

public class GameController extends UnicastRemoteObject implements Serializable, GameControllerInterface {

    /**
     * Each GameController affects a specific game, saved here
     * */
    private Game game;

    /**
     * Contructor, creates the GameController
     * @param game the game to which we associate the GameController
     * @throws RemoteException RMI Exception
     */
    public GameController(Game game) throws RemoteException {
        this.game = game;
    }

    /**
     * Creates a chat file for each player in the game.
     */
    public void createChatFile() {
        try {
            deleteChatFile();
            // Create the directory if it doesn't exist
            Path chatDirectory = Paths.get("main/resources/chats/" + game.getId());
            if (!Files.exists(chatDirectory)) {
                Files.createDirectories(chatDirectory);
            }

            for (Player p: game.getPlayers()) {

                // Create the chat file if it doesn't exist
                Path chatFilePath = Paths.get("main/resources/chats/" + game.getId() + "/" +p.getNickname());

                Files.deleteIfExists(chatFilePath);
                Files.createFile(chatFilePath);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Deletes the chat file for each player in the game.
     */
    public void deleteChatFile() {
        Path chatDirectory = Paths.get("main/resources/chats/" + game.getId());
        try {
            if (Files.exists(chatDirectory)) {
                Files.walkFileTree(chatDirectory, new SimpleFileVisitor<Path>() {
                    @Override
                    public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
                        Files.delete(file);
                        return FileVisitResult.CONTINUE;
                    }

                    @Override
                    public FileVisitResult postVisitDirectory(Path dir, IOException exc) throws IOException {
                        Files.delete(dir);
                        return FileVisitResult.CONTINUE;
                    }
                });
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Sends a message to the chat. The message is for a specific player if it starts with is name, or
     * is broadcasted to everyoneelse instead.
     *
     * @param message  the message to be sent
     * @param nickname the nickname of the player
     * @throws RemoteException RMI Exception
     */


    public void messageToChat(String message, String nickname)throws RemoteException{
        //se la prima parola di message è il nome di un giocatore lo mandi solo al suo file
        String[] array = message.split(" ");
        String firstWord = array[0];
        for(Player p:game.getPlayers()){
            if(Objects.equals(p.getNickname(), firstWord)){
                String CHAT_FILE ="main/resources/chats/" + game.getId() + "/" +p.getNickname();
                String chatown = "main/resources/chats/" + game.getId() + "/" +nickname;
                try (BufferedWriter writer = new BufferedWriter(new FileWriter(CHAT_FILE, true))) {
                    writer.write("["+ nickname+"]: "+ message);
                    writer.newLine();
                    if(p.getClient()!=null) {
                        p.getClient().refreshChat();
                    } else {
                        refreshchatTCP(p);
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                }
                try (BufferedWriter writer = new BufferedWriter(new FileWriter(chatown, true))) {
                    writer.write("["+ nickname+"]: "+ message);
                    writer.newLine();
                    if(p.getClient()!=null) {
                        p.getClient().refreshChat();
                    } else {
                        refreshchatTCP(p);
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                }
                return;
            }
        }

        for (Player p: game.getPlayers()) {
            String CHAT_FILE ="main/resources/chats/" + game.getId() + "/" +p.getNickname();

            try (BufferedWriter writer = new BufferedWriter(new FileWriter(CHAT_FILE, true))) {
                if (message.equals("")){
                    writer.write("");
                } else {
                    writer.write("[" + nickname + "]: " + message);
                    writer.newLine();
                }
                if(p.getClient()!=null) {
                    p.getClient().refreshChat();
                } else {
                    refreshchatTCP(p);
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

    }

    /**
     * Sends, using TCP, a signal to the client to update his local copy of file chat.
     *
     * @param p the player
     * @throws RemoteException RMI Exception
     */
    public void refreshchatTCP(Player p)throws RemoteException{
        try {
            p.getOut().writeObject("refreshChat");
            p.getOut().writeObject(getFile(p.getNickname()));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }


    }

    /**
     * Gets the chat file of a specific player.
     *
     * @param nickname the nickname of the player
     * @return the chat file as a byte array
     * @throws RemoteException RMI Exception
     */

    public byte[] getFile(String nickname) throws RemoteException {
        String filePath = "main/resources/chats/" + game.getId()+"/"+nickname;
        try (FileInputStream fis = new FileInputStream(filePath);
             ByteArrayOutputStream bos = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[1024];
            int bytesRead;
            while ((bytesRead = fis.read(buffer)) != -1) {
                bos.write(buffer, 0, bytesRead);
            }
            return bos.toByteArray();
        } catch (IOException e) {
            e.printStackTrace();
            throw new RemoteException("Error reading file", e);
        }
    }



    /**
     * method called to draw a visible card from the common area
     * as every other draw move it causes the end of the turn and
     * checks if there are the conditions to start the ending part of the game (EndGame)
     * @param nickname univocal string associated with a specific player, passed as a key to identify the caller of the action
     * @param type "resource" or "gold" card
     * @param choice int index of the card you want to draw from the previously specified group
     * @throws RemoteException RMI Exception
     * @throws  PlayerUndefinedException exception thrown when no player with the specified nickname exist in the game (in the final version of the game previous controls should prevent this exception from ever be thrown)
     *@throws InterruptedException propagation of a timeout related exception from GameNotifier
     * */

    public void drawCommonCard(String type,int choice, String nickname) throws RemoteException, PlayerUndefinedException, InterruptedException {
        Player player = game.getPlayerByNickname(nickname);
        switch (type.toLowerCase()){
            case "resource":
               player.DrawResourceCardFromCommonResource(choice);
               break;
            case "gold":
                player.DrawGoldCardFromCommonGold(choice);
                break;
        }
        if(player.getClient()!=null){
            player.getClient().setDrawFlag(false);
            player.getClient().drawCommonArea(game,player);
        }else{
            ObjectOutputStream out = player.getOut();
            try {
                out.writeObject("setDrawFlag");
                out.writeObject(false);
                out.writeObject("drawCommonArea");
                out.flush();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }

        if(player.getClient()!=null){
            if(!player.getClient().isPlaceFlag()) {

                    player.getClient().setTurnFlag(false);
                    player.getClient().send("YOU HAVE DRAWN. END OF YOUR TURN");
                    game.getGameNotifier().checkEndGame(player);
                    player.setGameState(Player.GameState.MAINGAME);
                    game.getGameNotifier().Turn();

            }
        }else{
            ObjectOutputStream out = player.getOut();
            try {
                out.writeObject("isPlaceFlag");
                if(!(boolean)player.getIn().readObject()){
                    try {
                        out.writeObject("setTurnFlag");
                        out.writeObject(false);

                        out.writeObject("send");
                        out.writeObject("YOU HAVE DRAWN. END OF YOUR TURN");

                        out.flush();
                        game.getGameNotifier().checkEndGame(player);
                        player.setGameState(Player.GameState.MAINGAME);
                        game.getGameNotifier().Turn();
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                }
            } catch (IOException | ClassNotFoundException e) {
                throw new RuntimeException(e);
            }

        }
    }

    /**
     * Method called to draw a covered card from a deck.
     * As every other draw move it causes the end of the turn and
     * checks if there are the conditions to start the ending part of the game (EndGame).
     * @param nickname univocal string associated with a specific player, passed as a key to identify the caller of the action
     * @param type "resource" or "gold" card
     * @throws DeckIsFinishedException when a deck has no more cards in it
     * @throws RemoteException RMI Exception
     * @throws  PlayerUndefinedException exception thrown when no player with the specified nickname exist in the game (in the final version of the game previous controls should prevent this exception from ever be thrown)
     * @throws InterruptedException propagation of a timeout related exception from GameNotifier
     */
    public void drawDeckCard(String type, String nickname) throws RemoteException, PlayerUndefinedException, InterruptedException, DeckIsFinishedException {
        Player player = game.getPlayerByNickname(nickname);
        switch (type.toLowerCase()){
            case "resource":
                player.DrawResourceCardFromResourceDeck();
                break;
            case "gold":
                player.DrawGoldCardFromGoldDeck();
                break;
        }

        if(player.getClient()!=null){
            player.getClient().setDrawFlag(false);
            player.getClient().drawCommonArea(game,player);

            if(!player.getClient().isPlaceFlag()) {
                player.getClient().setTurnFlag(false);
                player.getClient().send("YOU HAVE DRAWN. END OF YOUR TURN");
                game.getGameNotifier().checkEndGame(player);
                player.setGameState(Player.GameState.MAINGAME);
                game.getGameNotifier().Turn();

            }

        }else{
            ObjectOutputStream out = player.getOut();
            try {
                out.writeObject("setDrawFlag");
                out.writeObject(false);

                out.writeObject("drawCommonArea");

                out.writeObject("isPlaceFlag");
                if(!(boolean)player.getIn().readObject()) {
                    out.writeObject("setTurnFlag");
                    out.writeObject(false);
                    out.writeObject("send");
                    out.writeObject("YOU HAVE DRAWN. END OF YOUR TURN");
                    out.flush();
                    game.getGameNotifier().checkEndGame(player);
                    player.setGameState(Player.GameState.MAINGAME);
                    game.getGameNotifier().Turn();
                }
                //todo tcp
            } catch (IOException | ClassNotFoundException e) {
                throw new RuntimeException(e);
            }
        }
    }

    /**
     * Method called to place a card, from the player hand into the player's playing grid.
     * When a card is placed the PlaceFlag is set to false (the player cannot place any more cards, and the DrawFlag is set to true (now the player can draw.
     * @param nickname univocal string associated with a specific player, passed as a key to identify the caller of the action
     * @param idCard index of the card in the player's hand
     * @param side "false" (the card is placed with the front upwards), or "true" (the card is placed with the back upwards)
     * @param X x coordinate on the playing grid, where you want to place the card
     * @param Y y coordinate on the playing grid, where you want to place the card
     * @throws NotPlaceableException it's not possible to place a card in the given coordinates
     * @throws GoldCostException the requirements necessary to place the gold card are not respected
     * @throws RemoteException RMI Exception
     * @throws  PlayerUndefinedException exception thrown when no player with the specified nickname exist in the game (in the final version of the game previous controls should prevent this exception from ever be thrown)
     * @throws InterruptedException propagation of a timeout related exception from GameNotifier
     */
    public void placeCard(int idCard, String nickname, boolean side, Integer X, Integer Y) throws RemoteException, PlayerUndefinedException, NotPlaceableException, GoldCostException, InterruptedException {

        PlacementCard placement = new PlacementCard(X, Y);

           Player player = game.getPlayerByNickname(nickname);
           PlayableCard card = player.getHandAsArrayList().get(idCard);

           card.setPlacement(placement);
           card.getPlayingCard().setSide(side);
           if (!player.place(card)) {
               throw new NotPlaceableException("This card cannot be placed here");
               //this exception will, in fact, never be thrown because player.place throws more specific exeptions after update
           }
           player.setPlacedcards(player.getPlacedcards()+1);
           card.setOrderOfPlacing(player.getPlacedcards());

           if(player.getClient()!=null){
               player.getClient().drawPlayingScreen(player, game);
           }else{
               ObjectOutputStream out = player.getOut();
               try {
                   out.writeObject("drawPlayingScreen");
                   out.flush();
               } catch (IOException e) {
                   //throw new RuntimeException(e);
               }

           }

           if(!game.getGameNotifier().isLastturn())
           {
            if(player.getClient()!=null){
                player.getClient().setDrawFlag(true);
                player.getClient().setPlaceFlag(false);
                player.getClient().send("CARD PLACED SUCCESFULLY");
            }else{
                ObjectOutputStream out = player.getOut();
                try {
                    out.writeObject("setDrawFlag");
                    out.writeObject(true);
                    out.writeObject("setPlaceFlag");
                    out.writeObject(false);
                    out.writeObject("send");
                    out.writeObject("CARD PLACED SUCCESFULLY");
                    out.flush();
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }
           } else {
              if(player.getClient()!=null){
                  player.getClient().setPlaceFlag(false);
                  player.getClient().setTurnFlag(false);
                  player.getClient().send("CARD PLACED SUCCESFULLY, THIS WAS YOUR LAST TURN. WAIT FOR THE OTHER PLAYERS");
              }else{
                  ObjectOutputStream out = player.getOut();
                  try {
                      out.writeObject("setPlaceFlag");
                      out.writeObject(false);
                      out.writeObject("setTurnFlag");
                      out.writeObject(false);
                      out.writeObject("send");
                      out.writeObject("CARD PLACED SUCCESFULLY, THIS WAS YOUR LAST TURN. WAIT FOR THE OTHER PLAYERS");
                      out.flush();
                  } catch (IOException e) {
                      throw new RuntimeException(e);
                  }

              }
               addObjectivesPoints(player);
            //  player.setGameState(Player.GameState.ENDED); //todo questa da problemi con il socket per le sequenze di eventi
               game.getGameNotifier().Turn();

           }
    }

    /**
     * Method called to choose one of the two possible personal objective cards at the beginning of a game
     * @param nickname univocal string associated with a specific player, passed as a key to identify the caller of the action
     * @param idCard index of the objective card ( 0 or 1)
     * @throws RemoteException RMI Exception
     * @throws  PlayerUndefinedException exception thrown when no player with the specified nickname exist in the game (in the final version of the game previous controls should prevent this exception from ever be thrown)
     */
    public void chooseObjective(int idCard, String nickname) throws RemoteException, PlayerUndefinedException {

        Player player = game.getPlayerByNickname(nickname);
        if (idCard ==0)player.getObjectiveCards().remove(1);
        if (idCard ==1)player.getObjectiveCards().remove(0);


        if (player.getClient()!=null){
            player.getClient().send("OBJECTIVE CHOSEN SUCCESFULLY");
            player.getClient().drawPlayingScreen(player, game);
        }else {
            try {
                ObjectOutputStream out = player.getOut();
                out.writeObject("send");
                out.writeObject("OBJECTIVE CHOSEN SUCCESFULLY");
                out.writeObject("drawPlayingScreen");
                out.flush();
            } catch (IOException e) {
                throw new RuntimeException(e);
            } catch (NullPointerException e) {

            }
        }
        player.setGameState(Player.GameState.STARTERCARD);

    }

    /**
     * Method called to draw the first three cards, the so-called starting hand
     * It marks the player as "ready" and checks if every player is ready. If so it start the turn sequence.
     * @param nickname univocal string associated with a specific player, passed as a key to identify the caller of the action
     * @throws DeckIsFinishedException when a deck has no more cards in it
     * @throws RemoteException RMI Exception
     * @throws  PlayerUndefinedException exception thrown when no player with the specified nickname exist in the game (in the final version of the game previous controls should prevent this exception from ever be thrown)
     * @throws InterruptedException propagation of a timeout related exception from GameNotifier
     */
    public synchronized void drawStartingHand(String nickname) throws RemoteException, PlayerUndefinedException, InterruptedException, DeckIsFinishedException {
        Player player = game.getPlayerByNickname(nickname);
            player.DrawResourceCardFromResourceDeck();
            player.DrawResourceCardFromResourceDeck();
            player.DrawGoldCardFromGoldDeck();
       // player.getClient().drawPlayingScreen(player, game);
        game.getGameNotifier().incrementReadyPlayers();
        if(player.getClient()!=null){
            player.getClient().drawPlayingScreen(player, game);
            player.getClient().setDrawFlag(false);
            player.getClient().send("STARTER CARD PLACED SUCCESFULLY");
            player.getClient().send("Waiting for the other players...");
        }else{
            ObjectOutputStream out = player.getOut();
            try {
                out.writeObject("drawPlayingScreen");
                out.writeObject("setDrawFlag");
                out.writeObject(false);
                out.writeObject("send");
                out.writeObject("STARTER CARD PLACED SUCCESFULLY");
                out.writeObject("send");
                out.writeObject("Waiting for the other players...");
                out.flush();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }

        if(game.getGameNotifier().checkReadyPlayers() && !game.getGameNotifier().isMaingame()){
            game.getGameNotifier().setMaingame(true);
            game.getGameNotifier().Turn();

        }

    }

    /**
     * Method called to place the starter card in the center of the playing grid.
     * @param nickname univocal string associated with a specific player, passed as a key to identify the caller of the action
     * @param side "false" (the card is placed with the front upwards), or "true" (the card is placed with the back upwards)
     * @param idCard always 0, the starter card is the only present in players hand.
     * @throws NotPlaceableException never really thrown, coordinates are imposed.
     * @throws RemoteException RMI Exception
     * @throws  PlayerUndefinedException exception thrown when no player with the specified nickname exist in the game (in the final version of the game previous controls should prevent this exception from ever be thrown)
     */
    public void  placeStarterCard(int idCard, String nickname, boolean side) throws RemoteException, PlayerUndefinedException, NotPlaceableException {

        Player player = game.getPlayerByNickname(nickname);
        PlayableCard card = player.getHandAsArrayList().get(idCard);
        card.getPlayingCard().setSide(side);
        player.getPlayerArea().placeStarterCard(card);
        player.getHandAsArrayList().remove(card);

        if(player.getClient()!=null){
            player.getClient().send("STARTER CARD PLACED SUCCESFULLY");
        }else{
            ObjectOutputStream out = player.getOut();
            try {
                out.writeObject("send");
                out.writeObject("STARTER CARD PLACED SUCCESFULLY");
                out.flush();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
        player.setGameState(Player.GameState.MAINGAME);


    }

    /**
     * Method called once, at the end of the game, to add to player's score the points of the objectives cards.
     * @param player here the player is not passed as a nickname because this is a private method called by placeCard
     * @throws RemoteException RMI Exception
     */
    private void addObjectivesPoints(Player player) throws RemoteException {
        int points=0;
        points += player.verifyObjectiveCard(player.getSecretObjective());
        points +=  player.verifyObjectiveCard(player.getCommonArea().getCommonObjectiveCardsAsList().get(0));
        points += player.verifyObjectiveCard(player.getCommonArea().getCommonObjectiveCardsAsList().get(1));

        if(player.getClient()!=null){
            player.getClient().send("You got "+ points +" points from objective cards");
        }else{
            ObjectOutputStream out = player.getOut();
            try {
                out.writeObject("send");
                out.writeObject("You got "+ points +" points from objective cards");
                out.flush();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }

    }
    /**
     * Flips a card in the hand changing its side parameter
     * @param nickname univocal string associated with a specific player, passed as a key to identify the caller of the action
     * @param cardId index of the desired card to flip in the player's hand.
     * @throws RemoteException RMI Exception
     * @throws  PlayerUndefinedException exception thrown when no player with the specified nickname exist in the game (in the final version of the game previous controls should prevent this exception from ever be thrown)
     */
    public void flipCard(String nickname, int cardId) throws RemoteException, PlayerUndefinedException {
        Player player = game.getPlayerByNickname(nickname);
        for (PlayableCard c:  player.getHandAsArrayList()) {
            if (c.getPlayingCard().getId() == cardId) c.getPlayingCard().setSide(!c.getPlayingCard().isSide());
        }
    }

}


