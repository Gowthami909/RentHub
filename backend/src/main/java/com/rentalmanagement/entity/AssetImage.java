package com.rentalmanagement.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "asset_images")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AssetImage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 500)
    private String imageUrl;

    @Column(name = "is_primary", nullable = false)
    @Builder.Default
    private boolean primary = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "asset_id", nullable = false)
    private Asset asset;
}
