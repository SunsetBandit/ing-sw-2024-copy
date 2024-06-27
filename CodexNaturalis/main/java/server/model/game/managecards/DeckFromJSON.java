package main.java.server.model.game.managecards;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import main.java.Exceptions.DeckIsFinishedException;
import main.java.server.model.card.*;

import java.io.File;
import java.io.IOException;
import java.io.Serializable;
import java.lang.reflect.ParameterizedType;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;

/**
 * The class DeckFromJSON extends the class Deck and creates a Deck from the JSON file
 * */

public class DeckFromJSON<T> extends Deck implements Serializable {

    /**
     * Creates a deck from the JSON card database.
     * @param fileJSONtoInitializeDeck file json to initialize the deck
     * */

    public DeckFromJSON(String fileJSONtoInitializeDeck) {
        ObjectMapper mapper = new ObjectMapper();
        try {
            JsonNode jsonNodeRoot = mapper.readTree(readFileAsString(fileJSONtoInitializeDeck));
            JsonNode jsonNodeCards = jsonNodeRoot.get("cards");
            JsonNode jsonNodeTypeCards = jsonNodeRoot.get("type");
            if (!jsonNodeCards.isEmpty()) {
                if (jsonNodeCards.isArray()) {
                    cards = new ArrayList<>();
                    for (JsonNode node : jsonNodeCards) {
                        switch (jsonNodeTypeCards.asText()) {
                            case "resource" -> {
                                ResourceCard card = mapper.treeToValue(node, ResourceCard.class);
                                cards.add(card);
                            }
                            case "gold" -> {
                                GoldCard card = mapper.treeToValue(node, GoldCard.class);
                                cards.add(card);
                            }
                            case "starter" -> {
                                StarterCard card = mapper.treeToValue(node, StarterCard.class);
                                cards.add(card);
                            }
                            case "objective" -> {
                                ObjectiveCard card = mapper.treeToValue(node, ObjectiveCard.class);
                                cards.add(card);
                            }
                            default ->
                                    throw new IllegalStateException("Unexpected value: " + jsonNodeTypeCards.asText());
                        }
                    }
                } else {
                    System.out.println("cards is not an array.");
                }
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Reads the file as a string
     * @param filePath the file path
     * @throws IOException
     * */
    static public String readFileAsString(String filePath) throws IOException {
        return new String(Files.readAllBytes(Paths.get(filePath)));
    }

    /**
     * A card is drawn
     * @throws DeckIsFinishedException The deck is empty
     * */
    @Override
    public T draw() throws DeckIsFinishedException {
        if (!this.isEmpty()) {
            if (indexOfTheHeadCard < cards.size()){
               indexOfTheHeadCard++;
                return (T) this.draw(indexOfTheHeadCard-1);
            }else throw new DeckIsFinishedException("There are no more cards in this deck");

        }
        return null;
    }
}
