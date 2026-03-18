package bouda.med.company.encadrantsServices.travauxPratiquesService;

import bouda.med.company.DTO.submission.GradeSubmissionDto;
import bouda.med.company.DTO.submission.SubmissionResDto;
import java.util.List;

public interface EncadrantTPSubmissionService {
    List<SubmissionResDto> getSubmissionsByTP(String tpId);

    SubmissionResDto gradeSubmission(String submissionId, GradeSubmissionDto gradeDto);
}
