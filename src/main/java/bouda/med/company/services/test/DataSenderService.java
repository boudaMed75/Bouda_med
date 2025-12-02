package bouda.med.company.services.test;




import bouda.med.company.models.ProposalSection;
import bouda.med.company.dao.ProposalSectionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Service
public class DataSenderService {

    private final ProposalSectionRepository proposalSectionRepository;

    @Autowired
    public DataSenderService(ProposalSectionRepository proposalSectionRepository) {
        this.proposalSectionRepository = proposalSectionRepository;
    }

    @Transactional
    public void add200TestElements() {
        List<ProposalSection> proposalSections = new ArrayList<>();
        Random random = new Random();

        String[] statuses = {"Done", "In Progress", "Not Started"};
        String[] reviewers = {"Eddie Lake", "Jamik Tashpulatov", "Emily Whalen", "Assign reviewer"};

        for (int i = 1; i <= 200; i++) {
            ProposalSection section = new ProposalSection();
            section.setHeader("Section " + i);
            section.setType("Type " + (i % 5 + 1));
            section.setStatus(statuses[random.nextInt(statuses.length)]);
            section.setTarget(String.valueOf(random.nextInt(20) + 1));
            section.setLimit(String.valueOf(random.nextInt(30) + 10));
            section.setReviewer(reviewers[random.nextInt(reviewers.length)]);

            proposalSections.add(section);
        }

        proposalSectionRepository.saveAll(proposalSections);
    }
}