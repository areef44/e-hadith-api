package com.hadith.services;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import com.hadith.exceptions.BadRequestException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.hadith.dto.ParameterCategoryRequest;
import com.hadith.dto.ParameterCategoryResponse;
import com.hadith.dto.ParameterQueryFilterRequest;
import com.hadith.exceptions.DuplicateResourceException;
import com.hadith.exceptions.ResourceNotFoundException;
import com.hadith.models.entities.ParameterCategory;
import com.hadith.models.repository.ParameterCategoryRepo;

import jakarta.persistence.EntityNotFoundException;

import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ParameterCategoryService {

    private final ParameterCategoryRepo parameterCategoryRepo;

     private ParameterCategoryResponse toResponse(ParameterCategory parameterCategory) {
        return new ParameterCategoryResponse(
                parameterCategory.getId(),
                parameterCategory.getCode(),
                parameterCategory.getName(),
                parameterCategory.getDescription(),
                parameterCategory.getAllowAdd(),
                parameterCategory.getInUse(),
                parameterCategory.getIsActive());
    }

    private void apply(ParameterCategory parameterCategory, ParameterCategoryRequest parameterCategoryRequest) {
        parameterCategory.setCode(parameterCategoryRequest.getCode());
        parameterCategory.setName(parameterCategoryRequest.getName());
        parameterCategory.setDescription(parameterCategoryRequest.getDescription());
        parameterCategory.setAllowAdd(
                parameterCategoryRequest.getAllowAdd() != null ? parameterCategoryRequest.getAllowAdd() : true);
        parameterCategory.setIsActive(
                parameterCategoryRequest.getIsActive() != null ? parameterCategoryRequest.getIsActive() : true);
    }

    @Transactional
    public ParameterCategoryResponse create(ParameterCategoryRequest parameterCategoryRequest) {

        List<String> errors = new ArrayList();
        
        if (parameterCategoryRepo.existsByCodeAndIsDeletedFalse(parameterCategoryRequest.getCode())) {
            errors.add("Code sudah digunakan");
        }
        if(parameterCategoryRepo.existsByNameAndIsDeletedFalse(parameterCategoryRequest.getName())){
            errors.add("Nama sudah digunakan");
        }

        if(!errors.isEmpty()) {
            throw new DuplicateResourceException(errors);
        }

        ParameterCategory parameterCategory = new ParameterCategory();
        apply(parameterCategory, parameterCategoryRequest);

        ParameterCategory saved = parameterCategoryRepo.save(parameterCategory);

        return toResponse(saved);
    }

    @Transactional
    public ParameterCategoryResponse update(ParameterCategoryRequest  parameterCategoryRequest){
        if(parameterCategoryRequest.getId() == null){
            throw new BadRequestException("Id Wajib Diisi");
        }

        Long id = parameterCategoryRequest.getId();

        ParameterCategory parameterCategory = findOne(id);

        List<String> errors = new ArrayList<>();
        if(parameterCategoryRepo.existsByCodeAndIsDeletedFalseAndIdNot(parameterCategoryRequest.getCode(), id)){
            errors.add("Code sudah digunakan");
        }

        if(parameterCategoryRepo.existsByNameIgnoreCaseAndIsDeletedFalseAndIdNot(parameterCategoryRequest.getName(), id)){
            errors.add("Nama sudah digunakan");
        }

        if(!errors.isEmpty()){
            throw new DuplicateResourceException(errors);
        }
        apply(parameterCategory, parameterCategoryRequest);
        return toResponse(parameterCategoryRepo.save(parameterCategory));
    }

    @Transactional(readOnly = true)
    public ParameterCategory findOne(Long id) {
        return parameterCategoryRepo.findByIdAndIsDeletedFalse(id).orElseThrow(() -> new ResourceNotFoundException("Id parameter Kategori tidak ditemukan"));
    }

    private static final Set<String> SORTABLE = Set.of("name", "code", "createdDate");

    @Transactional(readOnly = true)
    public Page<ParameterCategoryResponse> findAll(ParameterQueryFilterRequest parameterQueryFilterRequest) {
        String sortBy = SORTABLE.contains(parameterQueryFilterRequest.getSortBy()) ? parameterQueryFilterRequest.getSortBy() : "name";
        Sort.Direction direction = Sort.Direction.fromString(parameterQueryFilterRequest.getSortDirection());

        Pageable pageable = PageRequest.of(parameterQueryFilterRequest.getPage(), parameterQueryFilterRequest.getSize(), Sort.by(direction, sortBy));

        String name = parameterQueryFilterRequest.getName() == null ? "" : parameterQueryFilterRequest.getName();
        return parameterCategoryRepo.findByFilter(name, parameterQueryFilterRequest.getIsActive(), pageable).map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<ParameterCategory> findByName(String name, Pageable pageable) {
        return parameterCategoryRepo.findByNameContainsIgnoreCaseAndIsDeletedFalse(name, pageable);
    }

    @Transactional(readOnly = true)
    public ParameterCategoryResponse detail(Long id){
        return toResponse(findOne(id));
    }

    public void removeOne(Long id) {
        ParameterCategory parameterCategory = findOne(id);
        if(Boolean.TRUE.equals(parameterCategory.getInUse())) {
            throw new IllegalStateException("Kategori sedang digunakan, nonaktifkan saja");
        }
        parameterCategory.setIsDeleted(true);
        parameterCategoryRepo.save(parameterCategory);
    }


}
