package com.hadith.models.entities;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;


@Entity
@Table(name = "tbl_parameter") 
@Getter 
@Setter 
public class Parameter extends BaseEntity<String> implements Serializable {
    
    private static final long serialVersionUID = 1L;

    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name= "category_id", nullable = false)
    private ParameterCategory category;

    @Column(nullable = false)
    private String code;

    @Column(length=100, nullable=false, unique = true)
    private String name;

    @Column(length=255)
    private String description;

    @Column(name="sort_order", nullable = false)
    private Integer sortOrder = 0;

    @Column(name = "in_use", nullable = false)
    private Boolean inUse;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive;

    @Column(name = "is_deleted", nullable = false)
    private Boolean isDeleted;

}