package org.example.controller;

import org.example.entidades.Base;
import org.example.service.IBaseService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.Serializable;
import java.util.List;

public abstract class BaseControllerImpl<E extends Base, D, ID extends Serializable, S extends IBaseService<E, ID>> implements BaseController<D, ID> {

    private static final Logger logger = LoggerFactory.getLogger(BaseControllerImpl.class);
    protected S service;

    public BaseControllerImpl(S service) {
        this.service = service;
    }

    // Abstract methods for DTO conversion - to be implemented by subclasses
    protected abstract D convertToDto(E entity);
    protected abstract E convertToEntity(D dto);
    protected abstract List<D> convertToDtoList(List<E> entities);

    @GetMapping("/{id}")
    @Override
    public ResponseEntity<D> getById(@PathVariable ID id) {
        logger.info("INICIO GET BY ID {}", id);
        E entity = service.getById(id);
        return ResponseEntity.ok(convertToDto(entity));
    }

    @GetMapping
    @Override
    public ResponseEntity<List<D>> getAll() {
        logger.info("INICIO GET ALL");
        List<E> entities = service.getAll();
        return ResponseEntity.ok(convertToDtoList(entities));
    }

    @PostMapping()
    @Override
    public ResponseEntity<D> create(@RequestBody D dto) {
        logger.info("INICIO CREATE {}", dto.getClass());
        E entity = convertToEntity(dto);
        E savedEntity = service.create(entity);
        return ResponseEntity.ok(convertToDto(savedEntity));
    }

    @PutMapping("/{id}")
    @Override
    public ResponseEntity<D> edit(@RequestBody D dto, @PathVariable ID id) {
        logger.info("INICIO EDIT {} with ID {}", dto.getClass(), id);
        E entity = convertToEntity(dto);
        E updatedEntity = service.update(entity);
        return ResponseEntity.ok(convertToDto(updatedEntity));
    }

    @DeleteMapping("/{id}")
    @Override
    public ResponseEntity<?> deleteById(@PathVariable ID id) {
        logger.info("INICIO DELETE BY ID {}", id);
        service.deleteById(id);
        return ResponseEntity.ok().build();
    }
}