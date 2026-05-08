package com.misforio.repository;
import com.misforio.model.Project;
import com.misforio.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PRepository extends JpaRepository<Project, Long>
{
    List<Project> findByDeletedFalse();
    Optional<Project> findByIdAndDeletedFalse(Long id);
    Optional<Project> findByInviteCodeAndDeletedFalse(String code);
    Page<Project> findByDeletedFalse(Pageable pageable);
}
