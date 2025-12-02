// package bouda.med.company.services.Projet;

// import java.time.LocalDateTime;
// import java.util.ArrayList;
// import java.util.List;
// import java.util.Optional;
// import java.util.stream.Collectors;

// import org.modelmapper.ModelMapper;
// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.data.domain.Page;
// import org.springframework.data.domain.PageRequest;
// import org.springframework.data.domain.Pageable;
// import org.springframework.data.jpa.domain.Specification;
// import org.springframework.stereotype.Service;
// import org.springframework.util.StringUtils;

// import bouda.med.company.DTO.projet.AjouterProjetDto;
// import bouda.med.company.DTO.projet.ProjectRequest;
// import bouda.med.company.DTO.projet.ProjectResDto;
// import bouda.med.company.dao.ProjetDao;
// import bouda.med.company.exception.EntityNotFoundException;
// import bouda.med.company.models.Projet;
// import bouda.med.company.user.User;
// import jakarta.persistence.criteria.Predicate;

// @Service
// public class ProjetImpl implements ProjetService {

//     @Autowired
//     private ProjetDao projetDao;

//     @Autowired
//     private ModelMapper modelMapper;

    

    
//     @Override
//     public List<ProjectResDto> getAll() {
//         return projetDao.findAll().stream().map(el -> this.convertToDto(el))
//                         .collect(Collectors.toList());
//     }

//     @Override
//     public void ajouter(AjouterProjetDto req, User user) {
//         Projet pro = modelMapper.map(req,Projet.class);
//         pro.setProjectID(this.generateProjectId());
//         pro.setChef(user);
//         projetDao.save(pro);
//     }


//     @Override
//     public Projet findById(String id) {
//         return projetDao.findById(id).orElseThrow(()->new EntityNotFoundException("Project Not Found"));
//     }

//     @Override
//     public String generateProjectId() {
//         Optional<Projet> lastIteams = projetDao.findTopByOrderByProjectIDDesc();
//         int newIdNumber = 1; 

//         if (lastIteams.isPresent()) {
//             String lastId = lastIteams.get().getProjectID();
//             String numberPart = lastId.substring(2); 
//             newIdNumber = Integer.parseInt(numberPart) + 1; // Incrémente
//         }

//         return String.format("PO%02d", newIdNumber); // Formate en "EN00"
//     }

//     @Override
//     public Projet findByChef(User user) {

//         return projetDao.findByChef(user).orElseThrow(()->new EntityNotFoundException("Project Not Found"));
        
//     }

//     @Override
//     public List<ProjectResDto> getByYears(int year) {
//         return projetDao.findProjectsByYear(year).stream().map(el -> modelMapper.map(el,ProjectResDto.class))
//                         .collect(Collectors.toList());
//     }

//     @Override
//     public Projet projetActuelle() {
//         LocalDateTime currentDate = LocalDateTime.now();
       
//         return projetDao.findCurrentProjects(currentDate).orElseThrow(()-> new EntityNotFoundException("Aucun Projet Trouve"));
//     }


//     public Page<ProjectResDto> findProjectsWithFilters(ProjectRequest req) {
//     // Validate page and size parameters
//     int page = req.getPage() != null ? Math.max(0, req.getPage()) : 0;
//     int size = req.getSize() != null ? Math.min(100, Math.max(1, req.getSize())) : 10;
    
//     Pageable pageable = PageRequest.of(page, size);
    
//     Specification<Projet> spec = (root, query, cb) -> {
//         List<Predicate> predicates = new ArrayList<>();
        
//         if (StringUtils.hasText(req.getProjectID())) {
//             predicates.add(cb.equal(root.get("projectID"), req.getProjectID()));
//         }
        
//         if (StringUtils.hasText(req.getName())) {
//             predicates.add(cb.like(cb.lower(root.get("name")), 
//                 "%" + req.getName().toLowerCase() + "%"));
//         }
        
//         if (StringUtils.hasText(req.getDescription())) {
//             predicates.add(cb.like(cb.lower(root.get("description")), 
//                 "%" + req.getDescription().toLowerCase() + "%"));
//         }
        
//         if (req.getStart_date() != null) {
//             predicates.add(cb.greaterThanOrEqualTo(root.get("start_date"), req.getStart_date()));
//         }
        
//         if (req.getEnd_date() != null) {
//             predicates.add(cb.lessThanOrEqualTo(root.get("end_date"), req.getEnd_date()));
//         }
        
//         if (req.getIs_active() != null) {
//             predicates.add(cb.equal(root.get("is_active"), req.getIs_active()));
//         }
        
//         if (req.getNote() != null) {
//             predicates.add(cb.equal(root.get("note"), req.getNote()));
//         }
        
//         if (StringUtils.hasText(req.getUserId())) {
//             predicates.add(cb.equal(root.get("chef").get("id"), req.getUserId()));
//         }
        
//         return cb.and(predicates.toArray(new Predicate[0]));
//     };
    
    
//     return projetDao.findAll(spec, pageable)
//             .map(this::convertToDto);
// }

// private ProjectResDto convertToDto(Projet projet) {
//     return ProjectResDto.builder()
//             .id(projet.getProjectID())
//             .name(projet.getName())
//             .description(projet.getDescription())
//             .start_date(projet.getStart_date())
//             .end_date(projet.getEnd_date())
//             .is_active(projet.is_active())
//             .chef(projet.getChef().getNom() + projet.getChef().getPrenom())
//             .build();
// }


// }
