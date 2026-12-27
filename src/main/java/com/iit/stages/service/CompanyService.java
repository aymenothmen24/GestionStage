package com.iit.stages.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.iit.stages.entity.Company;
import com.iit.stages.repository.CompanyRepository;
import com.iit.stages.repository.InternshipRepository;

@Service
public class CompanyService {

    private final CompanyRepository companyRepository;
    private final InternshipRepository internshipRepository;

    public CompanyService(CompanyRepository companyRepository, InternshipRepository internshipRepository) {
        this.companyRepository = companyRepository;
        this.internshipRepository = internshipRepository;
    }

    public List<Company> findAll() {
        return companyRepository.findAll();
    }

    public Company findById(Long id) {
        return companyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Entreprise introuvable"));
    }

    @Transactional
    public Company create(Company company) {
        return companyRepository.save(company);
    }

    @Transactional
    public Company update(Long id, Company newData) {
        Company company = findById(id);
        company.setName(newData.getName());
        company.setSector(newData.getSector());
        company.setAddress(newData.getAddress());
        company.setEmail(newData.getEmail());
        company.setPhone(newData.getPhone());
        return companyRepository.save(company);
    }

    @Transactional
    public void delete(Long id) {
        Company company = findById(id);
        if (internshipRepository.existsByCompanyId(id)) {
            throw new BusinessException("Impossible de supprimer cette entreprise : elle a encore des stages");
        }
        companyRepository.delete(company);
    }
}
