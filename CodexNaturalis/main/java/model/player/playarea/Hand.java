package main.java.model.player.playarea;

import main.java.model.card.Card;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class Hand<T> {
    /**
     * The hand of card of the player.
     */
    private ArrayList<T> cards;
    Hand(){
        this.cards = new ArrayList<T>();
    }

    public boolean putCard(T card){
        return this.cards.add(card);
    }

    public boolean getCard(T card){
        return this.cards.remove(card);
    }
    public List<T> getCards() {
        return Collections.unmodifiableList(new ArrayList<>(cards));
    }

















    private boolean enabledPlacementScenarios;
    private PlacementScenarios scenariosOfPlacement = null;

    Hand(boolean enablePlacementScenarios){
        this.enabledPlacementScenarios = enablePlacementScenarios;
        if(this.enabledPlacementScenarios) {
            this.scenariosOfPlacement = new PlacementScenarios();
        }
    }

    /**
     * To implement for having the opportunity
     * to choose which placement of every possible placements
     */
    private class PlacementScenarios{
        private Map<PlayableCard,ArrayList<PlacementCard>> placementExpected;
    }

}
