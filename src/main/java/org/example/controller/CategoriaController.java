package org.example.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.example.dto.CategoriaDto;
import org.example.dto.CreateCategoriaRequest;
import org.example.entidades.Categoria;
import org.example.service.CategoriaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Controlador REST para la gestión de categorías
 *
 * Implementa las siguientes historias de usuario:
 * - HU-008: Crear Categorías Jerárquicas
 * - HU-009: Consultar Productos por Categoría
 */
@RestController
@RequestMapping("/api/v1/categorias")
@Slf4j
@Validated
@Tag(name = "Categorías", description = "API para gestión de categorías de productos del sistema")
public class CategoriaController extends BaseControllerImpl<Categoria, CategoriaDto, Long, CategoriaService> {

    private final CategoriaService categoriaService;

    public CategoriaController(CategoriaService categoriaService) {
        super(categoriaService);
        this.categoriaService = categoriaService;
    }

    /**
     * Crear nueva categoría con request específico
     */
    @Operation(
            summary = "Crear nueva categoría",
            description = "Registra una nueva categoría en el sistema con posibilidad de subcategorías"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Categoría creada exitosamente"),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos"),
            @ApiResponse(responseCode = "404", description = "Sucursal o categoría padre no encontrada")
    })
    @PostMapping("/request")
    public ResponseEntity<CategoriaDto> crearCategoria(
            @Valid @RequestBody CreateCategoriaRequest request) {
        log.info("POST /api/v1/categorias/request - Creando categoría: {}", request.getNombre());

        CategoriaDto categoriaCreada = categoriaService.crearCategoria(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(categoriaCreada);
    }

    /**
     * Actualizar categoría con request específico
     */
    @Operation(
            summary = "Actualizar categoría",
            description = "Modifica los datos de una categoría existente"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Categoría actualizada exitosamente"),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos o referencia circular"),
            @ApiResponse(responseCode = "404", description = "Categoría no encontrada")
    })
    @PutMapping("/{id}/request")
    public ResponseEntity<CategoriaDto> actualizarCategoria(
            @Parameter(description = "ID único de la categoría") @PathVariable Long id,
            @Valid @RequestBody CreateCategoriaRequest request) {
        log.info("PUT /api/v1/categorias/{}/request - Actualizando categoría", id);

        CategoriaDto categoriaActualizada = categoriaService.actualizarCategoria(id, request);
        return ResponseEntity.ok(categoriaActualizada);
    }

    /**
     * Buscar categorías por nombre
     */
    @Operation(
            summary = "Buscar categorías por nombre",
            description = "Busca categorías que contengan el texto especificado en su nombre"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Búsqueda completada exitosamente")
    })
    @GetMapping("/buscar-por-nombre")
    public ResponseEntity<List<CategoriaDto>> buscarPorNombre(
            @Parameter(description = "Texto a buscar en el nombre") @RequestParam String nombre) {
        log.info("GET /api/v1/categorias/buscar-por-nombre?nombre={}", nombre);

        List<CategoriaDto> categorias = categoriaService.buscarPorNombre(nombre);
        return ResponseEntity.ok(categorias);
    }

    /**
     * Buscar categorías por sucursal
     */
    @Operation(
            summary = "Buscar categorías por sucursal",
            description = "Obtiene todas las categorías de una sucursal específica"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Búsqueda completada exitosamente")
    })
    @GetMapping("/buscar-por-sucursal")
    public ResponseEntity<List<CategoriaDto>> buscarPorSucursal(
            @Parameter(description = "ID de la sucursal") @RequestParam Long sucursalId) {
        log.info("GET /api/v1/categorias/buscar-por-sucursal?sucursalId={}", sucursalId);

        List<CategoriaDto> categorias = categoriaService.buscarPorSucursal(sucursalId);
        return ResponseEntity.ok(categorias);
    }

    /**
     * Obtener categorías principales
     */
    @Operation(
            summary = "Obtener categorías principales",
            description = "Obtiene las categorías que no tienen categoría padre (categorías raíz)"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Categorías principales obtenidas exitosamente")
    })
    @GetMapping("/principales")
    public ResponseEntity<List<CategoriaDto>> obtenerCategoriasPrincipales() {
        log.info("GET /api/v1/categorias/principales - Obteniendo categorías principales");

        List<CategoriaDto> categorias = categoriaService.obtenerCategoriasPrincipales();
        return ResponseEntity.ok(categorias);
    }

    // Implementación de métodos abstractos de BaseControllerImpl
    @Override
    protected CategoriaDto convertToDto(Categoria entity) {
        return categoriaService.obtenerCategoriaPorId(entity.getId());
    }

    @Override
    protected Categoria convertToEntity(CategoriaDto dto) {
        // Note: This is a simplified conversion for basic CRUD operations
        // For complex creation, use the specific request endpoints
        throw new UnsupportedOperationException("Use /request endpoints for creating/updating categories with full data");
    }

    @Override
    protected List<CategoriaDto> convertToDtoList(List<Categoria> entities) {
        return entities.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
}