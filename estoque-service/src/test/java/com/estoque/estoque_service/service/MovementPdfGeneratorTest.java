package com.estoque.estoque_service.service;


import com.estoque.estoque_service.dto.MovementReportRow;
import com.estoque.estoque_service.enums.MovementType;
import com.estoque.estoque_service.report.MovementPdfGenerator;
import org.junit.jupiter.api.Test;
import org.openpdf.text.pdf.PdfReader;
import org.openpdf.text.pdf.parser.PdfTextExtractor;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class MovementPdfGeneratorTest {

    private final MovementPdfGenerator generator = new MovementPdfGenerator();

    @Test
    void shouldGenerateValidPdfWithEmptyList() throws IOException {
        byte[] pdf = generator.generate(List.of(), "sem filtros");

        Files.write(Path.of("target/relatorio-vazio.pdf"), pdf);

        assertEquals("%PDF", new String(pdf, 0, 4));
        assertTrue(pdf.length > 0);
    }

    @Test
    void shouldGeneratePdfWithMovements() throws IOException {
        LocalDateTime now = LocalDateTime.now();

        List<MovementReportRow> movements = List.of(
                new MovementReportRow(now, "Caneta azul", MovementType.ENTRY, 100, "Admin"),
                new MovementReportRow(now.plusMinutes(5), "Caderno", MovementType.EXIT, 50, "Maria"),
                new MovementReportRow(now.plusHours(1), "Lápis preto", MovementType.ENTRY, 25, "João")
        );

        byte[] pdf = generator.generate(movements, "Todos os produtos");

        Files.write(Path.of("target/relatorio-com-dados.pdf"), pdf);

        assertEquals("%PDF", new String(pdf, 0, 4));
        assertTrue(pdf.length > 0);
        PdfReader reader = new PdfReader(pdf);
        String text = new PdfTextExtractor(reader).getTextFromPage(1);
        assertTrue(text.contains("Caneta azul"));
        assertTrue(text.contains("Admin"));
        assertTrue(text.contains("Caderno"));
        assertTrue(text.contains("Maria"));
    }

    @Test
    void shouldGeneratePdfWithOnlyEntries() throws IOException {
        List<MovementReportRow> movements = List.of(
                new MovementReportRow(LocalDateTime.now(), "Café", MovementType.ENTRY, 10, "Admin"),
                new MovementReportRow(LocalDateTime.now(), "Açúcar", MovementType.ENTRY, 20, "Admin")
        );

        byte[] pdf = generator.generate(movements, "Apenas entradas");

        Files.write(Path.of("target/relatorio-entradas.pdf"), pdf);

        assertEquals("%PDF", new String(pdf, 0, 4));
    }



    @Test
    void shouldGeneratePdfWithOnlyExits() throws IOException {
        List<MovementReportRow> movements = List.of(
                new MovementReportRow(LocalDateTime.now(), "Caneta vermelha", MovementType.EXIT, 5, "Admin"),
                new MovementReportRow(LocalDateTime.now(), "Borracha", MovementType.EXIT, 15, "Admin")
        );

        byte[] pdf = generator.generate(movements, "Apenas saídas");

        Files.write(Path.of("target/relatorio-saidas.pdf"), pdf);

        assertEquals("%PDF", new String(pdf, 0, 4));
    }

    @Test
    void shouldThrowExceptionWhenGenerationFails() {
        assertThrows(IllegalStateException.class, () -> {
            generator.generate(null, "filtros");
        });
    }

    @Test
    void shouldGenerateMultiplePagesWhenThereAreManyMovements() throws IOException {
        List<MovementReportRow> movements = new ArrayList<>();
        for (int i = 0; i < 120; i++) {
            movements.add(new MovementReportRow(
                    LocalDateTime.now().plusMinutes(i),
                    "Produto " + i,
                    i % 3 == 0 ? MovementType.EXIT : MovementType.ENTRY,
                    i + 1,
                    "Usuário " + i));
        }

        byte[] pdf = generator.generate(movements, "Muitas movimentações");

        Files.write(Path.of("target/relatorio-varias-paginas.pdf"), pdf);

        PdfReader reader = new PdfReader(pdf);
        assertTrue(reader.getNumberOfPages() > 1);
    }
}
