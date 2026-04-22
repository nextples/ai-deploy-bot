package org.nextples.gitlabadapterservice.infrastructure.gitlab.dto;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Singular;

@Getter
@Builder
public class GitLabCreatePipelineRequest {

    private final String ref;

    @Singular("variable")
    private final Map<String, String> variables;

    public RequestBody toRequestBody() {
        List<Map<String, String>> requestVariables = variables.entrySet()
                .stream()
                .map(entry -> {
                    Map<String, String> variable = new LinkedHashMap<>();
                    variable.put("key", entry.getKey());
                    variable.put("value", entry.getValue());
                    return variable;
                })
                .toList();
        return new RequestBody(requestVariables);
    }

    @Getter
    @AllArgsConstructor
    public static class RequestBody {

        private final List<Map<String, String>> variables;
    }
}
