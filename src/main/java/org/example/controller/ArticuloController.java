package org.example.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.example.dto.ArticuloDto;
import org.example.dto.CreateArticuloRequest;
import org.example.entidades.Articulo;
import org.example.service.ArticuloService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Controlador REST para la gestión de artículos
 *
 * Implementa las siguientes historias de usuario:
 * - HU-006: Gestionar Artículos del Catálogo
 * - HU-007: Consultar Stock de Productos
 */
@RestController
@RequestMapping("/api/v1/articulos")
@Slf4j
@Validated
@Tag(name = "Artículos", description = "API para gestión de productos e ingredientes del sistema")
public class ArticuloController extends BaseControllerImpl<Articulo, ArticuloDto, Long, ArticuloService> {

    private final ArticuloService articuloService;

    public ArticuloController(ArticuloService articuloService) {
        super(articuloService);
        this.articuloService = articuloService;
    }

    /**
     * Crear nuevo artículo (método específico que usa CreateArticuloRequest)
     */
    @Operation(
            summary = "Crear nuevo artículo con request específico",
            description = "Registra un nuevo artículo usando CreateArticuloRequest"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Artículo creado exitosamente"),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos"),
            @ApiResponse(responseCode = "404", description = "Unidad de medida o categoría no encontrada")
    })
    @PostMapping("/request")
    public ResponseEntity<ArticuloDto> crearArticuloConRequest(
            @Valid @RequestBody CreateArticuloRequest request) {
        log.info("POST /api/v1/articulos/request - Creando artículo: {}", request.getNombre());

        ArticuloDto articuloCreado = articuloService.crearArticulo(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(articuloCreado);
    }

    /**
     * Actualizar artículo (método específico que usa CreateArticuloRequest)
     */
    @Operation(
            summary = "Actualizar artículo con request específico",
            description = "Modifica un artículo usando CreateArticuloRequest"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Artículo actualizado exitosamente"),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos"),
            @ApiResponse(responseCode = "404", description = "Artículo no encontrado")
    })
    @PutMapping("/{id}/request")
    public ResponseEntity<ArticuloDto> actualizarArticuloConRequest(
            @Parameter(description = "ID único del artículo") @PathVariable Long id,
            @Valid @RequestBody CreateArticuloRequest request) {
        log.info("PUT /api/v1/articulos/{}/request - Actualizando artículo", id);

        ArticuloDto articuloActualizado = articuloService.actualizarArticulo(id, request);
        return ResponseEntity.ok(articuloActualizado);
    }

    // Los métodos CRUD básicos (getById, getAll, create, edit, deleteById) ahora son heredados de BaseControllerImpl

    /**
     * Buscar artículos por nombre
     */
    @Operation(
            summary = "Buscar artículos por nombre",
            description = "Busca artículos que contengan el texto especificado en su nombre"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Búsqueda completada exitosamente")
    })
    @GetMapping("/buscar-por-nombre")
    public ResponseEntity<List<ArticuloDto>> buscarPorNombre(
            @Parameter(description = "Texto a buscar en el nombre") @RequestParam String nombre) {
        log.info("GET /api/v1/articulos/buscar-por-nombre?nombre={}", nombre);

        List<ArticuloDto> articulos = articuloService.buscarPorNombre(nombre);
        return ResponseEntity.ok(articulos);
    }

    /**
     * Buscar artículos por tipo
     */
    @Operation(
            summary = "Buscar artículos por tipo",
            description = "Busca artículos según su tipo (INSUMO o MANUFACTURADO)"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Búsqueda completada exitosamente"),
            @ApiResponse(responseCode = "400", description = "Tipo de artículo inválido")
    })
    @GetMapping("/buscar-por-tipo")
    public ResponseEntity<List<ArticuloDto>> buscarPorTipo(
            @Parameter(description = "Tipo de artículo (INSUMO o MANUFACTURADO)") @RequestParam String tipo) {
        log.info("GET /api/v1/articulos/buscar-por-tipo?tipo={}", tipo);

        List<ArticuloDto> articulos = articuloService.buscarPorTipo(tipo);
        return ResponseEntity.ok(articulos);
    }

    // Implementación de métodos abstractos de BaseControllerImpl
    @Override
    protected ArticuloDto convertToDto(Articulo entity) {
        return articuloService.obtenerArticuloPorId(entity.getId());
    }

    @Override
    protected Articulo convertToEntity(ArticuloDto dto) {
        // Note: This is a simplified conversion for basic CRUD operations
        // For complex creation, use the specific request endpoints
        throw new UnsupportedOperationException("Use /request endpoints for creating/updating articles with full data");
    }

    @Override
    protected List<ArticuloDto> convertToDtoList(List<Articulo> entities) {
        return entities.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
}