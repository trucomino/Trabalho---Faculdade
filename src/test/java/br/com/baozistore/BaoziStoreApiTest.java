package br.com.baozistore;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Teste automatizado do fluxo completo do estudo de caso:
 * cadastra o cliente, o produto e o pedido, consulta, atualiza e exclui.
 * Usa um banco H2 em memoria, separado do banco da aplicacao.
 */
@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = "spring.datasource.url=jdbc:h2:mem:baozistore-teste;DB_CLOSE_DELAY=-1")
class BaoziStoreApiTest {

    @Autowired
    private MockMvc mvc;

    private final ObjectMapper mapper = new ObjectMapper();

    private long criar(String url, String json) throws Exception {
        MvcResult r = mvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode body = mapper.readTree(r.getResponse().getContentAsString());
        return body.get("id").asLong();
    }

    @Test
    void fluxoCompletoDoEstudoDeCaso() throws Exception {
        long clienteId = criar("/clientes",
                "{\"nome\":\"Gabriel Torres Georgeto5457779\",\"clienteDesde\":\"2026-11-28\"}");
        long produtoId = criar("/produtos",
                "{\"nome\":\"Baozi Tradicional\",\"preco\":12.00,\"estoque\":true}");
        long pedidoId = criar("/pedidos",
                "{\"clienteId\":" + clienteId + ",\"produtoId\":" + produtoId + ",\"quantidade\":3}");

        mvc.perform(get("/clientes/" + clienteId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Gabriel Torres Georgeto5457779"))
                .andExpect(jsonPath("$.clienteDesde").value("2026-11-28"));
        mvc.perform(get("/produtos/" + produtoId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Baozi Tradicional"))
                .andExpect(jsonPath("$.estoque").value(true));
        mvc.perform(get("/pedidos/" + pedidoId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantidade").value(3));

        mvc.perform(get("/clientes")).andExpect(status().isOk()).andExpect(jsonPath("$").isArray());
        mvc.perform(get("/produtos")).andExpect(status().isOk()).andExpect(jsonPath("$").isArray());
        mvc.perform(get("/pedidos")).andExpect(status().isOk()).andExpect(jsonPath("$").isArray());

        mvc.perform(put("/pedidos/" + pedidoId).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"clienteId\":" + clienteId + ",\"produtoId\":" + produtoId + ",\"quantidade\":3}"))
                .andExpect(status().isOk());

        // nao pode excluir cliente que possui pedido
        mvc.perform(delete("/clientes/" + clienteId)).andExpect(status().isConflict());

        mvc.perform(delete("/pedidos/" + pedidoId)).andExpect(status().isOk());
        mvc.perform(delete("/clientes/" + clienteId)).andExpect(status().isOk());
        mvc.perform(delete("/produtos/" + produtoId)).andExpect(status().isOk());
        mvc.perform(get("/clientes/" + clienteId)).andExpect(status().isNotFound());
    }

    @Test
    void pedidoInvalidoDeveSerRecusado() throws Exception {
        long clienteId = criar("/clientes", "{\"nome\":\"Cliente Teste\",\"clienteDesde\":\"2026-01-10\"}");
        long produtoId = criar("/produtos", "{\"nome\":\"Baozi Teste\",\"preco\":5.00,\"estoque\":true}");

        // cliente inexistente
        mvc.perform(post("/pedidos").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"clienteId\":99999,\"produtoId\":" + produtoId + ",\"quantidade\":1}"))
                .andExpect(status().isBadRequest());
        // produto inexistente
        mvc.perform(post("/pedidos").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"clienteId\":" + clienteId + ",\"produtoId\":99999,\"quantidade\":1}"))
                .andExpect(status().isBadRequest());
        // quantidade invalida
        mvc.perform(post("/pedidos").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"clienteId\":" + clienteId + ",\"produtoId\":" + produtoId + ",\"quantidade\":0}"))
                .andExpect(status().isBadRequest());
    }
}
