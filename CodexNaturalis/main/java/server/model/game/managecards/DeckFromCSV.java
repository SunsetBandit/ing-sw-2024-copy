package main.java.server.model.game.managecards;
import main.java.server.model.cardOld.*;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Scanner;

public class DeckFromCSV<T> extends Deck implements Serializable {
    static public final Integer supExtremeResourceBackCards = 4 + 1;
    static public final Integer supExtremeGoldBackCards = supExtremeResourceBackCards + 4;
    static public final Integer supExtremeResourceCards = supExtremeGoldBackCards + 40;
    static public final Integer supExtremeGoldCards = supExtremeResourceCards + 40;
    static public final Integer supExtremeStarterCards = supExtremeGoldCards + 6;
    static public final Integer supExtremeStarterBackCards = supExtremeGoldCards + 6;
    static public final Integer supExtremeObjectiveCards = supExtremeStarterBackCards + 16;

    public DeckFromCSV(ArrayList<T> cards,Integer numOfElements,
                       String keyOfInitialization, Scanner scanner) {
        this.cards = cards;
        this.initializeDeck(numOfElements,keyOfInitialization,scanner);
    }

    /** The method initialises a deck from the csv file.
     *  The correct parsing depends on which deck it's called from.
     *  A single scanner is used because the file is read sequentially, initialising each deck.*/
    private void initializeDeck(Integer numOfElements,String keyOfInitialization,
                                Scanner scanner){
            switch (keyOfInitialization){
                case"resource":
                    for(int i=0; i<numOfElements; i++){
                        if(scanner.hasNextInt()) {
                            ResourceCard c = new ResourceCard();
                            ArrayList<Item> items = new ArrayList<>();

                            c.setId(scanner.nextInt());
                            c.setPoints(scanner.nextInt());
                            c.setKingdom(Item.getByValue(scanner.nextInt()));
                            for (int k = 0; k <= 6; k++) {
                                items.add(Item.getByValue(scanner.nextInt()));
                            }
                            c.setCorners(items);

                            scanner.nextLine();
                            this.cards.add((T) c);
                        }
                    }
                    break;
                case"gold":
                    for(int i=0; i<numOfElements; i++){
                        if(scanner.hasNextInt()) {
                            GoldCard c = new GoldCard();
                            ArrayList<Item> items = new ArrayList<>();
                            ArrayList<Item> cost = new ArrayList<>();
                            c.setId(scanner.nextInt());
                            c.setPoints(scanner.nextInt());
                            c.setKingdom(Item.getByValue(scanner.nextInt()));
                            for (int k = 0; k < 7; k++) {
                                items.add(Item.getByValue(scanner.nextInt()));
                            }
                            c.setCorners(items);
                            c.setReward(Reward.getByValue(scanner.nextInt()));
                            for (int k = 0; k < 5; k++) {
                                cost.add(Item.getByValue(scanner.nextInt()));
                            }
                            c.setCost(cost);

                            scanner.nextLine();
                            this.cards.add((T) c);
                        }
                    }


                    break;
                case "objective":
                    for(int i=0; i<numOfElements; i++){
                        if(scanner.hasNextInt()) {

                            ObjectiveCard c = new ObjectiveCard();

                            c.setId(scanner.nextInt());
                            c.setPoints(scanner.nextInt());
                            while(!scanner.hasNextInt()){scanner.next();}
                            c.setObjective(Objective.getByValue(scanner.nextInt()));
                            c.setItem(Item.getByValue(scanner.nextInt()));
                            scanner.nextLine();
                            this.cards.add((T) c);
                        }
                    }
                    break;
                case "starter":
                    for(int i=0; i<numOfElements; i++){
                        if(scanner.hasNextInt()) {
                            StarterCard c = new StarterCard();
                            ArrayList<Item> items = new ArrayList<>();

                            c.setId(scanner.nextInt());
                            c.setPoints(scanner.nextInt());
                            c.setKingdom(Item.getByValue(scanner.nextInt()));
                            for (int k = 0; k <= 6; k++) {
                                items.add(Item.getByValue(scanner.nextInt()));
                            }
                            c.setCorners(items);

                            scanner.nextLine();
                            this.cards.add((T) c);
                        }
                    }
                    break;
                default:
            }
    }


    /** If the deck isn't empty, a card is drawn from the correct deck. */
    public T draw(){
        if (!this.isEmpty()) {
            boolean enable = false;
            if (this.cards.getLast() instanceof ResourceCard) {
                if (indexOfTheHeadCard < supExtremeResourceCards - supExtremeGoldBackCards)
                    enable = true;
            } else if (this.cards.getLast() instanceof GoldCard) {
                if (indexOfTheHeadCard < supExtremeGoldCards - supExtremeResourceCards)
                    enable = true;
            } else if (this.cards.getLast() instanceof StarterCard) {
                if (indexOfTheHeadCard < supExtremeStarterCards - supExtremeGoldCards)
                    enable = true;
            } else if (this.cards.getLast() instanceof ObjectiveCard) {
                if (indexOfTheHeadCard < supExtremeObjectiveCards - supExtremeStarterCards)
                    enable = true;
            }
            if(enable)
                return (T) this.draw(indexOfTheHeadCard++);
        }
        return null;
    }

    /** Adds a card to a deck*/
    public void putCardInTheDeck(T card){
        cards.add(card);
    }


    public PlayingCard getFaceDownOfTheCard(PlayingCard card){
        for(Object c : cards.toArray()){
            if(((PlayingCard)c).getKingdom() == card.getKingdom()){
                return (PlayingCard)c;
            }
        }
        return null;
    }

    public PlayingCard getFaceDownOfTheStarterCard(PlayingCard card){
        if(card instanceof StarterCard) {
            int indexOfTheCard = card.getId();
            indexOfTheCard -= supExtremeGoldCards;
            return (PlayingCard) this.draw(indexOfTheCard);
        }
        return null;
    }
}

