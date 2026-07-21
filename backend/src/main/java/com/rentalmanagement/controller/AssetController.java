package com.rentalmanagement.controller;

import com.rentalmanagement.constant.AppConstants;
import com.rentalmanagement.dto.request.AssetRequest;
import com.rentalmanagement.dto.response.AssetResponse;
import com.rentalmanagement.dto.response.PageResponse;
import com.rentalmanagement.service.AssetService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping(AppConstants.ASSET_API)
@Tag(name = "Assets", description = "Asset management APIs")
public class AssetController {

    private final AssetService assetService;

    public AssetController(AssetService assetService) {
        this.assetService = assetService;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('PROVIDER')")
    @Operation(summary = "Create asset with images")
    public ResponseEntity<AssetResponse> create(
            @Valid @RequestPart("asset") AssetRequest request,
            @RequestPart(value = "images", required = false) List<MultipartFile> images) {
        return ResponseEntity.status(HttpStatus.CREATED).body(assetService.create(request, images));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('PROVIDER','ADMIN')")
    @Operation(summary = "Update asset")
    public ResponseEntity<AssetResponse> update(@PathVariable Long id,
                                                 @Valid @RequestBody AssetRequest request) {
        return ResponseEntity.ok(assetService.update(id, request));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get asset by ID")
    public ResponseEntity<AssetResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(assetService.getById(id));
    }

    @GetMapping
    @Operation(summary = "Get all assets with pagination")
    public ResponseEntity<PageResponse<AssetResponse>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        return ResponseEntity.ok(assetService.getAll(page, size, sortBy, sortDir));
    }

    @GetMapping("/search")
    @Operation(summary = "Search assets")
    public ResponseEntity<PageResponse<AssetResponse>> search(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        return ResponseEntity.ok(assetService.search(name, categoryId, location, minPrice, maxPrice,
            page, size, sortBy, sortDir));
    }

    @GetMapping("/provider/{providerId}")
    @Operation(summary = "Get assets by provider")
    public ResponseEntity<PageResponse<AssetResponse>> getByProvider(
            @PathVariable Long providerId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(assetService.getByProvider(providerId, page, size));
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('PROVIDER')")
    @Operation(summary = "Get my assets")
    public ResponseEntity<PageResponse<AssetResponse>> getMyAssets(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(assetService.getMyAssets(page, size));
    }

    @PostMapping(value = "/{id}/images", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('PROVIDER')")
    @Operation(summary = "Add images to asset")
    public ResponseEntity<Void> addImages(@PathVariable Long id,
                                           @RequestParam("images") List<MultipartFile> images) {
        assetService.addImages(id, images);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{assetId}/images/{imageId}")
    @PreAuthorize("hasAnyRole('PROVIDER','ADMIN')")
    @Operation(summary = "Delete asset image")
    public ResponseEntity<Void> deleteImage(@PathVariable Long assetId, @PathVariable Long imageId) {
        assetService.deleteImage(assetId, imageId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('PROVIDER','ADMIN')")
    @Operation(summary = "Delete asset")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        assetService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/availability")
    @PreAuthorize("hasRole('PROVIDER')")
    @Operation(summary = "Toggle asset availability")
    public ResponseEntity<Void> toggleAvailability(@PathVariable Long id) {
        assetService.toggleAvailability(id);
        return ResponseEntity.noContent().build();
    }
}
