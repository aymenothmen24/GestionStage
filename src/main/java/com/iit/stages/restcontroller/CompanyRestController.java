package com.iit.stages.restcontroller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.iit.stages.dto.CompanyDto;
import com.iit.stages.service.CompanyService;

import jakarta.validation.Valid;

/** Gestion des entreprises. Réservée à l'administrateur (voir SecurityConfig). */
@RestController
@RequestMapping("/api/companies")
public class CompanyRestController {

    private final CompanyService companyService;

    public CompanyRestController(CompanyService companyService) {
        this.companyService = companyService;
    }

    @GetMapping
    public List<CompanyDto> findAll() {
        return companyService.findAll().stream().map(CompanyDto::fromEntity).toList();
    }

    @GetMapping("/{id}")
    public CompanyDto findById(@PathVariable Long id) {
        return CompanyDto.fromEntity(companyService.findById(id));
    }

    // @Valid vérifie les règles du DTO avant d'entrer dans la méthode
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CompanyDto create(@Valid @RequestBody CompanyDto company) {
        return CompanyDto.fromEntity(companyService.create(company.toEntity()));
    }

    @PutMapping("/{id}")
    public CompanyDto update(@PathVariable Long id, @Valid @RequestBody CompanyDto company) {
        return CompanyDto.fromEntity(companyService.update(id, company.toEntity()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        companyService.delete(id);
    }
}
