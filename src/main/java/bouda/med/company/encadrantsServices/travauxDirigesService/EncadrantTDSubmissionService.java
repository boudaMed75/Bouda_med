package bouda.med.company.encadrantsServices.travauxDirigesService;

import bouda.med.company.DTO.submission.GradeSubmissionDto;
import bouda.med.company.DTO.submission.SubmissionResDto;
import java.util.List;

public interface EncadrantTDSubmissionService {
    List<SubmissionResDto> getSubmissionsByTD(String tdId);

    SubmissionResDto gradeSubmission(String submissionId, GradeSubmissionDto gradeDto);
}
