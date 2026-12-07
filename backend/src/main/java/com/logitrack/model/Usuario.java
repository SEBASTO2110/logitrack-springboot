package com.logitrack.model;

import com.logitrack.model.enums.Rol;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "usuario")
@Setter @Getter
@NoArgsConstructor @AllArgsConstructor
public class Usuario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String username;

    //Se guarda la contraseña CIFRADA con BCrypt, nunca la original.
    @Column(nullable = false, length = 100)
    private String password;

    //Se guarda como texto ("ADMIN" / "EMPLEADO") y no como numero.
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Rol rol;
}
