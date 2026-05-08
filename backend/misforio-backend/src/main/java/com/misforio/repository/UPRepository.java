package com.misforio.repository;

import com.misforio.model.Project;
import com.misforio.model.Role;
import com.misforio.model.UserProject;
import com.misforio.model.UserProjectId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UPRepository extends JpaRepository<UserProject, UserProjectId>
{
    List<UserProject> findByProject_Id(Long projectId);
    List<UserProject> findByUser_Id(Long userId);
    List<UserProject> findByUser_Username(String username);
    boolean existsByUser_IdAndProject_Id(Long userId, Long projectId);
    Optional<UserProject> findByUser_IdAndProject_Id(Long userId, Long projectId);
    List<UserProject> findByProject_IdAndRoleIn(Long projectId, List<Role> roles);

}
