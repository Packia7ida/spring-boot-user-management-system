package org.example.repository;

import org.example.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public interface UserRepository extends JpaRepository<User, Long>, JpaSpecificationExecutor<User> {
    boolean existsByUsername(String username);

    @Query("SELECT u.username FROM User u")
    Set<String> findAllUsernames();

    @Query("SELECT t FROM User t WHERE t.id=:id")
    Optional<User> findById(Long id);

    @Query("SELECT t.id, t.password FROM User t WHERE t.username = :username")
    List<String> findByUsername(String username);
}