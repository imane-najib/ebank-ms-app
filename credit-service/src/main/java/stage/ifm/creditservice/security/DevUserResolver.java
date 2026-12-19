package stage.ifm.creditservice.security;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import stage.ifm.creditservice.exceptions.BusinessException;

@Component
public class DevUserResolver {

    @Value("${credit.security.dev-header-auth-enabled:false}")
    private boolean enabled;



    public String requireUserId(String userId) {

        checkEnabled();

        if (userId == null || userId.isBlank()) {

            throw new BusinessException(
                    "Ajoutez l'en-tête X-User-Id pour le test local."
            );
        }

        return userId.trim();
    }



    public void requireAdvisor(String role) {

        checkEnabled();

        if (role == null ||
                !"ADVISOR".equalsIgnoreCase(role.trim())) {

            throw new BusinessException(
                    "Accès conseiller requis : X-User-Role: ADVISOR."
            );
        }
    }


    private void checkEnabled() {

        if (!enabled) {

            throw new BusinessException(
                    "Mode de test désactivé : configurez Keycloak."
            );
        }
    }
}
