package com.rihem.clinic.service;

import com.rihem.clinic.model.Specialty;
import com.rihem.clinic.repository.SpecialtyRepository;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.util.List;

@Stateless                                          // (1)
public class SpecialtyService {

    @Inject                                         // (2)
    private SpecialtyRepository repository;

    public List<Specialty> getAll() {               // (3)
        return repository.findAll();
    }

    @Transactional                                  // (4)
    public Specialty create(String name) {
        if (name == null || name.isBlank()) {       // (5)
            throw new ValidationException("Name is required");
        }
        if (repository.existsByName(name.trim())) {
            throw new ValidationException("This specialty already exists");
        }
        Specialty s = new Specialty();
        s.setName(name.trim());
        repository.save(s);
        return s;
    }
}