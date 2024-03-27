package main.java.model;
import main.java.model.card.*;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Scanner;

public class CommonArea {

    private Deck backDeck;  //here we save the back sides of resource and gold card. Not visible to the player

    private Deck starterDeck; //here we save starter cards. Not visible to the player.

    private Deck objectiveDeck; // Not visible to the player.

    private Deck resourceDeck; //visible

    private Deck goldDeck; //visible

    private Deck commonCards;  // the 4 cards shown on the table that a player can draw.

    private ArrayList<Card> commonObjective; // the 2 common objectives.

    public static void main(String args[]){
//leggere i deck in ordine: back(8) resource(40) gold (40), starters (12), objective(16)

        try(FileInputStream fis = new FileInputStream("CodexNaturalis/main/resources/cardDB.csv");) {
            Scanner s = new Scanner(fis).useDelimiter(",|\n");
            System.out.println(s.nextLine());
            Deck backDeck = new Deck(8, "resource", s);
            Deck resourceDeck = new Deck(40, "resource", s);
            Deck goldDeck = new Deck(40, "gold", s);
            Deck starterDeck = new Deck(12, "starter", s);
            Deck objectiveDeck = new Deck(16, "objective",s);
            s.close();
        }catch(IOException e){
            throw new RuntimeException();
        }



    }
    public void setResourceDeck(Deck resourceDeck) {
        this.resourceDeck = resourceDeck;
    }

    public void setCommonCards(Deck commonCards) {
        this.commonCards = commonCards;
    }

    public void setObjectiveDeck(Deck objectiveDeck) {
        this.objectiveDeck = objectiveDeck;
    }

    public void setGoldDeck(Deck goldDeck) {
        this.goldDeck = goldDeck;
    }

    public ArrayList<Card> getCommonObjective() {
        return commonObjective;
    }

    public void setCommonObjective(ArrayList<Card> commonObjective) {
        this.commonObjective = commonObjective;
    }

    public Deck getResourceDeck() {
        return resourceDeck;
    }

    public Deck getCommonCards() {
        return commonCards;
    }

    public Deck getObjectiveDeck() {
        return objectiveDeck;
    }

    public Deck getGoldDeck() {
        return goldDeck;
    }



}