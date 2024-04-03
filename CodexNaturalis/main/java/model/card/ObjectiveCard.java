package main.java.model.card;


import main.java.model.PlayerArea;

import java.util.ArrayList;

/**
description of checkScore(), This method can be called at the end of the game for updating the scores of each player.
 It checks in different ways for each different objective cards if, and how many times, the conditions are respected
 ,and it returns an int value that you can some to the player previous score.



jkahfjkash
*/


public class ObjectiveCard extends Card {
    private Objective objective;
    private Item item;

    public Objective getObjective() {
        return objective;
    }

    public Item getItem() {
        return item;
    }

    public void setObjective(Objective objective) {
        this.objective = objective;
    }

    public void setItem(Item item) {
        this.item = item;
    }

    public int checkScore(PlayerArea playerArea){
        switch(objective){
            case TwoObjects:
                switch (item){
                    case QUILL: return ( playerArea.getCounter().get(Item.QUILL)%2)*getPoints();

                    case INKWELL: return ( playerArea.getCounter().get(Item.INKWELL)%2)*getPoints();

                    case MANUSCRIPT: return ( playerArea.getCounter().get(Item.MANUSCRIPT)%2)*getPoints();


                }
                break;
            case ThreeObjects:
                switch (item){
                    case MUSHROOM: return ( playerArea.getCounter().get(Item.MUSHROOM)%3)*getPoints();

                    case INSECT: return ( playerArea.getCounter().get(Item.INSECT)%3)*getPoints();

                    case PLANT: return ( playerArea.getCounter().get(Item.PLANT)%3)*getPoints();

                    case ANIMAL: return ( playerArea.getCounter().get(Item.ANIMAL)%3)*getPoints();

                    case Item.BLOCKED: return Math.min((playerArea.getCounter().get(Item.QUILL)),
                                         Math.min( playerArea.getCounter().get(Item.INKWELL), (playerArea.getCounter().get(Item.MANUSCRIPT))))*getPoints();
                }
                break;
            case Diagonal:
                return checkDiagonal(playerArea);

            case LetterL:
                return checkLetterL(playerArea);

        }
        return 0;
    }

    private int checkDiagonal(PlayerArea playerArea) {
        PlayingCard[][] field = playerArea.getField();

        int found = 0;
        switch (item) {
            case MUSHROOM:
                for (int i = 0; i < 98; i++) {
                    for (int j = 0; j < 98; j++) {
                        if (    field[i][j] != null && field [i + 1][j + 1] != null && field [i + 2][j + 2] != null
                                && field[i][j].getKingdom() == Item.MUSHROOM && field[i + 1][j + 1].getKingdom() == Item.MUSHROOM && field[i + 2][j + 2].getKingdom() == Item.MUSHROOM) {
                            found++;
                            field[i][j] = null;
                            field[i + 1][j + 1] = null;
                            field[i + 2][j + 2] = null;
                        }
                    }
                }
                return found * getPoints();
            case PLANT:
                for (int i = 0; i < 98 ; i++) {
                    for (int j = 2; j < 100; j++) {
                        if (    field[i][j] != null && field [i + 1][j - 1] != null && field [i + 2][j - 2] != null
                                && field[i][j].getKingdom() == Item.PLANT && field[i + 1][j - 1].getKingdom() == Item.PLANT && field[i + 2][j - 2].getKingdom() == Item.PLANT) {
                            found++;
                            field[i][j] = null;
                            field[i + 1][j - 1] = null;
                            field[i + 2][j - 2] = null;
                        }
                    }
                }
                return found * getPoints();
            case INSECT:
                for (int i = 0; i < 98; i++) {
                    for (int j = 2; j < 100; j++) {
                        if (    field[i][j] != null && field [i + 1][j - 1] != null && field [i + 2][j - 2] != null
                                && field[i][j].getKingdom() == Item.INSECT && field[i + 1][j - 1].getKingdom() == Item.INSECT && field[i + 2][j - 2].getKingdom() == Item.INSECT) {
                            found++;
                            field[i][j] = null;
                            field[i + 1][j - 1] = null;
                            field[i + 2][j - 2] = null;
                        }
                    }
                }
                return found * getPoints();
            case ANIMAL:
                for (int i = 0; i < 98; i++) {
                    for (int j = 0; j < 98; j++) {
                        if (    field[i][j] != null && field [i + 1][j + 1] != null && field [i + 2][j + 2] != null
                                && field[i][j].getKingdom() == Item.ANIMAL && field[i + 1][j + 1].getKingdom() == Item.ANIMAL && field[i + 2][j + 2].getKingdom() == Item.ANIMAL) {
                            found++;
                            field[i][j] = null;
                            field[i + 1][j + 1] = null;
                            field[i + 2][j + 2] = null;
                        }
                    }
                }
                return found * getPoints();
        }
        return 0;
    }
    private int checkLetterL(PlayerArea playerArea){
        PlayingCard[][] field = playerArea.getField();
        ArrayList<Integer> checked = new ArrayList<>();
        int i, found = 0;
        switch (item) {
            case MUSHROOM:
                for (i = 0; i < 99; i++) {
                    for (int j = 3; j < 100; j++) {
                        if (    field[i][j] != null && field [i][j - 2] != null && field [i + 1][j - 3] != null &&
                                field[i][j].getKingdom() == Item.MUSHROOM && field[i][j - 2].getKingdom() == Item.MUSHROOM && field[i + 1][j - 3].getKingdom() == Item.PLANT) {
                            found++;
                            field[i][j] = null;
                            field[i][j - 2] = null;
                            field[i + 1][j - 3] = null;
                        }
                    }
                }
                return found * getPoints();
            case PLANT:
                for ( i = 0; i < 100; i++) {
                    for (int j = 0; j < 97; j++) {
                        if (field[i][j] != null && field [i + 1][j + 1] != null && field [i + 1][j + 3] != null
                                && field[i][j].getKingdom() == Item.INSECT && field[i + 1][j + 1].getKingdom() == Item.PLANT && field[i + 1][j + 3].getKingdom() == Item.PLANT) {
                            found++;
                            field[i][j] = null;
                            field[i + 1][j + 1] = null;
                            field[i + 1][j + 3] = null;
                        }
                    }
                }
                return found * getPoints();
            case ANIMAL:
                for (i = 0; i < 99; i++) {
                    for (int j = 0; j < 97; j++) {
                        if (    field[i][j] != null && field [i][j + 2] != null && field [i + 1][j + 3] != null
                                && field[i][j].getKingdom() == Item.ANIMAL && field[i][j + 2].getKingdom() == Item.ANIMAL && field[i + 1][j + 3].getKingdom() == Item.MUSHROOM) {
                            found++;
                            field[i][j] = null;
                            field[i][j + 2] = null ;
                            field[i + 1][j + 3] = null;
                        }
                    }

                }
                return found * getPoints();
            case INSECT:
                for (i = 0; i < 99; i++) {
                    for (int j = 3; j < 97; j++) {
                        if (    field[i][j] != null && field [i + 1][j - 1] != null && field [i + 1][j - 3] != null
                                && field[i][j].getKingdom() == Item.ANIMAL && field[i + 1][j - 1].getKingdom() == Item.INSECT && field[i + 1][j - 3].getKingdom() == Item.INSECT) {
                            found++;
                            field[i][j] = null;
                            field[i + 1][j - 1] = null;
                            field[i + 1][j - 3] = null;
                        }
                    }

                }
                return found * getPoints();
        }
        return 0;
    }

}
