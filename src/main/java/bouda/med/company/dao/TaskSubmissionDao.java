package bouda.med.company.dao;

import bouda.med.company.models.TaskSubmission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TaskSubmissionDao extends JpaRepository<TaskSubmission, String> {
    List<TaskSubmission> findByTacheId(String tacheId);
}
