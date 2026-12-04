package com.ems.employee_manager_api.config;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;
import java.util.stream.Collectors;

//utility class for getting jwt claims in a useful format
@Component
public class CurrentUserProvider {
    private static final String ROLE_PREFIX = "ROLE_";
    private static final String PREFERRED_USERNAME="preferred_username";

    //get keycloak id from jwt. it matches the employee.keycloak_sub
    public String getSub(){
        return requireJwt().getSubject();
    }

    public UUID getSubAsUUID(){
        return UUID.fromString(getSub());
    }

    public String getUsername(){
        return requireJwt().getClaimAsString(PREFERRED_USERNAME);
    }

    //find roles that start with ROLE_ prefix and return them without prefix (substring)
    public Set<String> getRoles(){
        return requireAuthentication().getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(authority -> authority.startsWith(ROLE_PREFIX))
                .map(authority -> authority.substring(ROLE_PREFIX.length()))
                .collect(Collectors.toCollection(TreeSet::new));
    }

    //check if jwt has role by string
    public boolean hasRole(String role){
        return getRoles().contains(role);
    }

    public Jwt requireJwt(){
        return (Jwt)requireAuthentication().getPrincipal();
    }


    private Authentication requireAuthentication(){
        Authentication authentication=  SecurityContextHolder.getContext().getAuthentication();
        if(authentication == null || !authentication.isAuthenticated() ||
                !(authentication.getPrincipal() instanceof Jwt)){
            throw new IllegalStateException("No authentication Jwt found in security context");

        }
        return authentication;
    }

}
