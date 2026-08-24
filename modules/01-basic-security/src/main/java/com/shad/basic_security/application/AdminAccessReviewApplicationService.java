package com.shad.basic_security.application;

import com.shad.basic_security.infrastructure.persistence.UsersRepository;
import org.springframework.stereotype.Service;

@Service
public class AdminAccessReviewApplicationService {

    private final UsersRepository usersRepository;

    public AdminAccessReviewApplicationService(UsersRepository usersRepository) {
        this.usersRepository = usersRepository;
    }

    /**
     * Builds an access review summary for the admin performing the action.
     * The method gathers a simple operational snapshot: total registered users, how many are admins,
     * and how many accounts are currently disabled. This is a read-only reporting use case.
     */
    public AdminAccessReviewResponse getAccessReview(String requestedBy) {
        return new AdminAccessReviewResponse(
                requestedBy,
                usersRepository.count(),
                usersRepository.countByRole("ADMIN"),
                usersRepository.countByEnabledFalse()
        );
    }
}
