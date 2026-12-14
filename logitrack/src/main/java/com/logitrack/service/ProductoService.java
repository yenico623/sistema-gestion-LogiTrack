package com.logitrack.service;

import com.logitrack.dto.request.ProductoRequest;
import com.logitrack.dto.response.ProductoResponse;
import com.logitrack.exception.BusinessException;
import com.logitrack.exception.ResourceNotFoundException;
import com.logitrack.model.Categoria;
import com.logitrack.model.Producto;
import com.logitrack.repository.CategoriaRepository;
import com.logitrack.repository.InventarioBodegaRepository;
import com.logitrack.repository.ProductoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;
    private final InventarioBodegaRepository inventarioRepository;
    private final UsuarioActualService usuarioActualService;

    @Transactional(readOnly = true)
    public List<ProductoResponse> listar(Long categoriaId) {
        List<Producto> productos = categoriaId == null
                ? productoRepository.findAll()
                : productoRepository.findByCategoriaId(categoriaId);
        return productos.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public ProductoResponse obtener(Long id) {
        return toResponse(buscarEntidad(id));
    }

    @Transactional(readOnly = true)
    public Producto buscarEntidad(Long id) {
        return productoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado con id " + id));
    }

    @Transactional
    public ProductoResponse crear(ProductoRequest request) {
        usuarioActualService.validarAdmin();
        if (productoRepository.existsBySku(request.sku())) {
            throw new BusinessException("Ya existe un producto con el SKU " + request.sku());
        }
        Producto producto = new Producto();
        aplicarDatos(producto, request);
        return toResponse(productoRepository.save(producto));
    }

    @Transactional
    public ProductoResponse actualizar(Long id, ProductoRequest request) {
        usuarioActualService.validarAdmin();
        Producto producto = buscarEntidad(id);
        if (productoRepository.existsBySkuAndIdNot(request.sku(), id)) {
            throw new BusinessException("Ya existe un producto con el SKU " + request.sku());
        }
        aplicarDatos(producto, request);
        return toResponse(productoRepository.save(producto));
    }

    @Transactional
    public void eliminar(Long id) {
        usuarioActualService.validarAdmin();
        buscarEntidad(id);
        if (inventarioRepository.existsByProductoId(id)) {
            throw new BusinessException("No se puede eliminar el producto porque tiene inventario en bodegas");
        }
        productoRepository.deleteById(id);
    }

    private void aplicarDatos(Producto producto, ProductoRequest request) {
        Categoria categoria = categoriaRepository.findById(request.categoriaId())
                .orElseThrow(() -> new ResourceNotFoundException("Categoría no encontrada con id " + request.categoriaId()));
        producto.setSku(request.sku());
        producto.setNombre(request.nombre());
        producto.setPrecio(request.precio());
        producto.setCategoria(categoria);
    }

    private ProductoResponse toResponse(Producto producto) {
        Long stock = inventarioRepository.sumarStockPorProducto(producto.getId());
        return ProductoResponse.from(producto, stock.intValue());
    }
}