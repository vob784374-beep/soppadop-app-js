package com.contentapp.service;

import com.contentapp.mapper.GenericMapper;
import com.contentapp.repository.GenericRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RequiredArgsConstructor
public abstract class GenericServiceImpl<T, ID, R, C, U, M extends GenericMapper<T, R, C, U>, RPO extends GenericRepository<T, ID>> 
        implements GenericService<T, ID, R, C, U> {

    protected final RPO repository;
    protected final M mapper;

    @Override
    public List<R> findAll() {
        return repository.findAll().stream()
                .map(mapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<R> findAll(Sort sort) {
        return repository.findAll(sort).stream()
                .map(mapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public Page<R> findAll(Pageable pageable) {
        return repository.findAll(pageable)
                .map(mapper::toResponse);
    }

    @Override
    public Optional<R> findById(ID id) {
        return repository.findById(id)
                .map(mapper::toResponse);
    }

    @Override
    @Transactional
    public R create(C request) {
        T entity = mapper.fromCreateRequest(request);
        entity = repository.save(entity);
        return mapper.toResponse(entity);
    }

    @Override
    @Transactional
    public R update(ID id, U request) {
        T entity = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Entity not found with id: " + id));
        
        entity = mapper.fromUpdateRequest(entity, request);
        entity = repository.save(entity);
        return mapper.toResponse(entity);
    }

    @Override
    @Transactional
    public void delete(ID id) {
        if (!repository.existsById(id)) {
            throw new RuntimeException("Entity not found with id: " + id);
        }
        repository.deleteById(id);
    }

    @Override
    public boolean existsById(ID id) {
        return repository.existsById(id);
    }
}