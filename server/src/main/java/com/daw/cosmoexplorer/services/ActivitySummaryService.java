package com.daw.cosmoexplorer.services;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.daw.cosmoexplorer.model.Favorite;
import com.daw.cosmoexplorer.model.User;
import com.daw.cosmoexplorer.repositories.FavoriteRepository;
import com.daw.cosmoexplorer.repositories.UserRepository;

@Service
public class ActivitySummaryService {

    private final UserRepository userRepository;
    private final FavoriteRepository favoriteRepository;
    private final EmailService emailService;

    public ActivitySummaryService(
            UserRepository userRepository,
            FavoriteRepository favoriteRepository,
            EmailService emailService
    ) {
        this.userRepository = userRepository;
        this.favoriteRepository = favoriteRepository;
        this.emailService = emailService;
    }

    public void sendSummaryForUser(User user, int days) {
        LocalDateTime since = LocalDateTime.now().minusDays(days);

        List<Favorite> allFavorites = favoriteRepository.findByUser(user);
        long recentCount = allFavorites.stream()
                .filter(f -> f.createdAt != null && f.createdAt.isAfter(since))
                .count();

        StringBuilder body = new StringBuilder();
        body.append("Hola ").append(user.username).append(",\n\n");
        body.append("Aquí tienes tu resumen de actividad de los últimos ").append(days).append(" días en CosmoExplorer:\n");
        body.append("- Nuevos favoritos guardados: ").append(recentCount).append("\n");
        body.append("- Total de favoritos en tu cuenta: ").append(allFavorites.size()).append("\n\n");

        if (!allFavorites.isEmpty()) {
            body.append("Últimos favoritos guardados:\n");
            allFavorites.stream()
                    .limit(5)
                    .forEach(f -> body.append("  • ").append(f.title)
                            .append(" (").append(f.nasaDate).append(")\n"));
        }

        body.append("\n¡Sigue explorando el cosmos!");

        emailService.sendEmail(
                user.email,
                "Tu resumen de actividad en CosmoExplorer",
                body.toString()
        );
    }

    public void sendSummaryToAllActiveUsers(int days) {
        List<User> users = userRepository.findAll();
        for (User user : users) {
            if (user.enabled && user.email != null && !user.email.isBlank()) {
                sendSummaryForUser(user, days);
            }
        }
    }
}
