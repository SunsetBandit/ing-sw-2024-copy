package main.java.model;
import main.java.model.card.*;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Scanner;

/**
 *
 *
 *
 */
public class Deck {

    public Deck(int a, String b, Scanner s) {

       switch (b){
            case"resource":
                    for(int i=0; i<a; i++){
                        if(s.hasNextInt()) {
                            int n;
                            ResourceCard c = new ResourceCard();
                            ArrayList<Item> items = new ArrayList<>();

                            c.setId(s.nextInt());
                            c.setPoints(s.nextInt());
                            c.setKingdom(Item.getByValue(s.nextInt()));
                            for (int k = 0; k <= 6; k++) {
                                items.add(Item.getByValue(s.nextInt()));
                            }
                            c.setCorners(items);

                            s.nextLine();
                            /*System.out.println(c.getId());
                            System.out.println(c.getKingdom());
                            System.out.println(c.getCorners()+"\n");*/
                            this.cards.add(c);
                        }
                    }
            break;
            case"gold":
                for(int i=0; i<a; i++){
                if(s.hasNextInt()) {
                    GoldCard c = new GoldCard();
                    ArrayList<Item> items = new ArrayList<>();
                    ArrayList<Item> cost = new ArrayList<>();
                    c.setId(s.nextInt());
                    c.setPoints(s.nextInt());
                    c.setKingdom(Item.getByValue(s.nextInt()));
                    for (int k = 0; k < 7; k++) {
                        items.add(Item.getByValue(s.nextInt()));
                    }
                    c.setCorners(items);
                    c.setReward(Reward.getByValue(s.nextInt()));
                    for (int k = 0; k < 5; k++) {
                        cost.add(Item.getByValue(s.nextInt()));
                    }
                    c.setCost(cost);

                    s.nextLine();
                    /*System.out.println(c.getId());
                    System.out.println(c.getKingdom());
                    System.out.println(c.getCorners());
                    System.out.println(c.getPoints());
                    System.out.println(c.getReward());
                    System.out.println(c.getCost()+"\n");*/
                    this.cards.add(c);
                }
            }


            break;
            case "objective":
                for(int i=0; i<a; i++){
                if(s.hasNextInt()) {

                    ObjectiveCard c = new ObjectiveCard();

                    c.setId(s.nextInt());
                    c.setPoints(s.nextInt());
                    while(!s.hasNextInt()){s.next();}
                    c.setObjective(Objective.getByValue(s.nextInt()));
                    c.setItem(Item.getByValue(s.nextInt()));
                    s.nextLine();
                    /*System.out.println(c.getId());
                    System.out.println(c.getObjective());
                    System.out.println(c.getItem()+"\n");*/
                    this.cards.add(c);
                }
            }
            break;
            case "starter":
                for(int i=0; i<a; i++){
                if(s.hasNextInt()) {
                    int n;
                    StarterCard c = new StarterCard();
                    ArrayList<Item> items = new ArrayList<>();

                    c.setId(s.nextInt());
                    c.setPoints(s.nextInt());
                    c.setKingdom(Item.getByValue(s.nextInt()));
                    for (int k = 0; k <= 6; k++) {
                        items.add(Item.getByValue(s.nextInt()));
                    }
                    c.setCorners(items);

                    s.nextLine();

                   /* System.out.println(c.getId());
                    System.out.println(c.getKingdom());
                    System.out.println(c.getCorners()+"\n");*/
                    this.cards.add(c);
                }
            }
            break;
            default:
            }

        }


    protected ArrayList<Card> cards = new ArrayList<>();

    public ArrayList<Card> getCards() {
        return cards;
    }

    public void setCards(ArrayList<Card> cards) {
        this.cards = cards;
    }

    public void shuffle(){
        Collections.shuffle(cards);
    }

    public Card draw(){
        return cards.getLast();
    }

    public Card draw(int index){
        return cards.get(index);
    }

    public boolean isEmpty(){
        return(cards.isEmpty());
    }

}

