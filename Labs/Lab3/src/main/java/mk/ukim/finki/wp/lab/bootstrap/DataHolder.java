package mk.ukim.finki.wp.lab.bootstrap;

import jakarta.annotation.PostConstruct;
import mk.ukim.finki.wp.lab.model.Instructor;
import mk.ukim.finki.wp.lab.model.Workshop;
import mk.ukim.finki.wp.lab.repository.InstructorRepository;
import mk.ukim.finki.wp.lab.repository.WorkshopRepository;
import org.springframework.stereotype.Component;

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
        // instructors first, because workshops reference them
        if (instructorRepository.count() == 0) {
            instructorRepository.save(new Instructor("markiplier", "moo", "markimoo@gmail.com", "Gaming"));
            instructorRepository.save(new Instructor("jacksepticeye", "jack", "jacksepticeye@gmail.com", "Videos"));
            instructorRepository.save(new Instructor("pewdiepie", "pewds", "pewds@gmail.com", "Vlogging"));
        }

        if (workshopRepository.count() == 0) {
            // load the saved instructors (they now have generated ids)
            Instructor i1 = instructorRepository.findAll().get(0);
            Instructor i2 = instructorRepository.findAll().get(1);
            Instructor i3 = instructorRepository.findAll().get(2);

            workshopRepository.save(new Workshop("workshop1", "category1", 100, 0, i1));
            workshopRepository.save(new Workshop("workshop2", "category2", 200, 20, i1));
            workshopRepository.save(new Workshop("workshop3", "category3", 300, 30, i1));
            workshopRepository.save(new Workshop("workshop4", "category4", 400, 40, i1));
            workshopRepository.save(new Workshop("workshop5", "category5", 500, 50, i1));
            workshopRepository.save(new Workshop("workshop6", "category6", 600, 60, i2));
            workshopRepository.save(new Workshop("workshop7", "category7", 700, 70, i2));
            workshopRepository.save(new Workshop("workshop8", "category8", 800, 80, i2));
            workshopRepository.save(new Workshop("workshop9", "category9", 900, 90, i2));
            workshopRepository.save(new Workshop("workshop10", "category10", 1000, 100, i3));
        }
    }
}