package main.java.model.game;
import main.java.model.card.*;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;

public class CommonArea {
    private final int maximumCommonObjectiveCards;
    private final int maximumcommonResourceCards;
    private final int maximumCommonGoldCards;
    private ArrayList<ResourceCard> commonResourceCards;
    private ArrayList<GoldCard> commonGoldCards;
    private ArrayList<ObjectiveCard> commonObjectiveCards;
    private DeckFromCSV<PlayingCard> starterDeckFromCSV;
    private DeckFromCSV<ObjectiveCard> objectiveDeckFromCSV;
    private DeckFromCSV<PlayingCard> resourceDeckFromCSV;
    private DeckFromCSV<PlayingCard> goldDeckFromCSV;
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
            resourceDeckFromCSV = new DeckFromCSV(new ArrayList<PlayingCard>(),40, "resource", scannerOfCSVFile);
            goldDeckFromCSV = new DeckFromCSV(new ArrayList<PlayingCard>(),40, "gold", scannerOfCSVFile);
            starterDeckFromCSV = new DeckFromCSV(new ArrayList<PlayingCard>(),6, "starter", scannerOfCSVFile);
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
        if(commonResourceCards.toArray().length<maximumcommonResourceCards){
            commonResourceCards.add(card);
            return true;
        }
        return false;
    }
    private boolean addGoldCardToCommonGoldCards(GoldCard card){
        if(commonGoldCards.toArray().length<maximumCommonGoldCards){
            commonGoldCards.add(card);
            return true;
        }
        return false;
    }

    private boolean addObjectiveCardToCommonObjectiveCards(ObjectiveCard card){
        if(commonObjectiveCards.toArray().length<maximumCommonObjectiveCards){
            commonObjectiveCards.add(card);
            return true;
        }
        return false;
    }

    public PlayingCard drawCardFromResourceDeck(){
        return (PlayingCard) resourceDeckFromCSV.draw();
    }
    public PlayingCard drawFromCardGoldDeck(){
        return (PlayingCard) goldDeckFromCSV.draw();
    }
    public ObjectiveCard drawFromObjectiveDeck(){
        return (ObjectiveCard) objectiveDeckFromCSV.draw();
    }
    public PlayingCard drawFromStarterDeck(){return (PlayingCard) starterDeckFromCSV.draw();}
    public PlayingCard getFaceDownOfTheResourceCard(PlayingCard card){ return backResourceDeckFromCSV.getFaceDownOfTheCard(card); }
    public PlayingCard getFaceDownOfTheGoldCard(PlayingCard card){ return backGoldDeckFromCSV.getFaceDownOfTheCard(card); }
    public PlayingCard getFaceDownOfTheStarterCard(PlayingCard card){ return backStarterDeckFromCSV.getFaceDownOfTheStarterCard(card); }
    public List<Card> getCommonResourceCards() {return Collections.unmodifiableList(new ArrayList<>(commonResourceCards));}
    public List<Card> getCommonGoldCards() {
        return Collections.unmodifiableList(new ArrayList<>(commonGoldCards));
    }
    public List<Card> getCommonObjectiveCards() {return Collections.unmodifiableList(new ArrayList<>(commonObjectiveCards));}
    public void shuffleResourceDesk(){resourceDeckFromCSV.shuffle();}
    public void shuffleGoldDesk(){goldDeckFromCSV.shuffle();}
    public void shufflestarterDesk(){starterDeckFromCSV.shuffle();}
}