package com.coachingplatform.backend.dto.request;

import lombok.Getter;
import java.util.List;

@Getter
public class ReorderModulesRequest {
    // [ {id: "uuid1", orderIndex: 0}, {id: "uuid2", orderIndex: 1} ]
    private List<ModuleOrder> modules;

    @Getter
    public static class ModuleOrder {
        private String id;
        private int orderIndex;
    }
}