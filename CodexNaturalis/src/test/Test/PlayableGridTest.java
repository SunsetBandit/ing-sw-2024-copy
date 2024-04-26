import main.java.model.card.GoldCard;
import main.java.model.card.Item;
import main.java.model.card.ResourceCard;
import main.java.model.card.StarterCard;
import main.java.model.game.managecards.Deck;
import main.java.model.game.managecards.DeckFromJSON;
import main.java.model.player.playarea.PlacementCard;
import main.java.model.player.playarea.PlayableCard;
import main.java.model.player.playarea.PlayableGrid;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PlayableGridTest {

    Deck goldDeck = new DeckFromJSON<>("main/resources/json/gold.json");
    Deck starterDeck = new DeckFromJSON<>("main/resources/json/starter.json");
    Deck resourceDeck = new DeckFromJSON<>("main/resources/json/resource.json");

    PlayableGrid playableGrid;

    GoldCard quillGoldCard = (GoldCard) goldDeck.draw(0);
    GoldCard emptyGoldCard = (GoldCard) goldDeck.draw(39);
    StarterCard starterCard = (StarterCard) starterDeck.draw(0);
    ResourceCard onePointResourceCard = (ResourceCard) resourceDeck.draw(39);
    ResourceCard firstResourceCard = (ResourceCard) resourceDeck.draw(0);
    ResourceCard secondResourceCard = (ResourceCard) resourceDeck.draw(1);

    PlacementCard starterPlacement = new PlacementCard(10,10);
    PlacementCard resourcePlacement1 = new PlacementCard(11,11);
    PlacementCard resourcePlacement2 = new PlacementCard(9,9);
    PlacementCard resourcePlacement3 = new PlacementCard(9, 11);

    PlayableCard playableStarter = new PlayableCard(starterCard,starterPlacement);
    PlayableCard playableResource1 = new PlayableCard(onePointResourceCard,resourcePlacement1);
    PlayableCard playableResource2 = new PlayableCard(firstResourceCard,resourcePlacement2);
    PlayableCard playableResource3 = new PlayableCard(secondResourceCard, resourcePlacement3);

    int expectedPoints = 5;
    Item item = Item.QUILL;



    @BeforeEach
    void setUp() {
        System.out.println("Start setup...");
        playableGrid=new PlayableGrid(50,50);

        System.out.println("Setting origin...");
        playableGrid.setOrigin(playableStarter);
        System.out.println("Origin set.");

        playableGrid.putCard(playableStarter);
        //playableGrid.putCard(playableResource1);
        playableGrid.putCard(playableResource2);
        //playableGrid.putCard(playableResource3);

        //System.out.println(quillGoldCard.toString());
        //System.out.println(emptyGoldCard.toString());
        //System.out.println(starterCard.toString());
        //System.out.println(onePointResourceCard.toString());

        for(int i=0; i<5; i++){playableGrid.incrementCounterItem(item);}
        System.out.println("End setup.");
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
            System.out.println("Test passed!");
        }catch (RuntimeException e){
            System.out.println(e.getMessage());
        }

    }

    @Test
    void getCard() {
        System.out.println("\ngetCard test:");
        Assertions.assertEquals(playableStarter, playableGrid.getCard(starterPlacement));
        System.out.println("In position "+ starterPlacement.toString()+ " there is: "+ playableGrid.getCard(starterPlacement).getCard().toString());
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
        for(PlayableCard p : playableGrid.getSubGridOfCards(starterPlacement)){
            if(p != null){
                System.out.println(p.toString());
            }else{System.out.println("null");}
        }
    }

    @Test
    void collectPointsOfAObjectiveCard() {
    }

    @Test
    void printCounterOfItems() {
    }

    @Test
    void showGrid() {
    }

    @Test
    void getCounterItem() {
    }

    @Test
    void getWidth() {
    }

    @Test
    void getHeight() {
    }

    @Test
    void getOrigin() {
    }
}