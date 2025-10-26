package com.juanruiz.loans.model;

import java.time.LocalDateTime;
import java.util.UUID;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.domain.Persistable;
import org.springframework.data.relational.core.mapping.Table;
import org.springframework.data.relational.core.mapping.Column;

import jakarta.validation.constraints.*;

@Table("customer")
@Data
public final class Customer implements Persistable<UUID>{
    @Id
    @Column("id")
    private UUID id;
    @NotBlank
    @Size(max=80)  @Column("first_name")
    private String firstName;
    @NotBlank @Size(max=120) @Column("last_name")
    private String lastName;

    @NotBlank @Size(max=32)  @Column("document_number")
    private String documentNumber;

    @Size(max=32)  @Column("phone_number")
    private String phoneNumber;
    @Email
    @Size(max=190) @Column("email")
    private String email;

    @Column("created_at")
    private LocalDateTime createdAt;
    @Column("updated_at")
    private LocalDateTime updatedAt;

    @Transient
    private boolean isNew;
    @Override
    public boolean isNew() { return isNew || id == null; }
    public Customer markNew() { this.isNew = true; return this; }
}

