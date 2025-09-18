package com.example.emailmanagement.repository;

import com.example.emailmanagement.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Tìm user theo email
     */
    Optional<User> findByEmail(String email);

    /**
     * Kiểm tra email đã tồn tại chưa
     */
    boolean existsByEmail(String email);

    /**
     * Tìm tất cả user theo status
     */
    List<User> findByStatus(User.Status status);

    /**
     * Tìm user theo tên (không phân biệt hoa thường)
     */
    List<User> findByNameContainingIgnoreCase(String name);

    /**
     * Tìm user active theo email
     */
    @Query("SELECT u FROM User u WHERE u.email = :email AND u.status = 'ACTIVE'")
    Optional<User> findActiveUserByEmail(@Param("email") String email);

    /**
     * Đếm số lượng user theo status
     */
    @Query("SELECT COUNT(u) FROM User u WHERE u.status = :status")
    long countByStatus(@Param("status") User.Status status);

    /**
     * Tìm user theo email hoặc tên
     */
    @Query("SELECT u FROM User u WHERE u.email LIKE %:searchTerm% OR u.name LIKE %:searchTerm%")
    List<User> findByEmailOrNameContaining(@Param("searchTerm") String searchTerm);
}
