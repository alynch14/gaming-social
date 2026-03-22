package com.gamingsocial.config;

import com.gamingsocial.model.Game;
import com.gamingsocial.repository.GameRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class DataInitializer {

    private final GameRepository gameRepository;

    /**
     * Seeds the game table with 20 real-world games on first startup.
     * Cover art uses Steam's portrait CDN (600x900) — stable, official art.
     * Format: https://cdn.cloudflare.steamstatic.com/steam/apps/{appId}/library_600x900.jpg
     */
    @Bean
    CommandLineRunner seedGames() {
        return args -> {
            if (gameRepository.count() > 0) {
                log.info("Game table already populated — skipping seed.");
                return;
            }
            log.info("Seeding game catalog with 20 real-world titles...");

            List<Game> games = List.of(
                Game.builder()
                    .title("Elden Ring")
                    .genre("Action RPG")
                    .platform("PC, PlayStation, Xbox")
                    .developer("FromSoftware")
                    .publisher("Bandai Namco")
                    .releaseYear(2022)
                    .coverImageUrl("https://cdn.cloudflare.steamstatic.com/steam/apps/1245620/library_600x900.jpg")
                    .description("Rise, Tarnished, and be guided by grace to brandish the power of the Elden Ring. A new fantasy action-RPG from Hidetaka Miyazaki and George R. R. Martin.")
                    .build(),

                Game.builder()
                    .title("Cyberpunk 2077")
                    .genre("Action RPG")
                    .platform("PC, PlayStation, Xbox")
                    .developer("CD Projekt Red")
                    .publisher("CD Projekt")
                    .releaseYear(2020)
                    .coverImageUrl("https://cdn.cloudflare.steamstatic.com/steam/apps/1091500/library_600x900.jpg")
                    .description("Cyberpunk 2077 is an open-world, action-adventure RPG set in Night City — a megalopolis obsessed with power, glamour, and body modification.")
                    .build(),

                Game.builder()
                    .title("The Witcher 3: Wild Hunt")
                    .genre("Action RPG")
                    .platform("PC, PlayStation, Xbox, Nintendo Switch")
                    .developer("CD Projekt Red")
                    .publisher("CD Projekt")
                    .releaseYear(2015)
                    .coverImageUrl("https://cdn.cloudflare.steamstatic.com/steam/apps/292030/library_600x900.jpg")
                    .description("An epic open-world RPG where you play as Geralt of Rivia, a monster hunter for hire. Track down a child of prophecy in a vast open world rich with merchant cities, pirate islands, and dangerous mountain passes.")
                    .build(),

                Game.builder()
                    .title("Baldur's Gate 3")
                    .genre("RPG")
                    .platform("PC, PlayStation")
                    .developer("Larian Studios")
                    .publisher("Larian Studios")
                    .releaseYear(2023)
                    .coverImageUrl("https://cdn.cloudflare.steamstatic.com/steam/apps/1086940/library_600x900.jpg")
                    .description("Gather your party and return to the Forgotten Realms in a tale of fellowship and betrayal, sacrifice and survival, and the lure of absolute power.")
                    .build(),

                Game.builder()
                    .title("Red Dead Redemption 2")
                    .genre("Action Adventure")
                    .platform("PC, PlayStation, Xbox")
                    .developer("Rockstar Games")
                    .publisher("Rockstar Games")
                    .releaseYear(2018)
                    .coverImageUrl("https://cdn.cloudflare.steamstatic.com/steam/apps/1174180/library_600x900.jpg")
                    .description("America, 1899. Arthur Morgan and the Van der Linde gang are outlaws on the run. Epic tale of life in America's unforgiving heartland.")
                    .build(),

                Game.builder()
                    .title("God of War")
                    .genre("Action Adventure")
                    .platform("PC, PlayStation")
                    .developer("Santa Monica Studio")
                    .publisher("Sony Interactive Entertainment")
                    .releaseYear(2018)
                    .coverImageUrl("https://cdn.cloudflare.steamstatic.com/steam/apps/1593500/library_600x900.jpg")
                    .description("His vengeance against the Gods of Olympus years behind him, Kratos now lives as a man in the realm of Norse Gods and monsters.")
                    .build(),

                Game.builder()
                    .title("Hades")
                    .genre("Roguelike")
                    .platform("PC, PlayStation, Xbox, Nintendo Switch")
                    .developer("Supergiant Games")
                    .publisher("Supergiant Games")
                    .releaseYear(2020)
                    .coverImageUrl("https://cdn.cloudflare.steamstatic.com/steam/apps/1145360/library_600x900.jpg")
                    .description("Defy the god of the dead as you hack and slash your way out of the Underworld in this rogue-like dungeon crawler from the creators of Bastion and Transistor.")
                    .build(),

                Game.builder()
                    .title("Hollow Knight")
                    .genre("Metroidvania")
                    .platform("PC, PlayStation, Xbox, Nintendo Switch")
                    .developer("Team Cherry")
                    .publisher("Team Cherry")
                    .releaseYear(2017)
                    .coverImageUrl("https://cdn.cloudflare.steamstatic.com/steam/apps/367520/library_600x900.jpg")
                    .description("Forge your own path in Hollow Knight, a challenging 2D action-adventure through a vast ruined kingdom of insects and heroes.")
                    .build(),

                Game.builder()
                    .title("Stardew Valley")
                    .genre("Simulation")
                    .platform("PC, PlayStation, Xbox, Nintendo Switch, Mobile")
                    .developer("ConcernedApe")
                    .publisher("ConcernedApe")
                    .releaseYear(2016)
                    .coverImageUrl("https://cdn.cloudflare.steamstatic.com/steam/apps/413150/library_600x900.jpg")
                    .description("You've inherited your grandfather's old farm plot in Stardew Valley. With a little help from the townsfolk, you might just turn these overgrown fields into a thriving home.")
                    .build(),

                Game.builder()
                    .title("Celeste")
                    .genre("Platformer")
                    .platform("PC, PlayStation, Xbox, Nintendo Switch")
                    .developer("Extremely OK Games")
                    .publisher("Extremely OK Games")
                    .releaseYear(2018)
                    .coverImageUrl("https://cdn.cloudflare.steamstatic.com/steam/apps/504230/library_600x900.jpg")
                    .description("Help Madeline survive her inner demons on her journey to the top of Celeste Mountain in this precise platformer from the creators of TowerFall.")
                    .build(),

                Game.builder()
                    .title("Dark Souls III")
                    .genre("Action RPG")
                    .platform("PC, PlayStation, Xbox")
                    .developer("FromSoftware")
                    .publisher("Bandai Namco")
                    .releaseYear(2016)
                    .coverImageUrl("https://cdn.cloudflare.steamstatic.com/steam/apps/374320/library_600x900.jpg")
                    .description("The fire fades and the lords go without thrones. Experience the culmination of the Dark Souls series in a haunting journey through a kingdom in flames.")
                    .build(),

                Game.builder()
                    .title("Sekiro: Shadows Die Twice")
                    .genre("Action Adventure")
                    .platform("PC, PlayStation, Xbox")
                    .developer("FromSoftware")
                    .publisher("Activision")
                    .releaseYear(2019)
                    .coverImageUrl("https://cdn.cloudflare.steamstatic.com/steam/apps/814380/library_600x900.jpg")
                    .description("Carve your own clever path to vengeance in this brutal and mysterious adventure set in late 1500s Sengoku Japan.")
                    .build(),

                Game.builder()
                    .title("Monster Hunter: World")
                    .genre("Action RPG")
                    .platform("PC, PlayStation, Xbox")
                    .developer("Capcom")
                    .publisher("Capcom")
                    .releaseYear(2018)
                    .coverImageUrl("https://cdn.cloudflare.steamstatic.com/steam/apps/582010/library_600x900.jpg")
                    .description("Welcome to a new world! Take on the role of a hunter and slay ferocious monsters in a living, breathing ecosystem.")
                    .build(),

                Game.builder()
                    .title("Control")
                    .genre("Action Adventure")
                    .platform("PC, PlayStation, Xbox")
                    .developer("Remedy Entertainment")
                    .publisher("505 Games")
                    .releaseYear(2019)
                    .coverImageUrl("https://cdn.cloudflare.steamstatic.com/steam/apps/870780/library_600x900.jpg")
                    .description("A supernatural third-person action-adventure in a brutalist building. After a secretive agency in New York is invaded by an otherworldly threat, you become the new Director.")
                    .build(),

                Game.builder()
                    .title("Death Stranding")
                    .genre("Action Adventure")
                    .platform("PC, PlayStation")
                    .developer("Kojima Productions")
                    .publisher("Sony Interactive Entertainment")
                    .releaseYear(2019)
                    .coverImageUrl("https://cdn.cloudflare.steamstatic.com/steam/apps/1190460/library_600x900.jpg")
                    .description("Sam Porter Bridges must travel across a ravaged future America to reconnect isolated cities and help a fragmented society. From legendary game creator Hideo Kojima.")
                    .build(),

                Game.builder()
                    .title("Resident Evil 4 Remake")
                    .genre("Survival Horror")
                    .platform("PC, PlayStation, Xbox")
                    .developer("Capcom")
                    .publisher("Capcom")
                    .releaseYear(2023)
                    .coverImageUrl("https://cdn.cloudflare.steamstatic.com/steam/apps/2050650/library_600x900.jpg")
                    .description("Survive and unravel the mysteries of a mysterious cult in this faithful reimagining of the groundbreaking original Resident Evil 4.")
                    .build(),

                Game.builder()
                    .title("Hogwarts Legacy")
                    .genre("Action RPG")
                    .platform("PC, PlayStation, Xbox, Nintendo Switch")
                    .developer("Avalanche Software")
                    .publisher("Warner Bros. Games")
                    .releaseYear(2023)
                    .coverImageUrl("https://cdn.cloudflare.steamstatic.com/steam/apps/990080/library_600x900.jpg")
                    .description("Experience Hogwarts in the 1800s. Your character is a student who holds the key to an ancient secret that threatens to tear the wizarding world apart.")
                    .build(),

                Game.builder()
                    .title("Horizon Zero Dawn")
                    .genre("Action RPG")
                    .platform("PC, PlayStation")
                    .developer("Guerrilla Games")
                    .publisher("Sony Interactive Entertainment")
                    .releaseYear(2017)
                    .coverImageUrl("https://cdn.cloudflare.steamstatic.com/steam/apps/1151640/library_600x900.jpg")
                    .description("Experience Aloy's entire legendary quest to uncover the mysteries of a world ruled by deadly Machines and reclaim her destiny as a hero.")
                    .build(),

                Game.builder()
                    .title("The Last of Us Part I")
                    .genre("Action Adventure")
                    .platform("PC, PlayStation")
                    .developer("Naughty Dog")
                    .publisher("Sony Interactive Entertainment")
                    .releaseYear(2022)
                    .coverImageUrl("https://cdn.cloudflare.steamstatic.com/steam/apps/1888930/library_600x900.jpg")
                    .description("A rebuilt version of The Last of Us. Experience the emotional story of Joel and Ellie as they traverse a post-apocalyptic United States.")
                    .build(),

                Game.builder()
                    .title("Ghost of Tsushima")
                    .genre("Action Adventure")
                    .platform("PC, PlayStation")
                    .developer("Sucker Punch Productions")
                    .publisher("Sony Interactive Entertainment")
                    .releaseYear(2024)
                    .coverImageUrl("https://cdn.cloudflare.steamstatic.com/steam/apps/2215430/library_600x900.jpg")
                    .description("In the late 13th century, the Mongol empire has laid waste to the island of Tsushima. As one of the last surviving samurai, you rise from the ashes to fight back.")
                    .build()
            );

            gameRepository.saveAll(games);
            log.info("Seeded {} games into the catalog.", games.size());
        };
    }
}
