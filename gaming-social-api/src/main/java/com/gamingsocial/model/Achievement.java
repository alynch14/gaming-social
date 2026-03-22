package com.gamingsocial.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "achievements")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id")
public class Achievement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String name;

    @Column(length = 500)
    private String description;

    private String iconUrl;
    private String badgeColor;
    private String category;

    @Builder.Default
    private Integer xpReward = 50;

    @Builder.Default
    private Boolean isSecret = false;

    // Criteria for automatic unlocking
    private String criteriaType;  // e.g. GAMES_COMPLETED, POSTS_COUNT, FOLLOWERS_COUNT
    private Integer criteriaValue;
}
