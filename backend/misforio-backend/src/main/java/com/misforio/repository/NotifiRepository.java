package com.misforio.repository;

import com.misforio.model.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotifiRepository extends JpaRepository<Notification, Long>
{
    List<Notification> findByUser_EmailOrderByCreatedAtDesc(String email);
    List<Notification> findByUser_EmailAndReadFalse(String email);
}
