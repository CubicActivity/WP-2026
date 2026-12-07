package mk.ukim.finki.wp.lab.model;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data // getters & setters
@AllArgsConstructor // constructors
public class Workshop {
    private static long idCounter = 1;

    private Long id;
    String title;
    String category;
    double price;
    int capacity;
    private Instructor instructor;

    public Workshop(String title, String category, double price, int capacity, Instructor instructor) {
        this.id = idCounter++;
        this.title = title;
        this.category = category;
        this.price = price;
        this.capacity = capacity;
        this.instructor = instructor;
    }
}