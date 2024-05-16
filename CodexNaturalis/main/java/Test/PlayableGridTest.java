package main.java.Test;

import main.java.server.model.card.*;
import main.java.server.model.game.managecards.Deck;
import main.java.server.model.game.managecards.DeckFromJSON;
import main.java.server.model.player.playarea.PlacementCard;
import main.java.server.model.player.playarea.PlayableCard;
import main.java.server.model.player.playarea.PlayableGrid;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PlayableGridTest {

    Deck goldDeck = new DeckFromJSON<>("main/resources/json/gold.json");
    Deck starterDeck = new DeckFromJSON<>("main/resources/json/starter.json");
    Deck resourceDeck = new DeckFromJSON<>("main/resources/json/resource.json");
    Deck objectiveDeck = new DeckFromJSON<>("main/resources/json/objective.json");

    PlayableGrid playableGrid;

    ObjectiveCard diagMush = (ObjectiveCard) objectiveDeck.draw(0);
    ObjectiveCard diagPlant = (ObjectiveCard) objectiveDeck.draw(1);
    ObjectiveCard LMush = (ObjectiveCard) objectiveDeck.draw(4);
    GoldCard quillGoldCard = (GoldCard) goldDeck.draw(0);
    GoldCard emptyGoldCard = (GoldCard) goldDeck.draw(39);
    StarterCard starterCard = (StarterCard) starterDeck.draw(0);
    ResourceCard onePointResourceCard = (ResourceCard) resourceDeck.draw(39);
    ResourceCard firstResourceCard = (ResourceCard) resourceDeck.draw(0);
    ResourceCard secondResourceCard = (ResourceCard) resourceDeck.draw(1);
    ResourceCard mushroomResourceCard = (ResourceCard) resourceDeck.draw(2);
    ResourceCard plantResourceCard = (ResourceCard) resourceDeck.draw(16);

    PlacementCard starterPlacement = new PlacementCard(24,24);
    PlacementCard resourcePlacement1 = new PlacementCard(1,-1);
    PlacementCard resourcePlacement2 = new PlacementCard(-1,1);
    PlacementCard resourcePlacement3 = new PlacementCard(0, -1);
    //mushroom diagonal
    PlacementCard resourcePlacement4 = new PlacementCard(0, 1);
    PlacementCard resourcePlacement5 = new PlacementCard(2, 2);
    PlacementCard resourcePlacement6 = new PlacementCard(3, 3);
    //plant diagonal
    PlacementCard resourcePlacement7 = new PlacementCard(-1, 1);
    PlacementCard resourcePlacement8 = new PlacementCard(-2, 2);
    PlacementCard resourcePlacement9 = new PlacementCard(-3, 3);
    //mushroom L
    PlacementCard resourcePlacement10 = new PlacementCard(-4, 4);
    PlacementCard resourcePlacement11 = new PlacementCard(-5, 5);
    PlacementCard resourcePlacement12 = new PlacementCard(-5, 7);


    PlayableCard playableStarter = new PlayableCard(starterCard,starterPlacement);
    PlayableCard playableResource1 = new PlayableCard(onePointResourceCard,resourcePlacement1);
    PlayableCard playableResource2 = new PlayableCard(firstResourceCard,resourcePlacement2);
    PlayableCard playableResource3 = new PlayableCard(secondResourceCard, resourcePlacement3);
    //mushroom diagonal
    PlayableCard playableResource4 = new PlayableCard(mushroomResourceCard,resourcePlacement4);
    PlayableCard playableResource5 = new PlayableCard(mushroomResourceCard,resourcePlacement5);
    PlayableCard playableResource6 = new PlayableCard(mushroomResourceCard,resourcePlacement6);
    //plant diagonal
    PlayableCard playableResource7 = new PlayableCard(plantResourceCard,resourcePlacement7);
    PlayableCard playableResource8 = new PlayableCard(plantResourceCard,resourcePlacement8);
    PlayableCard playableResource9 = new PlayableCard(plantResourceCard,resourcePlacement9);
    //mushroom L
    PlayableCard playableResource10 = new PlayableCard(plantResourceCard,resourcePlacement10);
    PlayableCard playableResource11 = new PlayableCard(mushroomResourceCard,resourcePlacement11);
    PlayableCard playableResource12 = new PlayableCard(mushroomResourceCard,resourcePlacement12);

    int expectedPoints = 5;
    Item item = Item.QUILL;



    @BeforeEach
    void setUp() {
        System.out.println("Start setup...");
        playableGrid=new PlayableGrid(50,50);

        System.out.println("Setting origin...");
        playableGrid.setOrigin(playableStarter);
        System.out.println("Origin set.");


        //playableGrid.putCard(playableResource1);
        //playableGrid.putCard(playableResource2);
        //playableGrid.putCard(playableResource3);
        playableGrid.putCard(playableResource4);
        playableGrid.putCard(playableResource5);
        playableGrid.putCard(playableResource6);
        playableGrid.putCard(playableResource7);
        playableGrid.putCard(playableResource8);
        playableGrid.putCard(playableResource9);
        playableGrid.putCard(playableResource10);
        playableGrid.putCard(playableResource11);
        playableGrid.putCard(playableResource12);

        //System.out.println(quillGoldCard.toString());
        //System.out.println(emptyGoldCard.toString());
        //System.out.println(starterCard.toString());
        //System.out.println(onePointResourceCard.toString());

        for(int i=0; i<5; i++){playableGrid.incrementCounterItem(item);}
        System.out.println("End setup.");

        playableGrid.showGrid();
    }

    @Test
    void collectPointsOfACard() {
        Assertions.assertEquals(expectedPoints,playableGrid.collectPointsOfACard(quillGoldCard), "Collecting points of an ITEM gold card doesnt work");
        Assertions.assertEquals(expectedPoints,playableGrid.collectPointsOfACard(emptyGoldCard), "Collecting points of an EMPTY gold card doesnt work");
        Assertions.assertEquals(1,playableGrid.collectPointsOfACard(onePointResourceCard), "Collecting points of a resource card doesnt work");
        Assertions.assertEquals(0,playableGrid.collectPointsOfACard(starterCard), "Collecting points of a starter card doesnt work");
    }

    @Test
    void findCard() {
        System.out.println("\nfindCard test:");
        Assertions.assertEquals(playableStarter, playableGrid.findCard(starterCard), "Find Card doesnt work");
        System.out.println("Card is in position: " + playableGrid.findCard(starterCard).getPlacement().toString());
    }

    @Test
    void putCard() {
        System.out.println("\nputCard test: ");
        try{
            playableGrid.putCard(playableResource3);
            Assertions.assertEquals(playableResource3, playableGrid.findCard(secondResourceCard));
            System.out.println("main.java.Test.Test passed!");
        }catch (RuntimeException e){
            System.out.println(e.getMessage());
        }

    }

    @Test
    void getCard() {
        System.out.println("\ngetCard test:");
        Assertions.assertEquals(playableResource12, playableGrid.getCard(resourcePlacement12));
        System.out.println("In position "+ resourcePlacement12.toString()+ " there is: "+ playableGrid.getCard(resourcePlacement12).getPlayingCard().toString());
    }

    @Test
    void getOrigin() {
        System.out.println("\ngetOrigin test:");
        PlacementCard o = new PlacementCard(0,0);
        Assertions.assertEquals(starterCard, playableGrid.getCard(o).getPlayingCard());
        System.out.println("In position "+ o.toString()+ " there is: "+ playableGrid.getCard(o).getPlayingCard().toString());
    }

    @Test
    void getGrid() {
        PlayableCard[][] gridCopy = playableGrid.getGrid();
    }

    @Test
    void setOrigin() {
        playableGrid.setOrigin(playableStarter);
        Assertions.assertEquals(playableStarter, playableGrid.getOrigin());
    }

    @Test
    void getSubGridOfCards() {
        System.out.println("\ngetSubGridOfCards test:");
        for(PlayableCard p : playableGrid.getSubGridOfCards(resourcePlacement11)){
            if(p != null){
                System.out.println(p.toString());
            }else{System.out.println("null");}
        }
    }

    @Test
    void collectPointsOfAObjectiveCard() {
        System.out.println("\ncollectPointsOfAObjectiveCard test: ");
        int diagPoints = 2;
        int Lpoints = 3;
        //playableGrid.showCards();
        //System.out.println(diagMush.toString());

        Assertions.assertEquals(diagPoints, playableGrid.collectPointsOfAObjectiveCard(diagMush));
        System.out.println("Obtained from diagonal mushroom: "+playableGrid.collectPointsOfAObjectiveCard(diagMush));

        //System.out.println(diagPlant.toString());
        Assertions.assertEquals(diagPoints, playableGrid.collectPointsOfAObjectiveCard(diagPlant));
        System.out.println("Obtained from diagonal plant: "+playableGrid.collectPointsOfAObjectiveCard(diagPlant));
        Assertions.assertEquals(Lpoints, playableGrid.collectPointsOfAObjectiveCard(LMush));
        System.out.println("Obtained from L mushroom: "+playableGrid.collectPointsOfAObjectiveCard(LMush));
    }

}