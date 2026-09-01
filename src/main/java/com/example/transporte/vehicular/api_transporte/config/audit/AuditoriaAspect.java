package com.example.transporte.vehicular.api_transporte.config.audit;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import com.example.transporte.vehicular.api_transporte.security.UserDetailsImpl;

@Aspect
@Component
public class AuditoriaAspect {

    private static final Logger log = LoggerFactory.getLogger(AuditoriaAspect.class);

    @PersistenceContext
    private EntityManager entityManager;

    // Este Pointcut intercepta CUALQUIER método dentro de tus paquetes de repositorios
    // Ajusta el paquete "com.example..." si es necesario para que apunte a tus repositorios
    @Before("execution(* com.example.transporte.vehicular.api_transporte..repository..*(..))")
    public void setUserIdBeforeRepositoryCall() {

        // 1. Obtenemos la autenticación actual de Spring Security
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        // 2. Validamos que haya alguien logueado y no sea anónimo
        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal())) {
            // 2.1 Verificamos si la transacción actual es de solo lectura
            if (org.springframework.transaction.support.TransactionSynchronizationManager.isCurrentTransactionReadOnly()) {
                // Si es de solo lectura (como en dashboard), omitimos establecer el @app_user_id
                // ya que no habrá modificaciones a los datos y así evitamos el error.
                return;
            }
            try {
                // 3. Extraemos el ID del usuario (clase UserDetailsImpl)
                UserDetailsImpl userDetails = (UserDetailsImpl) auth.getPrincipal();
                Long userId = userDetails.getId();

                // 4. Le decimos a MySQL quién es el usuario actual usando query parametrizada
                // Usamos setParameter para evitar concatenación directa de SQL
                entityManager.createNativeQuery("SET @app_user_id = :uid")
                        .setParameter("uid", userId)
                        .executeUpdate();

            } catch (Exception e) {
                log.warn("Error en AuditoriaAspect al establecer app_user_id: {}", e.getMessage());
            }
        }
    }
}