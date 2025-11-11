package com.example.Gestion.de.prestamos.util;

import java.util.UUID;

/**
 * Utilidad para convertir Long IDs a String UUIDs
 * Para compatibilidad con app Android
 */
public class UuidConverter {
    
    public static String longToUuidString(Long id) {
        if (id == null) {
            return null;
        }
        return UUID.nameUUIDFromBytes(("prestamo-" + id).getBytes()).toString();
    }
    
    public static Long uuidStringToLong(String uuid) {
        if (uuid == null || uuid.isEmpty()) {
            return null;
        }
        try {
            return Long.parseLong(uuid);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}

