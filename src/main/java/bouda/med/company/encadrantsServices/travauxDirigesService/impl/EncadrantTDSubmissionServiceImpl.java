package bouda.med.company.encadrantsServices.travauxDirigesService.impl;

import bouda.med.company.DTO.submission.GradeSubmissionDto;
import bouda.med.company.DTO.submission.SubmissionResDto;
import bouda.med.company.dao.TDSubmissionDao;
import bouda.med.company.encadrantsServices.travauxDirigesService.EncadrantTDSubmissionService;
import bouda.med.company.models.TDSubmission;
import bouda.med.company.models.TravauxDiriges;
import bouda.med.company.models.access.ProjectAccessChecker;
import bouda.med.company.models.SousModules;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EncadrantTDSubmissionServiceImpl implements EncadrantTDSubmissionService {

    private final TDSubmissionDao tdSubmissionDao;
    private final bouda.med.company.dao.TravauxDirigesDao travauxDirigesDao;
    private final ProjectAccessChecker accessChecker;

    @Override
    public List<SubmissionResDto> getSubmissionsByTD(String tdId) {
        TravauxDiriges td = travauxDirigesDao.findById(tdId)
                .orElseThrow(() -> new EntityNotFoundException("TravauxDiriges not found with id: " + tdId));

        if (td.getSousModules() != null) {
            accessChecker.verifyAccessToEntity(td.getSousModules().getId(), SousModules.class);
        }

        return tdSubmissionDao.findByTravauxDirigesId(tdId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public SubmissionResDto gradeSubmission(String submissionId, GradeSubmissionDto gradeDto) {
        TDSubmission submission = tdSubmissionDao.findById(submissionId)
                .orElseThrow(() -> new EntityNotFoundException("Submission not found with id: " + submissionId));

        // Security Check: Ensure Encadrant has access to the TD of this submission
        if (submission.getTravauxDiriges() != null && submission.getTravauxDiriges().getSousModules() != null) {
            accessChecker.verifyAccessToEntity(submission.getTravauxDiriges().getSousModules().getId(),
                    SousModules.class);
        }

        submission.setNote(gradeDto.getNote());
        TDSubmission saved = tdSubmissionDao.save(submission);

        return mapToDto(saved);
    }

    private SubmissionResDto mapToDto(TDSubmission submission) {
        String studentName = "Unknown";
        if (submission.getUser() != null) {
            studentName = submission.getUser().getPrenom() + " " + submission.getUser().getNom();
        }

        return SubmissionResDto.builder()
                .id(submission.getId())
                .studentId(submission.getUser() != null ? submission.getUser().getId() : null)
                .studentName(studentName)
                .dateSoumission(submission.getDateSoumission())
                .renduFileUrl(submission.getRenduFileUrl())
                .note(submission.getNote())
                .build();
    }
}
