package com.auth.backend.authentication.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.*;

import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder

@Entity
@Table(name="roles")
public class Role {

    @Id
    private UUID id = UUID.randomUUID();
    private String name;
}
