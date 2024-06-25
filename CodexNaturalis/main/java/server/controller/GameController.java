package main.java.server.controller;

import main.java.Exceptions.DeckIsFinishedException;
import main.java.Exceptions.GoldCostException;
import main.java.Exceptions.NotPlaceableException;
import main.java.Exceptions.PlayerUndefinedException;
import main.java.server.model.game.Game;
import main.java.server.model.player.Player;
import main.java.server.model.player.playarea.PlacementCard;
import main.java.server.model.player.playarea.PlayableCard;
import main.java.server.remoteInterfaces.GameControllerInterface;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;


/** The class GameController ensures the communication through client controller and server model, it contains the possible
 * actions that a player may take during a game*/


public class GameController extends UnicastRemoteObject implements GameControllerInterface {

    /** Each GameController affects a specific game, saved here*/
    private Game game;

    /**
     * Contructor, creates the GameController
     * @param game the game to which we associate the GameController
     * @throws RemoteException RMI Exception
     */
    public GameController(Game game)throws RemoteException {
        this.game = game;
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
        player.getClient().setDrawFlag(false);
        player.getClient().drawCommonArea(game,player);

        if(!player.getClient().isPlaceFlag()) {
            player.getClient().setTurnFlag(false);
            player.getClient().send("YOU HAVE DRAWN. END OF YOUR TURN");
            game.getGameNotifier().checkEndGame(player);
            player.setGameState(Player.GameState.MAINGAME);
            game.getGameNotifier().Turn();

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
        player.getClient().setDrawFlag(false);

        player.getClient().drawCommonArea(game,player);
        if(!player.getClient().isPlaceFlag()) {
            player.getClient().setTurnFlag(false);
            player.getClient().send("YOU HAVE DRAWN. END OF YOUR TURN");
            game.getGameNotifier().checkEndGame(player);
            player.setGameState(Player.GameState.MAINGAME);
            game.getGameNotifier().Turn();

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

           player.getClient().drawPlayingScreen(player, game);

           if(!game.getGameNotifier().isLastturn())
           {
           player.getClient().setDrawFlag(true);
           player.getClient().setPlaceFlag(false);
           player.getClient().send("CARD PLACED SUCCESFULLY");
           } else {
               player.getClient().setPlaceFlag(false);
               player.getClient().setTurnFlag(false);
               player.getClient().send("CARD PLACED SUCCESFULLY, THIS WAS YOUR LAST TURN. WAIT FOR THE OTHER PLAYERS");
               addObjectivesPoints(player);
               player.setGameState(Player.GameState.ENDED);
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

        player.getClient().send("OBJECTIVE CHOSEN SUCCESFULLY");
        player.getClient().drawPlayingScreen(player, game);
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
        player.getClient().drawPlayingScreen(player, game);
        player.getClient().setDrawFlag(false);
        player.getClient().send("STARTER CARD PLACED SUCCESFULLY");
        player.getClient().send("Waiting for the other players...");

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

        player.getClient().send("STARTER CARD PLACED SUCCESFULLY");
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

        player.getClient().send("You got "+ points +" points from objective cards");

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


