package com.example.bank_account.exception;

import com.example.bank_account.dto.response.ApiErrorResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {
    private ResponseEntity<ApiErrorResponse> answer(HttpStatus status, String message

    ) {
        ApiErrorResponse response = new ApiErrorResponse(status.value(), message, LocalDateTime.now());
        return ResponseEntity.status(status).body(response);
    }

    // Lỗi validation từ dto
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> handleValidation(MethodArgumentNotValidException ex

    ) {
        String message = ex.getBindingResult().getFieldErrors().stream().map(error -> error.getField() + ": " + error.getDefaultMessage()).distinct().collect(Collectors.joining("; "));

        if (message.isBlank()) {
            message = "Data không hợp lệ";
        }

        return answer(HttpStatus.BAD_REQUEST, message);
    }

    // Lỗi Json không đọc được
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiErrorResponse> jsonHandler(HttpMessageNotReadableException ex) {
        return answer(HttpStatus.BAD_REQUEST, "Json không hợp lệ");
    }

    // Lỗi không tìm được tài nguyên
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> notFoundValidation(ResourceNotFoundException ex) {
        return answer(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    // Lỗi vi phạm quy tắc nghiệp vụ
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiErrorResponse> bussinessRuleHandler(BusinessException ex) {
        return answer(HttpStatus.UNPROCESSABLE_CONTENT, ex.getMessage());
    }

    // Lỗi tham số không hợp lệ
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiErrorResponse> paramHandler(IllegalArgumentException ex) {
        return answer(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    // Lỗi vi phạm ràng buộc Oracle
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiErrorResponse> constraintHandler(DataIntegrityViolationException ex) {
        return answer(HttpStatus.CONFLICT, "Dữ liệu bị trùng");
    }

    // Lỗi sai kiểu dữ liệu của path variable hoặc query parameter
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiErrorResponse> misMatchHandler(MethodArgumentTypeMismatchException ex) {

        String requiredType = ex.getRequiredType() != null ? ex.getRequiredType().getSimpleName() : "được yêu cầu";

        String message = "Tham số '" + ex.getName() + "' phải có kiểu dữ liệu " + requiredType;

        return answer(HttpStatus.BAD_REQUEST, message);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse> UnexpectedExceptionHandler(Exception ex) {

        log.error("Lỗi chưa được xử lí", ex);

        return answer(HttpStatus.INTERNAL_SERVER_ERROR,"Lỗi hệ thống");
    }

}
