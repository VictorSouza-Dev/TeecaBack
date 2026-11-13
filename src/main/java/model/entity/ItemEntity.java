package model.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import model.entity.enums.Category;

import java.util.UUID;

@Entity
@Table(name = "items")
@Getter
@Setter
@NoArgsConstructor
public class ItemEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(nullable = false, unique = true)
    private UUID publicId;

    private String name;

    private String description;

    @Column(columnDefinition = "TEXT")
    private String longDescription;

    private double price;

    private int quantity;

    @Enumerated(EnumType.STRING)
    private Category category;

    @Column(unique = true)
    private String sku;

    private String size;

    private String itemCondition;

    private String storageLocation;

    @Column(columnDefinition = "bytea")
    @Basic(fetch = FetchType.EAGER)
    private byte[] imageData;

    private String mimeType;

    @PrePersist
    public void prePersist() {
        if (publicId == null) {
            publicId = UUID.randomUUID();
        }
    }
}