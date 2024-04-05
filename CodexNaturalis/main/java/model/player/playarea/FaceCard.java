package main.java.model.player.playarea;

public enum FaceCard {
    FACEUP("The card is faceup."),
    FACEDOWN("The card is facedown.");
    private final String meaning;
    FaceCard(String meaning){
        this.meaning = meaning;
    }
}
