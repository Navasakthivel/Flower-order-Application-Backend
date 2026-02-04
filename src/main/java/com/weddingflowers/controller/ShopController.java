package com.weddingflowers.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Controller to provide public shop information.
 * This exposes non-sensitive owner contact details for the frontend.
 */
@RestController
@RequestMapping("/api/shop")
public class ShopController {

    @Value("${owner.name}")
    private String ownerName;

    @Value("${owner.phone}")
    private String ownerPhone;

    /**
     * GET /api/shop/contact
     * Returns public contact details for the shop owner.
     * This is used by the frontend footer to display contact info.
     */
    @GetMapping("/contact")
    public Map<String, String> getContactDetails() {
        Map<String, String> contact = new HashMap<>();
        contact.put("ownerName", ownerName);
        contact.put("ownerPhone", ownerPhone);
        contact.put("shopName", "SRI UCHIMAKALI VILAS");
        return contact;
    }
}
