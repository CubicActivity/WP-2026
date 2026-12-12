package mk.ukim.finki.wp.lab.bootstrap;

import jakarta.annotation.PostConstruct;
import mk.ukim.finki.wp.lab.model.Instructor;
import mk.ukim.finki.wp.lab.model.Workshop;
import mk.ukim.finki.wp.lab.repository.InstructorRepository;
import mk.ukim.finki.wp.lab.repository.WorkshopRepository;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DataHolder {

    private final InstructorRepository instructorRepository;
    private final WorkshopRepository workshopRepository;

    public DataHolder(InstructorRepository instructorRepository, WorkshopRepository workshopRepository) {
        this.instructorRepository = instructorRepository;
        this.workshopRepository = workshopRepository;
    }

    @PostConstruct
    public void init() {
        // Initialize Instructors only if the table is empty
        if (instructorRepository.count() == 0) {
            Instructor i1 = new Instructor();
            i1.setName("Markiplier");
            i1.setSurname("Moo");
            i1.setUsername("markiplier.moo"); // Must match WebSecurityConfig

            Instructor i2 = new Instructor();
            i2.setName("Jacksepticeye");
            i2.setSurname("Jack");
            i2.setUsername("jacksepticeye.jack"); // Must match WebSecurityConfig

            Instructor i3 = new Instructor();
            i3.setName("Pewdiepie");
            i3.setSurname("Pewds");
            i3.setUsername("pewdiepie.pewds"); // Must match WebSecurityConfig

            instructorRepository.saveAll(List.of(i1, i2, i3));
        }

        // Initialize Workshops only if the table is empty
        if (workshopRepository.count() == 0) {
            List<Instructor> instructors = instructorRepository.findAll();

            // Ensure we have instructors before creating workshops
            if (instructors.size() >= 3) {
                Instructor i1 = instructors.get(0);
                Instructor i2 = instructors.get(1);
                Instructor i3 = instructors.get(2);

                workshopRepository.save(new Workshop("Gaming 101", "Gaming", 100, 50, i1));
                workshopRepository.save(new Workshop("Video Editing", "Videos", 200, 40, i1));
                workshopRepository.save(new Workshop("Vlogging Basics", "Vlogging", 300, 30, i2));
                workshopRepository.save(new Workshop("Advanced Streaming", "Gaming", 400, 20, i2));
                workshopRepository.save(new Workshop("Content Creation", "General", 500, 60, i3));
            }
        }
    }
}