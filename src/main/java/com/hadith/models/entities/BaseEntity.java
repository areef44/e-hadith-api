package com.hadith.models.entities;

import java.time.Instant;

import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import jakarta.persistence.Column;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.MappedSuperclass;
import lombok.Data;

@MappedSuperclass
@Data
@EntityListeners(AuditingEntityListener.class) 
public class BaseEntity<T> {
    
    @CreatedBy 
    @Column(updatable = false)
    protected T CreatedBy;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    protected Instant createdDate;

    @LastModifiedBy 
    protected T updatedBy;

    @LastModifiedDate 
    @Column(nullable = false)
    protected Instant updatedDate;
}
