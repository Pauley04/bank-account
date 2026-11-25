package com.example.bank_account;

import com.example.bank_account.exception.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.core.MethodParameter;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.mock.http.MockHttpInputMessage;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class GlobalExceptionHandlerTest {
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        // Standalone MVC: kiểm tra việc chọn handler và JSON mà không khởi tạo DB.
        mvc = MockMvcBuilders.standaloneSetup(new ErrorController())
                .setControllerAdvice(new GlobalExceptionHandler()).build();
    }

    @Test
    void validationTra400VaLoiTheoTruong() throws Exception {
        expectError("validation", 400, "email: Email không hợp lệ");
    }

    @Test
    void jsonKhongHopLeTra400() throws Exception {
        expectError("json", 400, "Json không hợp lệ");
    }

    @Test
    void saiKieuThamSoTra400() throws Exception {
        expectError("type", 400, "Tham số 'maTk' phải có kiểu dữ liệu Long");
    }

    @Test
    void khongTimThayTra404() throws Exception {
        expectError("missing", 404, "Không tìm thấy tài khoản");
    }

    @Test
    void loiNghiepVuTra422() throws Exception {
        expectError("business", 422, "Không đủ số dư");
    }

    @Test
    void loiRangBuocTra409() throws Exception {
        expectError("constraint", 409, "Dữ liệu bị trùng");
    }

    @Test
    void fallbackTra500VaKhongLoChiTietNoiBo() throws Exception {
        expectError("unexpected", 500, "Lỗi hệ thống");
    }

    private void expectError(String type, int statusCode, String message) throws Exception {
        mvc.perform(get("/test-errors/{type}", type))
                .andExpect(status().is(statusCode))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(statusCode))
                .andExpect(jsonPath("$.message").value(message))
                .andExpect(jsonPath("$.time").exists());
    }

    @RestController
    static class ErrorController {
        @GetMapping("/test-errors/{type}")
        public void fail(@PathVariable("type") String type) throws Exception {
            switch (type) {
                case "validation" -> {
                    var errors = new BeanPropertyBindingResult(new Object(), "request");
                    errors.addError(new FieldError("request", "email", "Email không hợp lệ"));
                    var parameter = new MethodParameter(
                            ErrorController.class.getMethod("fail", String.class), 0);
                    throw new MethodArgumentNotValidException(parameter, errors);
                }
                case "json" -> throw new HttpMessageNotReadableException(
                        "Invalid JSON", new MockHttpInputMessage(new byte[0]));
                case "type" -> throw new MethodArgumentTypeMismatchException(
                        "abc", Long.class, "maTk", null, null);
                case "missing" -> throw new ResourceNotFoundException("Không tìm thấy tài khoản");
                case "business" -> throw new BusinessException("Không đủ số dư");
                case "constraint" -> throw new DataIntegrityViolationException("Internal SQL details");
                default -> throw new IllegalStateException("Internal secret details");
            }
        }
    }
}
