package me.kichyassine.logistics.aspect;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.DeclarePrecedence;

@Aspect
@DeclarePrecedence("me.kichyassine.logistics.aspect.LoggingAspect, me.kichyassine.logistics.aspect.SecurityAspect")
public class LoggingAspect {
    private static final List<String> LOGS = new CopyOnWriteArrayList<>();

    @Around("execution(* me.kichyassine.logistics.model..*(..)) || "
            + "execution(* me.kichyassine.logistics.strategy..*(..)) || "
            + "execution(* me.kichyassine.logistics.adapter..*(..)) || "
            + "execution(* me.kichyassine.logistics.state..*(..)) || "
            + "execution(* me.kichyassine.logistics.observer..*(..)) || "
            + "execution(* me.kichyassine.logistics.decorator..*(..)) || "
            + "execution(* me.kichyassine.logistics.factory..*(..)) || "
            + "execution(* me.kichyassine.logistics.builder..*(..)) || "
            + "execution(* me.kichyassine.logistics.validation..*(..)) || "
            + "execution(* me.kichyassine.logistics.memento..*(..))")
    public Object journaliser(ProceedingJoinPoint joinPoint) throws Throwable {
        String methodName = joinPoint.getSignature().toShortString();
        try {
            Object result = joinPoint.proceed();
            record("[LOG] " + methodName + " -> SUCCES");
            return result;
        } catch (Throwable ex) {
            record("[LOG] " + methodName + " -> EXCEPTION (" + ex.getClass().getSimpleName() + ": " + ex.getMessage() + ")");
            throw ex;
        }
    }

    private static void record(String entry) {
        LOGS.add(entry);
        System.out.println(entry);
    }

    public static List<String> getLogs() {
        return Collections.unmodifiableList(LOGS);
    }

    public static void clearLogs() {
        LOGS.clear();
    }
}
