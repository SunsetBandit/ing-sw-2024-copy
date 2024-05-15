package src.test.Test.src.test.Test;

import main.java.Exceptions.DeckIsFinishedException;
import main.java.Exceptions.GoldCostException;
import main.java.server.model.card.GoldCard;
import main.java.server.model.card.ObjectiveCard;
import main.java.server.model.card.ResourceCard;
import main.java.server.model.card.StarterCard;
import main.java.server.model.game.Color;
import main.java.server.model.game.CommonArea;
import main.java.server.model.game.Game;
import main.java.server.model.game.GameManager;
import main.java.server.model.game.managecards.Deck;
import main.java.server.model.game.managecards.DeckFromJSON;
import main.java.server.model.player.Player;
import main.java.server.model.player.playarea.PlacementCard;
import main.java.server.model.player.playarea.PlayableCard;
import main.java.server.model.player.playarea.PlayerArea;
import main.java.view.CommandLineInterface;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;

class CommandLineInterfaceTest {
    int commands;
    GameManager gameManager = new GameManager();
    CommonArea commonArea = new CommonArea(2,2,2,
            "main/resources/json/resource.json", "main/resources/json/gold.json",
            "main/resources/json/starter.json","main/resources/json/objective.json");
    CommandLineInterface cli = new CommandLineInterface();
    Player player1 = new Player("SunsetBandit", Color.BLUE, commonArea, 50,50,3,2);
    Player player2 = new Player("Tommy",Color.RED, commonArea, 50,50,3,2);
    Player player3 = new Player("Ludo", Color.YELLOW, commonArea, 50,50,3,2);
    Player player4 = new Player("Amin", Color.GREEN, commonArea, 50,50,3,2);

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
    ObjectiveCard LPlant = (ObjectiveCard) objectiveDeck.draw(5);
    ObjectiveCard LAnimal = (ObjectiveCard) objectiveDeck.draw(6);
    ObjectiveCard LInsect = (ObjectiveCard) objectiveDeck.draw(7);
    ObjectiveCard ThreeObj = (ObjectiveCard) objectiveDeck.draw(8);
    ObjectiveCard TwoObj = (ObjectiveCard) objectiveDeck.draw(15);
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
    Game game1 = new Game();
    ArrayList<ObjectiveCard> choiceObj = new ArrayList<>();

    CommandLineInterfaceTest() throws DeckIsFinishedException {
    }

    @BeforeEach
    void setUp() throws GoldCostException, DeckIsFinishedException {
        gameManager.addWaitingPlayer(player1);
        gameManager.addWaitingPlayer(player2);
        gameManager.addWaitingPlayer(player3);

        game1.setCommonArea(commonArea);

        player1.getPlayerArea().setScore(21);
        player2.getPlayerArea().setScore(17);
        player3.getPlayerArea().setScore(9);
        player4.getPlayerArea().setScore(12);
        game1.addPlayer(player1);
        game1.addPlayer(player2);
        game1.addPlayer(player3);
        game1.addPlayer(player4);
        player1.getObjectHand().putCard(playableGold);
        player1.getObjectHand().putCard(playableResource);
        player1.getObjectHand().putCard(playableResource2);



        //player1.place(playableResource6);
        //player1.place(playableResource7);
        //player1.place(playableResource8);
        commonArea.addResourceCardToCommonResourceCards((ResourceCard) commonArea.drawCardFromResourceDeck());
        commonArea.addResourceCardToCommonResourceCards((ResourceCard) commonArea.drawCardFromResourceDeck());
        commonArea.addGoldCardToCommonGoldCards((GoldCard) commonArea.drawFromCardGoldDeck());
        commonArea.addGoldCardToCommonGoldCards((GoldCard) commonArea.drawFromCardGoldDeck());
        commonArea.addObjectiveToCommonObjectives(LInsect);
        commonArea.addObjectiveToCommonObjectives(ThreeObj);

        choiceObj.add(diagPlant);
        choiceObj.add(TwoObj);
        player1.setObjectiveCards(choiceObj);


    }

    @Test
    void drawCommands() {
        for(int i=0;i<=7;i++){cli.drawCommands(6);}
    }

    @Test
    void drawStartScreen() {
        cli.drawStartScreen(0);
        cli.drawStartScreen(1);
    }

    @Test
    void drawLobby() {
        CommandLineInterface cli = new CommandLineInterface();
        cli.drawLobby(gameManager, 2);
    }

    @Test
    void drawPlayingScreen() throws GoldCostException {
        player1.placeStarterCard(playableStarter);
        cli.drawPlayingScreen(player1,game1);
        player1.place(playableResource4);
        cli.drawPlayingScreen(player1,game1);
        player1.place(playableResource7);
        cli.drawPlayingScreen(player1,game1);
        player1.place(playableResource8);
        cli.drawPlayingScreen(player1,game1);
        player1.place(playableResource9);
        cli.drawPlayingScreen(player1,game1);
        player1.place(playableResource10);
        cli.drawPlayingScreen(player1,game1);

    }

    @Test
    void drawObjectiveHand(){
        cli.drawObjectiveHand(player1);
    }


    @Test
    void drawCommonArea() {
        cli.drawCommonArea(game1,player1);
    }

    @Test
    void drawChat() throws IOException {
        File chatFile = new File("main/resources/chat");
        cli.drawChat(chatFile);
    }

    @Test
    void drawFinalRanking(){
        cli.drawFinalRanking(game1.getPlayers());
    }

    @Test
    void drawFinalScreen(){
        cli.drawFinalScreen(game1);
    }
}