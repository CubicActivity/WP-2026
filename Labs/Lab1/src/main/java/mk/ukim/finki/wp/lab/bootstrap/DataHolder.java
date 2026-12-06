package mk.ukim.finki.wp.lab.bootstrap;

import jakarta.annotation.PostConstruct;
import mk.ukim.finki.wp.lab.model.Registration;
import mk.ukim.finki.wp.lab.model.Workshop;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class DataHolder {
    public static List<Workshop> workshops = null;
    public static List<Registration> registrations = null;

    @PostConstruct
    public void init(){
        workshops = new ArrayList<>();
        registrations = new ArrayList<>();

        workshops.add(new Workshop("workshop1", "category1", 100, 0));
        workshops.add(new Workshop("workshop2", "category2", 200, 20));
        workshops.add(new Workshop("workshop3", "category3", 300, 30));
        workshops.add(new Workshop("workshop4", "category4", 400, 40));
        workshops.add(new Workshop("workshop5", "category5", 500, 50));
        workshops.add(new Workshop("workshop6", "category6", 600, 60));
        workshops.add(new Workshop("workshop7", "category7", 700, 70));
        workshops.add(new Workshop("workshop8", "category8", 800, 80));
        workshops.add(new Workshop("workshop9", "category9", 900, 90));
        workshops.add(new Workshop("workshop10", "category10", 1000, 100));

    }
}
