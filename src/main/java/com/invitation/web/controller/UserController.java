package com.invitation.web.controller;

import com.invitation.base.exception.LogicException;
import com.invitation.common.api.ApiResponse;
import com.invitation.facade.UserFacade;
import com.invitation.web.request.UserRequests.*;
import com.invitation.web.response.MeResponse;
import com.invitation.web.response.UserDetail;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import java.net.URI;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class UserController {
    private final UserFacade users;

    @PostMapping("/users")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<MeResponse> create(@Valid @RequestBody Create input) throws LogicException {
        var user = users.create(input);
        return ResponseEntity.created(URI.create("/api/users/" + user.getId())).body(user);
    }

    @GetMapping("/users/{id}")
    public UserDetail detail(@PathVariable Long id) throws LogicException {
        return users.detail(id);
    }

    @PutMapping("/users")
    public UserDetail edit(@Valid @RequestBody Edit input) throws LogicException {
        return users.edit(input);
    }

    @PatchMapping("/users/{id}/access")
    public UserDetail access(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id,
                             @Valid @RequestBody Access input) throws LogicException {
        return users.access(Long.valueOf(jwt.getSubject()), id, input);
    }

    @DeleteMapping("/users/{id}")
    public ApiResponse<Void> delete(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id,
                                    @RequestParam int updateCount) throws LogicException {
        users.delete(Long.valueOf(jwt.getSubject()), id, updateCount);
        return ApiResponse.ok(null);
    }

    @PutMapping("/auth/password")
    public ApiResponse<Void> password(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody Password input)
            throws LogicException {
        users.password(Long.valueOf(jwt.getSubject()), input);
        return ApiResponse.ok(null);
    }
}
