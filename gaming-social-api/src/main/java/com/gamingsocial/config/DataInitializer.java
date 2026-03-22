package com.gamingsocial.config;

import com.gamingsocial.model.Achievement;
import com.gamingsocial.model.Game;
import com.gamingsocial.repository.AchievementRepository;
import com.gamingsocial.repository.GameRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;

import java.util.ArrayList;
import java.util.List;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class DataInitializer {

    private final GameRepository gameRepository;
    private final AchievementRepository achievementRepository;

    /**
     * Seeds the game table with real-world games on first startup.
     * Cover art uses Steam's portrait CDN (600x900) for games available on Steam.
     * Nintendo-exclusive games use null coverImageUrl (handled by frontend fallback).
     */
    @Bean
    @Order(1)
    CommandLineRunner seedGames() {
        return args -> {
            if (gameRepository.count() > 0) {
                log.info("Game table already populated — skipping seed.");
                return;
            }
            log.info("Seeding game catalog...");

            List<Game> games = List.of(
                // ── Multi-platform ─────────────────────────────────────────────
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
                    .build(),

                // ── Nintendo Exclusives ─────────────────────────────────────────
                Game.builder()
                    .title("The Legend of Zelda: Breath of the Wild")
                    .genre("Action Adventure")
                    .platform("Nintendo Switch")
                    .developer("Nintendo EPD")
                    .publisher("Nintendo")
                    .releaseYear(2017)
                    .coverImageUrl("https://assets.nintendo.com/image/upload/q_auto/f_auto/store/software/switch/70010000000025/7137262b5a64d921e193653f8aa0b722925abc5680380ca0e18a5cfd91697f58")
                    .description("Step into a world of discovery, exploration, and adventure. Travel across vast fields, through forests, and to mountain peaks as you discover what has become of the ruined kingdom of Hyrule.")
                    .build(),

                Game.builder()
                    .title("The Legend of Zelda: Tears of the Kingdom")
                    .genre("Action Adventure")
                    .platform("Nintendo Switch")
                    .developer("Nintendo EPD")
                    .publisher("Nintendo")
                    .releaseYear(2023)
                    .coverImageUrl("https://assets.nintendo.com/image/upload/q_auto/f_auto/store/software/switch/70010000063714/fb30eab428df3fc993b41c76e20f72e4d76d49734d17d31996b5ab61c414b117")
                    .description("An epic adventure across the land and skies of Hyrule awaits. Explore the Hyrulean sky islands and the newly revealed underground Depths. Craft and combine items to forge powerful tools.")
                    .build(),

                Game.builder()
                    .title("Super Mario Odyssey")
                    .genre("Platformer")
                    .platform("Nintendo Switch")
                    .developer("Nintendo EPD")
                    .publisher("Nintendo")
                    .releaseYear(2017)
                    .coverImageUrl("https://assets.nintendo.com/image/upload/q_auto/f_auto/store/software/switch/70010000001130/c42553b4fd0312c31e70ec7468c6c9bccd739f340152925b9600631f2d29f8b5")
                    .description("Join Mario on a massive, globe-trotting 3D adventure and use his incredible new abilities to collect Moons so you can power up your airship, the Odyssey, and rescue Princess Peach from Bowser's wedding.")
                    .build(),

                Game.builder()
                    .title("Metroid Dread")
                    .genre("Metroidvania")
                    .platform("Nintendo Switch")
                    .developer("MercurySteam")
                    .publisher("Nintendo")
                    .releaseYear(2021)
                    .coverImageUrl("https://assets.nintendo.com/image/upload/q_auto/f_auto/store/software/switch/70010000042924/4f2c683f0196210ec212a2ab8bf6952223c0b88e827b820953407a2ba61c9cb2")
                    .description("Samus's story of escaping the dangerous alien world ZDR while being relentlessly pursued by the E.M.M.I. robots concludes the Metroid story arc begun in the original game.")
                    .build(),

                Game.builder()
                    .title("Animal Crossing: New Horizons")
                    .genre("Simulation")
                    .platform("Nintendo Switch")
                    .developer("Nintendo EPD")
                    .publisher("Nintendo")
                    .releaseYear(2020)
                    .coverImageUrl("https://assets.nintendo.com/image/upload/q_auto/f_auto/store/software/switch/70010000027619/9989957eae3a6b545194c42fec2071675c34aadacd65e6b33fdfe7b3b6a86c3a")
                    .description("Escape to a deserted island and create your own paradise as you explore, create, and customize in the Animal Crossing: New Horizons game.")
                    .build(),

                Game.builder()
                    .title("Splatoon 3")
                    .genre("Shooter")
                    .platform("Nintendo Switch")
                    .developer("Nintendo EPD")
                    .publisher("Nintendo")
                    .releaseYear(2022)
                    .coverImageUrl("https://assets.nintendo.com/image/upload/q_auto/f_auto/store/software/switch/70010000046395/94a4095cda06c4d85c637d1af451979f9933302b6b17174d97c45de7a68584a2")
                    .description("Enter the Splatlands, a sun-scorched desert inhabited by battle-hardened Inklings and Octolings. In this fresh take on turf war, ink is your weapon and territory is everything.")
                    .build(),

                Game.builder()
                    .title("Fire Emblem: Three Houses")
                    .genre("Tactical RPG")
                    .platform("Nintendo Switch")
                    .developer("Intelligent Systems")
                    .publisher("Nintendo")
                    .releaseYear(2019)
                    .coverImageUrl("https://assets.nintendo.com/image/upload/q_auto/f_auto/store/software/switch/70010000007606/c499fdc86779ca95e61daed1f94288a245d196360d278138e56d44097d1a3878")
                    .description("You are a professor at Garreg Mach Monastery, where officers from three rival nations study war and strategy. Choose a house and lead its students in a long, brutal conflict.")
                    .build(),

                Game.builder()
                    .title("Kirby and the Forgotten Land")
                    .genre("Platformer")
                    .platform("Nintendo Switch")
                    .developer("HAL Laboratory")
                    .publisher("Nintendo")
                    .releaseYear(2022)
                    .coverImageUrl("https://assets.nintendo.com/image/upload/q_auto/f_auto/store/software/switch/70010000046405/d1cf83dea46094b85247f40ca30ea4557730a319be0bfe544a4fa929144cf6c2")
                    .description("Kirby has been transported to a mysterious world full of abandoned structures from a past civilization. Use the new Mouthful Mode to inhale large objects and gain new abilities.")
                    .build(),

                // ── PlayStation Exclusives ──────────────────────────────────────
                Game.builder()
                    .title("God of War Ragnarök")
                    .genre("Action Adventure")
                    .platform("PC, PlayStation")
                    .developer("Santa Monica Studio")
                    .publisher("Sony Interactive Entertainment")
                    .releaseYear(2022)
                    .coverImageUrl("https://cdn.cloudflare.steamstatic.com/steam/apps/2322010/library_600x900.jpg")
                    .description("Kratos and Atreus must journey to each of the Nine Realms in search of answers as Asgardian forces prepare for a prophesied battle that will end the world.")
                    .build(),

                Game.builder()
                    .title("Spider-Man: Miles Morales")
                    .genre("Action Adventure")
                    .platform("PC, PlayStation")
                    .developer("Insomniac Games")
                    .publisher("Sony Interactive Entertainment")
                    .releaseYear(2020)
                    .coverImageUrl("https://cdn.cloudflare.steamstatic.com/steam/apps/1817070/library_600x900.jpg")
                    .description("In the latest adventure in the Marvel's Spider-Man universe, teenager Miles Morales is adjusting to his new home while following in the footsteps of his mentor, Peter Parker, as a new Spider-Man.")
                    .build(),

                Game.builder()
                    .title("Returnal")
                    .genre("Roguelike Shooter")
                    .platform("PC, PlayStation")
                    .developer("Housemarque")
                    .publisher("Sony Interactive Entertainment")
                    .releaseYear(2021)
                    .coverImageUrl("https://cdn.cloudflare.steamstatic.com/steam/apps/1649240/library_600x900.jpg")
                    .description("After crash-landing on a shape-shifting alien planet, Selene finds herself fighting through a labyrinth of horrors. Trapped in a time loop, she must unravel the mystery of the White Shadow signal.")
                    .build(),

                Game.builder()
                    .title("Ratchet & Clank: Rift Apart")
                    .genre("Action Platformer")
                    .platform("PC, PlayStation")
                    .developer("Insomniac Games")
                    .publisher("Sony Interactive Entertainment")
                    .releaseYear(2021)
                    .coverImageUrl("https://cdn.cloudflare.steamstatic.com/steam/apps/1895880/library_600x900.jpg")
                    .description("Go on a inter-dimensional adventure with Ratchet and Clank as they're accidentally separated and find themselves lost in different dimensions.")
                    .build(),

                Game.builder()
                    .title("Demon's Souls")
                    .genre("Action RPG")
                    .platform("PlayStation")
                    .developer("Bluepoint Games")
                    .publisher("Sony Interactive Entertainment")
                    .releaseYear(2020)
                    .coverImageUrl("https://image.api.playstation.com/vulcan/img/rnd/202011/1717/brIXKBE5BqYgBSrsDn6Wo18O.png")
                    .description("A complete remake of the original Demon's Souls, rebuilt from the ground up for PlayStation 5. Experience the challenging RPG that laid the groundwork for the Soulsborne genre.")
                    .build(),

                Game.builder()
                    .title("Bloodborne")
                    .genre("Action RPG")
                    .platform("PlayStation")
                    .developer("FromSoftware")
                    .publisher("Sony Interactive Entertainment")
                    .releaseYear(2015)
                    .coverImageUrl("https://image.api.playstation.com/vulcan/img/rnd/202010/2614/O2Z66UWrZH8zcejxopwWxhGu.png")
                    .description("Face your fears as you search for answers in the ancient city of Yharnam, now cursed with a strange endemic illness spreading through the streets like wildfire.")
                    .build(),

                Game.builder()
                    .title("Gran Turismo 7")
                    .genre("Racing")
                    .platform("PlayStation")
                    .developer("Polyphony Digital")
                    .publisher("Sony Interactive Entertainment")
                    .releaseYear(2022)
                    .coverImageUrl("https://image.api.playstation.com/vulcan/ap/rnd/202109/1321/y7iyxoBE8VKotN89QCFhLgLM.png")
                    .description("Whether you're a competitive or casual racer, car collector, tuning fan, or passionate about the history of cars — Gran Turismo 7 has something for you.")
                    .build(),

                // ── Xbox Exclusives ─────────────────────────────────────────────
                Game.builder()
                    .title("Halo Infinite")
                    .genre("First-Person Shooter")
                    .platform("PC, Xbox")
                    .developer("343 Industries")
                    .publisher("Xbox Game Studios")
                    .releaseYear(2021)
                    .coverImageUrl("https://cdn.cloudflare.steamstatic.com/steam/apps/1240440/library_600x900.jpg")
                    .description("When all hope is lost and humanity's fate hangs in the balance, the Master Chief is ready to confront the most ruthless foe he's ever faced. Begin anew and step inside the Halo ring.")
                    .build(),

                Game.builder()
                    .title("Forza Horizon 5")
                    .genre("Racing")
                    .platform("PC, Xbox")
                    .developer("Playground Games")
                    .publisher("Xbox Game Studios")
                    .releaseYear(2021)
                    .coverImageUrl("https://cdn.cloudflare.steamstatic.com/steam/apps/1551360/library_600x900.jpg")
                    .description("Your Ultimate Horizon Adventure awaits! Explore the vibrant and ever-evolving open world landscapes of Mexico with limitless, fun driving action in hundreds of the world's greatest cars.")
                    .build(),

                Game.builder()
                    .title("Gears 5")
                    .genre("Third-Person Shooter")
                    .platform("PC, Xbox")
                    .developer("The Coalition")
                    .publisher("Xbox Game Studios")
                    .releaseYear(2019)
                    .coverImageUrl("https://cdn.cloudflare.steamstatic.com/steam/apps/1097840/library_600x900.jpg")
                    .description("From one of gaming's most acclaimed sagas, Gears is bigger than it has ever been. With five thrilling modes and the deepest campaign yet, it's the best Gears ever made.")
                    .build(),

                Game.builder()
                    .title("Sea of Thieves")
                    .genre("Adventure")
                    .platform("PC, Xbox")
                    .developer("Rare")
                    .publisher("Xbox Game Studios")
                    .releaseYear(2018)
                    .coverImageUrl("https://cdn.cloudflare.steamstatic.com/steam/apps/1172620/library_600x900.jpg")
                    .description("A shared-world adventure game packed with sailing, fighting, and plundering. Create your pirate legend in a vast world of discovery and conflict.")
                    .build(),

                Game.builder()
                    .title("Starfield")
                    .genre("Action RPG")
                    .platform("PC, Xbox")
                    .developer("Bethesda Game Studios")
                    .publisher("Bethesda Softworks")
                    .releaseYear(2023)
                    .coverImageUrl("https://cdn.cloudflare.steamstatic.com/steam/apps/1716740/library_600x900.jpg")
                    .description("In this next generation role-playing game set amongst the stars, create any character you want and explore with unparalleled freedom as you embark on an epic journey to answer humanity's greatest mystery.")
                    .build()
            );

            gameRepository.saveAll(games);
            log.info("Seeded {} games into the catalog.", games.size());
        };
    }

    /**
     * Seeds the achievements table with in-game achievements from the catalog.
     * Uses the game title as the category for grouping.
     */
    @Bean
    @Order(2)
    CommandLineRunner seedAchievements() {
        return args -> {
            if (achievementRepository.count() > 0) {
                log.info("Achievements table already populated — skipping seed.");
                return;
            }
            log.info("Seeding in-game achievements...");

            List<Achievement> achievements = new ArrayList<>();

            // ── Elden Ring ──────────────────────────────────────────────────
            achievements.addAll(List.of(
                Achievement.builder().name("Elden Lord").description("Achieved the Age of Fracture ending. You sat upon the Elden Throne.").category("Elden Ring").badgeColor("#C8A951").xpReward(200).isSecret(false).build(),
                Achievement.builder().name("Age of the Stars").description("Achieved the Age of Stars ending with Ranni the Witch.").category("Elden Ring").badgeColor("#7B9DC8").xpReward(200).isSecret(true).build(),
                Achievement.builder().name("Dragonlord Placidusax").description("Defeated Dragonlord Placidusax, the ancient ruler of the Age of Dragons.").category("Elden Ring").badgeColor("#E8C060").xpReward(100).isSecret(true).build(),
                Achievement.builder().name("Malenia, Blade of Miquella").description("Defeated Malenia, one of the most formidable opponents in the Lands Between.").category("Elden Ring").badgeColor("#C44040").xpReward(150).isSecret(false).build()
            ));

            // ── Cyberpunk 2077 ──────────────────────────────────────────────
            achievements.addAll(List.of(
                Achievement.builder().name("The Devil").description("Completed the Devil ending. V made a deal with Arasaka.").category("Cyberpunk 2077").badgeColor("#FF3030").xpReward(200).isSecret(false).build(),
                Achievement.builder().name("The Star").description("Completed the Star ending. V rode off with the Aldecaldos.").category("Cyberpunk 2077").badgeColor("#FFD700").xpReward(200).isSecret(false).build(),
                Achievement.builder().name("Legend of Night City").description("Reached the maximum Street Cred level and became a Living Legend.").category("Cyberpunk 2077").badgeColor("#00D4FF").xpReward(100).isSecret(false).build(),
                Achievement.builder().name("Breathtaking").description("Collected all Iconic Weapons in Night City.").category("Cyberpunk 2077").badgeColor("#FF8C00").xpReward(120).isSecret(false).build()
            ));

            // ── The Witcher 3 ───────────────────────────────────────────────
            achievements.addAll(List.of(
                Achievement.builder().name("Geralt of Rivia").description("Completed The Witcher 3: Wild Hunt. The White Wolf's legend is complete.").category("The Witcher 3: Wild Hunt").badgeColor("#C8A951").xpReward(200).isSecret(false).build(),
                Achievement.builder().name("Power Overwhelming").description("Activated all Places of Power in the base game.").category("The Witcher 3: Wild Hunt").badgeColor("#9932CC").xpReward(80).isSecret(false).build(),
                Achievement.builder().name("Gwent Master").description("Defeated Gaunter O'Dimm at a round of Gwent — the highest honor.").category("The Witcher 3: Wild Hunt").badgeColor("#4169E1").xpReward(60).isSecret(false).build(),
                Achievement.builder().name("Walked the Path").description("Finished the game on Death March difficulty without changing it.").category("The Witcher 3: Wild Hunt").badgeColor("#8B0000").xpReward(150).isSecret(false).build()
            ));

            // ── Baldur's Gate 3 ─────────────────────────────────────────────
            achievements.addAll(List.of(
                Achievement.builder().name("Hero of the Forgotten Realms").description("Completed the game and defeated the Absolute — the Forgotten Realms are safe.").category("Baldur's Gate 3").badgeColor("#4169E1").xpReward(200).isSecret(false).build(),
                Achievement.builder().name("Absolute Power").description("Claimed the power of the Absolute and bent the world to your will.").category("Baldur's Gate 3").badgeColor("#8B0000").xpReward(200).isSecret(false).build(),
                Achievement.builder().name("Illithid Wisdom").description("Consumed enough illithid tadpoles to gain powerful psionic abilities.").category("Baldur's Gate 3").badgeColor("#9932CC").xpReward(80).isSecret(true).build(),
                Achievement.builder().name("Rogue").description("Pickpocketed 30 different characters without getting caught.").category("Baldur's Gate 3").badgeColor("#2F4F4F").xpReward(60).isSecret(false).build()
            ));

            // ── Red Dead Redemption 2 ───────────────────────────────────────
            achievements.addAll(List.of(
                Achievement.builder().name("Story Complete - Gold").description("Completed all story missions with a Gold medal ranking.").category("Red Dead Redemption 2").badgeColor("#FFD700").xpReward(200).isSecret(false).build(),
                Achievement.builder().name("Legendary Hunter").description("Hunted and sold all Legendary Animals to the Trapper.").category("Red Dead Redemption 2").badgeColor("#8B4513").xpReward(100).isSecret(false).build(),
                Achievement.builder().name("Lending a Hand").description("Completed all Stranger mission strands in the game.").category("Red Dead Redemption 2").badgeColor("#4682B4").xpReward(80).isSecret(false).build(),
                Achievement.builder().name("Notorious").description("Reached the highest wanted level and survived the encounter.").category("Red Dead Redemption 2").badgeColor("#DC143C").xpReward(60).isSecret(false).build()
            ));

            // ── God of War ──────────────────────────────────────────────────
            achievements.addAll(List.of(
                Achievement.builder().name("Father and Son").description("Completed the main story of God of War.").category("God of War").badgeColor("#4169E1").xpReward(200).isSecret(false).build(),
                Achievement.builder().name("Chooser of the Slain").description("Defeated all the Valkyries.").category("God of War").badgeColor("#C0C0C0").xpReward(150).isSecret(false).build(),
                Achievement.builder().name("Dragon Slayer").description("Freed all the dragons from their chains.").category("God of War").badgeColor("#228B22").xpReward(80).isSecret(false).build(),
                Achievement.builder().name("Worthy").description("Upgraded the Leviathan Axe to the maximum level.").category("God of War").badgeColor("#4FC3F7").xpReward(100).isSecret(false).build()
            ));

            // ── Hades ───────────────────────────────────────────────────────
            achievements.addAll(List.of(
                Achievement.builder().name("One Hell of an Escape").description("Successfully escaped the Underworld for the first time.").category("Hades").badgeColor("#FF6B35").xpReward(100).isSecret(false).build(),
                Achievement.builder().name("Tight-Knit Family").description("Reached the True Ending by completing the game's storyline.").category("Hades").badgeColor("#FFD700").xpReward(200).isSecret(true).build(),
                Achievement.builder().name("Boon Hunter").description("Collected every different Boon from the Olympian gods.").category("Hades").badgeColor("#9B59B6").xpReward(80).isSecret(false).build(),
                Achievement.builder().name("Ruthless Efficiency").description("Completed a run without dying in any chamber.").category("Hades").badgeColor("#E74C3C").xpReward(120).isSecret(false).build()
            ));

            // ── Hollow Knight ───────────────────────────────────────────────
            achievements.addAll(List.of(
                Achievement.builder().name("Pure Vessel").description("Defeated the Hollow Knight in its true, uninfected form.").category("Hollow Knight").badgeColor("#C0C0C0").xpReward(150).isSecret(true).build(),
                Achievement.builder().name("Sealed Siblings").description("Achieved the Sealed Siblings ending.").category("Hollow Knight").badgeColor("#4B0082").xpReward(200).isSecret(false).build(),
                Achievement.builder().name("Radiance").description("Defeated the Radiance and brought peace to Hallownest.").category("Hollow Knight").badgeColor("#FFD700").xpReward(200).isSecret(true).build(),
                Achievement.builder().name("Pantheon of Hallownest").description("Completed the entire Pantheon of Hallownest in one sitting.").category("Hollow Knight").badgeColor("#8B0000").xpReward(200).isSecret(false).build()
            ));

            // ── Stardew Valley ──────────────────────────────────────────────
            achievements.addAll(List.of(
                Achievement.builder().name("Grandpa's Evaluation").description("Received a 4-candle evaluation from Grandpa's shrine.").category("Stardew Valley").badgeColor("#FFD700").xpReward(100).isSecret(false).build(),
                Achievement.builder().name("Master Farmer").description("Reached level 10 in all five farming skills.").category("Stardew Valley").badgeColor("#228B22").xpReward(80).isSecret(false).build(),
                Achievement.builder().name("Community Center").description("Restored the Community Center by completing all the bundles.").category("Stardew Valley").badgeColor("#FF69B4").xpReward(150).isSecret(false).build(),
                Achievement.builder().name("The Bottom").description("Reached the bottom of the mines on floor 120.").category("Stardew Valley").badgeColor("#696969").xpReward(80).isSecret(false).build()
            ));

            // ── Celeste ─────────────────────────────────────────────────────
            achievements.addAll(List.of(
                Achievement.builder().name("Summit").description("Reached the top of Celeste Mountain and faced your inner self.").category("Celeste").badgeColor("#FF69B4").xpReward(150).isSecret(false).build(),
                Achievement.builder().name("True Summit").description("Reached the true summit on the B-Side of Chapter 9.").category("Celeste").badgeColor("#FFD700").xpReward(200).isSecret(true).build(),
                Achievement.builder().name("Strawberry Jam").description("Collected all 175 strawberries in the main game.").category("Celeste").badgeColor("#DC143C").xpReward(120).isSecret(false).build(),
                Achievement.builder().name("Heart of the Mountain").description("Collected all Crystal Hearts to unlock Chapter 9.").category("Celeste").badgeColor("#4169E1").xpReward(100).isSecret(false).build()
            ));

            // ── Dark Souls III ──────────────────────────────────────────────
            achievements.addAll(List.of(
                Achievement.builder().name("The End of Fire").description("Linked the First Flame, ending and restarting the Age of Fire.").category("Dark Souls III").badgeColor("#FF4500").xpReward(200).isSecret(false).build(),
                Achievement.builder().name("Lord of Hollows").description("Achieved the usurpation of fire ending.").category("Dark Souls III").badgeColor("#2F4F4F").xpReward(200).isSecret(true).build(),
                Achievement.builder().name("Sword Master").description("Defeated Sword Master Saber in his homeland of Farron Keep.").category("Dark Souls III").badgeColor("#708090").xpReward(80).isSecret(false).build(),
                Achievement.builder().name("Covenant Master").description("Obtained all covenant rewards from multiplayer covenants.").category("Dark Souls III").badgeColor("#9932CC").xpReward(100).isSecret(false).build()
            ));

            // ── Sekiro ──────────────────────────────────────────────────────
            achievements.addAll(List.of(
                Achievement.builder().name("Shura").description("Chose the path of the Shura and became a demon of slaughter.").category("Sekiro: Shadows Die Twice").badgeColor("#8B0000").xpReward(200).isSecret(true).build(),
                Achievement.builder().name("Purification").description("Purified the Dragon's Blood Droplet and saved the Divine Heir.").category("Sekiro: Shadows Die Twice").badgeColor("#4169E1").xpReward(200).isSecret(false).build(),
                Achievement.builder().name("Sword Saint").description("Defeated Sword Saint Isshin Ashina, the pinnacle of swordplay.").category("Sekiro: Shadows Die Twice").badgeColor("#C8A951").xpReward(150).isSecret(false).build(),
                Achievement.builder().name("Peak Physical Condition").description("Acquired all Shinobi Prosthetic upgrades and Posture skills.").category("Sekiro: Shadows Die Twice").badgeColor("#228B22").xpReward(80).isSecret(false).build()
            ));

            // ── Monster Hunter: World ───────────────────────────────────────
            achievements.addAll(List.of(
                Achievement.builder().name("Top of the Food Chain").description("Slew the Arch-Tempered Nergigante, the mightiest elder dragon.").category("Monster Hunter: World").badgeColor("#DC143C").xpReward(150).isSecret(false).build(),
                Achievement.builder().name("Obsidian Hunter").description("Achieved Hunter Rank 100 and forged an Obsidian weapon.").category("Monster Hunter: World").badgeColor("#2F4F4F").xpReward(100).isSecret(false).build(),
                Achievement.builder().name("Fatalis Slayer").description("Defeated the legendary Black Dragon Fatalis.").category("Monster Hunter: World").badgeColor("#1C1C1C").xpReward(200).isSecret(true).build(),
                Achievement.builder().name("Guild Card").description("Filled every entry in the Hunter's Guild Card with maximum research data.").category("Monster Hunter: World").badgeColor("#FFD700").xpReward(80).isSecret(false).build()
            ));

            // ── Control ─────────────────────────────────────────────────────
            achievements.addAll(List.of(
                Achievement.builder().name("A Hiss in the Dark").description("Completed the main story and cleared the Hiss from the Bureau of Control.").category("Control").badgeColor("#DC143C").xpReward(150).isSecret(false).build(),
                Achievement.builder().name("Head of Security").description("Defeated all the Bosses lurking within the Federal Bureau of Control.").category("Control").badgeColor("#8B0000").xpReward(120).isSecret(false).build(),
                Achievement.builder().name("Found Footage").description("Collected all the hidden Found Footage tapes scattered across the Bureau.").category("Control").badgeColor("#696969").xpReward(80).isSecret(false).build(),
                Achievement.builder().name("Master of Forms").description("Fully upgraded every Service Weapon Form to max level.").category("Control").badgeColor("#FF6347").xpReward(100).isSecret(false).build()
            ));

            // ── Death Stranding ─────────────────────────────────────────────
            achievements.addAll(List.of(
                Achievement.builder().name("Strand by Me").description("Completed the main story and reconnected all of America.").category("Death Stranding").badgeColor("#4169E1").xpReward(200).isSecret(false).build(),
                Achievement.builder().name("5 Star Deliveries").description("Earned a 5-star rating with every BRIDGES connection.").category("Death Stranding").badgeColor("#FFD700").xpReward(150).isSecret(false).build(),
                Achievement.builder().name("Timefall Survivor").description("Completed an Order while enduring a severe Timefall storm.").category("Death Stranding").badgeColor("#708090").xpReward(60).isSecret(false).build(),
                Achievement.builder().name("Ludens Fan").description("Collected all the Memory Chips hidden across the continent.").category("Death Stranding").badgeColor("#FF4500").xpReward(80).isSecret(false).build()
            ));

            // ── Resident Evil 4 Remake ──────────────────────────────────────
            achievements.addAll(List.of(
                Achievement.builder().name("Proffesional").description("Completed the game on Professional difficulty.").category("Resident Evil 4 Remake").badgeColor("#8B0000").xpReward(200).isSecret(false).build(),
                Achievement.builder().name("A-Rank Challenge").description("Earned an A rank or higher on every chapter.").category("Resident Evil 4 Remake").badgeColor("#FFD700").xpReward(150).isSecret(false).build(),
                Achievement.builder().name("Merchant's Favorite").description("Fully upgraded one weapon to its maximum level.").category("Resident Evil 4 Remake").badgeColor("#FF8C00").xpReward(80).isSecret(false).build(),
                Achievement.builder().name("The Merciless Knight").description("Defeated Salazar in the underground water hall without taking damage.").category("Resident Evil 4 Remake").badgeColor("#4B0082").xpReward(100).isSecret(true).build()
            ));

            // ── Hogwarts Legacy ─────────────────────────────────────────────
            achievements.addAll(List.of(
                Achievement.builder().name("The Hero of Hogwarts").description("Finished the main story and protected the wizarding world.").category("Hogwarts Legacy").badgeColor("#C8A951").xpReward(200).isSecret(false).build(),
                Achievement.builder().name("Collector's Edition").description("Collected every Field Guide Page in the game.").category("Hogwarts Legacy").badgeColor("#9932CC").xpReward(120).isSecret(false).build(),
                Achievement.builder().name("Merlin Trials Master").description("Completed all 95 Merlin Trials scattered across the Highlands.").category("Hogwarts Legacy").badgeColor("#228B22").xpReward(100).isSecret(false).build(),
                Achievement.builder().name("Ancient Magic").description("Mastered Ancient Magic and used it to its full devastating potential.").category("Hogwarts Legacy").badgeColor("#8B0000").xpReward(80).isSecret(false).build()
            ));

            // ── Horizon Zero Dawn ───────────────────────────────────────────
            achievements.addAll(List.of(
                Achievement.builder().name("The Womb of the Mountain").description("Completed the main quest and uncovered the truth of the world.").category("Horizon Zero Dawn").badgeColor("#FF8C00").xpReward(200).isSecret(false).build(),
                Achievement.builder().name("All Tallnecks Scaled").description("Climbed all Tallnecks to reveal the full map of the world.").category("Horizon Zero Dawn").badgeColor("#4169E1").xpReward(80).isSecret(false).build(),
                Achievement.builder().name("Combat Specialist").description("Earned the highest combat rank by defeating every type of machine.").category("Horizon Zero Dawn").badgeColor("#DC143C").xpReward(100).isSecret(false).build(),
                Achievement.builder().name("Hunter's Lodge Member").description("Completed all Hunting Ground trials with Blazing Suns.").category("Horizon Zero Dawn").badgeColor("#FFD700").xpReward(100).isSecret(false).build()
            ));

            // ── The Last of Us Part I ───────────────────────────────────────
            achievements.addAll(List.of(
                Achievement.builder().name("Endure and Survive").description("Completed The Last of Us on Survivor difficulty.").category("The Last of Us Part I").badgeColor("#8B4513").xpReward(200).isSecret(false).build(),
                Achievement.builder().name("The Last of Us").description("Completed the game on any difficulty.").category("The Last of Us Part I").badgeColor("#228B22").xpReward(150).isSecret(false).build(),
                Achievement.builder().name("Collectibles Extraordinaire").description("Found all Artifacts, Shiv Doors, Comics, and Training Manuals.").category("The Last of Us Part I").badgeColor("#FF8C00").xpReward(100).isSecret(false).build(),
                Achievement.builder().name("No Matter What").description("Rescued Ellie from the Fireflies' operating table.").category("The Last of Us Part I").badgeColor("#DC143C").xpReward(80).isSecret(true).build()
            ));

            // ── Ghost of Tsushima ───────────────────────────────────────────
            achievements.addAll(List.of(
                Achievement.builder().name("Ghost of Tsushima").description("Liberated all of Tsushima and became a true Ghost.").category("Ghost of Tsushima").badgeColor("#4169E1").xpReward(200).isSecret(false).build(),
                Achievement.builder().name("Legend of Tsushima").description("Reached the maximum Legendary status across all regions.").category("Ghost of Tsushima").badgeColor("#FFD700").xpReward(150).isSecret(false).build(),
                Achievement.builder().name("Haiku Master").description("Composed all Haiku on the island and received their rewards.").category("Ghost of Tsushima").badgeColor("#FF69B4").xpReward(60).isSecret(false).build(),
                Achievement.builder().name("Mythic Hero").description("Completed all Mythic Tales and obtained all Mythic weapons.").category("Ghost of Tsushima").badgeColor("#9932CC").xpReward(100).isSecret(false).build()
            ));

            // ── The Legend of Zelda: Breath of the Wild ─────────────────────
            achievements.addAll(List.of(
                Achievement.builder().name("Defeat Calamity Ganon").description("Defeated Calamity Ganon and freed Hyrule from darkness.").category("The Legend of Zelda: Breath of the Wild").badgeColor("#9932CC").xpReward(200).isSecret(false).build(),
                Achievement.builder().name("Shrine Seeker").description("Discovered and completed all 120 Shrines of Trials.").category("The Legend of Zelda: Breath of the Wild").badgeColor("#FFD700").xpReward(150).isSecret(false).build(),
                Achievement.builder().name("Korok Seeds").description("Collected all 900 Korok Seeds for Hestu's ultimate reward.").category("The Legend of Zelda: Breath of the Wild").badgeColor("#228B22").xpReward(120).isSecret(true).build(),
                Achievement.builder().name("Divine Beast Liberator").description("Freed all four Divine Beasts from Ganon's influence.").category("The Legend of Zelda: Breath of the Wild").badgeColor("#4169E1").xpReward(100).isSecret(false).build()
            ));

            // ── The Legend of Zelda: Tears of the Kingdom ───────────────────
            achievements.addAll(List.of(
                Achievement.builder().name("Hyrule's New Dawn").description("Defeated Demon King Ganondorf and restored peace to Hyrule.").category("The Legend of Zelda: Tears of the Kingdom").badgeColor("#FFD700").xpReward(200).isSecret(false).build(),
                Achievement.builder().name("Sky Island Conqueror").description("Completed all Sky Islands and found the Construct Factory.").category("The Legend of Zelda: Tears of the Kingdom").badgeColor("#87CEEB").xpReward(100).isSecret(false).build(),
                Achievement.builder().name("Depth Walker").description("Explored all of the Depths and lit every Lightroot.").category("The Legend of Zelda: Tears of the Kingdom").badgeColor("#2F4F4F").xpReward(100).isSecret(false).build(),
                Achievement.builder().name("Ultrahand Master").description("Built a vehicle using Ultrahand that carried you more than 500m.").category("The Legend of Zelda: Tears of the Kingdom").badgeColor("#FF8C00").xpReward(60).isSecret(false).build()
            ));

            // ── Super Mario Odyssey ─────────────────────────────────────────
            achievements.addAll(List.of(
                Achievement.builder().name("Bowser Defeated").description("Rescued Princess Peach from Bowser's wedding in the Moon Kingdom.").category("Super Mario Odyssey").badgeColor("#DC143C").xpReward(150).isSecret(false).build(),
                Achievement.builder().name("Moon Collector").description("Collected 500 Power Moons from all kingdoms.").category("Super Mario Odyssey").badgeColor("#FFD700").xpReward(200).isSecret(false).build(),
                Achievement.builder().name("Capture Expert").description("Used Cappy to capture 50 different types of enemies and objects.").category("Super Mario Odyssey").badgeColor("#FF69B4").xpReward(80).isSecret(false).build(),
                Achievement.builder().name("Super Star").description("Collected every Power Moon, Purple Coin, and costume in the game.").category("Super Mario Odyssey").badgeColor("#C8A951").xpReward(200).isSecret(false).build()
            ));

            // ── Metroid Dread ───────────────────────────────────────────────
            achievements.addAll(List.of(
                Achievement.builder().name("Dread No More").description("Defeated Raven Beak and escaped the planet ZDR.").category("Metroid Dread").badgeColor("#FF4500").xpReward(150).isSecret(false).build(),
                Achievement.builder().name("True Hunter").description("Completed the game on Dread Mode difficulty.").category("Metroid Dread").badgeColor("#8B0000").xpReward(200).isSecret(false).build(),
                Achievement.builder().name("Item Collector").description("Collected 100% of items in all areas.").category("Metroid Dread").badgeColor("#228B22").xpReward(100).isSecret(false).build(),
                Achievement.builder().name("EMMI Evader").description("Escaped from every E.M.M.I. encounter at least once without being caught.").category("Metroid Dread").badgeColor("#00D4FF").xpReward(80).isSecret(false).build()
            ));

            // ── Animal Crossing: New Horizons ────────────────────────────────
            achievements.addAll(List.of(
                Achievement.builder().name("Island Paradise").description("Achieved a 5-star island rating from Isabelle.").category("Animal Crossing: New Horizons").badgeColor("#FFD700").xpReward(200).isSecret(false).build(),
                Achievement.builder().name("Museum Benefactor").description("Donated at least one of every fish, bug, fossil, and painting to Blathers.").category("Animal Crossing: New Horizons").badgeColor("#4169E1").xpReward(150).isSecret(false).build(),
                Achievement.builder().name("Nook Miles Aficionado").description("Redeemed over 50,000 total Nook Miles.").category("Animal Crossing: New Horizons").badgeColor("#228B22").xpReward(80).isSecret(false).build(),
                Achievement.builder().name("Island Fashion").description("Collected every DIY recipe available from Nook Shopping.").category("Animal Crossing: New Horizons").badgeColor("#FF69B4").xpReward(80).isSecret(false).build()
            ));

            // ── Splatoon 3 ──────────────────────────────────────────────────
            achievements.addAll(List.of(
                Achievement.builder().name("Splat the Salmonids").description("Completed every Salmon Run scenario on Profreshional level.").category("Splatoon 3").badgeColor("#FF6B35").xpReward(150).isSecret(false).build(),
                Achievement.builder().name("Golden Sheldon").description("Purchased every item from Sheldon's Ammo Knights shop.").category("Splatoon 3").badgeColor("#FFD700").xpReward(100).isSecret(false).build(),
                Achievement.builder().name("Alterna Explorer").description("Collected every Alterna Log in the Return of the Mammalians campaign.").category("Splatoon 3").badgeColor("#00D4FF").xpReward(80).isSecret(false).build(),
                Achievement.builder().name("Turf War Champion").description("Won 50 Turf War battles with an S+ rank.").category("Splatoon 3").badgeColor("#DC143C").xpReward(100).isSecret(false).build()
            ));

            // ── Fire Emblem: Three Houses ────────────────────────────────────
            achievements.addAll(List.of(
                Achievement.builder().name("Professor Level A+").description("Reached the maximum Professor Level through teaching at the Academy.").category("Fire Emblem: Three Houses").badgeColor("#FFD700").xpReward(100).isSecret(false).build(),
                Achievement.builder().name("Verdant Wind").description("Completed the Golden Deer route with Claude.").category("Fire Emblem: Three Houses").badgeColor("#228B22").xpReward(200).isSecret(false).build(),
                Achievement.builder().name("Azure Moon").description("Completed the Blue Lions route with Dimitri.").category("Fire Emblem: Three Houses").badgeColor("#4169E1").xpReward(200).isSecret(false).build(),
                Achievement.builder().name("Crimson Flower").description("Completed the Black Eagles route to side with Edelgard.").category("Fire Emblem: Three Houses").badgeColor("#8B0000").xpReward(200).isSecret(true).build()
            ));

            // ── Kirby and the Forgotten Land ─────────────────────────────────
            achievements.addAll(List.of(
                Achievement.builder().name("Return to Dream Land").description("Defeated Fecto Elfilis and rescued the Waddle Dees.").category("Kirby and the Forgotten Land").badgeColor("#FF69B4").xpReward(150).isSecret(false).build(),
                Achievement.builder().name("True Final Boss").description("Defeated the true final boss of Forgo Dreams.").category("Kirby and the Forgotten Land").badgeColor("#9932CC").xpReward(200).isSecret(true).build(),
                Achievement.builder().name("Mouthful Mode Expert").description("Successfully used every type of Mouthful Mode.").category("Kirby and the Forgotten Land").badgeColor("#FF8C00").xpReward(80).isSecret(false).build(),
                Achievement.builder().name("Rescue All").description("Rescued all 300 Waddle Dees across every stage.").category("Kirby and the Forgotten Land").badgeColor("#FFD700").xpReward(120).isSecret(false).build()
            ));

            // ── God of War Ragnarök ──────────────────────────────────────────
            achievements.addAll(List.of(
                Achievement.builder().name("God of War").description("Completed the main story of God of War Ragnarök.").category("God of War Ragnarök").badgeColor("#4169E1").xpReward(200).isSecret(false).build(),
                Achievement.builder().name("Full Gufa").description("Defeated Gna, Queen of the Valkyries.").category("God of War Ragnarök").badgeColor("#C0C0C0").xpReward(150).isSecret(false).build(),
                Achievement.builder().name("Invasive Species").description("Killed every type of enemy in the game.").category("God of War Ragnarök").badgeColor("#DC143C").xpReward(80).isSecret(false).build(),
                Achievement.builder().name("Funeral for a Friend").description("Completed the secret Favor for a lost companion.").category("God of War Ragnarök").badgeColor("#2F4F4F").xpReward(100).isSecret(true).build()
            ));

            // ── Spider-Man: Miles Morales ─────────────────────────────────────
            achievements.addAll(List.of(
                Achievement.builder().name("Our Own Worst Enemy").description("Completed the main story and defeated the Tinkerer.").category("Spider-Man: Miles Morales").badgeColor("#DC143C").xpReward(200).isSecret(false).build(),
                Achievement.builder().name("Venom Punch").description("Defeated 200 enemies using Venom Powers.").category("Spider-Man: Miles Morales").badgeColor("#9932CC").xpReward(80).isSecret(false).build(),
                Achievement.builder().name("All the Way Up").description("Collected all Underground Caches hidden in Harlem.").category("Spider-Man: Miles Morales").badgeColor("#FF6B35").xpReward(80).isSecret(false).build(),
                Achievement.builder().name("FNSM App Supporter").description("Completed all Community Support missions.").category("Spider-Man: Miles Morales").badgeColor("#4169E1").xpReward(80).isSecret(false).build()
            ));

            // ── Returnal ────────────────────────────────────────────────────
            achievements.addAll(List.of(
                Achievement.builder().name("Deliverance").description("Completed the final cycle and saw the true ending of Atropos.").category("Returnal").badgeColor("#9932CC").xpReward(200).isSecret(true).build(),
                Achievement.builder().name("Ixion Slayer").description("Defeated Ixion, the Aerial Nemesis.").category("Returnal").badgeColor("#00D4FF").xpReward(100).isSecret(false).build(),
                Achievement.builder().name("Xenoglyph Scholar").description("Translated every Xenoglyph inscription found on Atropos.").category("Returnal").badgeColor("#708090").xpReward(80).isSecret(false).build(),
                Achievement.builder().name("Parasite Control").description("Had 3 Parasites equipped simultaneously.").category("Returnal").badgeColor("#228B22").xpReward(60).isSecret(false).build()
            ));

            // ── Ratchet & Clank: Rift Apart ──────────────────────────────────
            achievements.addAll(List.of(
                Achievement.builder().name("Through the Rift").description("Stopped Dr. Nefarious and healed the rifts between dimensions.").category("Ratchet & Clank: Rift Apart").badgeColor("#FF6B35").xpReward(200).isSecret(false).build(),
                Achievement.builder().name("Spybot Collector").description("Found all Spybots hidden across every planet.").category("Ratchet & Clank: Rift Apart").badgeColor("#4169E1").xpReward(80).isSecret(false).build(),
                Achievement.builder().name("Golden Wrench").description("Fully upgraded every weapon to its Omega version.").category("Ratchet & Clank: Rift Apart").badgeColor("#FFD700").xpReward(150).isSecret(false).build(),
                Achievement.builder().name("Fashion Icon").description("Purchased and equipped every suit in the game.").category("Ratchet & Clank: Rift Apart").badgeColor("#FF69B4").xpReward(80).isSecret(false).build()
            ));

            // ── Demon's Souls ────────────────────────────────────────────────
            achievements.addAll(List.of(
                Achievement.builder().name("True King of Boletaria").description("Defeated King Allant and freed Boletaria from the Deep Fog.").category("Demon's Souls").badgeColor("#4169E1").xpReward(200).isSecret(false).build(),
                Achievement.builder().name("Pure White Tendency").description("Achieved Pure White World Tendency in all five Archstones.").category("Demon's Souls").badgeColor("#F5F5F5").xpReward(150).isSecret(false).build(),
                Achievement.builder().name("All Weapons").description("Acquired every unique weapon available in the Kingdom of Boletaria.").category("Demon's Souls").badgeColor("#C8A951").xpReward(120).isSecret(false).build(),
                Achievement.builder().name("Dragon God Slayer").description("Defeated the massive Dragon God lurking in the Stonefang Mines.").category("Demon's Souls").badgeColor("#FF4500").xpReward(100).isSecret(false).build()
            ));

            // ── Bloodborne ──────────────────────────────────────────────────
            achievements.addAll(List.of(
                Achievement.builder().name("Yharnam Sunrise").description("Completed the game and watched the Yharnam Sunrise ending.").category("Bloodborne").badgeColor("#FF8C00").xpReward(200).isSecret(false).build(),
                Achievement.builder().name("Childhood's Beginning").description("Achieved the Childhood's Beginning ending — the true path.").category("Bloodborne").badgeColor("#9932CC").xpReward(200).isSecret(true).build(),
                Achievement.builder().name("Paleblood Hunt").description("Defeated every Great One and Kin of the Cosmos.").category("Bloodborne").badgeColor("#4B0082").xpReward(150).isSecret(false).build(),
                Achievement.builder().name("Master of Chalice").description("Completed every Chalice Dungeon including the Defiled Chalice.").category("Bloodborne").badgeColor("#8B0000").xpReward(120).isSecret(false).build()
            ));

            // ── Gran Turismo 7 ───────────────────────────────────────────────
            achievements.addAll(List.of(
                Achievement.builder().name("Circuit Experience Master").description("Completed every Circuit Experience with a Gold ranking.").category("Gran Turismo 7").badgeColor("#FFD700").xpReward(150).isSecret(false).build(),
                Achievement.builder().name("Legend Cars").description("Purchased every car from the Legend Car Dealership.").category("Gran Turismo 7").badgeColor("#C8A951").xpReward(100).isSecret(false).build(),
                Achievement.builder().name("Café Enthusiast").description("Completed all 39 Menu Books at the Gran Turismo Café.").category("Gran Turismo 7").badgeColor("#FF6B35").xpReward(120).isSecret(false).build(),
                Achievement.builder().name("Photo Mode Maestro").description("Took and shared 100 Scapes photos in Photo Travel mode.").category("Gran Turismo 7").badgeColor("#4169E1").xpReward(60).isSecret(false).build()
            ));

            // ── Halo Infinite ────────────────────────────────────────────────
            achievements.addAll(List.of(
                Achievement.builder().name("Harbinger Defeated").description("Defeated the Harbinger and ended the conflict on Zeta Halo.").category("Halo Infinite").badgeColor("#00D4FF").xpReward(200).isSecret(false).build(),
                Achievement.builder().name("Grappleshot Expert").description("Used the Grappleshot to traverse 5000m total distance.").category("Halo Infinite").badgeColor("#FF8C00").xpReward(80).isSecret(false).build(),
                Achievement.builder().name("Banished Boss Hunter").description("Defeated every named Banished boss on Zeta Halo.").category("Halo Infinite").badgeColor("#DC143C").xpReward(100).isSecret(false).build(),
                Achievement.builder().name("UNSC Arsenal").description("Collected and used every weapon type available in the game.").category("Halo Infinite").badgeColor("#4169E1").xpReward(80).isSecret(false).build()
            ));

            // ── Forza Horizon 5 ──────────────────────────────────────────────
            achievements.addAll(List.of(
                Achievement.builder().name("Horizon Festival Champion").description("Completed all Horizon Festival chapters and became the Champion.").category("Forza Horizon 5").badgeColor("#FFD700").xpReward(200).isSecret(false).build(),
                Achievement.builder().name("Barn Find Collector").description("Discovered and restored every Barn Find vehicle in Mexico.").category("Forza Horizon 5").badgeColor("#8B4513").xpReward(100).isSecret(false).build(),
                Achievement.builder().name("Accolades Master").description("Unlocked 500 Accolades from various in-game activities.").category("Forza Horizon 5").badgeColor("#228B22").xpReward(120).isSecret(false).build(),
                Achievement.builder().name("S2 999 Driver").description("Tuned a car to reach the maximum S2 999 Performance Index.").category("Forza Horizon 5").badgeColor("#DC143C").xpReward(80).isSecret(false).build()
            ));

            // ── Gears 5 ─────────────────────────────────────────────────────
            achievements.addAll(List.of(
                Achievement.builder().name("Beyond Redemption").description("Completed the campaign on Inconceivable difficulty.").category("Gears 5").badgeColor("#8B0000").xpReward(200).isSecret(false).build(),
                Achievement.builder().name("The Swarm Stops Here").description("Completed the full story campaign.").category("Gears 5").badgeColor("#228B22").xpReward(150).isSecret(false).build(),
                Achievement.builder().name("Component Collector").description("Found every Component collectible across all acts.").category("Gears 5").badgeColor("#4169E1").xpReward(80).isSecret(false).build(),
                Achievement.builder().name("Horde Master").description("Survived until Wave 50 in Horde mode.").category("Gears 5").badgeColor("#DC143C").xpReward(100).isSecret(false).build()
            ));

            // ── Sea of Thieves ───────────────────────────────────────────────
            achievements.addAll(List.of(
                Achievement.builder().name("Pirate Legend").description("Reached the maximum rank with all three Trading Companies.").category("Sea of Thieves").badgeColor("#FFD700").xpReward(200).isSecret(false).build(),
                Achievement.builder().name("Tall Tale Completionist").description("Completed every Tall Tale in the game.").category("Sea of Thieves").badgeColor("#4169E1").xpReward(150).isSecret(false).build(),
                Achievement.builder().name("Master Thief").description("Stole a chest directly from another crew's ship.").category("Sea of Thieves").badgeColor("#DC143C").xpReward(60).isSecret(false).build(),
                Achievement.builder().name("Ashen Dragon Slayer").description("Defeated the Ashen Dragon and earned its legendary treasures.").category("Sea of Thieves").badgeColor("#FF4500").xpReward(100).isSecret(false).build()
            ));

            // ── Starfield ────────────────────────────────────────────────────
            achievements.addAll(List.of(
                Achievement.builder().name("One Giant Leap").description("Finished the main story and discovered the truth about the Artifacts.").category("Starfield").badgeColor("#4169E1").xpReward(200).isSecret(false).build(),
                Achievement.builder().name("Constellation Explorer").description("Collected all 24 Artifacts for the Constellation organization.").category("Starfield").badgeColor("#C8A951").xpReward(150).isSecret(false).build(),
                Achievement.builder().name("Shopkeeper").description("Sold over 100,000 credits worth of items to various vendors.").category("Starfield").badgeColor("#228B22").xpReward(80).isSecret(false).build(),
                Achievement.builder().name("Master Pilot").description("Achieved the highest possible Piloting skill and defeated 50 ships.").category("Starfield").badgeColor("#FF8C00").xpReward(100).isSecret(false).build()
            ));

            achievementRepository.saveAll(achievements);
            log.info("Seeded {} in-game achievements.", achievements.size());
        };
    }
}
