package main.java.model.game;
import main.java.model.card.*;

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
    private DeckFromCSV<StarterCard> starterDeckFromCSV;
    private DeckFromCSV<ObjectiveCard> objectiveDeckFromCSV;
    private DeckFromCSV<ResourceCard> resourceDeckFromCSV;
    private DeckFromCSV<GoldCard> goldDeckFromCSV;
    private DeckFromCSV<PlayingCard> backResourceDeckFromCSV;
    private DeckFromCSV<PlayingCard> backGoldDeckFromCSV;
    private DeckFromCSV<PlayingCard> backStarterDeckFromCSV;

    private void shuffleAllDecks(){
        starterDeckFromCSV.shuffle();
        objectiveDeckFromCSV.shuffle();
        resourceDeckFromCSV.shuffle();
        goldDeckFromCSV.shuffle();
    }
    
    private void initializeDecksFromCSV(String pathOfCSVFile) throws IOException{
        //leggere i deck in ordine: back(8) resource(40) gold (40), starters (12), objective(16)

        try(FileInputStream fis = new FileInputStream(pathOfCSVFile);) {
            Scanner scannerOfCSVFile = new Scanner(fis).useDelimiter(",|\n");
            scannerOfCSVFile.nextLine();
            backResourceDeckFromCSV = new DeckFromCSV(new ArrayList<PlayingCard>(),4, "resource", scannerOfCSVFile);
            backGoldDeckFromCSV = new DeckFromCSV(new ArrayList<PlayingCard>(),4, "resource", scannerOfCSVFile);
            resourceDeckFromCSV = new DeckFromCSV(new ArrayList<ResourceCard>(),40, "resource", scannerOfCSVFile);
            goldDeckFromCSV = new DeckFromCSV(new ArrayList<GoldCard>(),40, "gold", scannerOfCSVFile);
            starterDeckFromCSV = new DeckFromCSV(new ArrayList<StarterCard>(),6, "starter", scannerOfCSVFile);
            backStarterDeckFromCSV = new DeckFromCSV(new ArrayList<PlayingCard>(),6, "starter", scannerOfCSVFile);
            objectiveDeckFromCSV = new DeckFromCSV(new ArrayList<ObjectiveCard>(),16, "objective",scannerOfCSVFile);
            scannerOfCSVFile.close();
        }
    }

    public CommonArea(int maximumCommonResourceCards,
                      int maximumCommonGoldCards,
                      int maximumCommonObjectiveCards,
                      String pathOfCSVFile){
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

    private boolean addResourceCardToCommonResourceCards(ResourceCard card){
        if(commonResourceCards.toArray().length<maximumcommonResourceCards && card != null){
            commonResourceCards.add(card);
            return true;
        }
        return false;
    }
    private boolean addGoldCardToCommonGoldCards(GoldCard card){
        if(commonGoldCards.toArray().length<maximumCommonGoldCards && card != null){
            commonGoldCards.add(card);
            return true;
        }
        return false;
    }

    private boolean addObjectiveCardToCommonObjectiveCards(ObjectiveCard card){
        if(commonObjectiveCards.toArray().length<maximumCommonObjectiveCards && card != null){
            commonObjectiveCards.add(card);
            return true;
        }
        return false;
    }

    public ResourceCard drawCardFromResourceDeck(){
        return resourceDeckFromCSV.draw();
    }
    public GoldCard drawFromCardGoldDeck(){
        return goldDeckFromCSV.draw();
    }
    public ObjectiveCard drawFromObjectiveDeck(){
        return (ObjectiveCard) objectiveDeckFromCSV.draw();
    }
    public StarterCard drawFromStarterDeck(){return starterDeckFromCSV.draw();}
    public PlayingCard getFaceDownOfTheResourceCard(PlayingCard card){ return backResourceDeckFromCSV.getFaceDownOfTheCard(card); }
    public PlayingCard getFaceDownOfTheGoldCard(PlayingCard card){ return backGoldDeckFromCSV.getFaceDownOfTheCard(card); }
    public PlayingCard getFaceDownOfTheStarterCard(PlayingCard card){ return backStarterDeckFromCSV.getFaceDownOfTheStarterCard(card); }
    public Iterator<ResourceCard> getCommonResourceCards() {return Collections.unmodifiableList(new ArrayList<>(commonResourceCards)).iterator();}
    public Iterator<GoldCard> getCommonGoldCards() {return Collections.unmodifiableList(new ArrayList<>(commonGoldCards)).iterator();}
    public Iterator<ObjectiveCard> getCommonObjectiveCards() {return Collections.unmodifiableList(new ArrayList<>(commonObjectiveCards)).iterator();}
    public ResourceCard drawCommonResourceCard(Integer index){
        ResourceCard card = commonResourceCards.get(index);
        this.addResourceCardToCommonResourceCards(resourceDeckFromCSV.draw());
        return card;
    }
    public GoldCard drawCommonGoldCard(Integer index){
        GoldCard card = commonGoldCards.get(index);
        this.addGoldCardToCommonGoldCards(goldDeckFromCSV.draw());
        return card;
    }

    public void shuffleResourceDesk(){resourceDeckFromCSV.shuffle();}
    public void shuffleGoldDesk(){goldDeckFromCSV.shuffle();}
    public void shuffleStarterDesk(){starterDeckFromCSV.shuffle();}
    public void printSizeDecks(){
        System.out.println(resourceDeckFromCSV.getNumOfCardsInTheDeck());
        System.out.println(goldDeckFromCSV.getNumOfCardsInTheDeck());
        System.out.println(starterDeckFromCSV.getNumOfCardsInTheDeck());
        System.out.println(objectiveDeckFromCSV.getNumOfCardsInTheDeck());
    }

    public static void main(String[] args) {
        CommonArea commonArea = new CommonArea(2,2,2,
                "main/resources/cardDB.csv");
        commonArea.printSizeDecks();

    }
}