package fr.uge.booqin.service.search;

import fr.uge.booqin.utils.RoleUtils;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

import java.security.Principal;
import java.util.Objects;

@Component
@AllArgsConstructor
public class SearchStrategyFactory {
    private final AdminSearchStrategy adminSearchStrategy;
    private final DefaultSearchStrategy defaultSearchStrategy;

    public SearchStrategy getStrategy(Principal principal) {
        Objects.requireNonNull(principal);
        if (RoleUtils.isAdmin(principal)) {
            return adminSearchStrategy;
        }
        return defaultSearchStrategy;
    }

}
