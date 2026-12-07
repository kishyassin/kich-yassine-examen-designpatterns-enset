package me.kichyassine.logistics.aspect;

import me.kichyassine.logistics.security.SecuredBy;
import me.kichyassine.logistics.security.SecurityContext;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;

@Aspect
public class SecurityAspect {
    @Before(value = "execution(* *(..)) && @annotation(securedBy)", argNames = "securedBy")
    public void verifierAcces(SecuredBy securedBy) {
        SecurityContext.checkRoles(securedBy.roles());
    }
}
