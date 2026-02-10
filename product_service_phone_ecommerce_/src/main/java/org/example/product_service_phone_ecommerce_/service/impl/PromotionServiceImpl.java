package org.example.product_service_phone_ecommerce_.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.product_service_phone_ecommerce_.dto.PromotionResponseDTO;
import org.example.product_service_phone_ecommerce_.dto.request.CreatePromotionRequest;
import org.example.product_service_phone_ecommerce_.entity.DiscountType;
import org.example.product_service_phone_ecommerce_.entity.Product;
import org.example.product_service_phone_ecommerce_.entity.ProductPromotionMapping;
import org.example.product_service_phone_ecommerce_.entity.Promotion;
import org.example.product_service_phone_ecommerce_.exception.ApplicationException;
import org.example.product_service_phone_ecommerce_.kafka.event.PromotionCreatedEvent;
import org.example.product_service_phone_ecommerce_.mapper.PromotionMapper;
import org.example.product_service_phone_ecommerce_.repository.ProductRepository;
import org.example.product_service_phone_ecommerce_.repository.PromotionProductMappingRepository;
import org.example.product_service_phone_ecommerce_.repository.PromotionRepository;
import org.example.product_service_phone_ecommerce_.service.PromotionService;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class PromotionServiceImpl implements PromotionService {
    private final PromotionRepository promotionRepository;
    private final PromotionMapper  promotionMapper;
    private final ProductRepository productRepository;
    private final PromotionProductMappingRepository promotionProductMappingRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Transactional
    @Override
    public Promotion createPromotionWithProducts(CreatePromotionRequest request) {

        if (request.getDiscountEnd().isBefore(request.getDiscountStart())) {
            throw new ApplicationException("Discount start must be before discount end");
        }
        if (request.getDiscountType() == DiscountType.PERCENT
                && request.getDiscountValue() > 100) {
            throw new ApplicationException("Percent discount cannot exceed 100%");
        }

        log.info("Create promotion - Start, code={}", request.getCode());

        Promotion promotion = promotionMapper.fromCreatePromotionRequest(request);
        Promotion result = promotionRepository.save(promotion);

        log.info("Create promotion - End, code={}", result.getCode());

        List<String> productIds = request.getProductIds();
        if (productIds == null || productIds.isEmpty()) {
            return result;
        }

        List<Product> foundProducts =
                productRepository.findAllByIdInAndIsDeletedFalse(productIds);

        Set<String> foundIds = foundProducts.stream()
                .map(Product::getId)
                .collect(Collectors.toSet());

        List<String> notFoundIds = productIds.stream()
                .filter(id -> !foundIds.contains(id))
                .toList();

        if (!notFoundIds.isEmpty()) {
            throw new ApplicationException("ProductIds not found: " + notFoundIds);
        }

        String promotionId = result.getId();

        List<ProductPromotionMapping> existingMappings =
                promotionProductMappingRepository
                        .findByPromotionIdAndProductIdInAndIsDeletedFalse(promotionId, productIds);

        Set<String> existedProductIds = existingMappings.stream()
                .map(ProductPromotionMapping::getProductId)
                .collect(Collectors.toSet());

        List<ProductPromotionMapping> newMappings =
                productIds.stream()
                        .filter(productId -> !existedProductIds.contains(productId))
                        .map(productId -> {
                            ProductPromotionMapping mapping = new ProductPromotionMapping();
                            mapping.setPromotionId(promotionId);
                            mapping.setProductId(productId);
                            return mapping;
                        })
                        .toList();

        if (newMappings.isEmpty()) {
            log.info("All products already assigned promotion {}", promotionId);
            return result;
        }

        promotionProductMappingRepository.saveAll(newMappings);

        log.info("Assign promotion to products - End, inserted={}", newMappings.size());

        PromotionCreatedEvent event = new PromotionCreatedEvent();
        event.setPromotionId(result.getId());
        event.setCode(request.getCode());
        event.setDiscountType(request.getDiscountType());
        event.setDiscountValue(request.getDiscountValue());
        event.setProductIds(productIds);

        kafkaTemplate.send("promotion_created", event);

        log.info("Sent promotion-created event, code={}", promotion.getCode());

        return result;
    }


    @Override
    public List<PromotionResponseDTO> getAllActivePromotions() {
        log.info("Get all active promotions - Start");
        List<Promotion> promotions = promotionRepository.getAllActivePromotions();

        if (promotions.isEmpty()) {
            return List.of();
        }

        List<String> promotionIds = new ArrayList<>();
        Map<String, PromotionResponseDTO> result = new HashMap<>();

        for (Promotion promotion : promotions) {
            PromotionResponseDTO promotionResponseDTO = new PromotionResponseDTO();
            promotionResponseDTO.setId(promotion.getId());
            promotionIds.add(promotion.getId());
            promotionResponseDTO.setCode(promotion.getCode());
            promotionResponseDTO.setTitle(promotion.getTitle());
            promotionResponseDTO.setDiscountType(promotion.getDiscountType());
            promotionResponseDTO.setDiscountValue(promotion.getDiscountValue());
            promotionResponseDTO.setDiscountEnd(promotion.getDiscountEnd());
            promotionResponseDTO.setDiscountStart(promotion.getDiscountStart());
            promotionResponseDTO.setDescription(promotion.getDescription());
            // Cần khởi tạo trước cho trường hợp không có sản phẩm nào được gán
            promotionResponseDTO.setProductIds(new ArrayList<>());

            result.put(promotion.getId(), promotionResponseDTO);
        }

        List<ProductPromotionMapping> mappings = promotionProductMappingRepository.findAllByPromotionIdInAndIsDeletedFalse(promotionIds);
        for (ProductPromotionMapping mapping : mappings) {
            PromotionResponseDTO response = result.get(mapping.getPromotionId());
            if (response != null) {
                response.getProductIds().add(mapping.getProductId());
            }
        }


        log.info("Get all active promotions - End, size={}",  result.size());
        return new ArrayList<>(result.values());
    }

    @Override
    public List<PromotionResponseDTO> getPromotionsByCodes(List<String> promotionCodes) {
        if (promotionCodes == null || promotionCodes.isEmpty()) {
            return List.of();
        }
        log.info("Get promotion by codes - Start, code={}", promotionCodes);

        List<Promotion> promotions = promotionRepository.findAllByCodeInAndIsDeletedFalse(promotionCodes);

        if (promotions.isEmpty()) {
            throw new ApplicationException("No promotions found for given code");
        }

        LocalDateTime now = LocalDateTime.now();

        // Validate xem promotion có hợp lệ về thời gian
        List<Promotion> validatedPromotions = promotions.stream()
                .filter(promotion -> {
                    if(promotion.getDiscountStart() != null &&
                            now.isBefore(promotion.getDiscountStart())) {
                        return false;
                    }
                    if (promotion.getDiscountEnd() != null &&
                            now.isAfter(promotion.getDiscountEnd())) {
                        return false;
                    }
                    return true;
                })
                .toList();

        if (validatedPromotions.isEmpty()) {
            return List.of();
        }

        // Lấy danh sách code hợp lệ để lấy mapping với sản phẩm
        List<String> promotionIds = validatedPromotions.stream()
                .map(Promotion::getId)
                .toList();

        // Lấy mapping
        List<ProductPromotionMapping> mappings = promotionProductMappingRepository
                .findAllByPromotionIdInAndIsDeletedFalse(promotionIds);

        // Tạo Map theo promotionId
        Map<String, List<String>> promotionProductMap = new HashMap<>();
        for (ProductPromotionMapping mapping : mappings) {
            String promotionId = mapping.getPromotionId();
            String productId = mapping.getProductId();

            if(!promotionProductMap.containsKey(promotionId)) {
                promotionProductMap.put(promotionId, new ArrayList<>());
            }
            promotionProductMap.get(promotionId).add(productId);
        }

        // Map DTO
        return validatedPromotions.stream()
                .map(promotion -> {
                    PromotionResponseDTO promotionResponseDTO = new PromotionResponseDTO();
                    promotionResponseDTO.setId(promotion.getId());
                    promotionResponseDTO.setCode(promotion.getCode());
                    promotionResponseDTO.setTitle(promotion.getTitle());
                    promotionResponseDTO.setDescription(promotion.getDescription());
                    promotionResponseDTO.setDiscountStart(promotion.getDiscountStart());
                    promotionResponseDTO.setDiscountEnd(promotion.getDiscountEnd());
                    promotionResponseDTO.setDiscountValue(promotion.getDiscountValue());
                    promotionResponseDTO.setDiscountType(promotion.getDiscountType());
                    promotionResponseDTO.setProductIds(
                            promotionProductMap.getOrDefault(
                                    promotion.getId(),
                                    List.of()
                            )
                    );
                    return promotionResponseDTO;
                })
                .toList();
    }

    @Override
    public Integer deleteExpiredPromotions() {
        log.info("Delete expired promotions - Start");

        Integer result = promotionRepository.deleteExpiredPromotions();

        log.info("Delete expired promotions - End, Number of deleted promotions={}",  result);
        return result;
    }


}
