package service;

import exception.PromotionException;
import lombok.extern.slf4j.Slf4j;
import model.entity.Order;
import model.entity.Promotion;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import repository.OrderRepository;
import repository.PromotionRepository;

@Service
@Slf4j
public class PromotionService {

    @Autowired private PromotionRepository promotionRepository;
    @Autowired private OrderRepository orderRepository;

    @Transactional
    public void applyPromotion(Long orderId, String promoCode) {
        log.info("Yêu cầu áp dụng mã khuyến mãi '{}' cho đơn hàng ID: {}", promoCode, orderId);

        // BẪY DỮ LIỆU KỊCH BẢN 1: Gặp mã "EXPIRED" ném BusinessException (Log WARN, HTTP 400)
        if ("EXPIRED".equalsIgnoreCase(promoCode)) {
            throw new PromotionException("PROMO_INVALID", "Mã giảm giá này đã hết hạn sử dụng!");
        }

        // BẪY DỮ LIỆU KỊCH BẢN 2: Gặp mã "CRASH" ném lỗi Runtime thô hệ thống (Log ERROR, HTTP 500)
        if ("CRASH".equalsIgnoreCase(promoCode)) {
            throw new NullPointerException("Giả lập lỗi hệ thống đứt con trỏ Object dữ liệu!");
        }

        // Tìm đơn hàng
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new PromotionException("ORDER_NOT_FOUND", "Không tìm thấy đơn hàng tương ứng!"));

        // Tìm mã khuyến mãi
        Promotion promotion = promotionRepository.findByCode(promoCode)
                .orElseThrow(() -> new PromotionException("PROMO_NOT_FOUND", "Mã giảm giá không tồn tại trên hệ thống!"));

        // Kiểm tra xem mã còn hoạt động không
        if (!promotion.getIsActive()) {
            throw new PromotionException("PROMO_INACTIVE", "Mã giảm giá này đã bị vô hiệu hóa!");
        }

        // Tính toán nghiệp vụ lõi
        double discountAmount = (order.getTotalAmount() * promotion.getDiscountPercent()) / 100.0;
        double finalAmount = order.getTotalAmount() - discountAmount;

        order.setDiscountAmount(discountAmount);
        order.setFinalAmount(finalAmount);
        orderRepository.save(order);

        log.info("Áp dụng mã thành công! Đơn hàng ID {} được giảm {}%. Số tiền cuối cùng phải trả: {}",
                orderId, promotion.getDiscountPercent(), finalAmount);
    }
}