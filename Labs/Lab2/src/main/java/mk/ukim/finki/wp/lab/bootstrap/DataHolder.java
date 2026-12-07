package mk.ukim.finki.wp.lab.bootstrap;

import jakarta.annotation.PostConstruct;
import mk.ukim.finki.wp.lab.model.Instructor;
import mk.ukim.finki.wp.lab.model.Registration;
import mk.ukim.finki.wp.lab.model.Workshop;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class DataHolder {
    public static List<Workshop> workshops = null;
    public static List<Registration> registrations = null;
    public static List<Instructor> instructors = null;

    @PostConstruct
    public void init(){
        workshops = new ArrayList<>();
        registrations = new ArrayList<>();
        instructors = new ArrayList<>();

        Instructor i1 = new Instructor(1L, "markiplier", "moo", "markimoo@gmail.com", "Gaming");
        Instructor i2 = new Instructor(2L, "jacksepticeye", "jack", "jacksepticeye@gmail.com", "Videos");
        Instructor i3 = new Instructor(3L, "pewdiepie", "pewds", "pewds@gmail.com", "Vlogging");
        instructors.add(i1);
        instructors.add(i2);
        instructors.add(i3);


        workshops.add(new Workshop("workshop1", "category1", 100, 0, i1));
        workshops.add(new Workshop("workshop2", "category2", 200, 20, i1));
        workshops.add(new Workshop("workshop3", "category3", 300, 30, i1));
        workshops.add(new Workshop("workshop4", "category4", 400, 40, i1));
        workshops.add(new Workshop("workshop5", "category5", 500, 50, i1));
        workshops.add(new Workshop("workshop6", "category6", 600, 60, i2));
        workshops.add(new Workshop("workshop7", "category7", 700, 70, i2));
        workshops.add(new Workshop("workshop8", "category8", 800, 80, i2));
        workshops.add(new Workshop("workshop9", "category9", 900, 90, i2));
        workshops.add(new Workshop("workshop10", "category10", 1000, 100, i3));

    }
}
