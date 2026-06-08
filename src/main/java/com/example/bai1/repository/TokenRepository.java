package com.example.bai1.repository;

import com.example.bai1.model.Token;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TokenRepository extends JpaRepository<Token, Long> {

    Optional<Token> findByTokenValue(String tokenValue);

    @Query("""
            select t from Token t
            where t.employee.id = :employeeId
            and t.revoked = false
            and t.expired = false
            """)
    List<Token> findAllValidTokensByEmployeeId(@Param("employeeId") Long employeeId);
}
