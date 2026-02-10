package org.example.product_service_phone_ecommerce_.controller;

import jakarta.validation.Valid;
import jakarta.ws.rs.core.Response;
import lombok.RequiredArgsConstructor;
import org.example.product_service_phone_ecommerce_.dto.BaseResponse;
import org.example.product_service_phone_ecommerce_.dto.PromotionResponseDTO;
import org.example.product_service_phone_ecommerce_.dto.request.CreatePromotionRequest;
import org.example.product_service_phone_ecommerce_.entity.BaseEntity;
import org.example.product_service_phone_ecommerce_.entity.Promotion;
import org.example.product_service_phone_ecommerce_.service.PromotionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/promotion")
@RequiredArgsConstructor
public class PromotionController {
    private final PromotionService promotionService;

    @PostMapping
    public ResponseEntity<BaseResponse<Promotion>> createPromotionWithProducts(
            @RequestBody CreatePromotionRequest request
    ) {
        Promotion promotion = promotionService.createPromotionWithProducts(request);
        return ResponseEntity.ok(
                new BaseResponse<>(promotion, "Create promotion successfully")
        );
    }

    @GetMapping("/active")
    public ResponseEntity<BaseResponse<List<PromotionResponseDTO>>> getAllActivePromotions() {
        return ResponseEntity.ok(new BaseResponse<>(promotionService.getAllActivePromotions(), "Get all active promotions successfully"));
    }

    @PostMapping("/search-by-codes")
    public ResponseEntity<BaseResponse<List<PromotionResponseDTO>>> getPromotionsByCodes(@RequestBody List<String> promotionCodes){
        return ResponseEntity.ok(new BaseResponse<>(promotionService.getPromotionsByCodes(promotionCodes), "Get promotion by code successfully"));
    }

    @DeleteMapping()
    public ResponseEntity<BaseResponse<Integer>> deleteExpiredPromotions(){
        return ResponseEntity.ok(new BaseResponse<>(promotionService.deleteExpiredPromotions(), "Delete expired promotions successfully"));
    }
}
