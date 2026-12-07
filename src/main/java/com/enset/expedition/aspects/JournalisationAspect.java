package com.enset.expedition.aspects;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;

@Aspect
public class JournalisationAspect {

    @Around("execution(* com.enset.expedition.model..*(..)) || " +
            "execution(* com.enset.expedition.troncons..*(..)) || " +
            "execution(* com.enset.expedition.tarification..*(..))")
    public Object journaliserAppel(ProceedingJoinPoint pjp) throws Throwable {
        String methode = pjp.getSignature().toShortString();
        try {
            Object resultat = pjp.proceed();
            System.out.println("[LOG-AOP] Méthode: " + methode + " | Issue: SUCCÈS");
            return resultat;
        } catch (Throwable ex) {
            System.out.println("[LOG-AOP] Méthode: " + methode + " | Issue: EXCEPTION (" + ex.getClass().getSimpleName() + ": " + ex.getMessage() + ")");
            throw ex;
        }
    }
}