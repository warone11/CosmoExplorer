package com.daw.cosmoexplorer;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

import com.daw.cosmoexplorer.dto.StatisticsDTO;
import com.daw.cosmoexplorer.repositories.FavoriteRepository;
import com.daw.cosmoexplorer.repositories.UserRepository;

@Service
public class AdminStatisticsService {

    private final UserRepository userRepository;
    private final FavoriteRepository favoriteRepository;

    public AdminStatisticsService(
            UserRepository userRepository,
            FavoriteRepository favoriteRepository
    ) {
        this.userRepository = userRepository;
        this.favoriteRepository = favoriteRepository;
    }

    public StatisticsDTO getStatistics() {
        long totalUsers = userRepository.count();
        long activeUsers = userRepository.countByEnabledTrue();
        long disabledUsers = userRepository.countByEnabledFalse();

        long totalFavorites = favoriteRepository.count();
        long favoritesLast7Days = favoriteRepository.countByCreatedAtAfter(
                LocalDateTime.now().minusDays(7)
        );

        return new StatisticsDTO(
                totalUsers,
                activeUsers,
                disabledUsers,
                totalFavorites,
                favoritesLast7Days,
                LocalDateTime.now()
        );
    }
}
