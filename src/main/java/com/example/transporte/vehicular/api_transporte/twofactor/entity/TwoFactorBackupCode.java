package com.example.transporte.vehicular.api_transporte.twofactor.entity;

import com.example.transporte.vehicular.api_transporte.usuarios.models.entity.Usuario;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDateTime;

@Entity
@Table(name = "user_two_factor_backup_codes", indexes = {
        @Index(name = "idx_2fa_backup_user", columnList = "id_user")
})
@Getter
@Setter
@NoArgsConstructor
public class TwoFactorBackupCode {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_user", nullable = false, foreignKey = @ForeignKey(name = "fk_2fa_backup_usuario"))
    private Usuario usuario;

    @Column(name = "codigo_hash", length = 64, nullable = false, unique = true)
    private String codigoHash;

    @Column(name = "usado_en")
    private LocalDateTime usadoEn;

    @Column(name = "fecha_creacion", nullable = false)
    private LocalDateTime fechaCreacion;

    @PrePersist
    void onCreate() {
        if (fechaCreacion == null)
            fechaCreacion = LocalDateTime.now();
    }
}