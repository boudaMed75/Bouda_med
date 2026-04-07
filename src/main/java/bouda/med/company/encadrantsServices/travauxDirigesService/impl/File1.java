package bouda.med.company.encadrantsServices.travauxDirigesService.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import bouda.med.company.DTO.submission.GradeSubmissionDto;
import bouda.med.company.DTO.submission.SubmissionResDto;
import bouda.med.company.encadrantsServices.travauxDirigesService.EncadrantTDSubmissionService;

@Service
public class File1 implements EncadrantTDSubmissionService {

    @Override
    public List<SubmissionResDto> getSubmissionsByTD(String tdId) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getSubmissionsByTD'");
    }

    @Override
    public SubmissionResDto gradeSubmission(String submissionId, GradeSubmissionDto gradeDto) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'gradeSubmission'");
    }

}
