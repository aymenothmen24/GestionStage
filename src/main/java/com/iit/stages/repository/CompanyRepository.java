package com.iit.stages.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.iit.stages.entity.Company;

public interface CompanyRepository extends JpaRepository<Company, Long> {
}
