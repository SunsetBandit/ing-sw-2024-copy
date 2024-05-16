package main.java.Test;

import main.java.Exceptions.GoldCostException;
import main.java.server.model.card.GoldCard;
import main.java.server.model.card.Item;
import main.java.server.model.card.ResourceCard;
import main.java.server.model.card.StarterCard;
import main.java.server.model.game.managecards.Deck;
import main.java.server.model.game.managecards.DeckFromJSON;
import main.java.server.model.player.playarea.PlacementCard;
import main.java.server.model.player.playarea.PlayableCard;
import main.java.server.model.player.playarea.PlayerArea;
import main.java.server.model.player.playarea.Verifier;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class VerifierTest {
    Verifier verifier = new Verifier();
    PlayerArea playerArea = new PlayerArea(50, 50);
    Deck resourceDeck = new DeckFromJSON<>("main/resources/json/resource.json");
    Deck starterDeck = new DeckFromJSON<>("main/resources/json/starter.json");
    Deck goldDeck = new DeckFromJSON<>("main/resources/json/gold.json");

    StarterCard starterCard = (StarterCard) starterDeck.draw(0);
    ResourceCard rc1 = (ResourceCard) resourceDeck.draw(0);
    GoldCard gc1 = (GoldCard) goldDeck.draw(0);
    GoldCard gc2 = (GoldCard) goldDeck.draw(9);

    PlacementCard starterPlacement = new PlacementCard(24,24);
    PlacementCard placement1 = new PlacementCard(0,0);
    PlacementCard forbiddenPlacement = new PlacementCard(1,2);
    PlacementCard placement2 = new PlacementCard(2,0);
    PlacementCard placement3 = new PlacementCard(2,2);

    PlayableCard starterPlayableCard = new PlayableCard(starterCard, starterPlacement);
    PlayableCard resourcePlayableCard = new PlayableCard(rc1, placement1);
    PlayableCard notPlayableCard = new PlayableCard(rc1, placement2);
    PlayableCard goldPlayableCard = new PlayableCard(gc1, placement3);
    PlayableCard goldPlayableCard2 = new PlayableCard(gc2, placement3);


    @BeforeEach
    void setUp() {
        System.out.println("Start setup...");
        System.out.println("Setting origin...");
        playerArea.placeStarterCard(starterPlayableCard);
        System.out.println("Origin set.");
        System.out.println("End setup.");

    }


    @Test
    void isAForbiddenPlace() {
        System.out.println("\nisAForbiddenPlace test: ");
        Assertions.assertEquals(false, verifier.isAForbiddenPlace(starterPlacement, placement1));
        System.out.println(placement1.toString()+ " is a valid placement.");
        Assertions.assertEquals(true, verifier.isAForbiddenPlace(starterPlacement, forbiddenPlacement));
        System.out.println(forbiddenPlacement.toString()+ " is a forbidden placement.");
    }

    @Test
    void isEnableToPlaceACard() throws GoldCostException {
        System.out.println("\nisEnableToPlaceACard test: ");

        Assertions.assertEquals(true, verifier.isEnableToPlaceACard(playerArea.getGridOfCards(), resourcePlayableCard ));
        System.out.println("Resource card is placeable in "+resourcePlayableCard.getPlacement().toString());
        playerArea.placeCard(resourcePlayableCard);


        Assertions.assertEquals(false, verifier.isEnableToPlaceACard(playerArea.getGridOfCards(), notPlayableCard ));
        System.out.println("Resource card is not placeable in "+notPlayableCard.getPlacement().toString()+": blocked corner");
        Assertions.assertEquals(false, verifier.isEnableToPlaceACard(playerArea.getGridOfCards(), goldPlayableCard ));
        System.out.println("Gold card is not placeable in "+notPlayableCard.getPlacement().toString()+": not enough resources");

        for(int i=0; i<5; i++){playerArea.getGridOfCards().incrementCounterItem(Item.MUSHROOM);}
        Assertions.assertEquals(true, verifier.isEnableToPlaceACard(playerArea.getGridOfCards(), goldPlayableCard2 ));
        System.out.println("Gold card is placeable in "+goldPlayableCard2.getPlacement().toString()+": enough resources");
    }

    @Test
    void isSatisfiesTheCostOfTheGoldCard() throws GoldCostException {
        System.out.println("\nisSatisfiesTheCostOfTheGoldCard test: ");
        for(int i=0; i<5; i++){playerArea.getGridOfCards().incrementCounterItem(Item.MUSHROOM);}
        System.out.println("MUSHROOM: "+playerArea.getGridOfCards().getCounterItem(Item.MUSHROOM));
        Assertions.assertEquals(true, verifier.isSatisfiesTheCostOfTheGoldCard(playerArea.getGridOfCards(), gc2 ));

    }

}