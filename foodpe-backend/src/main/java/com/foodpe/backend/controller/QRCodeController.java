package com.foodpe.backend.controller;

import com.foodpe.backend.dto.*;
import com.foodpe.backend.service.QRCodeService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/qr")
public class QRCodeController {

    @Autowired
    private QRCodeService qrCodeService;

    @PostMapping("/generate")
    public ResponseEntity<QRCodeResponseDTO> generateQR(@Valid @RequestBody QRCodeRequestDTO request) {
        return ResponseEntity.ok(qrCodeService.generateQRCode(request));
    }

    @PostMapping("/verify")
    public ResponseEntity<QRVerificationResponseDTO> verifyQR(@Valid @RequestBody QRVerificationRequestDTO request) {
        return ResponseEntity.ok(qrCodeService.verifyQRCode(request));
    }
}