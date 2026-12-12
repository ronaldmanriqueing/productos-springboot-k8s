package com.ronaldarias.productos;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Pruebas de integración sobre la API completa con base de datos H2 en memoria. */
@SpringBootTest
@AutoConfigureMockMvc
class ProductoApiTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void flujoCrearAjustarYConsultarStockBajo() throws Exception {
        var json = """
                {"sku":"HER-401","nombre":"Taladro percutor","categoria":"Herramientas","precio":349000,"stock":6}
                """;
        var respuesta = mvc.perform(post("/api/productos").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/api/productos/")))
                .andReturn().getResponse().getHeader("Location");

        mvc.perform(post(respuesta + "/stock").contentType(MediaType.APPLICATION_JSON).content("{\"cantidad\":-4}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stock").value(2));

        mvc.perform(post(respuesta + "/stock").contentType(MediaType.APPLICATION_JSON).content("{\"cantidad\":-5}"))
                .andExpect(status().isConflict());

        mvc.perform(get("/api/productos/stock-bajo?umbral=3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.sku=='HER-401')]").exists());
    }

    @Test
    void validaLosDatosDeEntrada() throws Exception {
        var json = """
                {"sku":"malo","nombre":"X","categoria":"Aseo","precio":0,"stock":-1}
                """;
        mvc.perform(post("/api/productos").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail", containsString("sku")));
    }

    @Test
    void exponeSondasDeSaludParaKubernetes() throws Exception {
        mvc.perform(get("/actuator/health/readiness")).andExpect(status().isOk());
        mvc.perform(get("/actuator/health/liveness")).andExpect(status().isOk());
    }
}
