package com.plasticsegregation.utils;

import com.plasticsegregation.model.PlasticItem;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class PDFReportGenerator {

    public static void generateReport(
            List<PlasticItem> items,
            Map<String, Double> totals,
            File file) throws IOException {

        List<String> lines = new ArrayList<>();

        double grandTotal = 0;

        for (double weight : totals.values()) {
            grandTotal += weight;
        }

        lines.add("SMART PLASTIC WASTE SEGREGATION SYSTEM");
        lines.add("----------------------------------------");
        lines.add("");
        lines.add("PLASTIC SEGREGATION REPORT");
        lines.add("Generated: " + LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm")));
        lines.add("");
        lines.add("SUMMARY");
        lines.add("Total records: " + items.size());
        lines.add(String.format("Total weight: %.2f kg", grandTotal));
        lines.add("");
        lines.add("WEIGHT PER BIN");

        for (Map.Entry<String, Double> entry : totals.entrySet()) {
            lines.add(entry.getKey() + ": "
                    + String.format("%.2f kg", entry.getValue()));
        }

        lines.add("");
        lines.add("SEGREGATION HISTORY");
        lines.add("----------------------------------------");
        lines.add("Item | Type | Weight | Bin");

        for (PlasticItem item : items) {
            lines.add(
                    item.getName() + " | "
                            + item.getType().name() + " | "
                            + String.format("%.2f kg", item.getWeightKg())
                            + " | " + item.getBin()
            );
        }

        try (PDDocument document = new PDDocument()) {

            PDType1Font font = new PDType1Font(
                    Standard14Fonts.FontName.HELVETICA);

            int index = 0;

            while (index < lines.size()) {

                PDPage page = new PDPage();
                document.addPage(page);

                try (PDPageContentStream content =
                             new PDPageContentStream(document, page)) {

                    content.beginText();
                    content.setFont(font, 11);
                    content.newLineAtOffset(50, 750);

                    int count = 0;

                    while (index < lines.size() && count < 48) {

                        String text = lines.get(index);

                        // Keep text compatible with the standard PDF font.
                        text = text.replaceAll("[^\\x20-\\x7E]", "?");

                        if (text.length() > 100) {
                            text = text.substring(0, 100);
                        }

                        content.showText(text);
                        content.newLineAtOffset(0, -14);

                        index++;
                        count++;
                    }

                    content.endText();
                }
            }

            document.save(file);
        }
    }
}