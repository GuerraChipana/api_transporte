package com.example.transporte.vehicular.api_transporte.config.audit;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
// import org.springframework.transaction.annotation.Transactional;

import com.example.transporte.vehicular.api_transporte.usuarios.auth.security.UserDetailsImpl;

@Aspect
@Component
public class AuditoriaAspect {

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
            try {
                // 3. Extraemos el ID del usuario (Tu clase UserDetailsImpl)
                UserDetailsImpl userDetails = (UserDetailsImpl) auth.getPrincipal();
                Long userId = userDetails.getId();

                // 4. MÁGIA: Le decimos a MySQL quién es el usuario actual
                // Esto ejecuta "SET @app_user_id = 3" en la base de datos
                entityManager.createNativeQuery("SET @app_user_id = " + userId).executeUpdate();

            } catch (Exception e) {
                System.err.println("Error en AuditoriaAspect: " + e.getMessage());
            }
        }
    }
}