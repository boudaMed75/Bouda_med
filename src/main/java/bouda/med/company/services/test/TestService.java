package bouda.med.company.services.test;

import bouda.med.company.models.ProposalSection;
import bouda.med.company.dao.ProposalSectionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class TestService {

    private final ProposalSectionRepository proposalSectionRepository;

    @Autowired
    public TestService(ProposalSectionRepository proposalSectionRepository) {
        this.proposalSectionRepository = proposalSectionRepository;
    }

    public Page<ProposalSection> getAllProposalSections(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return proposalSectionRepository.findAll(pageable);
    }
}