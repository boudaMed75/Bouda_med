package bouda.med.company.dao;

import org.springframework.data.jpa.repository.JpaRepository;

import bouda.med.company.models.ProposalSection;

public interface ProposalSectionRepository extends JpaRepository<ProposalSection, Long> {
    // Custom query methods can be added here if needed
}