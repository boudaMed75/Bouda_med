package bouda.med.company.encadrantsServices.travauxPratiquesService.impl;

import bouda.med.company.DTO.submission.GradeSubmissionDto;
import bouda.med.company.DTO.submission.SubmissionResDto;
import bouda.med.company.dao.TPSubmissionDao;
import bouda.med.company.encadrantsServices.travauxPratiquesService.EncadrantTPSubmissionService;
import bouda.med.company.models.TPSubmission;
import bouda.med.company.models.TravauxPratiques;
import bouda.med.company.models.access.ProjectAccessChecker;
import bouda.med.company.models.SousModules;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EncadrantTPSubmissionServiceImpl implements EncadrantTPSubmissionService {

    private final TPSubmissionDao tpSubmissionDao;
    private final bouda.med.company.dao.TravauxPratiquesDao travauxPratiquesDao;
    private final ProjectAccessChecker accessChecker;

    @Override
    public List<SubmissionResDto> getSubmissionsByTP(String tpId) {
        TravauxPratiques tp = travauxPratiquesDao.findById(tpId)
                .orElseThrow(() -> new EntityNotFoundException("TravauxPratiques not found with id: " + tpId));

        if (tp.getSousModules() != null) {
            accessChecker.verifyAccessToEntity(tp.getSousModules().getId(), SousModules.class);
        }

        return tpSubmissionDao.findByTravauxPratiquesId(tpId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public SubmissionResDto gradeSubmission(String submissionId, GradeSubmissionDto gradeDto) {
        TPSubmission submission = tpSubmissionDao.findById(submissionId)
                .orElseThrow(() -> new EntityNotFoundException("Submission not found with id: " + submissionId));

        // Security Check: Ensure Encadrant has access to the TP of this submission
        if (submission.getTravauxPratiques() != null && submission.getTravauxPratiques().getSousModules() != null) {
            accessChecker.verifyAccessToEntity(submission.getTravauxPratiques().getSousModules().getId(),
                    SousModules.class);
        }

        submission.setNote(gradeDto.getNote());
        TPSubmission saved = tpSubmissionDao.save(submission);

        return mapToDto(saved);
    }

    private SubmissionResDto mapToDto(TPSubmission submission) {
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
