package com.example.bank_account;

import com.example.bank_account.dto.response.TaiKhoanResponse;
import com.example.bank_account.entity.KhachHangEntity;
import com.example.bank_account.entity.TaiKhoanEntity;
import com.example.bank_account.repositories.KhachHangRepository;
import com.example.bank_account.services.TaiKhoanService;
import com.example.bank_account.services.TraCuuTaiKhoanService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import javax.print.attribute.standard.Media;
import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class BankApiIntegrationIT {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private KhachHangRepository khachHangRepo;

	@Autowired
	private TaiKhoanService taiKhoanService;

	@Autowired
	private TraCuuTaiKhoanService traCuuService;

	@Test
	void testQuyTrinhChuyenTienQuaApi() throws Exception {
		// Tạo khách hàng test
		String email = "api-test-"
				+ UUID.randomUUID()
				+ "@example.com";

		KhachHangEntity kh = khachHangRepo.save(
				new KhachHangEntity(
					"Test",
					email
				)
		);

		// Mở 2 tk
		TaiKhoanResponse a = taiKhoanService.moTaiKhoan(
				kh.getMaKh(),
				new BigDecimal("500000.00")
		);

		TaiKhoanResponse b = taiKhoanService.moTaiKhoan(
				kh.getMaKh(),
				new BigDecimal("100000.00")
		);

		// Tạo JSON Request chuyển tiền
		String json = """
				{
					"maTkNguon": %d,
					"maTkDich": %d,
					"soTien": 100000
				}
				""".formatted(a.getMaTk(), b.getMaTk());

		// Gọi HTTP POST bằng mockMvc
		mockMvc.perform(
				post("/api/giao-dich/chuyen-tien")
						.contentType(MediaType.APPLICATION_JSON)
						.content(json)
		)
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.maGd").exists())
				.andExpect(jsonPath("$.loaiGd")
				.value("CHUYEN_TIEN"));

		// Gọi HTTP GET xem tk A
		mockMvc.perform(
				get("/api/tai-khoan/{maTk}", a.getMaTk())
		)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.maTk")
				.value(a.getMaTk()));

		// Gọi HTTP GET xem lịch sử
		mockMvc.perform(
				get("/api/tai-khoan/{maTk}/giao-dich", a.getMaTk())
		)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].maGd").exists());

		// Kiểm tra số dư sau ck
		BigDecimal soDuA = traCuuService
				.xemTaiKhoan(a.getMaTk())
				.getSoDu();

		BigDecimal soDuB = traCuuService
				.xemTaiKhoan(b.getMaTk())
				.getSoDu();

		assertEquals(
				0,
				new BigDecimal("400000.00")
						.compareTo(soDuA)
		);

		assertEquals(
				0,
				new BigDecimal("200000.00")
						.compareTo(soDuB)
		);

		// Kiểm tra số lượng gd của A
		assertEquals(
				2,
				traCuuService.xemLichSu(a.getMaTk()).size()
		);

		// Kiểm tra HTTP 400
		String wrongJson = """
				{
					"maTkNguon": %d,
					"maTkDich": %d,
					"soTien": -100000
				}
				""".formatted(a.getMaTk(), b.getMaTk());

		mockMvc.perform(
				post("/api/giao-dich/chuyen-tien")
						.contentType(MediaType.APPLICATION_JSON)
						.content(wrongJson)
		)
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.status").value(400));

		// Kiểm tra HTTP 422
		String notEnoughJson = """
				{
					"maTkNguon": %d,
					"maTkDich": %d,
					"soTien": 1000000.00
				}
				""".formatted(a.getMaTk(), b.getMaTk());

		mockMvc.perform(
				post("/api/giao-dich/chuyen-tien")
						.contentType(MediaType.APPLICATION_JSON)
						.content(notEnoughJson)
		)
				.andExpect(status().isUnprocessableContent())
				.andExpect(jsonPath("$.status").value(422));
	}
}
