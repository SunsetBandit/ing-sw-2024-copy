package main.java.model.game;
import main.java.model.card.*;
import main.java.model.player.Player;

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
    private Deck backDeck;
    private Deck starterDeck;
    private Deck objectiveDeck;
    private Deck resourceDeck;
    private Deck goldDeck;

    private void shuffleAllDecks(){
        starterDeck.shuffle();
        objectiveDeck.shuffle();
        resourceDeck.shuffle();
        goldDeck.shuffle();
    }
    
    private void initializeDecksFromCSV(String pathOfCSVFile) throws IOException{
        //leggere i deck in ordine: back(8) resource(40) gold (40), starters (12), objective(16)

        try(FileInputStream fis = new FileInputStream(pathOfCSVFile);) {
            Scanner s = new Scanner(fis).useDelimiter(",|\n");
            s.nextLine();
            this.backDeck = new Deck(8, "resource", s);
            this.resourceDeck = new Deck(40, "resource", s);
            this.goldDeck = new Deck(40, "gold", s);
            this.starterDeck = new Deck(12, "starter", s);
            this.objectiveDeck = new Deck(16, "objective",s);
            s.close();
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
        if(this.commonResourceCards.toArray().length<this.maximumcommonResourceCards){
            this.commonResourceCards.add(card);
            return true;
        }
        return false;
    }
    private boolean addGoldCardToCommonGoldCards(GoldCard card){
        if(this.commonGoldCards.toArray().length<this.maximumCommonGoldCards){
            this.commonGoldCards.add(card);
            return true;
        }
        return false;
    }

    private boolean addObjectiveCardToCommonObjectiveCards(ObjectiveCard card){
        if(this.commonObjectiveCards.toArray().length<this.maximumCommonObjectiveCards){
            this.commonObjectiveCards.add(card);
            return true;
        }
        return false;
    }

    public PlayingCard drawCardFromResourceDeck(){
        return (PlayingCard) resourceDeck.draw();
    }
    public PlayingCard drawFromCardGoldDeck(){
        return (PlayingCard) goldDeck.draw();
    }

    public ObjectiveCard drawFromObjectiveDeck(){
        return (ObjectiveCard) objectiveDeck.draw();
    }
    
    public PlayingCard drawFromStarterDeck(){
        return (PlayingCard) starterDeck.draw();
    }
    public List<Card> getCommonResourceCards() {
        return Collections.unmodifiableList(new ArrayList<>(commonResourceCards));
    }
    public List<Card> getCommonGoldCards() {
        return Collections.unmodifiableList(new ArrayList<>(commonGoldCards));
    }
    public List<Card> getCommonObjectiveCards() {
        return Collections.unmodifiableList(new ArrayList<>(commonObjectiveCards));
    }
}