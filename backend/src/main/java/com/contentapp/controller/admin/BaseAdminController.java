package com.contentapp.controller.admin;

import com.contentapp.dto.ApiResponse;
import com.contentapp.service.GenericService;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@AllArgsConstructor
public abstract class BaseAdminController<T, ID, R, C, U, S extends GenericService<T, ID, R, C, U>> {

    protected final S service;
    
    protected abstract String getResourceName();

    @GetMapping
    public ResponseEntity<ApiResponse<List<R>>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir
    ) {
        Sort sort = sortDir.equalsIgnoreCase("asc") 
                ? Sort.by(sortBy).ascending() 
                : Sort.by(sortBy).descending();
        
        List<R> entities = service.findAll(sort);
        return ResponseEntity.ok(ApiResponse.success(entities));
    }

    @GetMapping("/paginated")
    public ResponseEntity<ApiResponse<Page<R>>> getAllPaginated(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir
    ) {
        Sort sort = sortDir.equalsIgnoreCase("asc") 
                ? Sort.by(sortBy).ascending() 
                : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        
        Page<R> entities = service.findAll(pageable);
        return ResponseEntity.ok(ApiResponse.success(entities));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<R>> getById(@PathVariable ID id) {
        return service.findById(id)
                .map(entity -> ResponseEntity.ok(ApiResponse.success(entity)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<ApiResponse<R>> create(@RequestBody C request) {
        R created = service.create(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(getResourceName() + " created successfully", created));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<R>> update(@PathVariable ID id, @RequestBody U request) {
        R updated = service.update(id, request);
        return ResponseEntity.ok(ApiResponse.success(getResourceName() + " updated successfully", updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable ID id) {
        service.delete(id);
        return ResponseEntity.ok(ApiResponse.success(getResourceName() + " deleted successfully", null));
    }
}