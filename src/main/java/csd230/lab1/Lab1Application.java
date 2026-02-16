package csd230.lab1;

import com.github.javafaker.Commerce;
import com.github.javafaker.Faker;
import csd230.lab1.entities.*;
import csd230.lab1.repositories.*;
import jakarta.transaction.Transactional;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.security.crypto.password.PasswordEncoder;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.time.LocalDate;

@SpringBootApplication

public class Lab1Application implements CommandLineRunner {

    private final BookEntityRepository bookEntityRepository;
    private final MagazineRepository magazineRepository;
    private final DiscMagRepository discMagRepository;
    private final TicketRepository ticketRepository;
    private final SmartphoneRepository smartphoneRepository;
    private final LaptopRepository laptopRepository;

    private final UserEntityRepository userRepo;
    private final PasswordEncoder passwordEncoder;

    public Lab1Application(
            BookEntityRepository bookEntityRepository,
            MagazineRepository magazineRepository,
            DiscMagRepository discMagRepository,
            TicketRepository ticketRepository,
            SmartphoneRepository smartphoneRepository,
            LaptopRepository laptopRepository,
            UserEntityRepository userRepo,
            PasswordEncoder passwordEncoder
    ) {
        this.bookEntityRepository = bookEntityRepository;
        this.magazineRepository = magazineRepository;
        this.discMagRepository = discMagRepository;
        this.ticketRepository = ticketRepository;
        this.smartphoneRepository = smartphoneRepository;
        this.laptopRepository = laptopRepository;
        this.userRepo = userRepo;
        this.passwordEncoder = passwordEncoder;
    }

    public static void main(String[] args) {
        SpringApplication.run(Lab1Application.class, args);
    }

    @Override
    @Transactional
    public void run(String... args) {

        if (bookEntityRepository.count() == 0) {
            Faker faker = new Faker();
            Commerce cm = faker.commerce();

            BookEntity b1 = new BookEntity(
                    faker.book().title(),
                    faker.lorem().sentence(6),
                    Double.parseDouble(cm.price()),
                    faker.book().author(),
                    faker.code().isbn13()
            );

            BookEntity b2 = new BookEntity(
                    faker.book().title(),
                    faker.lorem().sentence(6),
                    Double.parseDouble(cm.price()),
                    faker.book().author(),
                    faker.code().isbn13()
            );

            MagazineEntity m1 = new MagazineEntity(
                    "Tech Monthly",
                    faker.lorem().sentence(6),
                    Double.parseDouble(cm.price()),
                    100,
                    "TechPress"
            );

            DiscMagEntity d1 = new DiscMagEntity(
                    "Music Disc Mag",
                    faker.lorem().sentence(6),
                    Double.parseDouble(cm.price()),
                    45,
                    "DiscPublisher",
                    "CD"
            );

            TicketEntity t1 = new TicketEntity(
                    "Event Ticket",
                    faker.lorem().sentence(6),
                    Double.parseDouble(cm.price()),
                    "Concert Slayer",
                    LocalDate.now().plusDays(57)
            );

            SmartphoneEntity s1 = new SmartphoneEntity(
                    cm.productName(),
                    faker.lorem().sentence(6),
                    Double.parseDouble(cm.price()),
                    faker.company().name(),
                    faker.number().numberBetween(6, 36),
                    faker.number().numberBetween(64, 512),
                    faker.bool().bool()
            );

            LaptopEntity l1 = new LaptopEntity(
                    cm.productName(),
                    faker.lorem().sentence(6),
                    Double.parseDouble(cm.price()),
                    faker.company().name(),
                    faker.number().numberBetween(6, 36),
                    faker.number().numberBetween(8, 64),
                    "Intel i7"
            );

            bookEntityRepository.save(b1);
            bookEntityRepository.save(b2);
            magazineRepository.save(m1);
            discMagRepository.save(d1);
            ticketRepository.save(t1);
            smartphoneRepository.save(s1);
            laptopRepository.save(l1);

            System.out.println("Seeded default products.");
        } else {
            System.out.println("Products already exist, skipping seed.");
        }

        if (userRepo.findByUsername("admin") == null) {
            UserEntity admin = new UserEntity();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("admin"));
            admin.setRole("ADMIN");
            userRepo.save(admin);
        }

        if (userRepo.findByUsername("user") == null) {
            UserEntity user = new UserEntity();
            user.setUsername("user");
            user.setPassword(passwordEncoder.encode("user"));
            user.setRole("USER");
            userRepo.save(user);
        }

        System.out.println("Default users ready: admin/admin and user/user");
    }
}
