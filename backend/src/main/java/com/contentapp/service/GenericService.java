package com.contentapp.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.Optional;

public interface GenericService<T, ID, R, C, U> {
    
    List<R> findAll();
    
    List<R> findAll(Sort sort);
    
    Page<R> findAll(Pageable pageable);
    
    Optional<R> findById(ID id);
    
    R create(C request);
    
    R update(ID id, U request);
    
    void delete(ID id);
    
    boolean existsById(ID id);
}