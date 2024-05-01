/* trovi segni di commento a riga 1 e riga 347 perchè mi dava problemi questa classe che non ho sbatti di risolvere

package main.java.view;


import main.java.Exceptions.AlreadyJoinedException;
import main.java.Exceptions.NoGamesException;
import main.java.server.model.card.*;
import main.java.server.model.game.Color;
import main.java.server.model.game.CommonArea;
import main.java.server.model.game.Game;
import main.java.server.model.game.GameManager;
import main.java.server.model.game.managecards.Deck;
import main.java.server.model.player.Hand;
import main.java.server.model.player.Player;
import main.java.server.model.player.playarea.PlayableCard;
import main.java.server.model.player.playarea.PlayableGrid;

import java.util.ArrayList;
import java.util.Map;

public class CommandLineInterface implements DrawInterface {
    public static final String RED = "\u001B[31m";
    public static final String GREEN = "\u001B[32m";
    public static final String YELLOW = "\u001B[33m";
    public static final String GOLD = "\u001B[93m";
    public static final String BLUE = "\u001B[34m";
    public static final String RESET = "\u001B[0m";
    @Override
    public void drawCommands(int commands) {
        switch (commands){
            case 0:
                System.out.println(
                                "                                                   ╔═══════════════════════════════════════════════╗\n" +
                                "                                                   ║                                               ║\n" +
                                "                                                   ║                                               ║\n" +
                                "                                                   ║                Connecting to                  ║\n" +
                                "                                                   ║                   server...                   ║\n" +
                                "                                                   ║                                               ║\n" +
                                "                                                   ║                                               ║\n" +
                                "                                                   ╚═══════════════════════════════════════════════╝\n");
            break;
            case 1:
                System.out.println(
                                "                                                   ╔═══════════════════════════════════════════════╗\n" +
                                "                                                   ║                                               ║\n" +
                                "                                                   ║                  Connected!                   ║\n" +
                                "                                                   ║                                               ║\n" +
                                "                                                   ║             Insert your username...           ║\n" +
                                "                                                   ║                                               ║\n" +
                                "                                                   ║                                               ║\n" +
                                "                                                   ╚═══════════════════════════════════════════════╝\n");
                break;
            case 2:
                System.out.println(
                                "                                                   ╔═══════════════════════════════════════════════╗\n" +
                                "                                                   ║                 COMMAND LIST                  ║\n" +
                                "                                                   ║                                               ║\n" +
                                "                                                   ║  !create: creates a game                      ║\n" +
                                "                                                   ║  !start: starts the game if you're the host   ║\n" +
                                "                                                   ║  !join [game number]: join the selected game  ║\n" +
                                "                                                   ║                                               ║\n" +
                                "                                                   ╚═══════════════════════════════════════════════╝\n");
                break;
        }
    }

    @Override
    public void drawText(String text) {
        System.out.println(text);
    }

    @Override
    public void drawStartScreen(int commands) {
        drawLogo();
        drawCommands(commands);
    }

    @Override
    public void drawLogo() {
        System.out.println(
                        "                     ██████╗ ██████╗ ██████╗ ███████╗██╗  ██╗    ███╗   ██╗ █████╗ ████████╗██╗   ██╗██████╗  █████╗ ██╗     ██╗███████╗\n" +
                        "                    ██╔════╝██╔═══██╗██╔══██╗██╔════╝╚██╗██╔╝    ████╗  ██║██╔══██╗╚══██╔══╝██║   ██║██╔══██╗██╔══██╗██║     ██║██╔════╝\n" +
                        "                    ██║     ██║   ██║██║  ██║█████╗   ╚███╔╝     ██╔██╗ ██║███████║   ██║   ██║   ██║██████╔╝███████║██║     ██║███████╗\n" +
                        "                    ██║     ██║   ██║██║  ██║██╔══╝   ██╔██╗     ██║╚██╗██║██╔══██║   ██║   ██║   ██║██╔══██╗██╔══██║██║     ██║╚════██║\n" +
                        "                    ╚██████╗╚██████╔╝██████╔╝███████╗██╔╝ ██╗    ██║ ╚████║██║  ██║   ██║   ╚██████╔╝██║  ██║██║  ██║███████╗██║███████║\n" +
                        "                     ╚═════╝ ╚═════╝ ╚═════╝ ╚══════╝╚═╝  ╚═╝    ╚═╝  ╚═══╝╚═╝  ╚═╝   ╚═╝    ╚═════╝ ╚═╝  ╚═╝╚═╝  ╚═╝╚══════╝╚═╝╚══════╝\n" +
                        "                                                                                                                                        ");
    }

    @Override
    public void drawLobby(GameManager gameManager, int commands) {
        commands=2;
        drawLogo();
        drawCommands(commands);
        drawGameList(gameManager);

    }

    @Override
    public void drawGameList(GameManager gameManager) {
        try{
        ArrayList<Game> gameList = gameManager.getGames();
        int i=0;
        System.out.print(
                "                                                        ______________________________________\n" +
                "                                                      / \\                                     \\.\n" +
                "                                                     |   |                                    |.\n" +
                "                                                      \\_ |                                    |.\n" +
                "                                                         |                                    |.\n" +
                "                                                         |                                    |.\n" +
                "                                                         |                                    |.\n" );


        for(Game game : gameList){
            drawGame(game, gameManager, i);
            i++;
        }


        System.out.println(
                "                                                         |                                    |.\n" +
                "                                                         |                                    |.\n" +
                "                                                         |                                    |.\n" +
                "                                                         |                                    |.\n" +
                "                                                         |                                    |.\n" +
                "                                                         |                                    |.\n" +
                "                                                         |                                    |.\n" +
                "                                                         |                                    |.\n" +
                "                                                         |   _________________________________|___\n" +
                "                                                         |  /                                    /.\n" +
                "                                                         \\_/dc__________________________________/.");





    } catch (NoGamesException e){
    }

    @Override
    public void drawGame(Game game, GameManager gameManager, int index) {
        int spacing=33-game.getHost().getNickname().length()-22;
        System.out.print("                                                         |   "+index+":"+game.getHost().getNickname()+"'s Game     ");

        for(int j=0;j<=spacing;j++){
            System.out.print(" ");
        }
        drawPlayers(game, gameManager);
        System.out.println("    |.");
    }

    @Override
    public void drawPlayers(Game game, GameManager gameManager) {
        int numberOfPlayers = 0;
        Map<Player, Game> selectedGame = gameManager.getSelectedGame();
        for(Player player : gameManager.getWaitingPlayers()){
            if(selectedGame.containsKey(player) && selectedGame.get(player).equals(game)){
                numberOfPlayers++;
            }
        }
        System.out.print(numberOfPlayers+"/4");

    }

    @Override
    public void drawPlayingScreen() {

    }

    @Override
    public void drawScoreboard(Game game) {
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
    }

    @Override
    public void drawCommonArea(CommonArea commonArea) {

    }

    @Override
    public void drawCard(PlayableCard card) {
        ArrayList<String> string = new ArrayList<>();
        ArrayList<Item> corners;
        ArrayList<String> cost = new ArrayList<>();
        String reward = "";
        if(card.getCard().isSide()){
            corners = card.getCard().getFaceDownCorners();
        }else{
            corners = card.getCard().getFaceUpCorners();
        }
        for(Item item: corners){
            switch (item){
                case MUSHROOM:  string.add("\uD83C\uDF44"); break;
                case ANIMAL: string.add("\uD83D\uDC3A"); break;
                case PLANT: string.add("\uD83E\uDD6C"); break;
                case INSECT: string.add("\uD83E\uDD8B"); break;
                case INKWELL: string.add("\uD83E\uDDC9"); break;
                case MANUSCRIPT: string.add("\uD83D\uDD8A\uFE0F"); break;
                case QUILL: string.add("\uD83E\uDEB6"); break;
                case EMPTY: string.add("⬜"); break;
                case BLOCKED: string.add("❌");
            }
        }
        if(card.getCard() instanceof GoldCard){
            for(Item item: ((GoldCard)card.getCard()).getCost()){
                switch (item){
                    case MUSHROOM: cost.add("\uD83C\uDF44"); break;
                    case ANIMAL: cost.add("\uD83D\uDC3A"); break;
                    case PLANT: cost.add("\uD83E\uDD6C"); break;
                    case INSECT: cost.add("\uD83E\uDD8B"); break;
                }
            }
            switch (((GoldCard) card.getCard()).getReward()){
                case INKWELL: reward="\uD83E\uDDC9"; break;
                case QUILL: reward="\uD83E\uDEB6"; break;
                case MANUSCRIPT: reward="\uD83D\uDD8A\uFE0F"; break;
                case CORNERS: reward="\uD83D\uDCD0"; break;
                case EMPTY: reward="⬜"; break;
                
            }
            System.out.print("_____________________\n");
            System.out.print("|"+string.get(0)+"      ");
            System.out.print( ((GoldCard) card.getCard()).getPoints());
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
            if(card.getCard() instanceof ResourceCard){
                System.out.print("_____________________\n");
                System.out.print("|"+string.get(0)+"       ");
                System.out.print( ((ResourceCard) card.getCard()).getPoints());
                System.out.print("       "+string.get(1)+"|\n");
                System.out.print("|                    |\n");
                System.out.print("|                    |\n");
                System.out.print("|"+string.get(3)+"_______________");
                System.out.print(string.get(2)+"|\n");
            }
        }
    }

    @Override
    public void drawDeck(Deck deck) {

    }

    @Override
    public void drawObjective(Objective objective) {

    }

    @Override
    public void drawHand(Hand hand) {

    }

    @Override
    public void drawGrid(PlayableGrid playableGrid) {

    }

    @Override
    public void drawCounterScreen() {

    }

    @Override
    public void drawFinalScreen() {

    }

    @Override
    public void drawFinalRanking(ArrayList<Player> players) {

    }

    @Override
    public void clear(){
        for(int i=0;i<100;i++){System.out.println("\n");}
    }

    public static void main(String[] args) throws InterruptedException, AlreadyJoinedException {
        int commands;
        GameManager gameManager = new GameManager();
        CommonArea commonArea = new CommonArea(40,40,2,
                "main/resources/json/resource.json", "main/resources/json/gold.json",
                "main/resources/json/starter.json","main/resources/json/objective.json");
        CommandLineInterface cli = new CommandLineInterface();
        Player player1 = new Player("SunsetBandit",Color.BLUE, commonArea, 50,50,3,2);
        Player player2 = new Player("Tommy",Color.RED, commonArea, 50,50,3,2);
        Player player3 = new Player("Ludo");

        GoldCard goldCard = commonArea.drawFromCardGoldDeck();
        ResourceCard resourceCard = commonArea.drawCardFromResourceDeck();

        PlayableCard playableGold = new PlayableCard(goldCard);
        PlayableCard playableResource = new PlayableCard(resourceCard);
        /* Test lobby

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

        /* Test score

        Game game1 = new Game();

        player1.getPlayerArea().setScore(5);
        player2.getPlayerArea().setScore(5);
        game1.addPlayer(player1);
        game1.addPlayer(player2);
        cli.drawScoreboard(game1);*/

    /*    cli.drawCard(playableGold);
        char escCode = 0x1B;
        int row = 20; int column = 10;
        cli.drawCard(playableResource);
    }
}
*/