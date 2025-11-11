package com.example.LibrosCatalogo.util;

import java.util.UUID;

/**
 * Utilidad para convertir Long IDs a String UUIDs
 * Para compatibilidad con app Android
 */
public class UuidConverter {
    
    /**
     * Convierte un Long ID a String UUID
     * Nota: En producción, esto debería usar UUID reales desde la base de datos
     * Por ahora, generamos un UUID determinístico basado en el ID
     */
    public static String longToUuidString(Long id) {
        if (id == null) {
            return null;
        }
        // Generar UUID determinístico basado en el ID
        // En producción, deberías tener UUIDs reales en la BD
        return UUID.nameUUIDFromBytes(("libro-" + id).getBytes()).toString();
    }
    
    /**
     * Convierte un String UUID a Long ID (para requests)
     * Nota: Esto es temporal hasta que la BD use UUIDs reales
     */
    public static Long uuidStringToLong(String uuid) {
        if (uuid == null || uuid.isEmpty()) {
            return null;
        }
        // Por ahora, extraer el ID del UUID si es posible
        // En producción, hacer lookup en BD por UUID
        try {
            // Intentar parsear como Long directamente (compatibilidad temporal)
            return Long.parseLong(uuid);
        } catch (NumberFormatException e) {
            // Si es UUID real, necesitarías hacer lookup en BD
            // Por ahora, retornar null y manejar error
            return null;
        }
    }
}

