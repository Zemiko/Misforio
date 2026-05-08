package com.misforio.repository;

import com.misforio.model.InvitationStatus;
import com.misforio.model.ProjectInvitation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InvRepository extends JpaRepository<ProjectInvitation, Long>
{
    List<ProjectInvitation> findByEmailAndStatus(String email, InvitationStatus status);
}
