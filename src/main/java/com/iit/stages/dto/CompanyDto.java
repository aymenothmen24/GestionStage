package com.iit.stages.dto;

import com.iit.stages.entity.Company;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Entreprise échangée en JSON avec le navigateur.
 * Un record crée automatiquement le constructeur et les méthodes de lecture : name(), email()...
 */
public record CompanyDto(
        Long id,

        @NotBlank(message = "Le nom de l'entreprise est obligatoire")
        @Size(max = 255, message = "255 caractères maximum")
        String name,

        @Size(max = 255, message = "255 caractères maximum")
        String sector,

        @Size(max = 255, message = "255 caractères maximum")
        String address,

        @Email(message = "L'email n'est pas valide")
        @Size(max = 255, message = "255 caractères maximum")
        String email,

        @Size(max = 255, message = "255 caractères maximum")
        String phone) {

    // Entité -> JSON
    public static CompanyDto fromEntity(Company company) {
        return new CompanyDto(company.getId(), company.getName(), company.getSector(),
                company.getAddress(), company.getEmail(), company.getPhone());
    }

    // JSON -> entité. L'id envoyé par le navigateur est ignoré : c'est celui de l'adresse qui compte.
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
