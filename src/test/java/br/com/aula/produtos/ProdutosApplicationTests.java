package br.com.aula.produtos;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:lojateste;MODE=MySQL;DB_CLOSE_DELAY=-1",
    "spring.datasource.username=sa", "spring.datasource.password=",
    "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
class ProdutosApplicationTests {
    @Autowired MockMvc mvc;

    @Test void cadastraELista() throws Exception {
        mvc.perform(post("/api/produtos").contentType(MediaType.APPLICATION_JSON)
            .content("{\"nome\":\"Teclado\",\"preco\":89.90,\"quantidade\":10}"))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.id").isNumber());
        mvc.perform(get("/api/produtos")).andExpect(status().isOk())
            .andExpect(jsonPath("$[0].nome").value("Teclado"));
    }

    @Test void rejeitaDadosInvalidos() throws Exception {
        mvc.perform(post("/api/produtos").contentType(MediaType.APPLICATION_JSON)
            .content("{\"nome\":\"\",\"preco\":-1,\"quantidade\":-2}"))
            .andExpect(status().isBadRequest());
    }

    @Test void entregaFrontend() throws Exception {
        mvc.perform(get("/index.html")).andExpect(status().isOk());
        mvc.perform(get("/produtos.html")).andExpect(status().isOk());
    }
}
