package com.staytrack.modules.tenant;

import com.staytrack.common.enums.TenantStatus;
import com.staytrack.modules.tenant.dto.TenantRequestDTO;
import com.staytrack.modules.tenant.dto.TenantResponseDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/tenants")
public class TenantController {

    @Autowired
    private TenantService tenantService;

    @PostMapping
    public TenantResponseDTO createTenant(@RequestBody TenantRequestDTO request) {
        return tenantService.createTenant(request);
    }

    @GetMapping
    public List<TenantResponseDTO> getAllTenants() {
        return tenantService.getAllTenants();
    }

    @GetMapping("/{id}")
    public ResponseEntity<TenantResponseDTO> getTenantById(@PathVariable UUID id) {
        TenantResponseDTO tenant = tenantService.getTenantById(id);
        return tenant != null ? ResponseEntity.ok(tenant) : ResponseEntity.notFound().build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<TenantResponseDTO> updateTenant(@PathVariable UUID id,
                                                          @RequestBody TenantRequestDTO request) {
        TenantResponseDTO updated = tenantService.updateTenant(id, request);
        return updated != null ? ResponseEntity.ok(updated) : ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTenant(@PathVariable UUID id) {
        boolean deleted = tenantService.deleteTenant(id);
        return deleted ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<TenantResponseDTO> updateTenantStatus(
        @PathVariable UUID id,
        @RequestParam String status) {

    TenantStatus tenantStatus;
    try {
        tenantStatus = TenantStatus.valueOf(status.toUpperCase()); 
    } catch (IllegalArgumentException e) {
        return ResponseEntity.badRequest().build(); 
    }

    TenantResponseDTO updated = tenantService.updateTenantStatus(id, tenantStatus);
    return updated != null ? ResponseEntity.ok(updated) : ResponseEntity.notFound().build();
}
}