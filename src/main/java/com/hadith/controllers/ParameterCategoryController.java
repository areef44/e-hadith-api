package com.hadith.controllers;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hadith.dto.ApiSuccessResponse;
import com.hadith.dto.IdRequest;
import com.hadith.dto.ParameterCategoryRequest;
import com.hadith.dto.ParameterCategoryResponse;
import com.hadith.dto.ParameterQueryFilterRequest;
import com.hadith.services.ParameterCategoryService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("api/v1/parameter-category")
@RequiredArgsConstructor
public class ParameterCategoryController {
    private final ParameterCategoryService parameterCategoryService;

    @PostMapping("/create")
    public ResponseEntity<ApiSuccessResponse<ParameterCategoryResponse>> create(@Valid @RequestBody ParameterCategoryRequest parameterCategoryRequest){
        ParameterCategoryResponse result = parameterCategoryService.create(parameterCategoryRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiSuccessResponse.ok("success", result));
    }

    @PostMapping("/list")
    public ResponseEntity<Page<ParameterCategoryResponse>> findAll(@RequestBody(required = false) ParameterQueryFilterRequest parameterQueryFilterRequest){
        if(parameterQueryFilterRequest == null){
            parameterQueryFilterRequest = new ParameterQueryFilterRequest();
        }
        return ResponseEntity.ok(parameterCategoryService.findAll(parameterQueryFilterRequest));
    }

    @PostMapping("/update")
    public ResponseEntity<ApiSuccessResponse<ParameterCategoryResponse>> update(
        @Valid @RequestBody ParameterCategoryRequest parameterCategoryRequest
    ){
        return ResponseEntity.ok(ApiSuccessResponse.ok("success", parameterCategoryService.update(parameterCategoryRequest)));
    }

    @PostMapping("/detail")
    public ResponseEntity<ApiSuccessResponse<ParameterCategoryResponse>> detail(@Valid @RequestBody IdRequest idRequest){
        return ResponseEntity.ok(ApiSuccessResponse.ok("success", parameterCategoryService.detail(idRequest.getId())));
    }

    @PostMapping("/delete")
    public ResponseEntity<ApiSuccessResponse<Void>> delete(@Valid @RequestBody IdRequest idRequest){
        parameterCategoryService.delete(idRequest.getId());
        return ResponseEntity.ok(ApiSuccessResponse.ok("success"));
    }
}
