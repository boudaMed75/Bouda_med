package bouda.med.company.dao;

import bouda.med.company.models.TDSubmission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TDSubmissionDao extends JpaRepository<TDSubmission, String> {
    List<TDSubmission> findByTravauxDirigesId(String tdId);

    List<TDSubmission> findByUserId(String userId);
}
