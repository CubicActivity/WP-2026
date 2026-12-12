package mk.ukim.finki.wp.lab.service;

import mk.ukim.finki.wp.lab.model.Instructor;
import mk.ukim.finki.wp.lab.model.Workshop;
import java.util.List;

public interface WorkshopService {
    // List all workshops (for public page)
    List<Workshop> listWorkshops();

    // Get single workshop by ID
    Workshop getWorkshopById(Long id);

    // Add new workshop
    void addWorkshop(String title, String category, Double price, Integer capacity, Instructor instructor);
    // Edit existing workshop
    void editWorkshop(Long id, String title, String category, Double price, Integer capacity, Instructor instructor);
    // Delete workshop
    void deleteWorkshop(Long id);

    // Lab 4: Security check for ownership
    boolean canEdit(Long workshopId, String username, boolean isAdmin);

    // Optional: Keep search if you still need it
    List<Workshop> search(String text, Double maxPrice);
}