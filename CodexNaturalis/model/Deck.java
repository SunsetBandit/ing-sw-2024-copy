package model;
import model.card.*;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.Scanner;

public class Deck {

    protected ArrayList<Card> cards;

    public ArrayList<Card> getCards() {
        return cards;
    }

    public void setCards(File file) {

    }
    public static void main(String[] args) throws RuntimeException {
        File file = new File("CodexNaturalis/db/cardDB.csv");
        try {
            FileInputStream fis = new FileInputStream(file);
            Scanner s = new Scanner(fis).useDelimiter(",");
            System.out.println(s.nextLine());
            for(int i=0;i<8;i++){s.nextLine();}
            for(int i=0; i<=78; i++){
                if(s.hasNextInt()) {
                    int n;
                    ResourceCard c = new ResourceCard();
                    ArrayList<Item> items = new ArrayList<>();

                    c.setId(s.nextInt());
                    c.setPoints(s.nextInt());
                    c.setKingdom(Item.getByValue(s.nextInt()));
                    for (int k = 0; k <= 3; k++) {
                        items.add(Item.getByValue(s.nextInt()));
                    }
                    c.setCorners(items);
                    for (int k = 0; k <= 2; k++) {
                        s.next();
                    }
                    System.out.println(c.getId());
                    System.out.println(c.getKingdom());
                    System.out.println(c.getCorners());
                }else{s.nextLine();}
            }
            s.close();

        }catch(FileNotFoundException e){
            throw new RuntimeException();
        }
    }
}



