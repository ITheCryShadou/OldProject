package com.example.template.controller;

import com.example.template.dto.AdminUserResponse;
import com.example.template.dto.ChangeStatusRequest;
import com.example.template.dto.ItemResponse;
import com.example.template.dto.StatisticsResponse;
import com.example.template.service.AdminService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/users")
    public List<AdminUserResponse> users() {
        return adminService.getAllUsers();
    }

    @PutMapping("/users/{id}/block")
    public AdminUserResponse blockUser(@PathVariable Long id) {
        return adminService.blockUser(id);
    }

    @PutMapping("/users/{id}/activate")
    public AdminUserResponse activateUser(@PathVariable Long id) {
        return adminService.activateUser(id);
    }

    @DeleteMapping("/items/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteItem(@PathVariable Long id) {
        adminService.deleteAnyItem(id);
    }

    @PutMapping("/items/{id}/status")
    public ItemResponse changeStatus(@PathVariable Long id, @Valid @RequestBody ChangeStatusRequest request) {
        return adminService.changeItemStatus(id, request.status());
    }

    @GetMapping("/statistics")
    public StatisticsResponse statistics() {
        return adminService.getStatistics();
    }
}
