package org.chat.server.util;
import org.chat.model.Room;
import java.util.List;

public class ResponseHelper {
    public static String buildRoomListResponse(
            List<Room> publicUserRooms,
            List<String> privateRoomsWithOtherUserNames,
            List<Room> availablePublicRooms
    ) {
        StringBuilder response = new StringBuilder();

        response.append("=== Suas Salas ===\n");
        appendPublicUserRooms(response, publicUserRooms);
        appendPrivateRooms(response, privateRoomsWithOtherUserNames);

        response.append("\n=== Salas Públicas Disponíveis ===\n");
        appendAvailablePublicRooms(response, availablePublicRooms);

        return response.toString();
    }

    private static void appendPublicUserRooms(StringBuilder sb, List<Room> publicUserRooms) {
        sb.append("\n--- Salas Públicas ---\n");
        if (publicUserRooms.isEmpty()) {
            sb.append("Nenhuma sala pública participando\n");
            return;
        }
        publicUserRooms.forEach(room ->
                sb.append("• ").append(room.getName()).append("\n")
        );
    }

    private static void appendPrivateRooms(StringBuilder sb, List<String> privateRooms) {
        sb.append("\n--- Salas Privadas ---\n");
        if (privateRooms.isEmpty()) {
            sb.append("Nenhuma sala privada\n");
            return;
        }
        privateRooms.forEach(username ->
                sb.append("• @").append(username).append("\n")
        );
    }

    private static void appendAvailablePublicRooms(StringBuilder sb, List<Room> availablePublicRooms) {
        if (availablePublicRooms.isEmpty()) {
            sb.append("Nenhuma sala pública disponível\n");
            return;
        }
        availablePublicRooms.forEach(room ->
                sb.append("• ").append(room.getName()).append("\n")
        );
    }
}