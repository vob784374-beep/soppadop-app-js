package com.contentapp.repository;

import com.contentapp.entity.ResourceOwnership;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ResourceOwnershipRepository extends JpaRepository<ResourceOwnership, Long> {
    Optional<ResourceOwnership> findByResourceTypeAndResourceId(String resourceType, Long resourceId);
    List<ResourceOwnership> findByOwnerId(Long ownerId);
    List<ResourceOwnership> findByResourceType(String resourceType);
    boolean existsByResourceTypeAndResourceIdAndOwnerId(String resourceType, Long resourceId, Long ownerId);
}