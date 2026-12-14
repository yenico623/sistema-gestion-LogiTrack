package com.logitrack.service;

import com.logitrack.exception.BusinessException;
import com.logitrack.exception.ResourceNotFoundException;
import com.logitrack.model.Categoria;
import com.logitrack.repository.CategoriaRepository;
import com.logitrack.repository.ProductoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioActualService usuarioActualService;

    @Transactional(readOnly = true)
    public List<Categoria> listar() {
        return categoriaRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Categoria buscar(Long id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categoría no encontrada con id " + id));
    }

    @Transactional
    public Categoria crear(Categoria categoria) {
        usuarioActualService.validarAdmin();
        if (categoriaRepository.existsByNombreIgnoreCase(categoria.getNombre())) {
            throw new BusinessException("Ya existe una categoría con el nombre " + categoria.getNombre());
        }
        categoria.setId(null);
        return categoriaRepository.save(categoria);
    }

    @Transactional
    public Categoria actualizar(Long id, Categoria datos) {
        usuarioActualService.validarAdmin();
        Categoria categoria = buscar(id);
        if (categoriaRepository.existsByNombreIgnoreCaseAndIdNot(datos.getNombre(), id)) {
            throw new BusinessException("Ya existe una categoría con el nombre " + datos.getNombre());
        }
        categoria.setNombre(datos.getNombre());
        return categoriaRepository.save(categoria);
    }

    @Transactional
    public void eliminar(Long id) {
        usuarioActualService.validarAdmin();
        buscar(id);
        if (productoRepository.existsByCategoriaId(id)) {
            throw new BusinessException("No se puede eliminar la categoría porque tiene productos asociados");
        }
        categoriaRepository.deleteById(id);
    }
}