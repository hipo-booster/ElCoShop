package com.elcoshop.recibos;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import tools.jackson.databind.json.JsonMapper;
import org.junit.jupiter.api.BeforeEach;

import com.elcoshop.recibos.controller.ReciboController;
import com.elcoshop.recibos.repository.ReciboRepository;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
	"spring.kafka.listener.auto-startup=false",
	"spring.kafka.admin.auto-create=false",
	"spring.datasource.url=jdbc:h2:mem:recibostest;DB_CLOSE_DELAY=-1",
	"spring.datasource.username=sa",
	"spring.datasource.password="
})
class RecibosApplicationTests {

	private MockMvc mockMvc;

	@Autowired
	private JsonMapper jsonMapper;

	@Autowired
	private ReciboController reciboController;

	@Autowired
	private ReciboRepository reciboRepository;

	@BeforeEach
	void setUp() {
		reciboRepository.deleteAll();
		mockMvc = MockMvcBuilders.standaloneSetup(reciboController).build();
	}

	@Test
	void contextLoads() {
	}

	@Test
	void shouldCreateAndFindReceipt() throws Exception {
		mockMvc.perform(post("/recibos")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{
						  "pedidoId": "11111111-1111-1111-1111-111111111111",
						  "clienteId": 42,
						  "total": 10.50
						}
						"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.pedidoId").value("11111111-1111-1111-1111-111111111111"))
				.andExpect(jsonPath("$.clienteId").value(42))
				.andExpect(jsonPath("$.estado").value("EMITIDO"));

		mockMvc.perform(get("/recibos"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$").isArray());

		mockMvc.perform(get("/recibos/pedido/11111111-1111-1111-1111-111111111111"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.pedidoId").value("11111111-1111-1111-1111-111111111111"));
	}

	@Test
	void shouldRejectInvalidDuplicateAndMissingReceipt() throws Exception {
		mockMvc.perform(post("/recibos")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{}"))
				.andExpect(status().isBadRequest());

		mockMvc.perform(get("/recibos/999999"))
				.andExpect(status().isNotFound());

		String pedidoId = "22222222-2222-2222-2222-222222222222";
		String body = """
				{
				  "pedidoId": "%s",
				  "clienteId": 43,
				  "total": 35.75
				}
				""".formatted(pedidoId);

		mockMvc.perform(post("/recibos")
				.contentType(MediaType.APPLICATION_JSON)
				.content(body))
				.andExpect(status().isCreated());

		mockMvc.perform(post("/recibos")
				.contentType(MediaType.APPLICATION_JSON)
				.content(body))
				.andExpect(status().isConflict());

		mockMvc.perform(get("/recibos/pedido/" + pedidoId))
				.andExpect(status().isOk());
	}

	@Test
	void shouldDeleteReceipt() throws Exception {
		String created = """
				{
				  "pedidoId": "33333333-3333-3333-3333-333333333333",
				  "clienteId": 44,
				  "total": 99.99
				}
				""";

		mockMvc.perform(post("/recibos")
				.contentType(MediaType.APPLICATION_JSON)
				.content(created))
				.andExpect(status().isCreated());

		MvcResult found = mockMvc.perform(get("/recibos/pedido/33333333-3333-3333-3333-333333333333"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").exists())
				.andReturn();

		ReceiptResponse receipt = jsonMapper.readValue(found.getResponse().getContentAsString(), ReceiptResponse.class);
		mockMvc.perform(delete("/recibos/" + receipt.id()))
				.andExpect(status().isNoContent());

		mockMvc.perform(get("/recibos/" + receipt.id()))
				.andExpect(status().isNotFound());
	}

	private record ReceiptResponse(Long id) {
	}

}
