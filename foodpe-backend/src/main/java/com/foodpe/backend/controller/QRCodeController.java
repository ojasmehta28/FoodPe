package com.foodpe.backend.controller;

import com.foodpe.backend.dto.QRCodeRequestDTO;
import com.foodpe.backend.dto.QRCodeResponseDTO;
import com.foodpe.backend.dto.QRVerificationRequestDTO;
import com.foodpe.backend.dto.QRVerificationResponseDTO;
import com.foodpe.backend.dto.StaticQRCodeResponseDTO;
import com.foodpe.backend.service.QRCodeService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/qr")
public class QRCodeController {

    private final QRCodeService qrCodeService;

    /**
     * Uses constructor injection for the QRCodeService dependency (Spring best practice).
     */
    @Autowired
    public QRCodeController(QRCodeService qrCodeService) {
        this.qrCodeService = qrCodeService;
    }

    /**
     * Endpoint for the FoodPe Admin/Setup process.
     * Generates the unique, STATIC and PERMANENT content string (e.g., "FOODPE_R_2") 
     * for a restaurant's physical QR code sticker.
     * URL: GET /api/qr/static/{restaurantId}
     */
    @GetMapping("/static/{restaurantId}")
    public ResponseEntity<StaticQRCodeResponseDTO> getStaticQRData(@PathVariable Long restaurantId) {
        return ResponseEntity.ok(qrCodeService.getStaticRestaurantQRCodeData(restaurantId));
    }

    /**
     * Endpoint for the CUSTOMER APP.
     * Initiates a dynamic meal redemption transaction AFTER the customer scans the static QR.
     * Creates a time-limited Order record in the database.
     * URL: POST /api/qr/generate
     */
    @PostMapping("/generate")
    public ResponseEntity<QRCodeResponseDTO> generateQR(@Valid @RequestBody QRCodeRequestDTO request) {
        return ResponseEntity.ok(qrCodeService.generateQRCode(request));
    }

    /**
     * Endpoint for the RESTAURANT STAFF APP.
     * Verifies the dynamic Order ID/code generated in the 'generate' step and completes the transaction.
     * URL: POST /api/qr/verify
     */
    @PostMapping("/verify")
    public ResponseEntity<QRVerificationResponseDTO> verifyQR(@Valid @RequestBody QRVerificationRequestDTO request) {
        return ResponseEntity.ok(qrCodeService.verifyQRCode(request));
    }
}
