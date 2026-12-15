package com.estoque.estoque_service.report;

import com.estoque.estoque_service.dto.MovementReportRow;
import com.estoque.estoque_service.dto.StockMovementResponseDto;
import com.estoque.estoque_service.enums.MovementType;
import org.openpdf.text.Chunk;
import org.openpdf.text.Document;
import org.openpdf.text.Element;
import org.openpdf.text.Font;
import org.openpdf.text.FontFactory;
import org.openpdf.text.PageSize;
import org.openpdf.text.Paragraph;
import org.openpdf.text.Phrase;
import org.openpdf.text.Rectangle;
import org.openpdf.text.pdf.ColumnText;
import org.openpdf.text.pdf.PdfContentByte;
import org.openpdf.text.pdf.PdfPCell;
import org.openpdf.text.pdf.PdfPTable;
import org.openpdf.text.pdf.PdfPageEventHelper;
import org.openpdf.text.pdf.PdfWriter;
import org.springframework.stereotype.Component;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Component
public class MovementPdfGenerator {

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private static final Color DARK_BLUE = new Color(12, 68, 124);
    private static final Color LIGHT_BLUE = new Color(230, 241, 251);
    private static final Color GREEN_BG = new Color(234, 243, 222);
    private static final Color GREEN_TEXT = new Color(39, 80, 10);
    private static final Color RED_BG = new Color(252, 235, 235);
    private static final Color RED_TEXT = new Color(121, 31, 31);
    private static final Color GRAY_TEXT = new Color(94, 94, 94);
    private static final Color LINE = new Color(209, 209, 209);

    public byte[] generate(List<MovementReportRow> movements, String filters) {
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            org.openpdf.text.Document document = new Document(PageSize.A4.rotate(), 36, 36, 36, 50);
            PdfWriter writer = PdfWriter.getInstance(document, out);
            writer.setPageEvent(new FooterEvent());
            document.open();

            document.add(buildHeader());
            document.add(buildFilters(filters));
            document.add(buildSummary(movements));
            document.add(buildTable(movements));

            document.close();
            return out.toByteArray();
        } catch (Exception ex) {
            throw new IllegalStateException("Could not generate PDF report", ex);
        }
    }

    private PdfPTable buildHeader() {
        PdfPTable table = new PdfPTable(new float[]{3, 1});
        table.setWidthPercentage(100);
        table.addCell(cell("Relatório de movimentações",
                font(FontFactory.HELVETICA_BOLD, 16, Color.WHITE), DARK_BLUE, Element.ALIGN_LEFT, 12));
        table.addCell(cell("Gerado em " + LocalDateTime.now().format(DATE_FORMAT),
                font(FontFactory.HELVETICA, 9, Color.WHITE), DARK_BLUE, Element.ALIGN_RIGHT, 12));
        return table;
    }

    private Paragraph buildFilters(String filters) {
        Paragraph p = new Paragraph(filters, font(FontFactory.HELVETICA, 9, GRAY_TEXT));
        p.setSpacingBefore(8);
        p.setSpacingAfter(8);
        return p;
    }

    private PdfPTable buildSummary(List<MovementReportRow> movements) {
        int entries = movements.stream()
                .filter(m -> m.type() == MovementType.ENTRY)
                .mapToInt(MovementReportRow::quantity).sum();
        int exits = movements.stream()
                .filter(m -> m.type() == MovementType.EXIT)
                .mapToInt(MovementReportRow::quantity).sum();

        PdfPTable table = new PdfPTable(3);
        table.setWidthPercentage(100);
        table.setSpacingAfter(10);
        table.addCell(summaryCell("Entradas", String.valueOf(entries),
                GREEN_BG, new Color(59, 109, 17), GREEN_TEXT));
        table.addCell(summaryCell("Saídas", String.valueOf(exits),
                RED_BG, new Color(163, 45, 45), RED_TEXT));
        table.addCell(summaryCell("Movimentações", String.valueOf(movements.size()),
                LIGHT_BLUE, new Color(24, 95, 165), DARK_BLUE));
        return table;
    }

    private PdfPTable buildTable(List<MovementReportRow> movements) {
        PdfPTable table = new PdfPTable(new float[]{2.4f, 3.2f, 1.2f, 1.1f, 3.2f});
        table.setWidthPercentage(100);
        table.setHeaderRows(1);

        Font headerFont = font(FontFactory.HELVETICA_BOLD, 9, Color.WHITE);
        table.addCell(cell("Data", headerFont, DARK_BLUE, Element.ALIGN_LEFT, 6));
        table.addCell(cell("Produto", headerFont, DARK_BLUE, Element.ALIGN_LEFT, 6));
        table.addCell(cell("Tipo", headerFont, DARK_BLUE, Element.ALIGN_CENTER, 6));
        table.addCell(cell("Qtd", headerFont, DARK_BLUE, Element.ALIGN_RIGHT, 6));
        PdfPCell userHeader = cell("ID do usuário", headerFont, DARK_BLUE, Element.ALIGN_LEFT, 6);
        userHeader.setPaddingLeft(18);
        table.addCell(userHeader);

        Font textFont = font(FontFactory.HELVETICA, 9, Color.BLACK);
        for (int i = 0; i < movements.size(); i++) {
            MovementReportRow  m = movements.get(i);
            Color rowColor = i % 2 == 1 ? LIGHT_BLUE : Color.WHITE;
            boolean entry = m.type() == MovementType.ENTRY;

            table.addCell(bodyCell(m.createdAt().format(DATE_FORMAT), textFont, rowColor, Element.ALIGN_LEFT));
            table.addCell(bodyCell(m.productName().toString(), textFont, rowColor, Element.ALIGN_LEFT));
            table.addCell(bodyCell(entry ? "Entrada" : "Saída",
                    font(FontFactory.HELVETICA_BOLD, 9, entry ? GREEN_TEXT : RED_TEXT),
                    entry ? GREEN_BG : RED_BG, Element.ALIGN_CENTER));
            table.addCell(bodyCell(String.valueOf(m.quantity()), textFont, rowColor, Element.ALIGN_RIGHT));
            PdfPCell userCell = bodyCell(m.userId(), textFont, rowColor, Element.ALIGN_LEFT);
            userCell.setPaddingLeft(18);
            table.addCell(userCell);
        }
        return table;
    }

    private PdfPCell cell(String text, Font font, Color background, int align, float padding) {
        PdfPCell c = new PdfPCell(new Phrase(text, font));
        c.setBackgroundColor(background);
        c.setHorizontalAlignment(align);
        c.setVerticalAlignment(Element.ALIGN_MIDDLE);
        c.setPadding(padding);
        c.setBorder(Rectangle.NO_BORDER);
        return c;
    }

    private PdfPCell bodyCell(String text, Font font, Color background, int align) {
        PdfPCell c = cell(text, font, background, align, 5);
        c.setBorder(Rectangle.BOTTOM);
        c.setBorderColor(LINE);
        c.setBorderWidth(0.5f);
        return c;
    }

    private PdfPCell summaryCell(String label, String value, Color background,
                                 Color labelColor, Color valueColor) {
        Paragraph p = new Paragraph();
        p.add(new Chunk(label + "\n", font(FontFactory.HELVETICA, 9, labelColor)));
        p.add(new Chunk(value, font(FontFactory.HELVETICA_BOLD, 16, valueColor)));
        PdfPCell c = new PdfPCell(p);
        c.setBackgroundColor(background);
        c.setPadding(8);
        c.setBorderColor(Color.WHITE);
        c.setBorderWidth(3);
        return c;
    }

    private static Font font(String name, float size, Color color) {
        return FontFactory.getFont(name, size, color);
    }

    private static class FooterEvent extends PdfPageEventHelper {
        @Override
        public void onEndPage(PdfWriter writer, Document document) {
            PdfContentByte cb = writer.getDirectContent();
            Font font = FontFactory.getFont(FontFactory.HELVETICA, 8, GRAY_TEXT);
            float y = document.bottom() - 18;

            cb.setColorStroke(LINE);
            cb.setLineWidth(0.5f);
            cb.moveTo(document.left(), y + 12);
            cb.lineTo(document.right(), y + 12);
            cb.stroke();

            ColumnText.showTextAligned(cb, Element.ALIGN_LEFT,
                    new Phrase("Estoque V2 · Relatório de movimentações", font),
                    document.left(), y, 0);
            ColumnText.showTextAligned(cb, Element.ALIGN_RIGHT,
                    new Phrase("Página " + writer.getPageNumber(), font),
                    document.right(), y, 0);
        }
    }
}