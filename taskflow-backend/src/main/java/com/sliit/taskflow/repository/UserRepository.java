package com.sliit.taskflow.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.sliit.taskflow.entity.Role;
import com.sliit.taskflow.entity.User;

@Repository
public interface UserRepository extends JpaRepository<User, String>, JpaSpecificationExecutor<User> {
    
    Optional<User> findByEmail(String email);
    
    Optional<User> findByUserId(String userId);
    
    List<User> findByRole(Role role);
    
    List<User> findByIsActiveTrue();
    
    List<User> findByRoleAndIsActiveTrue(Role role);
    
    @Query("SELECT u FROM User u WHERE u.role IN :roles AND u.isActive = true")
    List<User> findByRolesAndIsActiveTrue(@Param("roles") List<Role> roles);
    
    @Query("SELECT u FROM User u WHERE " +
           "(:role IS NULL OR u.role = :role) AND " +
           "(:isActive IS NULL OR u.isActive = :isActive) AND " +
           "(:search IS NULL OR " +
           "LOWER(u.firstName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(u.lastName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(u.email) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(u.userId) LIKE LOWER(CONCAT('%', :search, '%')))")
    List<User> findUsersWithFilters(@Param("role") Role role, 
                                  @Param("isActive") Boolean isActive, 
                                  @Param("search") String search);
    
    boolean existsByEmail(String email);
    
    boolean existsByUserId(String userId);
}