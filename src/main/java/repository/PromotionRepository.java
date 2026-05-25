package repository;

import model.entity.Promotion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PromotionRepository extends JpaRepository<Promotion, Long> {

    // Hàm tìm kiếm mã giảm giá dựa vào chuỗi Code truyền lên từ API
    Optional<Promotion> findByCode(String code);
}