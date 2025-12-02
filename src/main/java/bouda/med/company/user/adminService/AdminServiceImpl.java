// package bouda.med.company.user.adminService;

// import java.io.IOException;
// import java.util.List;
// import java.util.stream.Collectors;

// import org.modelmapper.ModelMapper;
// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.security.crypto.password.PasswordEncoder;
// import org.springframework.stereotype.Service;

// import bouda.med.company.DTO.SousModule.AjouterSousModuleDto;
// import bouda.med.company.DTO.SousModule.SousModulesResDto;
// import bouda.med.company.DTO.SousModule.SousModulesSimpleResDto;
// import bouda.med.company.DTO.chapitre.AjouterChapitreDto;
// import bouda.med.company.DTO.chapitre.ChapitreResSimpleDto;
// import bouda.med.company.DTO.modules.AjouterModuleDto;
// import bouda.med.company.DTO.modules.ModuleResSimple;
// import bouda.med.company.DTO.modules.ModulesSousModulesResDto;
// import bouda.med.company.DTO.projet.AjouterProjetDto;
// import bouda.med.company.DTO.projet.ProjectResDto;
// import bouda.med.company.DTO.tache.AjouterTacheDto;
// import bouda.med.company.DTO.utilisateur.AjouterReq;
// import bouda.med.company.DTO.utilisateur.AjouterReqV1;
// import bouda.med.company.DTO.utilisateur.UtilisateurRes;
// import bouda.med.company.dao.TachesDao;
// import bouda.med.company.models.Chapitre;
// import bouda.med.company.models.Modules;
// import bouda.med.company.models.Projet;
// import bouda.med.company.models.SousModules;

// import bouda.med.company.services.File.FileProfileService;
// import bouda.med.company.services.Modules.ModuleAdminSerImpl;
// import bouda.med.company.services.SousModule.SousModuleSerImpl;
// import bouda.med.company.shared.CodeGenerator;
// import bouda.med.company.user.User;
// import bouda.med.company.user.UserDao;
// import bouda.med.company.user.userService.UserServiceImpl;
// import jakarta.validation.Valid;

// @Service
// public class AdminServiceImpl implements AdminService{

//     @Autowired
//     private UserServiceImpl userService;

   

//     @Autowired
//     private ModuleAdminSerImpl moduleAdminSerImpl;

//     @Autowired
//     private SousModuleSerImpl sousModuleSerImpl;

//     // @Autowired
//     // private ChapitreSerImpl chapitreSerImpl;

   

//     @Autowired
//     private FileProfileService profileSer;

//     @Autowired
//     private CodeGenerator codeGenerator;

//     @Autowired
//     private ModelMapper modelMapper;

//     @Autowired
//     private PasswordEncoder passwordEncoder;

//     @Autowired
//     private UserDao userDao;

    
//     // @Override
//     // public void ajouter_module(AjouterModuleDto req) {

//     //     // moduleAdminSerImpl.ajouter(req,projetImpl.findById(req.getId_pro()), userService.findById(req.getId_user()));
        
//     // }

//     // @Override
//     // public void ajouter_sous_module(AjouterSousModuleDto req) {

//     //     Modules module = moduleAdminSerImpl.findById(req.getModule_id());

//     //     sousModuleSerImpl.ajouter(req, module);

//     // }

//     // @Override
//     // public void ajouter_chapitre(AjouterChapitreDto req) {
//     //     SousModules sousModule = sousModuleSerImpl.findById(req.getId_sous_mo());
//     //     chapitreSerImpl.ajouter(req, sousModule);
//     // }

//     // @Override
//     // public void ajouter_tache(AjouterTacheDto req) {
//     //     Chapitre chapitre = chapitreSerImpl.findById(req.getId_chapitre());

//     //     tacheSerImpl.ajouter(req, chapitre);
//     // }

//    @Override
// public void ajouter_encadrant(@Valid AjouterReq req) throws IllegalStateException, IOException {
//     // 1. Check if email already exists
  
//     // 2. Generate a unique code
//     String code_en = codeGenerator.generateCodeUnique(8);

//     // 3. Sanitize and create a safe filename
//     String sanitizedEmail = req.getEmail().replaceAll("[^a-zA-Z0-9.-]", "_");
//     String file_name = sanitizedEmail + "_" + code_en;

//     // 4. Save profile image (handle potential IOException)
//     try {
//         profileSer.saveFile(req.getImgs(), file_name);
//     } catch (IOException e) {
//         throw new IOException("Failed to save profile image", e);
//     }

//     // 5. Map and save user
//     User user = modelMapper.map(req, User.class);
//     user.setProfil_img(file_name);
//     user.setPassWord(passwordEncoder.encode(req.getPassWord()));
    
//     // 6. Assign ENCADRANT role (adjust based on your Role enum)
//     user.setRole(req.getRole()); // Or your equivalent role system

//     userDao.save(user);
// }



    
//     @Override
//     public List<UtilisateurRes> getAllUser() {
//         return userService.getAllUser();

//     }

//     // @Override
//     // public List<ProjectResDto> getAllProject() {
//     //     return projetImpl.getAll();
//     // }

//     // @Override
//     // public List<ProjectResDto> getProjectByYears(int years) {
//     //     return projetImpl.getByYears(years);
//     // }

//     // // SousModules

//     // @Override
//     // public void ajouter_module(AjouterModuleDto req) {
//     //    moduleAdminSerImpl.ajouter(req, projetImpl.findById(req.getPro()),userService.findById(req.getUser()));
//     // }

//     @Override
//     public Modules findById(String id) {
//        Modules module =  moduleAdminSerImpl.findById(id);

//        return module;
//     }

//     @Override
//     public List<ModuleResSimple> findByUser(String user_id) {
//         return moduleAdminSerImpl.findByUser(userService.findById(user_id)).stream().map(el -> modelMapper.map(el,ModuleResSimple.class))
//         .collect(Collectors.toList());
//     }

   
//     @Override
//     public void ajouter_sous_module(AjouterSousModuleDto req) {
//         sousModuleSerImpl.ajouter(req, moduleAdminSerImpl.findById(req.getModule()));
//     }

//     @Override
//     public SousModulesSimpleResDto getSousModuleById(String id) {
//         SousModules sousodule = sousModuleSerImpl.findById(id);

//         return modelMapper.map(sousodule,SousModulesSimpleResDto.class);
//     }
        

//     @Override
//     public List<SousModulesResDto> getSousModulesByModule(String id) {
//         List<SousModules> sousModules = sousModuleSerImpl.findByModule(moduleAdminSerImpl.findById(id));

       
//         return sousModuleSerImpl.findByModule(moduleAdminSerImpl.findById(id)).stream().map(el -> modelMapper.map(el,SousModulesResDto.class))
//         .collect(Collectors.toList());
//     }

//     @Override
//     public List<SousModules> getSousModuleByModule(String id) {
//         return sousModuleSerImpl.findByModule(moduleAdminSerImpl.findById(id));
//     }



//    s

//     @Override
//     public void ajouter_encadrant_v1(AjouterReqV1 req) {
//        userService.ajouter_v1(req);
//     }

//     @Override
//     public void ajouter_tache(AjouterTacheDto req) {
//         // TODO Auto-generated method stub
//         throw new UnsupportedOperationException("Unimplemented method 'ajouter_tache'");
//     }

//     @Override
//     public void ajouter_module(AjouterModuleDto req) {
//         // TODO Auto-generated method stub
//         throw new UnsupportedOperationException("Unimplemented method 'ajouter_module'");
//     }

//     @Override
//     public List<ProjectResDto> getAllProject() {
//         // TODO Auto-generated method stub
//         throw new UnsupportedOperationException("Unimplemented method 'getAllProject'");
//     }

//     @Override
//     public List<ProjectResDto> getProjectByYears(int years) {
//         // TODO Auto-generated method stub
//         throw new UnsupportedOperationException("Unimplemented method 'getProjectByYears'");
//     }




//     @Override
//     public void ajouter(AjouterProjetDto req) {
//         // TODO Auto-generated method stub
//         throw new UnsupportedOperationException("Unimplemented method 'ajouter'");
//     }




//     @Override
//     public List<ModuleResSimple> findByProject(String pro_id) {
//         // TODO Auto-generated method stub
//         throw new UnsupportedOperationException("Unimplemented method 'findByProject'");
//     }




//     @Override
//     public ProjectResDto getProjetById(String id) {
//         // TODO Auto-generated method stub
//         throw new UnsupportedOperationException("Unimplemented method 'getProjetById'");
//     }

//     // @Override
//     // public void ajouter_tache(AjouterTacheDto req) {
//     //     tacheSerImpl.ajouter(req, chapitreSerImpl.findById(req.getChapitre()));
//     // }

    
    
// }
