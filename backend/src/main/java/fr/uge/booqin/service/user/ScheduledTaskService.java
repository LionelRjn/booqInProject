package fr.uge.booqin.service.user;

import lombok.AllArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class ScheduledTaskService {
    private final UserService userService;

    @Scheduled(fixedRate = 300000) // 5min
    public void cleanUnvalidatedUsers() {
        userService.removeUnvalidatedUsers();
    }
}