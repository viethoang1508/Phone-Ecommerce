package org.example.product_service_phone_ecommerce_.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.product_service_phone_ecommerce_.dto.FilterProducts;
import org.example.product_service_phone_ecommerce_.dto.ProductResponseDTO;
import org.example.product_service_phone_ecommerce_.dto.request.CreateProductRequest;
import org.example.product_service_phone_ecommerce_.dto.request.UpdateProductRequest;
import org.example.product_service_phone_ecommerce_.entity.Product;
import org.example.product_service_phone_ecommerce_.exception.ApplicationException;
import org.example.product_service_phone_ecommerce_.kafka.event.LockFailedEvent;
import org.example.product_service_phone_ecommerce_.kafka.event.LockedSuccessEvent;
import org.example.product_service_phone_ecommerce_.kafka.event.OrderCreatedEvent;
import org.example.product_service_phone_ecommerce_.kafka.event.OrderItemEvent;
import org.example.product_service_phone_ecommerce_.mapper.ProductMapper;
import org.example.product_service_phone_ecommerce_.repository.CategoryRepository;
import org.example.product_service_phone_ecommerce_.repository.ProductRepository;
import org.example.product_service_phone_ecommerce_.service.ProductService;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {
    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final ProductMapper productMapper;
    private final RedissonClient redissonClient;

    @Override
    public List<Product> getAllProducts() {
        log.info("Get All Products - Start");
        List<Product> allProducts = productRepository.findAllByIsDeletedFalse();
        log.info("Get All Products - End, size={}", allProducts.size());
        return allProducts;
    }

    @Override
    public List<ProductResponseDTO> getProductsByIdsList(FilterProducts filterProducts) {

        if (filterProducts.getProductIds() == null ||
                filterProducts.getProductIds().isEmpty()) {
            return List.of();
        }

        log.info("Get products by ids - Start, ids={}", filterProducts.getProductIds());

        List<Product> products =
                productRepository.findAllByIdInAndIsDeletedFalse(filterProducts.getProductIds());

        if (products.size() != filterProducts.getProductIds().size()) {
            throw new ApplicationException("Some products not found or deleted");
        }

        List<ProductResponseDTO> productResponseList = products.stream()
                .map(product -> {
                    ProductResponseDTO dto = new ProductResponseDTO();
                    dto.setId(product.getId());
                    dto.setName(product.getName());
                    dto.setPrice(product.getPrice());
                    dto.setStock(product.getStock());
                    return dto;
                })
                .toList();

        log.info("Get products by ids - End, size={}", productResponseList.size());

        return productResponseList;
    }


    @Override
    @Transactional
    public Product createProduct(CreateProductRequest request) {
        log.info("Create Product - Start, name = {}", request.getName());

        categoryRepository.findByIdAndIsDeletedFalse(request.getCategoryId())
                .orElseThrow(() -> new ApplicationException("Category id not found"));

        Product product = productMapper.fromProductCreateRequest(request);
        Product savedProduct = productRepository.save(product);

        log.info("Create Product - End, product={}", savedProduct);
        return savedProduct;
    }

    @Override
    public Product getProductById(String productId) {
        if (productId == null){
            throw new IllegalArgumentException("ProductId cannot be null");
        }
        log.info("Get product by id - Start, productId = {}", productId);
        Product product = productRepository.findByIdAndIsDeletedFalse(productId)
                        .orElseThrow(() -> new ApplicationException("Product id not found"));

        log.info("Get product by id - End, product={}", product);
        return product;

    }

    @Override
    @Transactional
    public Product updateProduct(String id, UpdateProductRequest request) {
        log.info("Update Product - Start, productId = {}", id);

        Product product = productRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new ApplicationException("Product not found"));

        if(request.getCategoryId() != null) {
            categoryRepository.findByIdAndIsDeletedFalse(request.getCategoryId())
                    .orElseThrow(() -> new ApplicationException("Category id not found"));
        }

        productMapper.fromProductUpdateRequest(request, product);
        Product savedProduct = productRepository.save(product);

        log.info("Update Product - End, product={}", savedProduct);
        return savedProduct;
    }

    @Override
    @Transactional
    public List<Product> deleteProductById(List<String> productIds) {
        if (productIds == null || productIds.isEmpty()) {
            throw new ApplicationException("ProductIds cannot be null or empty");
        }

        List<Product> foundProducts = productRepository.findAllByIdInAndIsDeletedFalse(productIds);

        Set<String> foundIds = foundProducts.stream()
                .map(Product::getId)
                .collect(Collectors.toSet());

        List<String> notFoundIds = productIds.stream()
                .filter(id -> !foundIds.contains(id))
                .toList();

        if (!notFoundIds.isEmpty()) {
            throw new ApplicationException("ProductIds not found: " + notFoundIds);
        }

        log.info("Delete Product - Start, productIds={}", productIds);

        productRepository.softDeleteByIds(productIds);

        log.info("Delete Product - End, deletedProducts={}", foundProducts);

        return foundProducts;
    }

    @Override
    @Transactional
    public void lockProductsForOrders(OrderCreatedEvent event) {
        if (event.getItems() == null || event.getItems().isEmpty()) {
            return;
        }

        String orderId = event.getOrderId();
        String userId = event.getUserId();

        log.info("Lock Product - Start, orderId={}", orderId);

        // Gộp qty theo productId
        Map<String, Integer> qtyByProductId = new HashMap<>();
        for(OrderItemEvent orderItemEvent : event.getItems()) {
            String productId = orderItemEvent.getProductId();
            Integer quantity = orderItemEvent.getQuantity();
            if (qtyByProductId.containsKey(productId)) {
                qtyByProductId.put(productId, qtyByProductId.get(productId) + quantity);
            }else  {
                qtyByProductId.put(productId, quantity);
            }
        }

        List<String> productIds = new ArrayList<>(qtyByProductId.keySet());

        // Sort productIds tránh deadlock
        productIds.sort(String::compareTo);

        // 3. Tạo Distributed Lock (Redis)
        String lockKey = "lock:products:" + String.join(",", productIds);
        RLock lock = redissonClient.getLock(lockKey);

        log.info(
                "Start locking products, orderId={}, productIds={}, lockKey={}",
                event.getOrderId(),
                productIds,
                lockKey
        );
        boolean acquired = false;

        try {
            // 4. Thử lấy lock trong 10s, giữu lock tỏng 5s
            acquired = lock.tryLock(10, 5, TimeUnit.SECONDS);
            if(!acquired) {
                log.warn("Lock products failed, orderId = {}", event.getOrderId());
                lockFailed(event.getOrderId(), userId, "TRY_LATER");
                return;
            }
            log.info("Lock acquired, orderId={}", orderId);

            // 5. Load products
            List<Product> products = productRepository.findAllByIdInAndIsDeletedFalse(productIds);

            Map<String, Product> productMap = new HashMap<>();
            for (Product p : products) {
                productMap.put(p.getId(), p);
            }

            // 6. validate và trừ stock
            for (String id : productIds) {
                Product product = productMap.get(id);
                if (product == null) {
                    log.error("Product with id {} not found", id);
                    lockFailed(event.getOrderId(), userId, "Product Not Found: " + id);
                    return;
                }

                int needQty = qtyByProductId.get(id);

                if (product.getStock() < needQty) {
                    log.error("Product with id {} has reached stock", id);
                    lockFailed(event.getOrderId(), userId, "Out of stock: " + id);
                    return;
                }

                product.setStock(product.getStock() - needQty);
            }
            // 7. Save stock
            productRepository.saveAll(products);

            log.info(
                    "Lock products SUCCESS, orderId={}, productIds={}",
                    orderId,
                    productIds
            );

            // 8. Publish event lock thành công
            lockSuccessful (orderId, userId, qtyByProductId);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("Lock interrupted, orderId={}", orderId, e);
            lockFailed(orderId, userId, "LOCK_INTERRUPTED");
            throw new RuntimeException(e);
        } finally {
            if (acquired && lock.isHeldByCurrentThread()) {
                lock.unlock();
                log.info(
                        "Unlock success, orderId={}, lockKey={}",
                        orderId,
                        lockKey
                );
            }
        }
    }
    private void lockFailed(String orderId, String userId, String reason) {
        LockFailedEvent event = new LockFailedEvent();
        event.setOrderId(orderId);
        event.setUserId(userId);
        event.setReason(reason);
        event.setFailedAt(LocalDateTime.now());

        kafkaTemplate.send("product-lock-failed", event);

        log.warn(
                "Publish LockFailedEvent, orderId={}, reason={}",
                orderId, reason
        );
    }
    private void lockSuccessful(String orderId, String userId, Map<String, Integer> qtyByProductId) {
        LockedSuccessEvent event = new LockedSuccessEvent();
        event.setOrderId(orderId);
        event.setUserId(userId);
        event.setItems(qtyByProductId);
        event.setLockedAt(LocalDateTime.now());

        kafkaTemplate.send("product-lock-success", event);

        log.info(
                "Publish LockedSuccessEvent, orderId={}, itemCount={}",
                orderId, qtyByProductId.size()
        );
    }
}
