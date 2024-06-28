package main.java.server.model.game.managecards;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import main.java.Exceptions.DeckIsFinishedException;
import main.java.server.model.card.*;

import java.io.IOException;
import java.io.InputStream;
import java.io.Serializable;
import java.util.ArrayList;

public class DeckFromJSON<T> extends Deck implements Serializable {

    public DeckFromJSON(String fileJSONtoInitializeDeck) {
        ObjectMapper mapper = new ObjectMapper();
        try {
            InputStream inputStream = getClass().getClassLoader().getResourceAsStream(fileJSONtoInitializeDeck);
            if (inputStream == null) {
                throw new IOException("Resource " + fileJSONtoInitializeDeck + " not found");
            }
            JsonNode jsonNodeRoot = mapper.readTree(inputStream);
            JsonNode jsonNodeCards = jsonNodeRoot.get("cards");
            JsonNode jsonNodeTypeCards = jsonNodeRoot.get("type");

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
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public T draw() throws DeckIsFinishedException {
        if (!this.isEmpty()) {
            if (indexOfTheHeadCard < cards.size()) {
                indexOfTheHeadCard++;
                return (T) this.draw(indexOfTheHeadCard - 1);
            } else {
                throw new DeckIsFinishedException("There are no more cards in this deck");
            }
        }
        return null;
    }
}