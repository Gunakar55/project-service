package com.humancloud.dto;

import lombok.Data;

import java.util.List;

@Data
public class AssignUsersRequest {
    private List<Long> userIds;
}