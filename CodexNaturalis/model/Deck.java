package model;
import model.card.*;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.Reader;
import java.util.ArrayList;
import java.util.Scanner;

public class Deck {

    public Deck(int a, String b) {

      /*  switch (b){
            case"resource":
            break;
            case"gold":
            break;
            case "objective":
            break;
            case "starter":
            break;
            default:
            ;
       */
        }


    protected ArrayList<Card> cards;

    public ArrayList<Card> getCards() {
        return cards;
    }

    public void setCards(ArrayList<Card> cards) {
        this.cards = cards;
    }

}
        }
