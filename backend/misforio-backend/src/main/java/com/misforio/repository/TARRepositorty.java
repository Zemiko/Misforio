package com.misforio.repository;

import com.misforio.model.RequestStatus;
import com.misforio.model.TaskAssignmentRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
@Repository
public interface TARRepositorty extends JpaRepository<TaskAssignmentRequest, Long>
{
    List<TaskAssignmentRequest> findByTask_Id(Long taskId);
    List<TaskAssignmentRequest> findByStatus(RequestStatus status);
    List<TaskAssignmentRequest> findByTask_Project_IdAndStatus(Long projectId, RequestStatus status);
}
