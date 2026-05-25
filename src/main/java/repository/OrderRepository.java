package repository;


import model.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    // Tự động có sẵn các hàm CRUD cơ bản, không cần viết thêm hàm tùy biến nào khác
}