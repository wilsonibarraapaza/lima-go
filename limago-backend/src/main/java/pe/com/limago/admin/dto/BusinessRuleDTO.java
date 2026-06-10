package pe.com.limago.admin.dto;

public record BusinessRuleDTO(
        Long id,
        String ruleCode,
        String name,
        String description,
        String conditionExpression,
        String actionExpression,
        Integer priority,
        String status
) {}
