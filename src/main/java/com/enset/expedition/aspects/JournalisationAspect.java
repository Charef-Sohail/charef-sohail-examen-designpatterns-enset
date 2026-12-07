package com.enset.expedition.aspects;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Aspect
public class JournalisationAspect {

    private static final Path LOG_FILE = Paths.get("logs", "expeditions-audit.log");
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Around("execution(* com.enset.expedition.model..*(..)) || " +
            "execution(* com.enset.expedition.troncons..*(..)) || " +
            "execution(* com.enset.expedition.tarification..*(..))")
    public Object journaliserAppel(ProceedingJoinPoint pjp) throws Throwable {
        String methode = pjp.getSignature().toShortString();
        String classeCible = pjp.getSignature().getDeclaringType().getSimpleName();
        String horodatage = LocalDateTime.now().format(FORMATTER);
        String role = SecurityContext.getRole();

        try {
            Object resultat = pjp.proceed();
            String ligneLog = String.format("[%s] [Role:%s] Méthode: %s | Issue: SUCCÈS", horodatage, role, methode);

            // 1. Tout est consigné dans le fichier d'audit
            ecrireDansFichier(ligneLog);

            // 2. Seules les opérations principales d'Expedition s'affichent dans la console
            if ("Expedition".equals(classeCible)) {
                System.out.println("[LOG-CONSOLE] " + methode + " -> SUCCÈS");
            }
            return resultat;
        } catch (Throwable ex) {
            String ligneErreur = String.format("[%s] [Role:%s] Méthode: %s | Issue: EXCEPTION (%s: %s)",
                    horodatage, role, methode, ex.getClass().getSimpleName(), ex.getMessage());

            // 1. Consignation dans le fichier
            ecrireDansFichier(ligneErreur);

            // 2. Affichage systématique des erreurs dans la console
            System.out.println("[LOG-CONSOLE] " + methode + " -> EXCEPTION (" + ex.getMessage() + ")");
            throw ex;
        }
    }

    private synchronized void ecrireDansFichier(String message) {
        try {
            Files.createDirectories(LOG_FILE.getParent());
            Files.writeString(
                    LOG_FILE,
                    message + System.lineSeparator(),
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND
            );
        } catch (IOException e) {
            System.err.println("Erreur d'écriture dans le fichier de journalisation : " + e.getMessage());
        }
    }
}