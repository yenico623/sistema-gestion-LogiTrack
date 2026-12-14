package com.logitrack.audit;

import com.logitrack.config.SpringContext;
import com.logitrack.model.enums.TipoOperacion;
import com.logitrack.service.AuditoriaService;
import jakarta.persistence.Entity;
import jakarta.persistence.PostLoad;
import jakarta.persistence.PostPersist;
import jakarta.persistence.PostRemove;
import jakarta.persistence.PostUpdate;
import org.hibernate.Hibernate;
import tools.jackson.databind.json.JsonMapper;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.time.temporal.Temporal;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.WeakHashMap;

public class AuditoriaListener {

    private static final JsonMapper MAPPER = JsonMapper.builder().build();
    private static final Map<Object, String> FOTOS = Collections.synchronizedMap(new WeakHashMap<>());

    @PostLoad
    public void alCargar(Object entidad) {
        FOTOS.put(entidad, aJson(entidad));
    }

    @PostPersist
    public void alInsertar(Object entidad) {
        String despues = aJson(entidad);
        registrar(TipoOperacion.INSERT, entidad, null, despues);
        FOTOS.put(entidad, despues);
    }

    @PostUpdate
    public void alActualizar(Object entidad) {
        String antes = FOTOS.get(entidad);
        String despues = aJson(entidad);
        registrar(TipoOperacion.UPDATE, entidad, antes, despues);
        FOTOS.put(entidad, despues);
    }

    @PostRemove
    public void alEliminar(Object entidad) {
        String antes = FOTOS.getOrDefault(entidad, aJson(entidad));
        registrar(TipoOperacion.DELETE, entidad, antes, null);
        FOTOS.remove(entidad);
    }

    private void registrar(TipoOperacion tipo, Object entidad, String antes, String despues) {
        SpringContext.getBean(AuditoriaService.class).registrar(
                tipo,
                Hibernate.getClass(entidad).getSimpleName(),
                obtenerId(entidad),
                antes,
                despues
        );
    }

    private String aJson(Object entidad) {
        Map<String, Object> datos = new LinkedHashMap<>();
        for (Field campo : Hibernate.getClass(entidad).getDeclaredFields()) {
            if (Modifier.isStatic(campo.getModifiers()) || campo.getName().equals("password")) {
                continue;
            }
            campo.setAccessible(true);
            Object valor;
            try {
                valor = campo.get(entidad);
            } catch (IllegalAccessException ex) {
                continue;
            }
            if (valor instanceof Collection<?>) {
                continue;
            }
            if (valor == null) {
                datos.put(campo.getName(), null);
            } else if (Hibernate.getClass(valor).isAnnotationPresent(Entity.class)) {
                datos.put(campo.getName() + "Id", obtenerId(valor));
            } else if (valor instanceof Enum<?> valorEnum) {
                datos.put(campo.getName(), valorEnum.name());
            } else if (valor instanceof Temporal) {
                datos.put(campo.getName(), valor.toString());
            } else {
                datos.put(campo.getName(), valor);
            }
        }
        return MAPPER.writeValueAsString(datos);
    }

    private Long obtenerId(Object entidad) {
        try {
            return (Long) entidad.getClass().getMethod("getId").invoke(entidad);
        } catch (Exception ex) {
            return null;
        }
    }
}
