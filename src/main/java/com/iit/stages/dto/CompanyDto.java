package com.iit.stages.dto;

import com.iit.stages.entity.Company;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CompanyDto(
        Long id,

        @NotBlank(message = "Le nom de l'entreprise est obligatoire")
        @Size(max = 255, message = "Le nom est trop long")
        String name,

        @Size(max = 255, message = "Le secteur est trop long")
        String sector,

        @Size(max = 255, message = "L'adresse est trop longue")
        String address,

        @Email(message = "L'email n'est pas valide")
        @Size(max = 255, message = "L'email est trop long")
        String email,

        @Size(max = 255, message = "Le téléphone est trop long")
        String phone) {

    // Entité -> DTO, pour répondre au navigateur
    public static CompanyDto from(Company company) {
        return new CompanyDto(company.getId(), company.getName(), company.getSector(),
                company.getAddress(), company.getEmail(), company.getPhone());
    }

    // DTO -> entité, pour enregistrer. L'id reçu n'est pas utilisé : il vient de l'URL.
    public Company toEntity() {
        Company company = new Company();
        company.setName(name);
        company.setSector(sector);
        company.setAddress(address);
        company.setEmail(email);
        company.setPhone(phone);
        return company;
    }
}
