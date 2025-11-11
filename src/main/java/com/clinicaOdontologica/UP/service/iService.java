package com.clinicaOdontologica.UP.service;

import java.util.List;

public interface iService<T> {
    T guardar(T t);
    T buscar(Integer id);
    List<T> buscarTodos();
    void eliminar(Integer id);
    void actualizar(T t);
    T buscarGenerico(String key);
}