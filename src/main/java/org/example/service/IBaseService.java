package org.example.service;

import org.example.entidades.Base;

import java.io.Serializable;
import java.util.List;

public interface IBaseService<E extends Base, ID extends Serializable> {
    E create(E entity);
    E getById(ID id);
    List<E> getAll();
    void deleteById(ID id);
    E update(E entity);
}