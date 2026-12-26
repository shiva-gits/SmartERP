package com.smartERP.Backend.Entities;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "stock", uniqueConstraints = {
        @UniqueConstraint(columnNames = { "company_id", "sku" }),
        @UniqueConstraint(columnNames = { "company_id", "hsn_code" })
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Stock {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(name = "item_name", nullable = false)
    private String itemName;

    @Column(name = "sku", length = 50)
    private String sku;

    @Column(name = "hsn_code", length = 20)
    private String hsnCode;

    @Column(name = "unit", nullable = false, length = 20)
    private String unit;

    @Column(name = "purchase_price", nullable = false)
    private double purchasePrice;

    @Column(name = "selling_price", nullable = false)
    private double sellingPrice;

    @Column(nullable = false)
    private Integer quantity;

    @Column(name = "unit_price", nullable = false)
    private double unitPrice;

    @Column(name = "reorder_level", nullable = false)
    private Integer reorderLevel;

    @Column(name = "gst_rate", nullable = false)
    private double gstRate;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;
}