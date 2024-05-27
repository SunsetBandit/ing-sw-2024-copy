package main.java.messages;

import java.io.Serial;

public class JoinGameMessage extends NetMessage {
    @Serial
    private static final long serialVersionUID = -7532758106393537051L;

    /**
     * Constructor of a JoinGameMessage
     */
    public JoinGameMessage() {
        super(MessageType.JOIN_GAME);
    }

}