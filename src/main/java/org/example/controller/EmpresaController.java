package org.example.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.example.dto.CreateEmpresaRequest;
import org.example.dto.EmpresaDto;
import org.example.entidades.Empresa;
import org.example.service.EmpresaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Controlador REST para la gestión de empresas
 *
 * Expone endpoints REST para las historias de usuario:
 * - HU-001: Crear Nueva Empresa
 * - HU-002: Consultar Información de Empresa
 * - HU-003: Actualizar Datos de Empresa
 */
@RestController
@RequestMapping("/api/v1/empresas")
@Slf4j
@Validated
@Tag(name = "Empresas", description = "API para gestión de empresas del sistema")
public class EmpresaController extends BaseControllerImpl<Empresa, EmpresaDto, Long, EmpresaService> {

    private final EmpresaService empresaService;

    public EmpresaController(EmpresaService empresaService) {
        super(empresaService);
        this.empresaService = empresaService;
    }

    /**
     * HU-001: Crear Nueva Empresa (método específico que usa CreateEmpresaRequest)
     *
     * POST /api/v1/empresas/request
     */
    @Operation(
            summary = "Crear nueva empresa con request específico",
            description = "Registra una nueva empresa en el sistema usando CreateEmpresaRequest"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Empresa creada exitosamente"),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos"),
            @ApiResponse(responseCode = "409", description = "Ya existe empresa con el mismo CUIL")
    })
    @PostMapping("/request")
    public ResponseEntity<EmpresaDto> crearEmpresaConRequest(
            @Valid @RequestBody CreateEmpresaRequest request) {
        log.info("POST /api/v1/empresas/request - Creando empresa: {}", request.getNombre());

        EmpresaDto empresaCreada = empresaService.crearEmpresa(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(empresaCreada);
    }

    // Los métodos CRUD básicos (getById, getAll, create, edit, deleteById) ahora son heredados de BaseControllerImpl

    /**
     * HU-003: Actualizar Datos de Empresa (método específico que usa CreateEmpresaRequest)
     *
     * PUT /api/v1/empresas/{id}/request
     */
    @Operation(
            summary = "Actualizar empresa con request específico",
            description = "Modifica los datos de una empresa existente usando CreateEmpresaRequest"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Empresa actualizada exitosamente"),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos"),
            @ApiResponse(responseCode = "404", description = "Empresa no encontrada"),
            @ApiResponse(responseCode = "409", description = "CUIL ya existe en otra empresa")
    })
    @PutMapping("/{id}/request")
    public ResponseEntity<EmpresaDto> actualizarEmpresaConRequest(
            @Parameter(description = "ID único de la empresa") @PathVariable Long id,
            @Valid @RequestBody CreateEmpresaRequest request) {
        log.info("PUT /api/v1/empresas/{}/request - Actualizando empresa", id);

        EmpresaDto empresaActualizada = empresaService.actualizarEmpresa(id, request);
        return ResponseEntity.ok(empresaActualizada);
    }

    /**
     * HU-002: Buscar empresa por nombre
     *
     * GET /api/v1/empresas/buscar-por-nombre
     */
    @Operation(
            summary = "Buscar empresa por nombre",
            description = "Busca una empresa específica por su nombre exacto"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Empresa encontrada"),
            @ApiResponse(responseCode = "404", description = "Empresa no encontrada")
    })
    @GetMapping("/buscar-por-nombre")
    public ResponseEntity<EmpresaDto> buscarPorNombre(
            @Parameter(description = "Nombre exacto de la empresa") @RequestParam String nombre) {
        log.info("GET /api/v1/empresas/buscar-por-nombre?nombre={}", nombre);

        EmpresaDto empresa = empresaService.buscarPorNombre(nombre);
        return ResponseEntity.ok(empresa);
    }

    /**
     * HU-002: Buscar empresas por razón social
     *
     * GET /api/v1/empresas/buscar-por-razon-social
     */
    @Operation(
            summary = "Buscar empresas por razón social",
            description = "Busca empresas que contengan el texto especificado en su razón social"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Búsqueda completada exitosamente")
    })
    @GetMapping("/buscar-por-razon-social")
    public ResponseEntity<List<EmpresaDto>> buscarPorRazonSocial(
            @Parameter(description = "Texto a buscar en la razón social") @RequestParam String razonSocial) {
        log.info("GET /api/v1/empresas/buscar-por-razon-social?razonSocial={}", razonSocial);

        List<EmpresaDto> empresas = empresaService.buscarPorRazonSocial(razonSocial);
        return ResponseEntity.ok(empresas);
    }

    // El método deleteById ahora es heredado de BaseControllerImpl

    // Implementación de métodos abstractos de BaseControllerImpl
    @Override
    protected EmpresaDto convertToDto(Empresa entity) {
        return empresaService.obtenerEmpresaPorId(entity.getId());
    }

    @Override
    protected Empresa convertToEntity(EmpresaDto dto) {
        return Empresa.builder()
                .id(dto.getId())
                .nombre(dto.getNombre())
                .razonSocial(dto.getRazonSocial())
                .cuil(dto.getCuil())
                .eliminado(dto.isEliminado())
                .build();
    }

    @Override
    protected List<EmpresaDto> convertToDtoList(List<Empresa> entities) {
        return entities.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
}