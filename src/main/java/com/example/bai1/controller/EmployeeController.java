package com.example.bai1.controller;

import com.example.bai1.model.Employee;
import com.example.bai1.model.Role;
import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    @GetMapping("/me")
    public CurrentEmployeeResponse me(@AuthenticationPrincipal Employee employee) {
        List<String> roles = employee.getRoles().stream()
                .map(Role::getName)
                .toList();
        return new CurrentEmployeeResponse(employee.getId(), employee.getUsername(), employee.isActive(), roles);
    }

    public record CurrentEmployeeResponse(Long id, String username, boolean active, List<String> roles) {
    }
}
