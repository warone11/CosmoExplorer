package com.daw.cosmoexplorer.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;

@AllArgsConstructor
public class StatisticsDTO {
    public long totalUsers;
    public long activeUsers;
    public long inactiveUsers;
    public long totalFavorites;
    public long favoritesLast7Days;
    public LocalDateTime generatedAt;
}
