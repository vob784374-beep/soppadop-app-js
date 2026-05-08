package com.contentapp.mapper;

public interface GenericMapper<E, R, C, U> {
    
    R toResponse(E entity);
    
    E fromCreateRequest(C request);
    
    E fromUpdateRequest(E entity, U request);
}