

package main.java.view;


import main.java.Exceptions.AlreadyJoinedException;
import main.java.Exceptions.DeckIsFinishedException;
import main.java.Exceptions.GoldCostException;
import main.java.Exceptions.NoGamesException;
import main.java.server.model.card.*;
import main.java.server.model.game.Color;
import main.java.server.model.game.CommonArea;
import main.java.server.model.game.Game;
import main.java.server.model.game.GameManager;
import main.java.server.model.game.managecards.Deck;
import main.java.server.model.game.managecards.DeckFromJSON;
import main.java.server.model.player.Player;
import main.java.server.model.player.playarea.PlacementCard;
import main.java.server.model.player.playarea.PlayableCard;
import main.java.server.model.player.playarea.PlayableGrid;
import main.java.server.model.player.playarea.PlayerArea;

import java.io.*;
import java.util.*;

import static main.java.server.model.card.Item.*;
import static main.java.server.model.card.Objective.Type.*;


/** This class is the backbone of the command line clients.
 * It contains every method for printing the screen to the terminal.*/
public class CommandLineInterface implements DrawInterface, Serializable {

    /** Escape codes used to colour the text*/
    public static final String RED = "\u001B[31m";
    public static final String GREEN = "\u001B[32m";
    public static final String YELLOW = "\u001B[33m";
    public static final String GOLD = "\u001B[93m";
    public static final String BLUE = "\u001B[34m";
    public static final String PURPLE = "\u001B[35m";
    public static final String RESET = "\u001B[0m";


    /** Prints a command box depending on the context.
     * @param commands used to select the correct graphics*/
    @Override
    public void drawCommands(int commands) {
        switch (commands){
            case 0:
                System.out.println(
                        """
                                                                                   ╔═══════════════════════════════════════════════╗
                                                                                   ║                                               ║
                                                                                   ║                                               ║
                                                                                   ║                Connecting to                  ║
                                                                                   ║                   server...                   ║
                                                                                   ║                                               ║
                                                                                   ║                                               ║
                                                                                   ╚═══════════════════════════════════════════════╝
                                """);
            break;
            case 1:
                System.out.println(
                        """
                                                                                   ╔═══════════════════════════════════════════════╗
                                                                                   ║                                               ║
                                                                                   ║                  Connected!                   ║
                                                                                   ║                                               ║
                                                                                   ║             Insert your username...           ║
                                                                                   ║                                               ║
                                                                                   ║                                               ║
                                                                                   ╚═══════════════════════════════════════════════╝
                                """);
                break;
            case 2:
                System.out.println(
                        """
                                                                                   ╔═══════════════════════════════════════════════╗
                                                                                   ║                 COMMAND LIST                  ║
                                                                                   ║                                               ║
                                                                                   ║  !create: create a new game                   ║
                                                                                   ║  !join: join an existing game                 ║
                                                                                   ║  !exit: leave the game you're in              ║
                                                                                   ║  !start: start the game (if you're the host)  ║
                                                                                   ║                                               ║
                                                                                   ╚═══════════════════════════════════════════════╝
                                """);
                break;
            case 3:
                System.out.println(
                        """
                                ╔═══════════════════════════════════════════════╗
                                ║                  DRAW A CARD                  ║
                                ║                                               ║
                                ║             Common cards  1 , 2               ║
                                ║             Gold cards    3 , 4               ║
                                ║                                               ║
                                ║             Common or Gold deck               ║
                                ║                                               ║
                                ╚═══════════════════════════════════════════════╝
                                """);
                break;
            case 4:
                System.out.println(
                        """
                                                                                 ╔═══════════════════════════════════════════════════════════════════════════╗
                                                                                 ║                                                                           ║
                                                                                 ║       Write something to send a message to everyone                       ║
                                                                                 ║       Write [nickname] [message] to send a private message to someone     ║
                                                                                 ║       !back: go back to playing area                                      ║
                                                                                 ║                                                                           ║
                                                                                 ╚═══════════════════════════════════════════════════════════════════════════╝\
                                """);
                break;
            case 5:
                System.out.println(
                        """
                                ╔══════════════════════════════════════╗
                                ║                                      ║
                                ║       !back: go back to lobby        ║
                                ║                                      ║
                                ╚══════════════════════════════════════╝
                                """);
                break;
            case 6:
                System.out.println(
                        """
                                ╔═══════════════════════════════════════════════════════════════════╗
                                ║                                                                   ║
                                ║     !placecard: choose a card to place from the hand,             ║
                                ║                 then choose where to place it on the grid (x,y)   ║
                                ║                                                                   ║
                                ║     !draw: draw a card from the common cards or from a deck       ║
                                ║     !commonarea: view the common area                             ║
                                ║     !playingarea: view the playing area                           ║
                                ║                                                                   ║
                                ║     !rules: view the rulebook                                     ║
                                ║     !chat: chat with the other players                            ║
                                ║     !back: go back to the playing area                            ║
                                ║                                                                   ║
                                ║                                                                   ║
                                ║                            WHAT YOU SEE                           ║
                                ║                                                                   ║
                                ║         \uD83C\uDF44: Mushroom                                              ║
                                ║         \uD83E\uDD6C: Plant                                                 ║
                                ║         \uD83D\uDC3A: Animal                                                ║
                                ║         \uD83E\uDD8B: Insect                                                ║
                                ║         \uD83E\uDDC9: Inkwell                                               ║
                                ║         \uD83D\uDCDC: Manuscript                                            ║
                                ║         \uD83E\uDEB6: Quill                                                 ║
                                ║         ⬜: Empty corner                                          ║
                                ║         ❌: Blocked corner                                        ║
                                ║                                                                   ║
                                ║         The player hand shows the front and te back of the        ║
                                ║         three cards, and the secret objective.                    ║
                                ║                                                                   ║
                                ║         The common area shows two common resource cards           ║
                                ║         and two common gold cards.                                ║
                                ║                                                                   ║
                                ╚═══════════════════════════════════════════════════════════════════╝
                                """);
                break;

            default:
                System.out.println(
                        """
                               ╔══════════════════════════════════════════════════════════════════════════════╗
                               ║                        ╦═╗╦ ╦╦  ╔═╗╔╗ ╔═╗╔═╗╦╔═                              ║
                               ║                        ╠╦╝║ ║║  ║╣ ╠╩╗║ ║║ ║╠╩╗                              ║
                               ║                        ╩╚═╚═╝╩═╝╚═╝╚═╝╚═╝╚═╝╩ ╩                              ║
                               ║                                                                              ║
                               ║                               Components                                     ║
                               ║                                                                              ║
                               ║      40 Resource cards                                                       ║
                               ║      40 Gold cards                                                           ║
                               ║      6 Starter cards                                                         ║
                               ║      16 Objective cards                                                      ║
                               ║                           Game overview                                      ║
                               ║                                                                              ║
                               ║     Play and place your cards carefully to benefit from the resources        ║
                               ║     and the objects to:                                                      ║
                               ║     - Play cards to win immediate points,                                    ║
                               ║     - Fulfill endgame objectives.                                            ║
                               ║     The first player to reach 20 points triggers the end of the game.        ║
                               ║     Do not hesitate to cover and lose resources to develop your              ║
                               ║     play area.                                                               ║
                               ║                                                                              ║
                               ║                            Game setup                                        ║
                               ║     Each player randomly takes one Starter card and places it in             ║
                               ║     front of them. They choose which face of the card they want to           ║
                               ║     show and that face will be played. Each player draws 2 Resource          ║
                               ║     cards and 1 Gold Card.                                                   ║
                               ║                                                                              ║
                               ║                                                                              ║
                               ║     Two objective cards are placed face up. These                            ║
                               ║     are common objectives: at the end of the game, all the players           ║
                               ║     may score points if they fulfill the conditions.                         ║
                               ║     Each player receives 2 Objective cards, they look at them and            ║
                               ║     choose one of them. This is your secret objective: at the end of         ║
                               ║     game, if you fulfill the conditions you will score the points.           ║
                               ║                                                                              ║
                               ║                          Playing the game                                    ║
                               ║                                                                              ║
                               ║     A game consists of several rounds that players take one after            ║
                               ║     another in a clockwise direction. In turn, the player must perform       ║
                               ║     the following two actions in order:                                      ║
                               ║                      1 - Play a card from their hand                         ║
                               ║                  2 - Draw a card                                             ║
                               ║                                                                              ║
                               ║     Play a card from their hand:                                             ║
                               ║     The player chooses one of the 3 cards in their hand and places it        ║
                               ║     intheir play area according to the illustration and respecting           ║
                               ║     these 2 rules:                                                           ║
                               ║                                                                              ║
                               ║     1 - Placement rule                                                       ║
                               ║     The card must cover one or several visible corners of cards already      ║
                               ║     present in their play area. It cannot cover more than one corner of      ║
                               ║     the same card. Only the card already present in the play area may        ║
                               ║     contain the necessary visible corners.                                   ║
                               ║     Important: if the player does not like the front of the card,            ║
                               ║          they can Play it facedown.                                          ║
                               ║                                                                              ║
                               ║     2 - Gold cards rule                                                      ║
                               ║     To place the Gold cards, the player must possess the indicated           ║
                               ║     resources visible in their play area. The ressources must be visible     ║
                               ║     before they place the card, but they may be covered afterwards           ║
                               ║                                                                              ║
                               ║     Scoring points:                                                          ║
                               ║     If the card placed allows the player to score points, they must be       ║
                               ║     immediately added to the Score track. The cards are detailed later.      ║
                               ║     Draw a card:                                                             ║
                               ║     After placing a card in their play area, the player chooses a new        ║
                               ║     card either from the four cards faceup in the center of the table        ║
                               ║     (a new card is then revealed to replace the one just taken), or the      ║
                               ║     first card from one of the two decks.                                    ║
                               ║                             End of game                                      ║
                               ║     The end of the game is triggered when a player reaches 20 points         ║
                               ║     (or more) or if the two decks are empty. Players finish the round        ║
                               ║     and then each have a last turn before the game ends.                     ║
                               ║     Each player counts the points from the Objective cards                   ║
                               ║     (2 common objectives + the secret objective) and adds them to the points ║
                               ║     already scored on the Score track.                                       ║
                               ║     The player with the most points wins the game. In case of a tie,         ║
                               ║     the player with the most Objective card points wins. If there is still   ║
                               ║     a tie, the players share the victory.                                    ║
                               ║                                                                              ║
                               ╚══════════════════════════════════════════════════════════════════════════════╝
                               """);
                break;

        }
    }


    /** Draws the login screen.
     * @param commands used to print the right command box*/
    @Override
    public void drawStartScreen(int commands) {
        drawLogo();
        drawCommands(commands);
    }

    /** Draws the logo.*/
    @Override
    public void drawLogo() {
        System.out.println(
                """
                                             ██████╗ ██████╗ ██████╗ ███████╗██╗  ██╗    ███╗   ██╗ █████╗ ████████╗██╗   ██╗██████╗  █████╗ ██╗     ██╗███████╗
                                            ██╔════╝██╔═══██╗██╔══██╗██╔════╝╚██╗██╔╝    ████╗  ██║██╔══██╗╚══██╔══╝██║   ██║██╔══██╗██╔══██╗██║     ██║██╔════╝
                                            ██║     ██║   ██║██║  ██║█████╗   ╚███╔╝     ██╔██╗ ██║███████║   ██║   ██║   ██║██████╔╝███████║██║     ██║███████╗
                                            ██║     ██║   ██║██║  ██║██╔══╝   ██╔██╗     ██║╚██╗██║██╔══██║   ██║   ██║   ██║██╔══██╗██╔══██║██║     ██║╚════██║
                                            ╚██████╗╚██████╔╝██████╔╝███████╗██╔╝ ██╗    ██║ ╚████║██║  ██║   ██║   ╚██████╔╝██║  ██║██║  ██║███████╗██║███████║
                                             ╚═════╝ ╚═════╝ ╚═════╝ ╚══════╝╚═╝  ╚═╝    ╚═╝  ╚═══╝╚═╝  ╚═╝   ╚═╝    ╚═════╝ ╚═╝  ╚═╝╚═╝  ╚═╝╚══════╝╚═╝╚══════╝
                                                                                                                                                                \
                        """);
    }

    /** Draws the lobby.
     * @param gameManager used to get the data to print
     * @param commands used to print the right command box*/
    @Override
    public void drawLobby(GameManager gameManager, int commands) {
        commands=2;
        drawLogo();
        drawCommands(commands);
        drawGameList(gameManager);

    }

    /** Draws the game list. If there are no games it prints the empty ASCII art.
     *  @param gameManager used to get the data to print*/
    @Override
    public void drawGameList(GameManager gameManager) {
        try{
        ArrayList<Game> gameList = gameManager.getGames();
        System.out.print(
                """
                                                                                ______________________________________
                                                                              / \\                                     \\.
                                                                             |   |                                    |.
                                                                              \\_ |                                    |.
                                                                                 |                                    |.
                                                                                 |                                    |.
                                                                                 |                                    |.
                        """);


        for(Game game : gameList){
            drawGame(game, gameManager, game.getId());
        }


        System.out.println(
                """
                                                                                 |                                    |.
                                                                                 |                                    |.
                                                                                 |                                    |.
                                                                                 |                                    |.
                                                                                 |                                    |.
                                                                                 |                                    |.
                                                                                 |                                    |.
                                                                                 |                                    |.
                                                                                 |   _________________________________|___
                                                                                 |  /                                    /.
                                                                                 \\_/dc__________________________________/.\
                        """);





    } catch (NoGamesException e){
            System.out.print(
                    """
                                                                                    ______________________________________
                                                                                  / \\                                     \\.
                                                                                 |   |                                    |.
                                                                                  \\_ |                                    |.
                                                                                     |                                    |.
                                                                                     |                                    |.
                                                                                     |                                    |.
                            """);
            System.out.println(
                    """
                                                                                     |                                    |.
                                                                                     |                                    |.
                                                                                     |                                    |.
                                                                                     |                                    |.
                                                                                     |                                    |.
                                                                                     |                                    |.
                                                                                     |                                    |.
                                                                                     |                                    |.
                                                                                     |   _________________________________|___
                                                                                     |  /                                    /.
                                                                                     \\_/dc__________________________________/.\
                            """);
        }
    }

    /** Draws a single game on the game list.
     * @param game the game to draw
     * @param gameManager used to get the data to print
     * @param index the game id to print*/
    @Override
    public void drawGame(Game game, GameManager gameManager, int index) {
        int spacing=33-game.getHost().getNickname().length()-22;
        if(!game.isStarted()){
            System.out.print("                                                         |   "+index+":"+game.getHost().getNickname()+"'s Game     ");
        }else{
            System.out.print("                                                         |   "+RED+index+":"+game.getHost().getNickname()+"'s Game     "+RESET);
        }

        for(int j=0;j<=spacing;j++){
            System.out.print(" ");
        }
        drawPlayers(game, gameManager);
        System.out.println("    |.");
    }

    /** Draws the number of players that selected the specified game.
     * @param game the specified game
     * @param gameManager used to get the data to print*/
    @Override
    public void drawPlayers(Game game, GameManager gameManager) {
        int numberOfPlayers = 0;
        Map<Player, Game> selectedGame = gameManager.getSelectedGame();
        for(Player player : selectedGame.keySet()){
            if(selectedGame.containsKey(player) && selectedGame.get(player).equals(game)){
                numberOfPlayers++;
            }
        }
        if(!game.isStarted()){
            System.out.print(numberOfPlayers+"/4");
        }else{
            System.out.print(RED+numberOfPlayers+"/4"+RESET);
        }

    }

    /** Draws the chat.
     * @param file the chat file to display*/
    @Override
    public void drawChat(File file) throws IOException {
        for(int i=0;i<=175;i++){System.out.print("=");}
        System.out.print("\n");
        drawCommands(4);
        System.out.print(
                   "\n"+"                                          ______________________________________________________________\n" +
                        "                                        / \\                                                             \\.\n" +
                        "                                       |   |                        ╔═╗╦ ╦╔═╗╔╦╗                        |.\n" +
                        "                                        \\_ |                        ║  ╠═╣╠═╣ ║                         |.\n" +
                        "                                           |                        ╚═╝╩ ╩╩ ╩ ╩                         |.\n" +
                        "                                           |                                                            |.\n" +
                        "                                           |                                                            |.\n" );

        try(Scanner scanner = new Scanner(file)){
            while(scanner.hasNextLine()){
                drawText(scanner.nextLine());
            }
        }



        System.out.println(
                """
                                                                   |                                                            |.
                                                                   |                                                            |.
                                                                   |                                                            |.
                                                                   |                                                            |.
                                                                   |                                                            |.
                                                                   |                                                            |.
                                                                   |                                                            |.
                                                                   |                                                            |.
                                                                   |   _________________________________________________________|___
                                                                   |  /                                                            /.
                                                                   \\_/dc__________________________________________________________/.

                        """);
        for(int i=0;i<=175;i++){System.out.print("=");}
        System.out.print("\n");

    }
    /** Draws a single line of the chat.
     * @param text the text to print*/
    @Override
    public void drawText(String text) {
        int spacing = 57-text.length();
        System.out.print("                                           |   "+text);
        for(int i=0;i<spacing;i++){System.out.print(" ");}
        System.out.print("|.\n");
    }

    /** Draws the main game screen composed of:
     * the grid of cards, the item counter, the hand and the scoreboard.
     * @param player the player
     * @param game the game in which the player is in*/
    @Override
    public void drawPlayingScreen(Player player, Game game) {
        drawGrid(player.getPlayerArea().getGridOfCards());
        drawItemCounter(player);
        drawHand(player);
        drawScoreboard(game);
    }

    /** Draws the scoreboard. It shows a coloured dot corresponding to each player in the game.
     * @param game used to get the scores of each player*/
    @Override
    public void drawScoreboard(Game game) {
        for(int i=0;i<=175;i++){System.out.print("=");}
        System.out.print("\n");
        System.out.print(BLUE+
                "╔═╗╔═╗╔═╗╦═╗╔═╗╔╗ ╔═╗╔═╗╦═╗╔╦╗\n" +
                "╚═╗║  ║ ║╠╦╝║╣ ╠╩╗║ ║╠═╣╠╦╝ ║║\n" +
                "╚═╝╚═╝╚═╝╩╚═╚═╝╚═╝╚═╝╩ ╩╩╚══╩╝"+RESET);
        System.out.print("\n");
        for(int i=0;i<=25;i++){
            for(Player p: game.getPlayers()){
                if(p.getScore()==i){
                    switch (p.getColor()){
                        case BLUE: System.out.print(BLUE+"●"+RESET);
                            break;
                        case RED: System.out.print(RED+"●"+RESET);
                            break;
                        case GREEN: System.out.print(GREEN+"●"+RESET);
                            break;
                        case YELLOW: System.out.print(YELLOW+"●"+RESET);
                            break;
                    }
                }
            }
            if(i>=20){
                System.out.print(GOLD+i+RESET+"   ");
            }else{
                System.out.print(i+"   ");
            }
        }

        System.out.print("\n");
        for(int i=0;i<=175;i++){System.out.print("=");}
        System.out.print("\n");
    }

    /** Draws the common area.
     * @param game used to get the common area
     * @param player used to draw their hand*/
    @Override
    public void drawCommonArea(Game game, Player player) {
        PlacementCard placementCard= new PlacementCard(0,0);
        CommonArea commonArea = game.getCommonArea();
        Iterator<ResourceCard> commonResources = commonArea.getCommonResourceCards();
        Iterator<GoldCard> commonGold = commonArea.getCommonGoldCards();
        for(int i=0;i<=175;i++){System.out.print("=");}
        System.out.println(BLUE+"\n"+
                "╔═╗╔═╗╔╦╗╔╦╗╔═╗╔╗╔  ╔═╗╔═╗╦═╗╔╦╗╔═╗\n" +
                "║  ║ ║║║║║║║║ ║║║║  ║  ╠═╣╠╦╝ ║║╚═╗\n" +
                "╚═╝╚═╝╩ ╩╩ ╩╚═╝╝╚╝  ╚═╝╩ ╩╩╚══╩╝╚═╝"+RESET);


        ArrayList<Map<Integer, String>> artList = new ArrayList<>();
        while(commonResources.hasNext()){
            saveLine(artList, commonResources.next(),0,0,placementCard);
        }
        for(int i=0; i<=4;i++){
            for(int j=0;j<artList.size();j++){
                System.out.print(artList.get(j).get(i));
            }
            System.out.print("\n");
        }
        artList = new ArrayList<>();
        while(commonGold.hasNext()){
            saveLine(artList, commonGold.next(),0,0,placementCard);
        }
        for(int i=0; i<=4;i++){
            for(int j=0;j<artList.size();j++){
                System.out.print(artList.get(j).get(i));
            }
            System.out.print("\n");
        }
        drawCommands(3);
        Iterator<ObjectiveCard> obj = commonArea.getCommonObjectiveCards();
        ArrayList<Object> objArray = new ArrayList<>();
        while(obj.hasNext()){objArray.add(obj.next());}
        System.out.println("Resource deck: "+(commonArea.getResourceDeck().getCards().size()-commonArea.getResourceDeck().getIndexOfTheHeadCard())+" cards.");
        System.out.println("Gold deck: "+(commonArea.getGoldDeck().getCards().size()-commonArea.getGoldDeck().getIndexOfTheHeadCard())+" cards.");
        drawObjective(objArray);
        drawHand(player);
        drawScoreboard(game);
    }

    /** Draws a single card, deprecated.
     * @param card the card to draw*/
    @Override
    public void drawCard(PlayableCard card) {
        ArrayList<String> string = new ArrayList<>();
        ArrayList<Item> corners;
        ArrayList<String> cost = new ArrayList<>();
        String reward = "";
        if(card.getPlayingCard().isSide()){
            corners = card.getPlayingCard().getFaceDownCorners();
        }else{
            corners = card.getPlayingCard().getFaceUpCorners();
        }
        for(Item item: corners){
            switch (item){
                case MUSHROOM:  string.add("\uD83C\uDF44"); break;
                case ANIMAL: string.add("\uD83D\uDC3A"); break;
                case PLANT: string.add("\uD83E\uDD6C"); break;
                case INSECT: string.add("\uD83E\uDD8B"); break;
                case INKWELL: string.add("\uD83E\uDDC9"); break;
                case MANUSCRIPT: string.add("\uD83D\uDCDC"); break;
                case QUILL: string.add("\uD83E\uDEB6"); break;
                case EMPTY: string.add("⬜"); break;
                case BLOCKED: string.add("❌");
            }
        }
        if(card.getPlayingCard() instanceof GoldCard){
            for(Item item: ((GoldCard)card.getPlayingCard()).getCost()){
                switch (item){
                    case MUSHROOM: cost.add("\uD83C\uDF44"); break;
                    case ANIMAL: cost.add("\uD83D\uDC3A"); break;
                    case PLANT: cost.add("\uD83E\uDD6C"); break;
                    case INSECT: cost.add("\uD83E\uDD8B"); break;
                }
            }
            switch (((GoldCard) card.getPlayingCard()).getReward()){
                case INKWELL: reward="\uD83E\uDDC9"; break;
                case QUILL: reward="\uD83E\uDEB6"; break;
                case MANUSCRIPT: reward="\uD83D\uDCDC"; break;
                case CORNERS: reward="\uD83D\uDCD0"; break;
                case EMPTY: reward="⬜"; break;
                
            }
            System.out.print("_____________________\n");
            System.out.print("|"+string.get(0)+"      ");
            System.out.print( ((GoldCard) card.getPlayingCard()).getPoints());
            System.out.print(reward);
            System.out.print("      "+string.get(1)+"|\n");
            System.out.print("|                    |\n");
            System.out.print("|                    |\n");
            System.out.print("|"+string.get(3)+"___");
            for(String s: cost){System.out.print(s);}
            for(int j=0;j<= 10-2*(cost.size());j++){System.out.print("_");}
            System.out.print(string.get(2)+"|\n");
            //System.out.print("|___________________|\n");
        }else{
            if(card.getPlayingCard() instanceof ResourceCard){
                System.out.print("_____________________\n");
                System.out.print("|"+string.get(0)+"       ");
                System.out.print( ((ResourceCard) card.getPlayingCard()).getPoints());
                System.out.print("       "+string.get(1)+"|\n");
                System.out.print("|                    |\n");
                System.out.print("|                    |\n");
                System.out.print("|"+string.get(3)+"_______________");
                System.out.print(string.get(2)+"|\n");
            }
        }
    }

    /** In the interface, never implemented.*/
    @Override
    public void drawDeck(Deck deck) {

    }

    /** Draws the common objective.
     * @param objectiveCards the objective cards to display*/
    @Override
    public void drawObjective(ArrayList<Object> objectiveCards) {
        PlacementCard placementCard= new PlacementCard(0,0);
        ArrayList<Map<Integer, String>> artList = new ArrayList<>();
        for(Object card: objectiveCards){
            saveLine(artList, card,0,0, placementCard);
        }
        for(int i=0; i<=4;i++){
            for(int j=0;j<artList.size();j++){
                System.out.print(artList.get(j).get(i));
            }
            System.out.print("\n");
        }
    }

    /** Draws the item counter. Since the corners of the cards aren't overlapping,
     *  this is crucial to know the number of items in the playing grid.
     *  @param player used to get the item counter*/
    @Override
    public void drawItemCounter(Player player) {
        System.out.print(" \uD83C\uDF44"+"x");
        System.out.print(player.getPlayerArea().getGridOfCards().getCounterItem(MUSHROOM));
        System.out.print(" \uD83E\uDD6C"+"x");
        System.out.print(player.getPlayerArea().getGridOfCards().getCounterItem(Item.PLANT));
        System.out.print(" \uD83D\uDC3A"+"x");
        System.out.print(player.getPlayerArea().getGridOfCards().getCounterItem(ANIMAL));
        System.out.print(" \uD83E\uDD8B"+"x");
        System.out.print(player.getPlayerArea().getGridOfCards().getCounterItem(Item.INSECT));
        System.out.print(" \uD83E\uDEB6"+"x");
        System.out.print(player.getPlayerArea().getGridOfCards().getCounterItem(Item.QUILL));
        System.out.print(" \uD83D\uDCDC️"+"x");
        System.out.print(player.getPlayerArea().getGridOfCards().getCounterItem(Item.MANUSCRIPT));
        System.out.print(" \uD83E\uDDC9"+"x");
        System.out.print(player.getPlayerArea().getGridOfCards().getCounterItem(Item.INKWELL));
        System.out.print("\n");
    }

    /** Draws the player hand. The cards are drawn on the front and back.
     *  The secret objective is also shown.
     * @param player used to get te hand*/
    @Override
    public void drawHand(Player player) {
        PlacementCard placementCard= new PlacementCard(0,0);
        ArrayList<Object> handFrontBack = new ArrayList<>();
        for(int i=0;i<=175;i++){System.out.print("=");}
        System.out.print(BLUE+"\n"+
                "╦ ╦╔═╗╔╗╔╔╦╗\n" +
                "╠═╣╠═╣║║║ ║║\n" +
                "╩ ╩╩ ╩╝╚╝═╩╝"+RESET);
        System.out.print("\n");

        Object secretObjective = player.getSecretObjective();

        for (Object obj : player.getObjectHand().getCardsAsList()){
            PlayableCard card = (PlayableCard)obj;
            handFrontBack.add(card.getPlayingCard());
        }
        handFrontBack.add(0);
        for (Object obj : player.getObjectHand().getCardsAsList()){
            PlayableCard card = (PlayableCard)obj;
            handFrontBack.add(card.getPlayingCard());
        }
        handFrontBack.add(0);
        handFrontBack.add(player.getSecretObjective());


        ArrayList<Map<Integer, String>> artList = new ArrayList<>();
        for(int i=0;i<handFrontBack.size()-2;i++){
            if(!(handFrontBack.get(i) instanceof Integer) && i>= handFrontBack.size()/2){
                ((PlayingCard)handFrontBack.get(i)).setSide(true);
                saveLine(artList, handFrontBack.get(i),0,1, placementCard);
            }else{
                saveLine(artList, handFrontBack.get(i),0,1, placementCard);
            }

        }
        saveLine(artList, handFrontBack.get(2*player.getObjectHand().getCardsAsList().size()+1),0,1, placementCard);
        saveLine(artList, handFrontBack.get(2*player.getObjectHand().getCardsAsList().size()+2),0,1, placementCard);

        for(int i=0; i<=4;i++){
            for(int j=0;j<artList.size();j++){
                System.out.print(artList.get(j).get(i));
            }
            System.out.print("\n");
        }

    }

    /** Draws the two objectives at the start of the game.
     * @param player used to get the objectives*/
    public void drawObjectiveHand(Player player) {
        PlacementCard placementCard= new PlacementCard(0,0);
        ArrayList<Object> handFrontBack = new ArrayList<>();
        for(int i=0;i<=175;i++){System.out.print("=");}
        System.out.print(BLUE+"\n"+
                "╦ ╦╔═╗╔╗╔╔╦╗\n" +
                "╠═╣╠═╣║║║ ║║\n" +
                "╩ ╩╩ ╩╝╚╝═╩╝"+RESET);
        System.out.print("\n");

        Object secretObjective = player.getSecretObjective();

        for (Object obj : player.getObjectiveCards()){
            handFrontBack.add(obj);
        }


        ArrayList<Map<Integer, String>> artList = new ArrayList<>();
        for(int i=0;i<handFrontBack.size();i++){
            saveLine(artList, handFrontBack.get(i),0,1, placementCard);
        }

        for(int i=0; i<=4;i++){
            for(int j=0;j<artList.size();j++){
                System.out.print(artList.get(j).get(i));
            }
            System.out.print("\n");
        }

    }

    /** Draws a single line of the card grid. This method is used to print horizontally the cards.
     * The line is read five times to create one of each layer that composes the graphics of a card.
     * The card info is sent to a method that saves the corresponding graphics.
     * If the space is empty, nothing is drawn. If the space is empty but playable,
     * the coordinates of the space are drawn.
     * @param minX the position of the leftmost card in the grid
     * @param length the length of the line, including the empty spaces
     * @param currY the vertical position of the line in the grid
     * @param grid the grid of cards*/
    @Override
    public void drawGridLine (int minX, int length, int currY, PlayableGrid grid) {
            ArrayList<Object> row = new ArrayList<>();
            int relX;
            int maxX = minX+length;
            relX = grid.getOrigin().getPlacement().getpositionX()-minX-length;
            for(int i=minX;i<minX+length;i++){
                if(grid.getGrid()[currY][i]!=null){
                    row.add(grid.getGrid()[currY][i].getPlayingCard());
                }else{
                    row.add(i);
                }
            }

            ArrayList<Map<Integer, String>> artList = new ArrayList<>();
            int i=0;
            for (Object card : row) {
                saveLine(artList, card,relX,currY, grid.getOrigin().getPlacement());
                relX+=1;
                i++;
            }
            for(i=0; i<=4;i++){
                for(int j=0;j<artList.size();j++){
                    System.out.print(artList.get(j).get(i));
                }
                System.out.print("\n");
            }


    }

    /** Draws the entire player grid. Firstly we calculate the current dimensions of the grid.
     * Then, each line is saved and printed.
     * @param grid the grid of cards to print*/
    @Override
    public void drawGrid(PlayableGrid grid) {
        int maxX=0, maxY=0, minX=grid.getWidth(),minY= grid.getHeight();

        for(int i=0;i < grid.getWidth();i++){
            for(int j=0;j < grid.getHeight();j++){
                if(grid.getGrid()[i][j]!=null && j>maxX) maxX=j;
            }
        }
        for(int j=0;j < grid.getHeight();j++){
            for(int i=0;i < grid.getWidth();i++){
                if(grid.getGrid()[i][j]!=null && i>maxY) maxY=i;
            }
        }
        for(int i=grid.getWidth()-1;i >=0 ;i--){
            for(int j=grid.getHeight()-1;j >=0 ;j--){
                if(grid.getGrid()[i][j]!=null && j<minX) minX=j;
            }
        }
        for(int j=grid.getHeight()-1;j >=0 ;j--){
            for(int i=grid.getWidth()-1;i >=0 ;i--){
                if(grid.getGrid()[i][j]!=null && i<minY) minY=i;
            }
        }
        for(int i=0;i<=175;i++){System.out.print("=");}
        System.out.print(BLUE+"\n"+
                "╔═╗╦  ╔═╗╦ ╦╦╔╗╔╔═╗  ╔═╗╦═╗╦╔╦╗\n" +
                "╠═╝║  ╠═╣╚╦╝║║║║║ ╦  ║ ╦╠╦╝║ ║║\n" +
                "╩  ╩═╝╩ ╩ ╩ ╩╝╚╝╚═╝  ╚═╝╩╚═╩═╩╝"+"\n"+RESET);

        for(int i=minY-1;i<=maxY+1;i++){
            drawGridLine(minX-1,maxX-minX+3,i,grid);
        }
    }

    /** This method is responsible for saving a single layer of the card. Each card has five layers.
     * @param artList each line is saved here. It's an array list of maps.
     *                Each map contains the graphics of a single layer, mapped to its corresponding number (1 to 5).
     *                The array represents an entire row of cards
     * @param card the card to process
     * @param x unused, the X position of the card is calculated another way
     * @param y the Y position of the card in the grid, used to print the coordinates if on an empty placeable space
     * @param starterPlacement the position of the starter card, used to calculate the X coordinate of an empty space*/
    private void saveLine(ArrayList<Map<Integer, String>> artList, Object card, int x, int y, PlacementCard starterPlacement) {
        Map<Integer, String> artMap = new HashMap<>();
        ArrayList<String> string = new ArrayList<>();
        ArrayList<Item> corners;
        String kingdom ="";
        ArrayList<Item> starterItems = null;
        ArrayList<String> objective = new ArrayList<>();
        StringBuilder starterItemsString = new StringBuilder();
        String color="";
        ArrayList<String> cost = new ArrayList<>();
        String reward = "";

        if ((!(card instanceof Integer)) && !(card instanceof ObjectiveCard) && !(card instanceof PlayableCard)) {
            if(((PlayingCard)card).getKingdom()!=null){
                switch (((PlayingCard)card).getKingdom()){
                    case MUSHROOM:
                        color = RED;
                        kingdom = "\uD83C\uDF44";
                        break;
                    case ANIMAL:
                        color = BLUE;
                        kingdom = "\uD83D\uDC3A";
                        break;
                    case PLANT:
                        color = GREEN;
                        kingdom = "\uD83E\uDD6C";
                        break;
                    case INSECT:
                        color = PURPLE;
                        kingdom = "\uD83E\uDD8B";
                        break;
                    default: color= "";
                }
            }

            if (((PlayingCard) card).isSide()) {
                corners = ((PlayingCard) card).getFaceDownCorners();
                starterItemsString.append("   ".repeat(3));
            } else {
                corners = ((PlayingCard) card).getFaceUpCorners();
                if(card instanceof StarterCard){
                    starterItems = ((StarterCard)card).getFaceUpItem();
                    for (Item item : starterItems) {
                        switch (item) {
                            case MUSHROOM:
                                starterItemsString.append("\uD83C\uDF44 ");
                                break;
                            case ANIMAL:
                                starterItemsString.append("\uD83D\uDC3A");
                                break;
                            case PLANT:
                                starterItemsString.append("\uD83E\uDD6C");
                                break;
                            case INSECT:
                                starterItemsString.append("\uD83E\uDD8B ");
                                break;
                            case EMPTY:
                                starterItemsString.append("   ");
                        }
                    }
                }
            }
            for (Item item : corners) {
                switch (item) {
                    case MUSHROOM:
                        string.add("\uD83C\uDF44 ");
                        break;
                    case ANIMAL:
                        string.add("\uD83D\uDC3A ");
                        break;
                    case PLANT:
                        string.add("\uD83E\uDD6C ");
                        break;
                    case INSECT:
                        string.add("\uD83E\uDD8B ");
                        break;
                    case INKWELL:
                        string.add("\uD83E\uDDC9 ");
                        break;
                    case MANUSCRIPT:
                        string.add("\uD83D\uDCDC ");
                        break;
                    case QUILL:
                        string.add("\uD83E\uDEB6 ");
                        break;
                    case EMPTY:
                        string.add("⬜ ");
                        break;
                    case BLOCKED:
                        string.add("❌ ");
                }
            }
        }


        if(card instanceof ObjectiveCard){
            switch (((ObjectiveCard)card).getObjective().getType()){
                case DIAGONAL, LETTER_L, THREE_OBJECTS, TWO_OBJECTS:
                    ArrayList<Item> items = ((ObjectiveCard)card).getObjective().getItem();
                    for (Item item : items) {
                        switch (item) {
                            case MUSHROOM:
                                objective.add("\uD83C\uDF44");
                                break;
                            case ANIMAL:
                                objective.add("\uD83D\uDC3A");
                                break;
                            case PLANT:
                                objective.add("\uD83E\uDD6C");
                                break;
                            case INSECT:
                                objective.add("\uD83E\uDD8B");
                                break;
                            case INKWELL:
                                objective.add("\uD83E\uDDC9");
                                break;
                            case MANUSCRIPT:
                                objective.add("\uD83D\uDCDC");
                                break;
                            case QUILL:
                                objective.add("\uD83E\uDEB6");
                                break;
                        }
                    }
            }
        }



        if (card instanceof GoldCard) {
            for (Item item : ((GoldCard) card).getCost()) {
                switch (item) {
                    case MUSHROOM:
                        cost.add("\uD83C\uDF44");
                        break;
                    case ANIMAL:
                        cost.add("\uD83D\uDC3A");
                        break;
                    case PLANT:
                        cost.add("\uD83E\uDD6C");
                        break;
                    case INSECT:
                        cost.add("\uD83E\uDD8B");
                        break;
                }
            }
            switch (((GoldCard) card).getReward()) {
                case INKWELL:
                    reward = "\uD83E\uDDC9";
                    break;
                case QUILL:
                    reward = "\uD83E\uDEB6";
                    break;
                case MANUSCRIPT:
                    reward = "\uD83D\uDCDC";
                    break;
                case CORNERS:
                    reward = "\uD83D\uDCD0";
                    break;
                case EMPTY:
                    reward = "──";
                    break;

            }
            if(!((GoldCard) card).isSide()){
                artMap.put(0,GOLD+ "╭" + string.get(0) + "──────" + ((GoldCard) card).getPoints() + reward + "─────" + string.get(1) + "╮"+RESET);
                artMap.put(1,color+"│                   │"+RESET);
                artMap.put(2,color+ "│                   │"+RESET);
                artMap.put(3,color+ "│                   │"+RESET);
                artMap.put(4,GOLD+ "╰" + string.get(3) + "───"+RESET);
                for (String s : cost) {
                    artMap.put(4, artMap.get(4) + s);
                }
                for (int j = 0; j <= 9 -  2*(cost.size()); j++) {
                    artMap.put(4, artMap.get(4) + GOLD+"─"+RESET);
                }
                artMap.put(4, artMap.get(4) + string.get(2) +GOLD+ "╯"+RESET);
                artList.add(artMap);
            }else{
                artMap.put(0,GOLD+ "╭" + string.get(0) + "──────────────" + string.get(1) + "╮"+RESET);
                artMap.put(1,color+"│                   │"+RESET);
                artMap.put(2,color+ "│        "+kingdom+"         │"+RESET);
                artMap.put(3,color+ "│                   │"+RESET);
                artMap.put(4,GOLD+ "╰" + string.get(3) + "──────────────"+string.get(2)+"╯"+RESET);
                artList.add(artMap);
            }
        } else {
            if (card instanceof ResourceCard) {
                if(!((ResourceCard) card).isSide()){
                    artMap.put(0, color+"╭" + string.get(0) + "───────" + ((ResourceCard) card).getPoints() + "──────"+string.get(1)+ "╮"+RESET);
                    artMap.put(1, color+"│                   │"+RESET);
                    artMap.put(2, color+"│                   │"+RESET);
                    artMap.put(3, color+"│                   │"+RESET);
                    artMap.put(4, color+"╰" + string.get(3) + "──────────────" + string.get(2) + "╯"+RESET);
                    artList.add(artMap);
                }else{
                    artMap.put(0, color+"╭" + string.get(0) + "──────────────"+string.get(1)+ "╮"+RESET);
                    artMap.put(1, color+"│                   │"+RESET);
                    artMap.put(2, color+"│        "+kingdom+"         │"+RESET);
                    artMap.put(3, color+"│                   │"+RESET);
                    artMap.put(4, color+"╰" + string.get(3) + "──────────────" + string.get(2) + "╯"+RESET);
                    artList.add(artMap);
                }
            } else {
                if (card instanceof StarterCard) {
                    if(!((StarterCard) card).isSide()){
                        artMap.put(0, "╭" + string.get(0) + "──────────────"+string.get(1)+ "╮");
                        artMap.put(1, "│                   │");
                        artMap.put(2, "│      ");
                        artMap.put(2,artMap.get(2)+starterItemsString);
                        artMap.put(2,artMap.get(2)+"      │");
                        artMap.put(3, "│                   │");
                        artMap.put(4, "╰" + string.get(3) + "──────────────" + string.get(2) + "╯");
                        artList.add(artMap);
                    }else{
                        artMap.put(0, "╭" + string.get(0) + "──────────────"+string.get(1)+ "╮");
                        artMap.put(1, "│                   │");
                        artMap.put(2, "│                   │");
                        artMap.put(3, "│                   │");
                        artMap.put(4, "╰" + string.get(3) + "──────────────" + string.get(2) + "╯");
                        artList.add(artMap);
                    }
                } else {
                    if(card instanceof ObjectiveCard){
                        if(((ObjectiveCard) card).getObjective().getType().equals(DIAGONAL)){
                            if(((ObjectiveCard) card).getObjective().getItem().getFirst().equals(Item.PLANT)||((ObjectiveCard) card).getObjective().getItem().getFirst().equals(Item.INSECT)){
                                artMap.put(0, GOLD+"╭───────────"+((ObjectiveCard) card).getPoints()+"─────── ╮"+RESET);
                                artMap.put(1, GOLD+"│ obj "+objective.get(0)+"            │"+RESET);
                                artMap.put(2, GOLD+"│        "+objective.get(1)+"         │"+RESET);
                                artMap.put(3, GOLD+"│           "+objective.get(2)+"      │"+RESET);
                                artMap.put(4, GOLD+"╰─────────────────── ╯"+RESET);
                                artList.add(artMap);
                            } else {
                                if(((ObjectiveCard) card).getObjective().getItem().getFirst().equals(Item.MUSHROOM)||((ObjectiveCard) card).getObjective().getItem().getFirst().equals(Item.ANIMAL)){
                                    artMap.put(0, GOLD+"╭──────────"+((ObjectiveCard) card).getPoints()+"──────── ╮"+RESET);
                                    artMap.put(1, GOLD+"│ obj        "+objective.get(0)+"     │"+RESET);
                                    artMap.put(2, GOLD+"│         "+objective.get(1)+"        │"+RESET);
                                    artMap.put(3, GOLD+"│      "+objective.get(2)+"           │"+RESET);
                                    artMap.put(4, GOLD+"╰─────────────────── ╯"+RESET);
                                    artList.add(artMap);
                                }
                            }
                        }else{
                            if(((ObjectiveCard) card).getObjective().getType().equals(LETTER_L)){
                                switch (((ObjectiveCard) card).getObjective().getItem().getFirst()){
                                    case PLANT:
                                        artMap.put(0, GOLD+"╭──────────"+((ObjectiveCard) card).getPoints()+"──────── ╮"+RESET);
                                        artMap.put(1, GOLD+"│ obj   "+objective.get(2)+"          │"+RESET);
                                        artMap.put(2, GOLD+"│       "+objective.get(1)+"          │"+RESET);
                                        artMap.put(3, GOLD+"│          "+objective.get(0)+"       │"+RESET);
                                        artMap.put(4, GOLD+"╰─────────────────── ╯"+RESET);
                                        artList.add(artMap);
                                        break;
                                    case MUSHROOM:
                                        artMap.put(0, GOLD+"╭──────────"+((ObjectiveCard) card).getPoints()+"──────── ╮"+RESET);
                                        artMap.put(1, GOLD+"│ obj      "+objective.get(0)+"       │"+RESET);
                                        artMap.put(2, GOLD+"│       "+objective.get(1)+"          │"+RESET);
                                        artMap.put(3, GOLD+"│       "+objective.get(2)+"          │"+RESET);
                                        artMap.put(4, GOLD+"╰─────────────────── ╯"+RESET);
                                        artList.add(artMap);
                                        break;
                                    case ANIMAL:
                                        artMap.put(0, GOLD+"╭──────────"+((ObjectiveCard) card).getPoints()+"──────── ╮"+RESET);
                                        artMap.put(1, GOLD+"│ obj   "+objective.get(0)+"          │"+RESET);
                                        artMap.put(2, GOLD+"│          "+objective.get(1)+"       │"+RESET);
                                        artMap.put(3, GOLD+"│          "+objective.get(2)+"       │"+RESET);
                                        artMap.put(4, GOLD+"╰─────────────────── ╯"+RESET);
                                        artList.add(artMap);
                                        break;
                                    case INSECT:
                                        artMap.put(0, GOLD+"╭──────────"+((ObjectiveCard) card).getPoints()+"──────── ╮"+RESET);
                                        artMap.put(1, GOLD+"│ obj       "+objective.get(2)+"      │"+RESET);
                                        artMap.put(2, GOLD+"│           "+objective.get(1)+"      │"+RESET);
                                        artMap.put(3, GOLD+"│       "+objective.get(0)+"          │"+RESET);
                                        artMap.put(4, GOLD+"╰─────────────────── ╯"+RESET);
                                        artList.add(artMap);
                                        break;
                                }
                            }else{
                                if(((ObjectiveCard) card).getObjective().getType().equals(THREE_OBJECTS)){
                                    artMap.put(0, GOLD+"╭──────────"+((ObjectiveCard) card).getPoints()+"──────── ╮"+RESET);
                                    artMap.put(1, GOLD+"│ obj     "+objective.get(0)+"        │"+RESET);
                                    artMap.put(2, GOLD+"│      "+objective.get(1)+"      "+objective.get(2)+"     │"+RESET);
                                    artMap.put(3, GOLD+"│                    │"+RESET);
                                    artMap.put(4, GOLD+"╰─────────────────── ╯"+RESET);
                                    artList.add(artMap);
                                }else{
                                    artMap.put(0, GOLD+"╭──────────"+((ObjectiveCard) card).getPoints()+"──────── ╮"+RESET);
                                    artMap.put(1, GOLD+"│ obj                │"+RESET);
                                    artMap.put(2, GOLD+"│      "+objective.get(0)+"      "+objective.get(1)+"     │"+RESET);
                                    artMap.put(3, GOLD+"│                    │"+RESET);
                                    artMap.put(4, GOLD+"╰─────────────────── ╯"+RESET);
                                    artList.add(artMap);
                                }
                            }
                        }

                    }else {
                        if (card instanceof Integer) {
                            artMap.put(0,"                     ");
                            artMap.put(1,"                     ");
                            artMap.put(2,"         ");
                            y -= starterPlacement.getpositionY();
                            y*=-1;
                            x=(Integer)card-starterPlacement.getpositionX();
                            String diff = String.valueOf(x)+String.valueOf(y);
                            if((x%2==0&&y%2==0)||(x%2!=0&&y%2!=0)){
                                artMap.put(2,artMap.get(2)+x+","+y);
                                for(int k=0;k<=10-diff.length();k++){artMap.put(2,artMap.get(2) + " ");}
                            }else{
                                artMap.put(2,"                     ");
                            }
                            //artMap.put(2,artMap.get(2) + ".");
                            artMap.put(3,"                     ");
                            artMap.put(4,"                     ");
                            artList.add(artMap);
                        }
                    }
                }
            }
        }
    }



    /** Draws the final screen: a podium ASCII art and the scoreboard.
     * @param game used to get the data to print*/
    @Override
    public void drawFinalScreen(Game game) {
        drawLogo();
        drawFinalRanking(game.getPlayers());
        drawScoreboard(game);
    }

    /** Class used at the end of the game to sort the player list based on the score.*/
    private class PlayerComparator implements Comparator<Player>{

        /** Compares two players based on their score.
         * @param p1 the first player
         * @param p2 the second player*/
        @Override
        public int compare(Player p1, Player p2) {
            return p2.getScore().compareTo(p1.getScore());
        }
    }

    /** Draws the podium ASCII art, with the player names in their final position.
     * @param players the list of players in the game */
    @Override
    public void drawFinalRanking(ArrayList<Player> players) {
        Collections.sort(players, new PlayerComparator());
        ArrayList<String> nickPodium = new ArrayList<>();
        for(int i=0;i<players.size();i++){
            nickPodium.add(players.get(i).getNickname());
        }
        for(int i=0;i<=4-players.size();i++){
            nickPodium.add("");
        }
        StringBuilder spacing = new StringBuilder();
        for(int i=0;i<19-nickPodium.get(1).length();i++){
            spacing.append(" ");
        }
        System.out.println(
                "\n\n                                                                        "+nickPodium.get(0)+"                                           \n" +
                "                                                                 @───────────────────────@                         \n" +
                "                                              "+nickPodium.get(1)+spacing+"│                       │                         \n" +
                "                                        @───────────────────────@│           1           │                         \n" +
                "                                        │                       │            │           │        "+nickPodium.get(2)+"                     \n" +
                "                                        │           2           │            │           │@───────────────────────@\n" +
                "                                        │           │           │            │           │|                       │ \n" +
                "                                        │           │           │            │           │|           3           │\n"+
                "                                        │           │           │            │           │|           │           │     "+nickPodium.get(3));
    }

    /** Prints 50 new lines to create space between screens.*/
    @Override
    public void clear(){
        for(int i=0;i<50;i++){System.out.println("\n");}
    }

    /** Used for testing.*/
    public static void main(String[] args) throws InterruptedException, AlreadyJoinedException, GoldCostException, DeckIsFinishedException {
        int commands;
        GameManager gameManager = new GameManager();
        CommonArea commonArea = new CommonArea(2,2,2,
                "main/resources/json/resource.json", "main/resources/json/gold.json",
                "main/resources/json/starter.json","main/resources/json/objective.json");
        CommandLineInterface cli = new CommandLineInterface();
        Player player1 = new Player("SunsetBandit",Color.BLUE, commonArea, 50,50,3,2);
        Player player2 = new Player("Tommy",Color.RED, commonArea, 50,50,3,2);
        Player player3 = new Player("Ludo");

        PlayerArea p1pa = player1.getPlayerArea();

        GoldCard goldCard = commonArea.drawFromCardGoldDeck();
        ResourceCard resourceCard = commonArea.drawCardFromResourceDeck();
        ResourceCard resourceCard2 = commonArea.drawCardFromResourceDeck();

        PlayableCard playableGold = new PlayableCard(goldCard);
        PlayableCard playableResource = new PlayableCard(resourceCard);

        Deck goldDeck = new DeckFromJSON<>("main/resources/json/gold.json");
        Deck starterDeck = new DeckFromJSON<>("main/resources/json/starter.json");
        Deck resourceDeck = new DeckFromJSON<>("main/resources/json/resource.json");
        Deck objectiveDeck = new DeckFromJSON<>("main/resources/json/objective.json");


        ObjectiveCard diagMush = (ObjectiveCard) objectiveDeck.draw(0);
        ObjectiveCard diagPlant = (ObjectiveCard) objectiveDeck.draw(1);
        ObjectiveCard LMush = (ObjectiveCard) objectiveDeck.draw(4);
        GoldCard quillGoldCard = (GoldCard) goldDeck.draw(0);
        GoldCard emptyGoldCard = (GoldCard) goldDeck.draw(39);
        StarterCard starterCard = (StarterCard) starterDeck.draw(0);
        ResourceCard onePointResourceCard = (ResourceCard) resourceDeck.draw(39);
        ResourceCard firstResourceCard = (ResourceCard) resourceDeck.draw(0);
        ResourceCard secondResourceCard = (ResourceCard) resourceDeck.draw(1);
        ResourceCard mushroomResourceCard = (ResourceCard) resourceDeck.draw(2);
        ResourceCard plantResourceCard = (ResourceCard) resourceDeck.draw(16);

        PlacementCard starterPlacement = new PlacementCard(24,24);
        PlacementCard resourcePlacement1 = new PlacementCard(1,-1);
        PlacementCard resourcePlacement2 = new PlacementCard(-1,1);
        PlacementCard resourcePlacement3 = new PlacementCard(-1, -1);
        //mushroom diagonal
        PlacementCard resourcePlacement4 = new PlacementCard(1, 1);
        PlacementCard resourcePlacement5 = new PlacementCard(2, 2);
        PlacementCard resourcePlacement6 = new PlacementCard(3, 3);
        //plant diagonal
        PlacementCard resourcePlacement7 = new PlacementCard(-1, 1);
        PlacementCard resourcePlacement8 = new PlacementCard(-2, 2);
        PlacementCard resourcePlacement9 = new PlacementCard(-3, 3);
        //mushroom L
        PlacementCard resourcePlacement10 = new PlacementCard(-4, 4);
        PlacementCard resourcePlacement11 = new PlacementCard(-5, 5);
        PlacementCard resourcePlacement12 = new PlacementCard(-5, 7);


        PlayableCard playableStarter = new PlayableCard(starterCard,starterPlacement);
        PlayableCard playableResource1 = new PlayableCard(onePointResourceCard,resourcePlacement1);
        PlayableCard playableResource2 = new PlayableCard(firstResourceCard,resourcePlacement2);
        PlayableCard playableResource3 = new PlayableCard(secondResourceCard, resourcePlacement3);
        //mushroom diagonal
        PlayableCard playableResource4 = new PlayableCard(mushroomResourceCard,resourcePlacement4);
        PlayableCard playableResource5 = new PlayableCard(mushroomResourceCard,resourcePlacement5);
        PlayableCard playableResource6 = new PlayableCard(mushroomResourceCard,resourcePlacement6);
        //plant diagonal
        PlayableCard playableResource7 = new PlayableCard(plantResourceCard,resourcePlacement7);
        PlayableCard playableResource8 = new PlayableCard(plantResourceCard,resourcePlacement8);
        PlayableCard playableResource9 = new PlayableCard(plantResourceCard,resourcePlacement9);
        //mushroom L
        PlayableCard playableResource10 = new PlayableCard(plantResourceCard,resourcePlacement10);
        PlayableCard playableResource11 = new PlayableCard(mushroomResourceCard,resourcePlacement11);
        PlayableCard playableResource12 = new PlayableCard(mushroomResourceCard,resourcePlacement12);
        /* main.java.Test.Test lobby

        gameManager.addWaitingPlayer(player1);
        gameManager.addWaitingPlayer(player2);
        gameManager.addWaitingPlayer(player3);
        gameManager.createGame(player1);
        gameManager.selectGame(gameManager.getGames().get(0), player3);
        cli.drawLobby(gameManager, 2);

        TimeUnit.SECONDS.sleep(3);
        cli.clear();
        gameManager.createGame(player2);
        cli.drawLobby(gameManager,2);*/

        //setting score

        Game game1 = new Game();
        game1.setCommonArea(commonArea);

        player1.getPlayerArea().setScore(5);
        player2.getPlayerArea().setScore(5);
        game1.addPlayer(player1);
        game1.addPlayer(player2);


        //setting hand
        player1.getObjectHand().putCard(goldCard);
        player1.getObjectHand().putCard(resourceCard);
        player1.getObjectHand().putCard(resourceCard2);

        player1.placeStarterCard(playableStarter);
        player1.place(playableResource4);
        player1.place(playableResource5);
        player1.place(playableResource6);
        player1.place(playableResource7);
        player1.place(playableResource8);
        //player1.place(playableResource9);
        //player1.place(playableResource10);
        //player1.place(playableResource11);

        //player1.getPlayerArea().getGridOfCards().showGrid();

        /*cli.drawGrid(player1.getPlayerArea().getGridOfCards());
        cli.drawHand(player1.getObjectHand());
        cli.drawScoreboard(game1);*/


        commonArea.addResourceCardToCommonResourceCards((ResourceCard) commonArea.drawCardFromResourceDeck());
        commonArea.addResourceCardToCommonResourceCards((ResourceCard) commonArea.drawCardFromResourceDeck());
        commonArea.addGoldCardToCommonGoldCards((GoldCard) commonArea.drawFromCardGoldDeck());
        commonArea.addGoldCardToCommonGoldCards((GoldCard) commonArea.drawFromCardGoldDeck());
        //cli.drawCommonArea(game1, player1);
        cli.drawPlayingScreen(player1,game1);
    }
}
