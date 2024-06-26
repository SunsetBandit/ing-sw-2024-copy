package main.java.server.model.game;

import com.beust.ah.A;
import main.java.Exceptions.DeckIsFinishedException;
import main.java.server.model.card.*;
import main.java.server.model.game.managecards.Deck;
import main.java.server.model.game.managecards.DeckFromCSV;
import main.java.server.model.game.managecards.DeckFromJSON;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.Serializable;
import java.util.*;

/**
 * The class CommonArea describes the common area that all the players in the game can see
 * */

public class CommonArea implements Serializable {

    /**
     * Max number of common objectuve cards
     * */
    private final int maximumCommonObjectiveCards;
    /**
     * Max number of common resource cards
     * */
    private final int maximumcommonResourceCards;
    /**
     * Max number of common gold cards
     * */
    private final int maximumCommonGoldCards;
    /**
     * The list of the common resource Cards you can see on the field
     * */
    private ArrayList<ResourceCard> commonResourceCards = new ArrayList<>();
    /**
     * The list of the resource common cards you can see on the field
     * */
    private ArrayList<GoldCard> commonGoldCards = new ArrayList<>();
    /**
     * The list of the common objective cards you can see on the field
     * */
    private ArrayList<ObjectiveCard> commonObjectiveCards = new ArrayList<>();
    /**
     * The deck of starter card
     * */
    private Deck<StarterCard> starterDeck;
    /**
     * The deck of objective card
     * */
    private Deck<ObjectiveCard> objectiveDeck;
    /**
     * The deck of resource card
     * */
    private Deck<ResourceCard> resourceDeck;
    /**
     * The deck of gold card
     * */
    private Deck<GoldCard> goldDeck;

    /**
     *  When the common area is created, every deck is also created and shuffled.
     * Constructor:
     * @param maximumCommonGoldCards  Max number of common gold cards
     * @param maximumCommonObjectiveCards Max number of common resource cards
     * @param maximumCommonResourceCards The list of the common resource Cards you can see on the field
     * @param pathOfJSONGold gold cards from json file
     * @param pathOfJSONObjective objective cards from json file
     * @param pathOfJSONResources resource cards from jason file
     * @param pathOfJSONStarter starter cards from json file
     * */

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

    /**
     * This method initialises each deck from the CSV card database.
     * @throws IOException
     * */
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

    /**
     * When a resource card is chosen from the common area, this method is called to get a new one.
     * @param card resource card chosen
     * */
    public boolean addResourceCardToCommonResourceCards(ResourceCard card) {
        if (commonResourceCards.toArray().length < maximumcommonResourceCards && card != null) {
            commonResourceCards.add(card);
            return true;
        }
        return false;
    }

    /**
     * When a gold card is chosen from the common area, this method is called to get a new one.
     * @param card gold card chosen
     * */
    public boolean addGoldCardToCommonGoldCards(GoldCard card) {
        if (commonGoldCards.toArray().length < maximumCommonGoldCards && card != null) {
            commonGoldCards.add(card);
            return true;
        }
        return false;
    }

    /**
     * When an objective card is chosen from the common area, this method is called to get a new one.
     * @param card objective card chosen
     * */
    public boolean addObjectiveToCommonObjectives(ObjectiveCard card) {
        if (commonObjectiveCards.toArray().length < maximumCommonObjectiveCards && card != null) {
            commonObjectiveCards.add(card);
            return true;
        }
        return false;
    }

    /**
     * Draw a card from a specific deck:
     * @throws DeckIsFinishedException The deck is empty
     * */
    public ResourceCard drawCardFromResourceDeck() throws DeckIsFinishedException {
        return resourceDeck.draw();
    }
    public GoldCard drawFromCardGoldDeck() throws DeckIsFinishedException {
        return goldDeck.draw();
    }
    public ObjectiveCard drawFromObjectiveDeck() throws DeckIsFinishedException {
        return objectiveDeck.draw();
    }
    public StarterCard drawFromStarterDeck() throws DeckIsFinishedException {
        return starterDeck.draw();
    }

    /**
     * Draw a specific resource card:
     * @param index the index of the resource card chosen
     * */
    public ResourceCard drawCommonResourceCard(Integer index) {
        ResourceCard card = commonResourceCards.get(index);
        commonResourceCards.remove(card);
        try {
            this.addResourceCardToCommonResourceCards(resourceDeck.draw());
        } catch (DeckIsFinishedException e){
            throw new RuntimeException("Resource Card deck is Finished");
        } finally {
            return card;
        }

    }

    /**
     * Draw a specific gold card:
     * @param index the index of the gold card chosen
     * */
    public GoldCard drawCommonGoldCard(Integer index) {
        GoldCard card = commonGoldCards.get(index);
        commonGoldCards.remove(card);
        try {
            this.addGoldCardToCommonGoldCards(goldDeck.draw());
        } catch (DeckIsFinishedException e){
            throw new RuntimeException("Gold Card deck is Finished");
        } finally {
            return card;
        }
    }

    /**
     * Shuffle a specific deck:
     * */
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

    /**
     * Shuffles all decks.
     * */
    private void shuffleAllDecks() {
        this.shuffleStarterDesk();
        this.shuffleResourceDesk();
        this.shuffleGoldDesk();
        this.shuffleObjectiveDesk();
    }

    /**
     * Prints the size of each deck.
     * */
    public void printSizeDecks() {
        System.out.println(resourceDeck.getNumOfCardsInTheDeck());
        System.out.println(goldDeck.getNumOfCardsInTheDeck());
        System.out.println(starterDeck.getNumOfCardsInTheDeck());
        System.out.println(objectiveDeck.getNumOfCardsInTheDeck());
    }

    /**
     *  Getters.
     *  */
    public Iterator<ResourceCard> getCommonResourceCards() {
        return commonResourceCards.iterator();
    }

    public Iterator<GoldCard> getCommonGoldCards() {
        return commonGoldCards.iterator();
    }

    public ArrayList<GoldCard> getCommonGoldCardsAsList(){
        return commonGoldCards;
    }

    public  ArrayList<ResourceCard> getCommonResourceCardsAsList(){
        return commonResourceCards;
    }

    public Iterator<ObjectiveCard> getCommonObjectiveCards() {
        return commonObjectiveCards.iterator();
    }

    public ArrayList<ObjectiveCard> getCommonObjectiveCardsAsList() {
        return commonObjectiveCards;
    }

    public Deck<StarterCard> getStarterDeck() {
        return starterDeck;
    }

    public Deck<ObjectiveCard> getObjectiveDeck() {
        return objectiveDeck;
    }

    public Deck<ResourceCard> getResourceDeck() {
        return resourceDeck;
    }

    public Deck<GoldCard> getGoldDeck() {
        return goldDeck;
    }

    public void setCommonResourceCards(ArrayList<ResourceCard> cr){this.commonResourceCards=cr;}
    public void setCommonGoldCards(ArrayList<GoldCard> cr){this.commonGoldCards=cr;}
    public void setCommonObjectiveCards(ArrayList<ObjectiveCard> cr){this.commonObjectiveCards=cr;}

    public static void main(String[] args) {
       try {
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
       }catch(DeckIsFinishedException e){

       }
    }
}