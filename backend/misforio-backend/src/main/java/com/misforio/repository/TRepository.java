package com.misforio.repository;

import com.misforio.model.Task;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface TRepository extends JpaRepository<Task,Long>
{
    List<Task> findByProject_IdAndDeletedFalse(Long project_id);
    List<Task> findByAssignedUsers_IdAndDeletedFalse(Long userId);
    List<Task> findByDeletedFalse();
    Optional<Task> findByIdAndDeletedFalse(Long id);
    Page<Task> findByDeletedFalse(Pageable pageable);

}
