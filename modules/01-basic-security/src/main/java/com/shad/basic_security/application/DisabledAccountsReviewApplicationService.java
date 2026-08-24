package com.shad.basic_security.application;

import com.shad.basic_security.infrastructure.dto.Users;
import com.shad.basic_security.infrastructure.persistence.UsersRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DisabledAccountsReviewApplicationService {

    private final UsersRepository usersRepository;

    public DisabledAccountsReviewApplicationService(UsersRepository usersRepository) {
        this.usersRepository = usersRepository;
    }

    /**
     * Returns a review list of disabled accounts in creation-time order.
     * This is useful for support and administration teams who need to review inactive users and decide
     * whether they should be re-enabled, deleted, or kept disabled for compliance reasons.
     */
    public DisabledAccountsReviewResponse getDisabledAccountsReview(String requestedBy) {
        List<DisabledAccountReviewItem> disabledAccounts = usersRepository.findByEnabledFalseOrderByCreatedAtAsc()
                .stream()
                .map(this::toReviewItem)
                .toList();

        return new DisabledAccountsReviewResponse(
                requestedBy,
                disabledAccounts.size(),
                disabledAccounts
        );
    }

    /**
     * Converts the persisted user entity into the API response model used by the client.
     */
    private DisabledAccountReviewItem toReviewItem(Users user) {
        return new DisabledAccountReviewItem(
                user.getEmail(),
                user.getName(),
                user.getRole()
        );
    }
}
