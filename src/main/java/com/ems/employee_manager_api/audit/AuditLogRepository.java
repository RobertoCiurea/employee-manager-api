package com.ems.employee_manager_api.audit;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog,Long> {

    //get last audit log from database
    Optional<AuditLog> findTopByOrderByIdDesc();

    List<AuditLog> findByIdGreaterThanOrderByIdAsc(Long id, Pageable pageable);
}
