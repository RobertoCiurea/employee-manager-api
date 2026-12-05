package com.ems.employee_manager_api.security;

import com.ems.employee_manager_api.config.CurrentUserProvider;
import com.ems.employee_manager_api.entity.Employee;
import com.ems.employee_manager_api.entity.Task;
import com.ems.employee_manager_api.repository.EmployeeRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;

import java.util.Optional;

//utility class for checking if user can access this object
//Broken Object Level Authorization (BOLA) prevention
//Comes as a complementary security implementation to RBAC
//Role Based Access Control (RBAC)
@Component
public class OwnershipEvaluator {

    private static final String ADMIN="ADMIN";
    private static final String MANAGER="MANAGER";

    private final boolean enabled;
    private final CurrentUserProvider currentUser;
    private final EmployeeRepository employeeRepository;

    public OwnershipEvaluator(@Value("${app.security.ownership-enabled:true}") boolean enabled,
                              CurrentUserProvider currentUser,
                              EmployeeRepository employeeRepository) {
        this.enabled = enabled;
        this.currentUser = currentUser;
        this.employeeRepository = employeeRepository;
    }

    //check if object ownership implementation is enabled


    public boolean isEnabled() {
        return enabled;
    }

    //check team whose data user can see
    //if it returns empty that means there is no restriction
    //(either the object ownership reinforcement is disabled or user is an admin
    //and has access to everything)

    public Optional<Long> visibleTeamId()  {
        if(!enforced()){
            return Optional.empty();
        }
        try {
            return Optional.of(requireOwnTeamId());
        } catch (AccessDeniedException e) {
            throw new RuntimeException(e);
        }
    }

    //admin can access any team
    //manager / employee only their own team
    public void requireAccessToTeam(Long teamId)  {
        if(!enforced()){
            return;
        }
        try {
            if(teamId==null || !teamId.equals(requireOwnTeamId())){
                throw denied();
            }
        } catch (AccessDeniedException e) {
            throw new RuntimeException(e);
        }
    }
    public void requireAccessToUpdateTaskStatus(Task task) {
        if(!enforced()){
            return;
        }
        if(currentUser.hasRole(MANAGER)){
            requireAccessToTeam(task.getTeamId());
            return;
        }

        Employee me = null;
        try {
            me = requireEmployee();
        } catch (AccessDeniedException e) {
            throw new RuntimeException(e);
        }
        if(task.getAssigneeId() == null || !task.getAssigneeId().equals(me.getId())){
            try {
                throw denied();
            } catch (AccessDeniedException e) {
                throw new RuntimeException(e);
            }
        }
    }

    private boolean enforced(){
        return enabled && !currentUser.hasRole(ADMIN);

    }

    private Long requireOwnTeamId() throws AccessDeniedException {
        Long teamId = requireEmployee().getTeamId();
        if(teamId==null){
            throw denied();
        }
        return teamId;
    }

    private Employee requireEmployee() throws AccessDeniedException {
        return employeeRepository.findByKeycloakSub(currentUser.getSubAsUUID())
                .orElseThrow(OwnershipEvaluator::denied);

    }

    private static AccessDeniedException denied(){
        return new AccessDeniedException("You are not allowed to access this resource");
    }

}
