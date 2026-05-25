package exception;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    // LỚP ĐỊNH DẠNG JSON TRẢ VỀ CHO CLIENT
    @Data
    @AllArgsConstructor
    public static class ErrorResponse {
        private int status;
        private String errorCode;
        private String message;
    }

    // 1. Xử lý lỗi Nghiệp vụ Khuyến mãi (HTTP 400 - WARN)
    @ExceptionHandler(PromotionException.class)
    public ResponseEntity<ErrorResponse> handlePromotionException(PromotionException ex) {
        log.warn("[Business Alert] Lỗi nghiệp vụ khuyến mãi: {} - {}", ex.getErrorCode(), ex.getMessage());
        ErrorResponse response = new ErrorResponse(HttpStatus.BAD_REQUEST.value(), ex.getErrorCode(), ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    // 2. Xử lý lỗi Vi phạm Validation đầu vào (HTTP 400 - WARN)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(MethodArgumentNotValidException ex) {
        // Gom tất cả các lỗi thuộc tính bị vi phạm thành 1 chuỗi tin nhắn thống nhất
        String errors = ex.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining(", "));

        log.warn("[Validation Alert] Dữ liệu đầu vào không hợp lệ: {}", errors);
        ErrorResponse response = new ErrorResponse(HttpStatus.BAD_REQUEST.value(), "PROMO_INVALID_INPUT", errors);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    // 3. Xử lý lỗi Hệ thống sập bí ẩn - NullPointerException, DB sập (HTTP 500 - ERROR)
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleSystemException(Exception ex) {
        // Bắt buộc ghi nhận log ERROR kèm đầy đủ Stack Trace (, ex) xuống hệ thống giám sát nội bộ
        log.error("[System Error] LỖI MÁY CHỦ NGHIÊM TRỌNG: ", ex);

        // Ẩn hoàn toàn Stack Trace nguyên bản với Client để bảo mật thông tin
        ErrorResponse response = new ErrorResponse(
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                "INTERNAL_SERVER_ERROR",
                "Lỗi máy chủ nội bộ. Vui lòng liên hệ quản trị viên"
        );
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }
}