package main.java.model.game;
import main.java.model.card.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Scanner;

public class DeckFromCSV<GenericTypeCard> {
    static public final Integer supExtremeResourceBackCards = 4 + 1;
    static public final Integer supExtremeGoldBackCards = supExtremeResourceBackCards + 4;
    static public final Integer supExtremeResourceCards = supExtremeGoldBackCards + 40;
    static public final Integer supExtremeGoldCards = supExtremeResourceCards + 40;
    static public final Integer supExtremeStarterCards = supExtremeGoldCards + 6;
    static public final Integer supExtremeStarterBackCards = supExtremeGoldCards + 6;
    static public final Integer supExtremeObjectiveCards = supExtremeStarterBackCards + 16;

    private ArrayList<GenericTypeCard> cards;
    private Integer indexOfTheHeadCard;

    public DeckFromCSV(ArrayList<GenericTypeCard> cards,Integer numOfElements,
                       String keyOfInitialization, Scanner scanner) {
        this.cards = cards;
        indexOfTheHeadCard = 0;
        this.initializeDeck(numOfElements,keyOfInitialization,scanner);
    }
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
                            this.cards.add((GenericTypeCard) c);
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
                            this.cards.add((GenericTypeCard) c);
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
                            this.cards.add((GenericTypeCard) c);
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
                            this.cards.add((GenericTypeCard) c);
                        }
                    }
                    break;
                default:
            }
    }

    public ArrayList<GenericTypeCard> getCards() {
        return cards;
    }

    public void setCards(ArrayList<GenericTypeCard> cards) {
        this.cards = cards;
    }

    public void shuffle(){
        Collections.shuffle(cards);
        indexOfTheHeadCard=0;
    }

    public GenericTypeCard draw(){
        GenericTypeCard card = null;
        if (!this.isEmpty()) {
            if (this.cards.getLast() instanceof ResourceCard) {
                if (indexOfTheHeadCard < supExtremeResourceCards - supExtremeGoldBackCards) {
                    card = this.draw(indexOfTheHeadCard);
                    indexOfTheHeadCard++;
                }
            } else if (this.cards.getLast() instanceof GoldCard) {
                if (indexOfTheHeadCard < supExtremeGoldCards - supExtremeResourceCards) {
                    card = this.draw(indexOfTheHeadCard);
                    indexOfTheHeadCard++;
                }
            } else if (this.cards.getLast() instanceof StarterCard) {
                if (indexOfTheHeadCard < supExtremeStarterCards - supExtremeGoldCards) {
                    card = this.draw(indexOfTheHeadCard);
                    indexOfTheHeadCard++;
                }
            } else if (this.cards.getLast() instanceof ObjectiveCard) {
                if (indexOfTheHeadCard < supExtremeObjectiveCards - supExtremeStarterCards) {
                    card = this.draw(indexOfTheHeadCard);
                    indexOfTheHeadCard++;
                }
            }
        }
        return card;
    }

    public GenericTypeCard draw(int index){
        return cards.get(index);
    }

    public void putCardInTheDeck(GenericTypeCard card){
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

    public boolean isEmpty(){
        return cards.isEmpty();
    }

    public Integer getSizeOfTheDeck(){return this.cards.size();}
    public Integer getNumOfCardsInTheDeck(){return this.cards.size() - indexOfTheHeadCard;}



}

