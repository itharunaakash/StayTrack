package com.staytrack.modules.tenant;
import java.util.UUID;

import com.staytrack.common.enums.TenantStatus;
import com.staytrack.modules.tenant.dto.TenantRequestDTO;
import com.staytrack.modules.tenant.dto.TenantResponseDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class TenantService {

    @Autowired
    private TenantRepository tenantRepository;

  
    public TenantResponseDTO createTenant(TenantRequestDTO request) {
        Tenant tenant = new Tenant();
        tenant.setName(request.getName());
        tenant.setPhone(request.getPhone());
        tenant.setEmail(request.getEmail());
        tenant.setCheckInDate(request.getCheckInDate());
        tenant.setCheckOutDate(request.getCheckOutDate());
        tenant.setStatus(TenantStatus.ACTIVE);

        Tenant saved = tenantRepository.save(tenant);
        return mapToResponse(saved);
    }

    public List<TenantResponseDTO> getAllTenants() {
        return tenantRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public TenantResponseDTO getTenantById(UUID id) {
        return tenantRepository.findById(id)
                .map(this::mapToResponse)
                .orElse(null);
    }

    public TenantResponseDTO updateTenant(UUID id, TenantRequestDTO request) {
        return tenantRepository.findById(id)
                .map(existing -> {
                    existing.setName(request.getName());
                    existing.setPhone(request.getPhone());
                    existing.setEmail(request.getEmail());
                    existing.setCheckInDate(request.getCheckInDate());
                    existing.setCheckOutDate(request.getCheckOutDate());
                    Tenant updated = tenantRepository.save(existing);
                    return mapToResponse(updated);
                }).orElse(null);
    }


    public boolean deleteTenant(UUID id) {
        return tenantRepository.findById(id)
                .map(existing -> {
                    tenantRepository.delete(existing);
                    return true;
                }).orElse(false);
    }

    public TenantResponseDTO updateTenantStatus(UUID id, TenantStatus status) {
        return tenantRepository.findById(id)
                .map(existing -> {
                    existing.setStatus(status);
                    Tenant updated = tenantRepository.save(existing);
                    return mapToResponse(updated);
                }).orElse(null);
    }

    private TenantResponseDTO mapToResponse(Tenant tenant) {
        TenantResponseDTO response = new TenantResponseDTO();
        response.setId(tenant.getId());
        response.setName(tenant.getName());
        response.setEmail(tenant.getEmail());
        response.setPhone(tenant.getPhone());
        response.setCheckInDate(tenant.getCheckInDate());
        response.setCheckOutDate(tenant.getCheckOutDate());
        response.setStatus(tenant.getStatus()); 
        return response;
    }
}