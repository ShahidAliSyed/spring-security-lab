package com.shad.basic_security.application;

import com.shad.basic_security.infrastructure.dto.Users;
import com.shad.basic_security.infrastructure.persistence.UsersRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class DisableAccountApplicationService {

    private final UsersRepository usersRepository;

    public DisableAccountApplicationService(UsersRepository usersRepository) {
        this.usersRepository = usersRepository;
    }

    /**
     * Disables a target user account after validating that the user exists and is currently enabled.
     * The flow is intentionally defensive:
     * 1. find user by email
     * 2. if not found -> return not-found
     * 3. if already disabled -> return already-disabled
     * 4. otherwise set enabled=false and persist the entity
     * The method is transactional so the status change is saved as a single unit of work.
     */
    @Transactional
    public DisableAccountResponse disableAccount(String email, String updatedBy) {
        Optional<Users> user = usersRepository.findByEmail(email);

        if (user.isEmpty()) {
            return new DisableAccountResponse(email, "not-found", false, updatedBy);
        }

        Users target = user.get();
        if (!target.isEnabled()) {
            return new DisableAccountResponse(target.getEmail(), "already-disabled", false, updatedBy);
        }

        target.setEnabled(false);
        usersRepository.save(target);

        return new DisableAccountResponse(target.getEmail(), "disabled", true, updatedBy);
    }
}
