package com.weddingflowers.service;

import com.itextpdf.text.DocumentException;
import com.weddingflowers.model.Order;
import com.weddingflowers.pdfgenerator.PdfGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class BillingService {

    @Autowired
    private OrderService orderService;

    @Autowired
    private PdfGenerator pdfGenerator;

    public byte[] generateBillRequest(Long orderId) {
        Order order = orderService.getOrderById(orderId);
        try {
            return pdfGenerator.generateBillRequest(order);
        } catch (DocumentException e) {
            throw new RuntimeException("Error generating PDF bill", e);
        }
    }
}
