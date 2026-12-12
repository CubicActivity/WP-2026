package mk.ukim.finki.wp.lab.service.impl;

import mk.ukim.finki.wp.lab.model.Instructor;
import mk.ukim.finki.wp.lab.model.Workshop;
import mk.ukim.finki.wp.lab.repository.WorkshopRepository;
import mk.ukim.finki.wp.lab.service.WorkshopService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class WorkshopServiceImpl implements WorkshopService {

    private final WorkshopRepository workshopRepository;

    public WorkshopServiceImpl(WorkshopRepository workshopRepository) {
        this.workshopRepository = workshopRepository;
    }

    @Override
    public List<Workshop> listWorkshops() {
        return workshopRepository.findAll();
    }

    @Override
    public Workshop getWorkshopById(Long id) {
        return workshopRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Workshop with id " + id + " not found"));
    }

    @Override
    public void addWorkshop(String title, String category, Double price, Integer capacity, Instructor instructor) {
        Workshop workshop = new Workshop();
        workshop.setTitle(title);
        workshop.setCategory(category);
        workshop.setPrice(price);
        workshop.setCapacity(capacity);
        workshop.setInstructor(instructor);
        workshopRepository.save(workshop);
    }

    @Override
    public void editWorkshop(Long id, String title, String category, Double price, Integer capacity, Instructor instructor) {
        Workshop workshop = workshopRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Workshop with id " + id + " not found"));

        workshop.setTitle(title);
        workshop.setCategory(category);
        workshop.setPrice(price);
        workshop.setCapacity(capacity);
        workshop.setInstructor(instructor);

        workshopRepository.save(workshop);
    }

    @Override
    public void deleteWorkshop(Long id) {
        workshopRepository.deleteById(id);
    }

    @Override
    public boolean canEdit(Long workshopId, String username, boolean isAdmin) {
        if (isAdmin) {
            return true;
        }

        Optional<Workshop> workshopOpt = workshopRepository.findById(workshopId);
        if (workshopOpt.isEmpty()) {
            return false;
        }

        Workshop workshop = workshopOpt.get();
        // Ensure instructor and username are not null to prevent NPE
        if (workshop.getInstructor() == null || workshop.getInstructor().getUsername() == null) {
            return false;
        }

        return workshop.getInstructor().getUsername().equals(username);
    }

    @Override
    public List<Workshop> search(String text, Double maxPrice) {
        List<Workshop> all = workshopRepository.findAll();

        return all.stream()
                .filter(w -> {
                    boolean matchesText = true;
                    if (text != null && !text.isBlank()) {
                        String lowerText = text.toLowerCase();
                        boolean titleMatch = w.getTitle() != null &&
                                w.getTitle().toLowerCase().contains(lowerText);
                        boolean categoryMatch = w.getCategory() != null &&
                                w.getCategory().toLowerCase().contains(lowerText);
                        matchesText = titleMatch || categoryMatch;
                    }

                    boolean matchesPrice = true;
                    if (maxPrice != null) {
                        matchesPrice = w.getPrice() <= maxPrice;
                    }

                    return matchesText && matchesPrice;
                })
                .collect(Collectors.toList());
    }
}