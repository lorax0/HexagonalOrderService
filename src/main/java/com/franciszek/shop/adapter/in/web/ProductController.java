package com.franciszek.shop.adapter.in.web;

import com.franciszek.shop.application.port.in.CatalogManagement;
import com.franciszek.shop.application.port.in.CatalogManagement.NewProduct;
import com.franciszek.shop.application.port.in.ProductQueries;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;
import java.util.UUID;

import static com.franciszek.shop.adapter.in.web.ApiDocs.BASIC_AUTH;
import static com.franciszek.shop.adapter.in.web.ApiDocs.PROBLEM_JSON;

@RestController
@RequestMapping(path = "/api/products", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Products", description = "The catalog and its stock")
public class ProductController {

    private final ProductQueries productQueries;
    private final CatalogManagement catalogManagement;

    public ProductController(ProductQueries productQueries, CatalogManagement catalogManagement) {
        this.productQueries = productQueries;
        this.catalogManagement = catalogManagement;
    }

    @GetMapping
    @Operation(summary = "List products", description = "Sorted by name.")
    @ApiResponse(responseCode = "200", description = "All products")
    public List<ProductResponse> getProducts() {
        return productQueries.getProducts().stream()
                .map(ProductResponse::fromDomain)
                .toList();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a product")
    @ApiResponse(responseCode = "200", description = "The product")
    @ApiResponse(
            responseCode = "404",
            description = "No product with this id",
            content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
    public ProductResponse getProduct(@PathVariable UUID id) {
        return ProductResponse.fromDomain(productQueries.getProduct(id));
    }

    @PostMapping
    @Operation(summary = "Add a product")
    @SecurityRequirement(name = BASIC_AUTH)
    @ApiResponse(
            responseCode = "401",
            description = "Missing or invalid credentials",
            content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(
            responseCode = "403",
            description = "The user is not an admin",
            content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(
            responseCode = "201",
            description = "Product added",
            headers = @Header(name = "Location", description = "URL of the new product"))
    @ApiResponse(
            responseCode = "400",
            description = "Invalid or malformed request body",
            content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
    public ResponseEntity<ProductResponse> addProduct(@Valid @RequestBody ProductRequest request) {
        ProductResponse response = ProductResponse.fromDomain(
                catalogManagement.addProduct(new NewProduct(request.name(), request.unitPrice(), request.stock())));
        return ResponseEntity.created(URI.create("/api/products/" + response.id()))
                .body(response);
    }

    @PostMapping("/{id}/restock")
    @Operation(summary = "Add stock to a product")
    @SecurityRequirement(name = BASIC_AUTH)
    @ApiResponse(
            responseCode = "401",
            description = "Missing or invalid credentials",
            content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(
            responseCode = "403",
            description = "The user is not an admin",
            content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "200", description = "The product with its new stock")
    @ApiResponse(
            responseCode = "400",
            description = "Invalid quantity",
            content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(
            responseCode = "404",
            description = "No product with this id",
            content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
    public ProductResponse restock(@PathVariable UUID id, @Valid @RequestBody RestockRequest request) {
        return ProductResponse.fromDomain(catalogManagement.restock(id, request.quantity()));
    }
}
