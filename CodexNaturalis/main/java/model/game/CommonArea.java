package main.java.model.game;

import main.java.model.card.*;
import main.java.model.game.managecards.Deck;
import main.java.model.game.managecards.DeckFromCSV;
import main.java.model.game.managecards.DeckFromJSON;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.*;

public class CommonArea {
    private final int maximumCommonObjectiveCards;
    private final int maximumcommonResourceCards;
    private final int maximumCommonGoldCards;
    private ArrayList<ResourceCard> commonResourceCards;
    private ArrayList<GoldCard> commonGoldCards;
    private ArrayList<ObjectiveCard> commonObjectiveCards;
    private Deck<StarterCard> starterDeck;
    private Deck<ObjectiveCard> objectiveDeck;
    private Deck<ResourceCard> resourceDeck;
    private Deck<GoldCard> goldDeck;

    public CommonArea(int maximumCommonResourceCards,
                      int maximumCommonGoldCards,
                      int maximumCommonObjectiveCards,
                      String pathOfJSONResources,
                      String pathOfJSONGold,
                      String pathOfJSONStarter,
                      String pathOfJSONObjective) {
        this.maximumcommonResourceCards = maximumCommonResourceCards;
        this.maximumCommonGoldCards = maximumCommonGoldCards;
        this.maximumCommonObjectiveCards = maximumCommonObjectiveCards;

        resourceDeck = new DeckFromJSON<>(pathOfJSONResources);
        goldDeck = new DeckFromJSON<>(pathOfJSONGold);
        starterDeck = new DeckFromJSON<>(pathOfJSONStarter);
        objectiveDeck = new DeckFromJSON<>(pathOfJSONObjective);
        this.shuffleAllDecks();
    }

    public CommonArea(int maximumCommonResourceCards,
                      int maximumCommonGoldCards,
                      int maximumCommonObjectiveCards,
                      String pathOfCSVFile) {
        this.maximumcommonResourceCards = maximumCommonResourceCards;
        this.maximumCommonGoldCards = maximumCommonGoldCards;
        this.maximumCommonObjectiveCards = maximumCommonObjectiveCards;
        try {
            this.initializeDecksFromCSV(pathOfCSVFile);
            this.shuffleAllDecks();
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }
    }

    private void initializeDecksFromCSV(String pathOfCSVFile) throws IOException {
        //leggere i deck in ordine: back(8) resource(40) gold (40), starters (12), objective(16)

        try (FileInputStream fis = new FileInputStream(pathOfCSVFile);) {
            Scanner scannerOfCSVFile = new Scanner(fis).useDelimiter(",|\n");
            for (int i = 0; i <= 8; i++)
                scannerOfCSVFile.nextLine();
            /*backResourceDeckFromCSV = new DeckFromCSV(new ArrayList<PlayingCard>(),4, "resource", scannerOfCSVFile);
            backGoldDeckFromCSV = new DeckFromCSV(new ArrayList<PlayingCard>(),4, "resource", scannerOfCSVFile);
            */
            resourceDeck = new DeckFromCSV(new ArrayList<ResourceCard>(), 40, "resource", scannerOfCSVFile);
            goldDeck = new DeckFromCSV(new ArrayList<GoldCard>(), 40, "gold", scannerOfCSVFile);
            starterDeck = new DeckFromCSV(new ArrayList<StarterCard>(), 6, "starter", scannerOfCSVFile);
            for (int i = 0; i < 6; i++)
                scannerOfCSVFile.nextLine();
//          backStarterDeckFromCSV = new DeckFromCSV(new ArrayList<PlayingCard>(),6, "starter", scannerOfCSVFile);
            objectiveDeck = new DeckFromCSV(new ArrayList<ObjectiveCard>(), 16, "objective", scannerOfCSVFile);
            scannerOfCSVFile.close();
        }
    }

    private boolean addResourceCardToCommonResourceCards(ResourceCard card) {
        if (commonResourceCards.toArray().length < maximumcommonResourceCards && card != null) {
            commonResourceCards.add(card);
            return true;
        }
        return false;
    }

    private boolean addGoldCardToCommonGoldCards(GoldCard card) {
        if (commonGoldCards.toArray().length < maximumCommonGoldCards && card != null) {
            commonGoldCards.add(card);
            return true;
        }
        return false;
    }

    private boolean addObjectiveCardToCommonObjectiveCards(ObjectiveCard card) {
        if (commonObjectiveCards.toArray().length < maximumCommonObjectiveCards && card != null) {
            commonObjectiveCards.add(card);
            return true;
        }
        return false;
    }

    public ResourceCard drawCardFromResourceDeck() {
        return resourceDeck.draw();
    }

    public GoldCard drawFromCardGoldDeck() {
        return goldDeck.draw();
    }

    public ObjectiveCard drawFromObjectiveDeck() {
        return objectiveDeck.draw();
    }

    public StarterCard drawFromStarterDeck() {
        return starterDeck.draw();
    }

    public Iterator<ResourceCard> getCommonResourceCards() {
        return commonResourceCards.iterator();
    }

    public Iterator<GoldCard> getCommonGoldCards() {
        return commonGoldCards.iterator();
    }

    public Iterator<ObjectiveCard> getCommonObjectiveCards() {
        return commonObjectiveCards.iterator();
    }

    public ResourceCard drawCommonResourceCard(Integer index) {
        ResourceCard card = commonResourceCards.get(index);
        this.addResourceCardToCommonResourceCards(resourceDeck.draw());
        return card;
    }

    public GoldCard drawCommonGoldCard(Integer index) {
        GoldCard card = commonGoldCards.get(index);
        this.addGoldCardToCommonGoldCards(goldDeck.draw());
        return card;
    }

    public void shuffleResourceDesk() {
        resourceDeck.shuffle();
    }

    public void shuffleGoldDesk() {
        goldDeck.shuffle();
    }

    public void shuffleStarterDesk() {
        starterDeck.shuffle();
    }

    public void shuffleObjectiveDesk() {
        objectiveDeck.shuffle();
    }

    private void shuffleAllDecks() {
        this.shuffleStarterDesk();
        this.shuffleResourceDesk();
        this.shuffleGoldDesk();
        this.shuffleObjectiveDesk();
    }

    public void printSizeDecks() {
        System.out.println(resourceDeck.getNumOfCardsInTheDeck());
        System.out.println(goldDeck.getNumOfCardsInTheDeck());
        System.out.println(starterDeck.getNumOfCardsInTheDeck());
        System.out.println(objectiveDeck.getNumOfCardsInTheDeck());
    }

    public static void main(String[] args) {
        CommonArea commonArea = new CommonArea(2, 2, 2,
                "main/resources/json/resource.json",
                "main/resources/json/gold.json",
                "main/resources/json/starter.json",
                "main/resources/json/objective.json");
        commonArea.printSizeDecks();
        System.out.println(commonArea.drawFromStarterDeck());
        System.out.println(commonArea.drawFromStarterDeck());
        System.out.println(commonArea.drawFromStarterDeck());
        System.out.println(commonArea.drawFromStarterDeck());
        commonArea.printSizeDecks();
        System.out.println(commonArea.drawCardFromResourceDeck());
        System.out.println(commonArea.drawCardFromResourceDeck());
        System.out.println(commonArea.drawCardFromResourceDeck());
        System.out.println(commonArea.drawCardFromResourceDeck());
        commonArea.printSizeDecks();
        System.out.println(commonArea.drawFromCardGoldDeck());
        System.out.println(commonArea.drawFromCardGoldDeck());
        System.out.println(commonArea.drawFromCardGoldDeck());
        System.out.println(commonArea.drawFromCardGoldDeck());
        commonArea.printSizeDecks();
        System.out.println(commonArea.drawFromObjectiveDeck());
        System.out.println(commonArea.drawFromObjectiveDeck());
        System.out.println(commonArea.drawFromObjectiveDeck());
        System.out.println(commonArea.drawFromObjectiveDeck());
        commonArea.printSizeDecks();
    }
}