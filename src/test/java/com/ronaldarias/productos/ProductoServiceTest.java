package com.ronaldarias.productos;

import com.ronaldarias.productos.dto.ProductoRequest;
import com.ronaldarias.productos.exception.ConflictoException;
import com.ronaldarias.productos.exception.RecursoNoEncontradoException;
import com.ronaldarias.productos.model.Producto;
import com.ronaldarias.productos.repository.ProductoRepository;
import com.ronaldarias.productos.service.ProductoService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductoServiceTest {

    @Mock
    private ProductoRepository repositorio;

    @InjectMocks
    private ProductoService servicio;

    private final ProductoRequest request =
            new ProductoRequest("ELE-101", "Mouse inalámbrico", "Electrónica", new BigDecimal("45000"), 10);

    @Test
    void rechazaSkuDuplicado() {
        when(repositorio.existsBySku("ELE-101")).thenReturn(true);

        assertThatThrownBy(() -> servicio.crear(request)).isInstanceOf(ConflictoException.class);
        verify(repositorio, never()).save(any());
    }

    @Test
    void creaProductoNuevo() {
        when(repositorio.existsBySku("ELE-101")).thenReturn(false);
        when(repositorio.save(any(Producto.class))).thenAnswer(inv -> inv.getArgument(0));

        var creado = servicio.crear(request);

        assertThat(creado.sku()).isEqualTo("ELE-101");
        assertThat(creado.stock()).isEqualTo(10);
    }

    @Test
    void noPermiteStockNegativo() {
        var producto = new Producto("ELE-101", "Mouse", "Electrónica", BigDecimal.TEN, 3);
        when(repositorio.findById(1L)).thenReturn(Optional.of(producto));

        assertThatThrownBy(() -> servicio.ajustarStock(1L, -4))
                .isInstanceOf(ConflictoException.class)
                .hasMessageContaining("Stock insuficiente");
        assertThat(producto.getStock()).isEqualTo(3);
    }

    @Test
    void productoInexistenteLanzaNoEncontrado() {
        when(repositorio.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> servicio.obtener(99L)).isInstanceOf(RecursoNoEncontradoException.class);
    }
}
