package com.jobportal.api.config;

import com.jobportal.api.entity.*;
import com.jobportal.api.repository.*;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UserRepository userRepo;
    private final CompanyRepository companyRepo;
    private final JobRepository jobRepo;
    private final ResumeRepository resumeRepo;
    private final ApplicationRepository appRepo;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepo.count() > 0) {
            log.info("Database already seeded. Skipping data initialization.");
            return;
        }
        log.info("Seeding default data...");

        String pwd = passwordEncoder.encode("password");

        // Admin
        User admin = userRepo.save(User.builder().email("admin@jobportal.com").password(pwd).role(Role.ROLE_ADMIN).build());

        // Employers
        User emp1 = userRepo.save(User.builder().email("employer1@company.com").password(pwd).role(Role.ROLE_EMPLOYER).build());
        User emp2 = userRepo.save(User.builder().email("employer2@company.com").password(pwd).role(Role.ROLE_EMPLOYER).build());

        // Companies
        Company epam = companyRepo.save(Company.builder().user(emp1).name("EPAM Systems")
                .description("Global software engineering and IT consulting leader")
                .website("https://epam.com").logoUrl(null).build());

        Company itpark = companyRepo.save(Company.builder().user(emp2).name("IT Park Uzbekistan")
                .description("Uzbekistan's leading technology park and innovation hub")
                .website("https://it-park.uz").logoUrl(null).build());

        // Seekers
        User s1 = userRepo.save(User.builder().email("seeker1@example.com").password(pwd).role(Role.ROLE_SEEKER).build());
        User s2 = userRepo.save(User.builder().email("seeker2@example.com").password(pwd).role(Role.ROLE_SEEKER).build());
        User s3 = userRepo.save(User.builder().email("seeker3@example.com").password(pwd).role(Role.ROLE_SEEKER).build());

        // Resumes
        Resume r1 = resumeRepo.save(Resume.builder().user(s1).firstName("Jasur").lastName("Toshmatov")
                .phone("+998901234567").skills("Java, Spring Boot, PostgreSQL, REST API")
                .experienceYears(2).summary("Passionate Java developer with 2 years of experience").build());

        Resume r2 = resumeRepo.save(Resume.builder().user(s2).firstName("Malika").lastName("Yusupova")
                .phone("+998907654321").skills("Vue.js, React, JavaScript, TypeScript, CSS")
                .experienceYears(3).summary("Creative frontend developer focused on beautiful UIs").build());

        Resume r3 = resumeRepo.save(Resume.builder().user(s3).firstName("Bobur").lastName("Rahimov")
                .phone("+998901111222").skills("Figma, Adobe XD, UI/UX Design, Prototyping")
                .experienceYears(4).summary("UX/UI designer with strong product design background").build());

        // Jobs
        Job j1 = jobRepo.save(Job.builder().company(epam).title("Junior Java Developer")
                .description("Join EPAM's dynamic team as a Junior Java Developer. You'll work on enterprise-grade applications using Spring Boot and microservices.").requirements("Java, Spring Boot, SQL, OOP")
                .location("Tashkent, Uzbekistan").jobType(JobType.REMOTE).salaryMin(500).salaryMax(800).active(true).build());

        Job j2 = jobRepo.save(Job.builder().company(itpark).title("Middle Vue.js Developer")
                .description("IT Park is looking for a Vue.js developer to build modern web platforms for government and enterprise clients.").requirements("Vue.js 3, Pinia, REST APIs, TailwindCSS")
                .location("Tashkent, Uzbekistan").jobType(JobType.ONSITE).salaryMin(1000).salaryMax(1500).active(true).build());

        Job j3 = jobRepo.save(Job.builder().company(epam).title("Senior Spring Boot Engineer")
                .description("Lead architectural decisions and mentor junior developers on our global team.").requirements("Spring Boot, Microservices, Kafka, Docker, AWS")
                .location("Remote").jobType(JobType.HYBRID).salaryMin(2500).salaryMax(4000).active(true).build());

        Job j4 = jobRepo.save(Job.builder().company(itpark).title("UI/UX Designer")
                .description("Design stunning user interfaces for mobile and web applications at IT Park.").requirements("Figma, Adobe XD, User Research, Prototyping")
                .location("Tashkent, Uzbekistan").jobType(JobType.REMOTE).salaryMin(800).salaryMax(1200).active(true).build());

        // Applications
        appRepo.save(JobApplication.builder().job(j1).resume(r1).status(ApplicationStatus.REVIEWING).build());
        appRepo.save(JobApplication.builder().job(j2).resume(r2).status(ApplicationStatus.INTERVIEW).build());
        appRepo.save(JobApplication.builder().job(j4).resume(r3).status(ApplicationStatus.PENDING).build());

        log.info("✅ Default data seeded successfully!");
        log.info("Admin: admin@jobportal.com / password");
        log.info("Employers: employer1@company.com, employer2@company.com / password");
        log.info("Seekers: seeker1@example.com, seeker2@example.com, seeker3@example.com / password");
    }
}
