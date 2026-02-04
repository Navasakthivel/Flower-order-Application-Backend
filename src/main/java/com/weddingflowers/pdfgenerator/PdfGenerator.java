package com.weddingflowers.pdfgenerator;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import com.weddingflowers.model.Order;
import com.weddingflowers.model.OrderItem;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class PdfGenerator {

    public byte[] generateBillRequest(Order order) throws DocumentException {
        Document document = new Document();
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        PdfWriter.getInstance(document, out);
        document.open();

        // Title
        Font font = FontFactory.getFont(FontFactory.COURIER, 14, BaseColor.BLACK);
        Paragraph para = new Paragraph("SRI UCHIMAKALI VILAS - Bill", font);
        para.setAlignment(Element.ALIGN_CENTER);
        document.add(para);
        document.add(Chunk.NEWLINE);

        // Order Details
        document.add(new Paragraph("Order ID: " + order.getId()));
        document.add(new Paragraph("Customer: " + (order.getUser() != null ? order.getUser().getName() : "Unknown")));
        document.add(new Paragraph("Phone: " + (order.getPhone() != null ? order.getPhone() : "N/A")));
        document.add(
                new Paragraph("Address: " + (order.getDeliveryAddress() != null ? order.getDeliveryAddress() : "N/A")));
        document.add(new Paragraph("Date: " + order.getCreatedAt()));
        document.add(Chunk.NEWLINE);

        // Group items by Occasion
        Map<String, List<OrderItem>> itemsByOccasion = new HashMap<>();
        for (OrderItem item : order.getOrderItems()) {
            String occasionName = item.getOccasion() != null ? item.getOccasion() : "Other";
            if (!itemsByOccasion.containsKey(occasionName)) {
                itemsByOccasion.put(occasionName, new ArrayList<>());
            }
            itemsByOccasion.get(occasionName).add(item);
        }

        for (Map.Entry<String, List<OrderItem>> entry : itemsByOccasion.entrySet()) {
            String occasion = entry.getKey();
            List<OrderItem> items = entry.getValue();

            document.add(new Paragraph("Occasion: " + occasion.toUpperCase(),
                    FontFactory.getFont(FontFactory.HELVETICA_BOLD)));

            PdfPTable table = new PdfPTable(4);
            table.setWidthPercentage(100);

            addTableHeader(table, "Product", "Date", "Qty", "Price");

            double occasionTotal = 0;
            for (OrderItem item : items) {
                double subTotal = item.getQuantity() * (item.getPrice() != null ? item.getPrice() : 0);
                addTableRow(table,
                        item.getProductName() != null ? item.getProductName() : "Unknown",
                        item.getDeliveryDate() != null ? item.getDeliveryDate().toString() : "N/A",
                        item.getQuantity().toString(),
                        String.format("%.2f", subTotal));
                occasionTotal += subTotal;
            }

            document.add(table);
            document.add(new Paragraph("Occasion Subtotal: " + String.format("%.2f", occasionTotal)));
            document.add(Chunk.NEWLINE);
        }

        // Totals
        document.add(new Paragraph("Grand Total: " + String.format("%.2f", order.getTotalAmount()),
                FontFactory.getFont(FontFactory.HELVETICA_BOLD)));
        if (order.getAdvanceRequired() != null && order.getAdvanceRequired() > 0) {
            document.add(new Paragraph("Advance Required: " + String.format("%.2f", order.getAdvanceRequired())));
        }
        if (order.getTransactionId() != null && !order.getTransactionId().isEmpty()) {
            document.add(new Paragraph("Transaction ID: " + order.getTransactionId()));
        }

        document.close();
        return out.toByteArray();
    }

    private void addTableHeader(PdfPTable table, String... headers) {
        for (String header : headers) {
            PdfPCell headerCell = new PdfPCell();
            headerCell.setBackgroundColor(BaseColor.LIGHT_GRAY);
            headerCell.setPhrase(new Phrase(header));
            table.addCell(headerCell);
        }
    }

    private void addTableRow(PdfPTable table, String... cells) {
        for (String cell : cells) {
            table.addCell(cell);
        }
    }
}
