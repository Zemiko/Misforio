package com.misforio.repository;
import com.misforio.model.Task;
import com.misforio.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface URepository extends JpaRepository<User, Long>
{
    Optional<User> findByUsernameAndDeletedFalse(String username);
    Optional<User> findByEmailAndDeletedFalse(String email);
    Optional<User> findByIdAndDeletedFalse(Long id);
    Page<User> findByDeletedFalse(Pageable pageable);
    Optional<User> findByToken(String token);
    Optional<User> findByResetPassToken(String resetPassToken);
}
