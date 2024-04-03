package test.java.model.card;

import main.java.model.CommonArea;
import main.java.model.Player;
import main.java.model.PlayerArea;
import main.java.model.card.ObjectiveCard;
import main.java.model.card.PlayingCard;
import org.junit.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

public class ObjectiveCardTest {


    Player giacomo;

    void setUp() {
        CommonArea commonArea = new CommonArea();

        giacomo= new Player();

        giacomo.setPlayerArea(new PlayerArea());

        giacomo.setObjective((ObjectiveCard) commonArea.getObjectiveDeck().draw(0));
        System.out.println(giacomo.getObjective().getObjective());
        System.out.println(giacomo.getObjective().getItem());


        PlayingCard[][] matrice = new PlayingCard[100][100];

        /* for (int i = 50; i < 100; i++) {
                    for (int j = 50; j < 100; j++) {
                        matrice[i][j] = (PlayingCard) commonArea.getResourceDeck().draw(0);
                matrice[i][j] = (PlayingCard) commonArea.getResourceDeck().draw(0);
                matrice[i][j] = (PlayingCard) commonArea.getResourceDeck().draw(0);
               }
            }*/
        matrice[10][10] = (PlayingCard) commonArea.getResourceDeck().draw(0);
        matrice[9][11] = (PlayingCard) commonArea.getResourceDeck().draw(0);
        matrice[8][12] = (PlayingCard) commonArea.getResourceDeck().draw(0);
        matrice[7][13] = (PlayingCard) commonArea.getResourceDeck().draw(0);
        matrice[6][14] = (PlayingCard) commonArea.getResourceDeck().draw(0);
        matrice[5][15] = (PlayingCard) commonArea.getResourceDeck().draw(0);
        giacomo.getPlayerArea().setField(matrice);
    }



    @org.junit.jupiter.api.Test

    @Test
    public void checkScore() {
        setUp();
        int a = giacomo.getObjective().checkScore(giacomo.getPlayerArea());
        System.out.println(a);
    }
}

/*
private int checkDiagonal(PlayerArea playerArea) {
        PlayingCard[][] field = playerArea.getField();
        ArrayList<Integer> checked = new ArrayList<>();
        int found = 0;
        switch (item) {
            case MUSHROOM:
                for (int i = 2; i < 100; i++) {
                    for (int j = 0; j < 98; j++) {
                        if (field[i][j] != null && field[i][j].getKingdom() == Item.MUSHROOM && field[i - 1][j + 1].getKingdom() == Item.MUSHROOM && field[i - 2][j + 2].getKingdom() == Item.MUSHROOM &&
                                !checked.contains(field[i][j].getId()) & !checked.contains(field[i - 1][j + 1].getId()) && !checked.contains(field[i - 2][j + 2].getId())) {
                            found++;
                            checked.add(field[i][j].getId());
                            checked.add(field[i - 1][j + 1].getId());
                            checked.add(field[i - 2][j + 2].getId());
                        }
                    }
                    return found * getPoints();
                }
            case PLANT:
                for (int i = 0; i < 98; i++) {
                    for (int j = 0; j < 98; j++) {
                        if (field[i][j] != null && field[i][j].getKingdom() == Item.PLANT && field[i + 1][j + 1].getKingdom() == Item.PLANT && field[i + 2][j + 2].getKingdom() == Item.PLANT &&
                                !checked.contains(field[i][j].getId()) & !checked.contains(field[i + 1][j + 1].getId()) && !checked.contains(field[i + 2][j + 2].getId())) {
                            found++;
                            checked.add(field[i][j].getId());
                            checked.add(field[i + 1][j + 1].getId());
                            checked.add(field[i + 2][j + 2].getId());
                        }
                    }
                    return found * getPoints();

                }
            case INSECT:
                for (int i = 0; i < 98; i++) {
                    for (int j = 0; j < 98; j++) {
                        if (field[i][j] != null && field[i][j].getKingdom() == Item.INSECT && field[i + 1][j + 1].getKingdom() == Item.INSECT && field[i + 2][j + 2].getKingdom() == Item.INSECT &&
                                !checked.contains(field[i][j].getId()) & !checked.contains(field[i + 1][j + 1].getId()) && !checked.contains(field[i + 2][j + 2].getId())) {
                            found++;
                            checked.add(field[i][j].getId());
                            checked.add(field[i + 1][j + 1].getId());
                            checked.add(field[i + 2][j + 2].getId());
                        }
                    }
                    return found * getPoints();
                }
            case ANIMAL:
                for (int i = 2; i < 100; i++) {
                    for (int j = 0; j < 98; j++) {
                        if (field[i][j] != null && field[i][j].getKingdom() == Item.ANIMAL && field[i - 1][j + 1].getKingdom() == Item.ANIMAL && field[i - 2][j + 2].getKingdom() == Item.ANIMAL &&
                                !checked.contains(field[i][j].getId()) & !checked.contains(field[i - 1][j + 1].getId()) && !checked.contains(field[i - 2][j + 2].getId())) {
                            found++;
                            checked.add(field[i][j].getId());
                            checked.add(field[i - 1][j + 1].getId());
                            checked.add(field[i - 2][j + 2].getId());
                        }
                    }
                    return found * getPoints();
                }

        }

        return 0;
    }
    private int checlLetterL(PlayerArea playerArea){
        PlayingCard[][] field = playerArea.getField();
        ArrayList<Integer> checked = new ArrayList<>();
        int found = 0;
        switch (item) {
            case MUSHROOM:
                for (int i = 0; i < 97; i++) {
                    for (int j = 0; j < 99; j++) {
                        if (field[i][j] != null && field [i + 2][j] != null && field [i + 3][j + 1] != null &&
                                field[i][j].getKingdom() == Item.MUSHROOM && field[i + 2][j].getKingdom() == Item.MUSHROOM && field[i + 3][j + 1].getKingdom() == Item.PLANT &&
                                !checked.contains(field[i][j].getId()) & !checked.contains(field[i + 2][j].getId()) && !checked.contains(field[i + 3][j + 1].getId())) {
                            found++;
                            checked.add(field[i][j].getId());
                            checked.add(field[i + 2][j].getId());
                            checked.add(field[i + 3][j + 1].getId());
                        }
                    }
                    return found * getPoints();
                }
            case PLANT:
                for (int i = 3; i < 100; i++) {
                    for (int j = 0; j < 99; j++) {
                        if (field[i][j] != null && field [i - 1][j + 1] != null && field [i - 2][j + 1] != null
                                && field[i][j].getKingdom() == Item.INSECT && field[i - 1][j + 1].getKingdom() == Item.PLANT && field[i - 2][j + 1].getKingdom() == Item.PLANT &&
                                !checked.contains(field[i][j].getId()) & !checked.contains(field[i - 1][j + 1].getId()) && !checked.contains(field[i - 2][j + 1].getId())) {
                            found++;
                            checked.add(field[i][j].getId());
                            checked.add(field[i - 1][j + 1].getId());
                            checked.add(field[i - 2][j + 1].getId());
                        }
                    }
                    return found * getPoints();

                }
            case INSECT:
                for (int i = 3; i < 100; i++) {
                    for (int j = 0; j < 99; j++) {
                        if (field[i][j] != null && field [i - 1][j + 1] != null && field [i - 2][j + 1] != null
                                && field[i][j].getKingdom() == Item.INSECT && field[i + 1][j + 1].getKingdom() == Item.INSECT && field[i + 2][j + 2].getKingdom() == Item.INSECT &&
                                !checked.contains(field[i][j].getId()) & !checked.contains(field[i + 1][j + 1].getId()) && !checked.contains(field[i + 2][j + 2].getId())) {
                            found++;
                            checked.add(field[i][j].getId());
                            checked.add(field[i + 1][j + 1].getId());
                            checked.add(field[i + 2][j + 2].getId());
                        }
                    }
                    return found * getPoints();
                }
            case ANIMAL:
                for (int i = 2; i < 100; i++) {
                    for (int j = 0; j < 98; j++) {
                        if (field[i][j] != null && field[i][j].getKingdom() == Item.ANIMAL && field[i - 1][j + 1].getKingdom() == Item.ANIMAL && field[i - 2][j + 2].getKingdom() == Item.ANIMAL &&
                                !checked.contains(field[i][j].getId()) & !checked.contains(field[i - 1][j + 1].getId()) && !checked.contains(field[i - 2][j + 2].getId())) {
                            found++;
                            checked.add(field[i][j].getId());
                            checked.add(field[i - 1][j + 1].getId());
                            checked.add(field[i - 2][j + 2].getId());
                        }
                    }
                    return found * getPoints();
                }

        }

        return 0;
    }

}

 */