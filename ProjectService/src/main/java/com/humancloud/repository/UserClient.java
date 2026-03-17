package com.humancloud.repository;

import com.humancloud.dto.UserDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(name = "USER-SERVICE")
public interface UserClient {

    @GetMapping("/user")
    List<UserDto> getUsersByIds(@RequestParam("ids") List<Long> ids);
}