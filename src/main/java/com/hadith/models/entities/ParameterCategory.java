package com.hadith.models.entities;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;


@Entity
@Table(name = "tbl_parameter_category") 
@Setter 
@Getter
public class ParameterCategory extends BaseEntity<String> implements Serializable {
    
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length=25, nullable = false, unique = true)
    private String code;

    @Column(length=100, nullable=false, unique = true)
    private String name;

    @Column(length=255)
    private String description;

    @Column(name="allow_add", nullable = false)
    private Boolean allowAdd;

    @Column(name="in_use", nullable = false)
    private Boolean inUse = false;

    @Column(name="is_active", nullable = false)
    private Boolean isActive = true;

    @Column(name="is_deleted", nullable = false)
    private Boolean isDeleted = false;

}