package com.ssk.order.service;

import com.lowagie.text.Document;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.ssk.context.TenantContext;
import com.ssk.order.model.Order;
import com.ssk.order.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class ReportService {

    private final OrderRepository orderRepository;

    public ReportService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Transactional(readOnly = true)
    public byte[] generateSalesReportPdf() {
        String tenantId = TenantContext.requireTenantId();
        List<Order> orders = orderRepository.findAllByTenantId(tenantId);

        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document document = new Document();
            PdfWriter.getInstance(document, out);
            document.open();

            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16);
            document.add(new Paragraph("Sales Report — Tenant: " + tenantId, titleFont));
            document.add(new Paragraph("Generated: " + java.time.Instant.now()
                    .atZone(java.time.ZoneId.systemDefault())
                    .format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)));
            document.add(new Paragraph("Total orders: " + orders.size()));
            document.add(new Paragraph(" "));

            PdfPTable table = new PdfPTable(5);
            table.setWidthPercentage(100);
            addHeader(table, "Order Number");
            addHeader(table, "SKU");
            addHeader(table, "Quantity");
            addHeader(table, "Total Price");
            addHeader(table, "Discount %");

            BigDecimal grandTotal = BigDecimal.ZERO;
            for (Order order : orders) {
                table.addCell(order.getOrderNumber());
                table.addCell(order.getSkuCode());
                table.addCell(String.valueOf(order.getQuantity()));
                table.addCell(order.getPrice().toPlainString());
                table.addCell(order.getDiscountPercent() != null
                        ? order.getDiscountPercent().toPlainString() : "0");
                grandTotal = grandTotal.add(order.getPrice());
            }
            document.add(table);
            document.add(new Paragraph(" "));
            document.add(new Paragraph("Grand total: " + grandTotal.toPlainString(),
                    FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12)));
            document.close();
            return out.toByteArray();
        } catch (Exception e) {
            throw new IllegalStateException("Failed to generate sales report", e);
        }
    }

    private void addHeader(PdfPTable table, String text) {
        PdfPCell cell = new PdfPCell(new Phrase(text,
                FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10)));
        table.addCell(cell);
    }
}
