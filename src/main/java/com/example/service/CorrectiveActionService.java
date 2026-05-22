package com.example.service;

import com.example.model.CorrectiveAction;
import com.example.model.SupplierNonConformanceReport;
import com.example.repository.CorrectiveActionRepository;
import com.example.repository.NCRRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class CorrectiveActionService {

    private final CorrectiveActionRepository correctiveActionRepository;
    private final NCRRepository ncrRepository;

    public CorrectiveActionService(CorrectiveActionRepository correctiveActionRepository,
                                   NCRRepository ncrRepository) {
        this.correctiveActionRepository = correctiveActionRepository;
        this.ncrRepository = ncrRepository;
    }

    public CorrectiveAction save(CorrectiveAction action) {
        return correctiveActionRepository.save(action);
    }

    public List<CorrectiveAction> findAll() {
        return correctiveActionRepository.findAll();
    }

    public Optional<CorrectiveAction> findById(Long id) {
        return correctiveActionRepository.findById(id);
    }

    public List<CorrectiveAction> findByReport(Long reportId) {
        return ncrRepository.findById(reportId)
                .map(correctiveActionRepository::findByReport)
                .orElse(List.of());
    }
}
