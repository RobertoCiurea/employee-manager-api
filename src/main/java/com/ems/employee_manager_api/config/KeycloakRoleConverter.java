package com.ems.employee_manager_api.config;


import org.springframework.core.convert.converter.Converter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

import java.lang.annotation.Annotation;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

//Gets roles from jwt claim found in realmAccess.roles
//Format role into Spring Security authorities: ADMIN -> ROLE_ADMIN
//ignore other default roles except for ADMIN, MANAGER, EMPLOYEE
public class KeycloakRoleConverter implements Converter<Jwt, Collection<GrantedAuthority>> {

    private static final String REALM_ACCESS_CLAIM="realm_access";
    private static final String ROLES_KEY = "roles";
    private static final String ROLE_PREFIX = "ROLE_";
    private static final Set<String> APPLICATION_ROLES=Set.of("ADMIN",  "MANAGER", "EMPLOYEE");
    @Override
    public Collection<GrantedAuthority> convert(Jwt jwt) {
        Object realmAccess = jwt.getClaim(REALM_ACCESS_CLAIM);
        if(!(realmAccess instanceof Map<?, ?> realmAccessMap)){
            return List.of();
        }

        Object roles = realmAccessMap.get(ROLES_KEY);
        if(!(roles instanceof Collection<?> rolesCollection)){
            return List.of();
        }
        return rolesCollection.stream()
                .filter(String.class::isInstance)
                .map(String.class::cast)
                .filter(APPLICATION_ROLES::contains)
                .<GrantedAuthority> map(role -> new SimpleGrantedAuthority(ROLE_PREFIX+role))
                .toList();

    }
}
