package org.chat.server;

public enum Command {
    REGISTER,
    LOGIN,
    UPDATE_USER,
    CREATE_ROOM,
    JOIN_ROOM,
    JOIN_PRIVATE_ROOM,
    SEND_MESSAGE,
    BACK_LOBBY,
    LIST_ROOMS,
    DELETE_ROOM,
    LOGOUT,
    DELETE_USER,
    UNKNOWN;

    public static Command parse(String input) {
        try {
            return valueOf(input.toUpperCase());
        } catch (IllegalArgumentException e) {
            return UNKNOWN;
        }
    }
}