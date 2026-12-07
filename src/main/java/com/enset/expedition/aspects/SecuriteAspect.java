package com.enset.expedition.aspects;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;

@Aspect
public class SecuriteAspect {

    @Before("@annotation(roleRequis)")
    public void verifierAcces(JoinPoint jp, RoleRequis roleRequis) {
        String roleActuel = SecurityContext.getRole();
        if (!roleRequis.value().equalsIgnoreCase(roleActuel)) {
            throw new SecurityException(
                    "Accès refusé à " + jp.getSignature().getName() +
                            " : rôle requis = " + roleRequis.value() + ", rôle actuel = " + roleActuel
            );
        }
    }
}