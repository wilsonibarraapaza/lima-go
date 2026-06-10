package pe.com.limago.admin.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.com.limago.admin.dto.BusinessRuleDTO;
import pe.com.limago.admin.dto.SystemParameterDTO;
import pe.com.limago.admin.service.AdminService;
import pe.com.limago.common.dto.ApiResponse;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/parameters")
    public ResponseEntity<ApiResponse<List<SystemParameterDTO>>> getParameters() {
        List<SystemParameterDTO> params = adminService.getAllParameters();
        return ResponseEntity.ok(new ApiResponse<>(true, "Parámetros del sistema", params));
    }

    @PutMapping("/parameters/{key}")
    public ResponseEntity<ApiResponse<SystemParameterDTO>> updateParameter(
            @PathVariable String key,
            @RequestParam String value) {
        SystemParameterDTO param = adminService.updateParameter(key, value);
        return ResponseEntity.ok(new ApiResponse<>(true, "Parámetro actualizado", param));
    }

    @GetMapping("/rules")
    public ResponseEntity<ApiResponse<List<BusinessRuleDTO>>> getRules() {
        List<BusinessRuleDTO> rules = adminService.getAllRules();
        return ResponseEntity.ok(new ApiResponse<>(true, "Reglas de negocio", rules));
    }
}
