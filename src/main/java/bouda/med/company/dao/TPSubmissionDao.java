package bouda.med.company.dao;

import bouda.med.company.models.TPSubmission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TPSubmissionDao extends JpaRepository<TPSubmission, String> {
    List<TPSubmission> findByTravauxPratiquesId(String tpId);

    List<TPSubmission> findByUserId(String userId);
}
