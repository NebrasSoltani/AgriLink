package com.agrilink.agriculturalmanagementservice.openfeign;

import com.agrilink.agriculturalmanagementservice.dto.UserMS1ResponseDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "user-management-service", url = "${MS1_SERVICE_URL:http://user-management-service:8083}")
public interface UserManagementClient {

    @GetMapping("/api/ms1/users/me")
    UserMS1ResponseDTO getConnectedUser(@RequestHeader(HttpHeaders.AUTHORIZATION) String authorizationHeader);
}
