package com.example.gestion.de.informes.util;

import com.example.gestion.de.informes.dto.SolicitudInformeDTO;
import com.example.gestion.de.informes.entity.Informe;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.io.FileOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.format.DateTimeFormatter;

@Component
@RequiredArgsConstructor
@Slf4j
public class GeneradorReportes {

    @Value("${app.reports.directory}")
    private String directorioReportes;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public void generarReportePrestamos(Informe informe, SolicitudInformeDTO solicitud) throws Exception {
        String nombreArchivo = generarNombreArchivo(informe, solicitud.getFormato());
        Path rutaCompleta = Paths.get(directorioReportes, nombreArchivo);

        Files.createDirectories(Paths.get(directorioReportes));

        switch (solicitud.getFormato().toUpperCase()) {
            case "EXCEL":
                generarExcelPrestamos(rutaCompleta.toString(), solicitud);
                break;
            case "PDF":
                generarPDFPrestamos(rutaCompleta.toString(), solicitud);
                break;
            case "CSV":
                generarCSVPrestamos(rutaCompleta.toString(), solicitud);
                break;
            default:
                throw new IllegalArgumentException("Formato no soportado: " + solicitud.getFormato());
        }

        informe.setRutaArchivo(rutaCompleta.toString());
    }

    public void generarReporteUsuarios(Informe informe, SolicitudInformeDTO solicitud) throws Exception {
        String nombreArchivo = generarNombreArchivo(informe, solicitud.getFormato());
        Path rutaCompleta = Paths.get(directorioReportes, nombreArchivo);

        Files.createDirectories(Paths.get(directorioReportes));

        switch (solicitud.getFormato().toUpperCase()) {
            case "EXCEL":
                generarExcelUsuarios(rutaCompleta.toString(), solicitud);
                break;
            case "PDF":
                generarPDFUsuarios(rutaCompleta.toString(), solicitud);
                break;
            case "CSV":
                generarCSVUsuarios(rutaCompleta.toString(), solicitud);
                break;
            default:
                throw new IllegalArgumentException("Formato no soportado: " + solicitud.getFormato());
        }

        informe.setRutaArchivo(rutaCompleta.toString());
    }

    public void generarReporteInventario(Informe informe, SolicitudInformeDTO solicitud) throws Exception {
        String nombreArchivo = generarNombreArchivo(informe, solicitud.getFormato());
        Path rutaCompleta = Paths.get(directorioReportes, nombreArchivo);

        Files.createDirectories(Paths.get(directorioReportes));

        switch (solicitud.getFormato().toUpperCase()) {
            case "EXCEL":
                generarExcelInventario(rutaCompleta.toString(), solicitud);
                break;
            case "PDF":
                generarPDFInventario(rutaCompleta.toString(), solicitud);
                break;
            case "CSV":
                generarCSVInventario(rutaCompleta.toString(), solicitud);
                break;
            default:
                throw new IllegalArgumentException("Formato no soportado: " + solicitud.getFormato());
        }

        informe.setRutaArchivo(rutaCompleta.toString());
    }

    public void generarReporteEstadisticas(Informe informe, SolicitudInformeDTO solicitud) throws Exception {
        String nombreArchivo = generarNombreArchivo(informe, solicitud.getFormato());
        Path rutaCompleta = Paths.get(directorioReportes, nombreArchivo);

        Files.createDirectories(Paths.get(directorioReportes));

        switch (solicitud.getFormato().toUpperCase()) {
            case "EXCEL":
                generarExcelEstadisticas(rutaCompleta.toString(), solicitud);
                break;
            case "PDF":
                generarPDFEstadisticas(rutaCompleta.toString(), solicitud);
                break;
            case "CSV":
                generarCSVEstadisticas(rutaCompleta.toString(), solicitud);
                break;
            default:
                throw new IllegalArgumentException("Formato no soportado: " + solicitud.getFormato());
        }

        informe.setRutaArchivo(rutaCompleta.toString());
    }

    private String generarNombreArchivo(Informe informe, String formato) {
        String timestamp = java.time.LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        return String.format("%s_%s_%s.%s", 
            informe.getTipo().toLowerCase(), 
            informe.getUsuarioSolicitante(),
            timestamp,
            formato.toLowerCase());
    }

    private void generarExcelPrestamos(String archivo, SolicitudInformeDTO solicitud) throws Exception {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Préstamos");

            // Estilo para encabezados
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);

            // Encabezados
            Row headerRow = sheet.createRow(0);
            String[] headers = {"ID", "Usuario", "Libro", "Fecha Préstamo", "Fecha Devolución", "Estado", "Días Retraso"};
            
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            // Datos de ejemplo (en producción, estos vendrían de la base de datos)
            Object[][] datos = {
                {1, "Juan Pérez", "Cien Años de Soledad", "2024-01-15", "2024-01-30", "DEVUELTO", 0},
                {2, "María García", "El Quijote", "2024-01-20", "2024-02-05", "EN PRÉSTAMO", 0},
                {3, "Carlos López", "1984", "2024-01-10", "2024-01-25", "RETRASADO", 5}
            };

            int rowNum = 1;
            for (Object[] dato : datos) {
                Row row = sheet.createRow(rowNum++);
                for (int i = 0; i < dato.length; i++) {
                    row.createCell(i).setCellValue(dato[i].toString());
                }
            }

            // Autoajustar columnas
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            try (FileOutputStream outputStream = new FileOutputStream(archivo)) {
                workbook.write(outputStream);
            }
        }
        log.info("Reporte de préstamos generado: {}", archivo);
    }

    private void generarExcelUsuarios(String archivo, SolicitudInformeDTO solicitud) throws Exception {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Usuarios");

            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);

            Row headerRow = sheet.createRow(0);
            String[] headers = {"ID", "Nombre", "Email", "Tipo Usuario", "Fecha Registro", "Préstamos Activos", "Estado"};
            
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            Object[][] datos = {
                {1, "Ana Martínez", "ana@email.com", "ESTUDIANTE", "2023-05-15", 2, "ACTIVO"},
                {2, "Pedro Rodríguez", "pedro@email.com", "PROFESOR", "2023-03-20", 1, "ACTIVO"},
                {3, "Laura Sánchez", "laura@email.com", "ESTUDIANTE", "2024-01-10", 0, "SUSPENDIDO"}
            };

            int rowNum = 1;
            for (Object[] dato : datos) {
                Row row = sheet.createRow(rowNum++);
                for (int i = 0; i < dato.length; i++) {
                    row.createCell(i).setCellValue(dato[i].toString());
                }
            }

            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            try (FileOutputStream outputStream = new FileOutputStream(archivo)) {
                workbook.write(outputStream);
            }
        }
        log.info("Reporte de usuarios generado: {}", archivo);
    }

    private void generarExcelInventario(String archivo, SolicitudInformeDTO solicitud) throws Exception {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Inventario");

            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);

            Row headerRow = sheet.createRow(0);
            String[] headers = {"ID", "Título", "Autor", "Categoría", "ISBN", "Ejemplares", "Disponibles", "Prestados"};
            
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            Object[][] datos = {
                {1, "Cien Años de Soledad", "Gabriel García Márquez", "Novela", "978-8437604947", 5, 3, 2},
                {2, "El Quijote", "Miguel de Cervantes", "Clásico", "978-8424113496", 3, 2, 1},
                {3, "1984", "George Orwell", "Ciencia Ficción", "978-8499890944", 4, 4, 0}
            };

            int rowNum = 1;
            for (Object[] dato : datos) {
                Row row = sheet.createRow(rowNum++);
                for (int i = 0; i < dato.length; i++) {
                    row.createCell(i).setCellValue(dato[i].toString());
                }
            }

            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            try (FileOutputStream outputStream = new FileOutputStream(archivo)) {
                workbook.write(outputStream);
            }
        }
        log.info("Reporte de inventario generado: {}", archivo);
    }

    private void generarExcelEstadisticas(String archivo, SolicitudInformeDTO solicitud) throws Exception {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Estadísticas");

            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);

            Row headerRow = sheet.createRow(0);
            String[] headers = {"Categoría", "Total", "Activos", "Completados", "Promedio Días"};
            
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            Object[][] datos = {
                {"Préstamos Enero", 150, 25, 125, 15},
                {"Préstamos Febrero", 180, 30, 150, 14},
                {"Usuarios Activos", 85, 85, 0, 0},
                {"Libros Prestados", 55, 55, 0, 0}
            };

            int rowNum = 1;
            for (Object[] dato : datos) {
                Row row = sheet.createRow(rowNum++);
                for (int i = 0; i < dato.length; i++) {
                    if (dato[i] instanceof Number) {
                        row.createCell(i).setCellValue(((Number) dato[i]).doubleValue());
                    } else {
                        row.createCell(i).setCellValue(dato[i].toString());
                    }
                }
            }

            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            try (FileOutputStream outputStream = new FileOutputStream(archivo)) {
                workbook.write(outputStream);
            }
        }
        log.info("Reporte estadístico generado: {}", archivo);
    }

    private void generarPDFPrestamos(String archivo, SolicitudInformeDTO solicitud) throws Exception {
        // Implementación básica de PDF - en producción usarías iText
        String contenido = "REPORTE DE PRÉSTAMOS\n\n" +
                          "Período: " + solicitud.getFechaInicio() + " a " + solicitud.getFechaFin() + "\n" +
                          "Formato: PDF\n\n" +
                          "Este es un reporte de ejemplo en formato PDF.\n" +
                          "En una implementación real, se generaría un PDF con iText.";
        
        Files.write(Paths.get(archivo), contenido.getBytes());
        log.info("PDF de préstamos generado: {}", archivo);
    }

    private void generarPDFUsuarios(String archivo, SolicitudInformeDTO solicitud) throws Exception {
        String contenido = "REPORTE DE USUARIOS\n\n" +
                          "Formato: PDF\n\n" +
                          "Lista de usuarios del sistema.\n" +
                          "En una implementación real, se generaría un PDF con iText.";
        
        Files.write(Paths.get(archivo), contenido.getBytes());
        log.info("PDF de usuarios generado: {}", archivo);
    }

    private void generarPDFInventario(String archivo, SolicitudInformeDTO solicitud) throws Exception {
        String contenido = "REPORTE DE INVENTARIO\n\n" +
                          "Formato: PDF\n\n" +
                          "Inventario actual de la biblioteca.\n" +
                          "En una implementación real, se generaría un PDF con iText.";
        
        Files.write(Paths.get(archivo), contenido.getBytes());
        log.info("PDF de inventario generado: {}", archivo);
    }

    private void generarPDFEstadisticas(String archivo, SolicitudInformeDTO solicitud) throws Exception {
        String contenido = "REPORTE ESTADÍSTICO\n\n" +
                          "Formato: PDF\n\n" +
                          "Estadísticas del sistema.\n" +
                          "En una implementación real, se generaría un PDF con iText.";
        
        Files.write(Paths.get(archivo), contenido.getBytes());
        log.info("PDF estadístico generado: {}", archivo);
    }

    private void generarCSVPrestamos(String archivo, SolicitudInformeDTO solicitud) throws Exception {
        String csvContent = "ID,Usuario,Libro,Fecha Préstamo,Fecha Devolución,Estado,Días Retraso\n" +
                           "1,Juan Pérez,Cien Años de Soledad,2024-01-15,2024-01-30,DEVUELTO,0\n" +
                           "2,María García,El Quijote,2024-01-20,2024-02-05,EN PRÉSTAMO,0\n" +
                           "3,Carlos López,1984,2024-01-10,2024-01-25,RETRASADO,5\n";
        
        Files.write(Paths.get(archivo), csvContent.getBytes());
        log.info("CSV de préstamos generado: {}", archivo);
    }

    private void generarCSVUsuarios(String archivo, SolicitudInformeDTO solicitud) throws Exception {
        String csvContent = "ID,Nombre,Email,Tipo Usuario,Fecha Registro,Préstamos Activos,Estado\n" +
                           "1,Ana Martínez,ana@email.com,ESTUDIANTE,2023-05-15,2,ACTIVO\n" +
                           "2,Pedro Rodríguez,pedro@email.com,PROFESOR,2023-03-20,1,ACTIVO\n" +
                           "3,Laura Sánchez,laura@email.com,ESTUDIANTE,2024-01-10,0,SUSPENDIDO\n";
        
        Files.write(Paths.get(archivo), csvContent.getBytes());
        log.info("CSV de usuarios generado: {}", archivo);
    }

    private void generarCSVInventario(String archivo, SolicitudInformeDTO solicitud) throws Exception {
        String csvContent = "ID,Título,Autor,Categoría,ISBN,Ejemplares,Disponibles,Prestados\n" +
                           "1,Cien Años de Soledad,Gabriel García Márquez,Novela,978-8437604947,5,3,2\n" +
                           "2,El Quijote,Miguel de Cervantes,Clásico,978-8424113496,3,2,1\n" +
                           "3,1984,George Orwell,Ciencia Ficción,978-8499890944,4,4,0\n";
        
        Files.write(Paths.get(archivo), csvContent.getBytes());
        log.info("CSV de inventario generado: {}", archivo);
    }

    private void generarCSVEstadisticas(String archivo, SolicitudInformeDTO solicitud) throws Exception {
        String csvContent = "Categoría,Total,Activos,Completados,Promedio Días\n" +
                           "Préstamos Enero,150,25,125,15\n" +
                           "Préstamos Febrero,180,30,150,14\n" +
                           "Usuarios Activos,85,85,0,0\n" +
                           "Libros Prestados,55,55,0,0\n";
        
        Files.write(Paths.get(archivo), csvContent.getBytes());
        log.info("CSV estadístico generado: {}", archivo);
    }
}