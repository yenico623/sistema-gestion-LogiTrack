package com.logitrack.service;

import com.logitrack.exception.BusinessException;
import com.logitrack.exception.ResourceNotFoundException;
import com.logitrack.model.Ciudad;
import com.logitrack.repository.BodegaRepository;
import com.logitrack.repository.CiudadRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CiudadService {

    private final CiudadRepository ciudadRepository;
    private final BodegaRepository bodegaRepository;
    private final UsuarioActualService usuarioActualService;

    @Transactional(readOnly = true)
    public List<Ciudad> listar() {
        return ciudadRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Ciudad buscar(Long id) {
        return ciudadRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ciudad no encontrada con id " + id));
    }

    @Transactional
    public Ciudad crear(Ciudad ciudad) {
        usuarioActualService.validarAdmin();
        ciudad.setId(null);
        return ciudadRepository.save(ciudad);
    }

    @Transactional
    public Ciudad actualizar(Long id, Ciudad datos) {
        usuarioActualService.validarAdmin();
        Ciudad ciudad = buscar(id);
        ciudad.setNombre(datos.getNombre());
        ciudad.setDepartamento(datos.getDepartamento());
        return ciudadRepository.save(ciudad);
    }

    @Transactional
    public void eliminar(Long id) {
        usuarioActualService.validarAdmin();
        buscar(id);
        if (bodegaRepository.existsByCiudadId(id)) {
            throw new BusinessException("No se puede eliminar la ciudad porque tiene bodegas asociadas");
        }
        ciudadRepository.deleteById(id);
    }
}
