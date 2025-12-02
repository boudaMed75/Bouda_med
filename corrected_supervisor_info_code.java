// // PROBLEMATIC CODE (ORIGINAL):
// List<SupervisorInfo> supervisorInfo = renion.getParticipants().stream()
//         .map(participant -> SupervisorInfo.builder()
//                 .id(participant.getUser().getId())
//                 .nom(participant.getUser().getNom())
//                 .prenom(participant.getUser().getPrenom())
//                 .email(participant.getUser().getEmail())
//                 .role(participant.getRole())
//                 .moduleCount(participant.getModules().size())
//                 .build())
//         .orElseThrow(() -> new RuntimeException("Cannot get information for a LANCEMENT_PROJET renion"));

// // CORRECTED CODE:
// List<SupervisorInfo> supervisorInfo = renion.getParticipants().stream()
//         .map(participant -> SupervisorInfo.builder()
//                 .id(participant.getUser().getId())
//                 .nom(participant.getUser().getNom())
//                 .prenom(participant.getUser().getPrenom())
//                 .email(participant.getUser().getEmail())
//                 .role(participant.getRoleParticipant() != null ? participant.getRoleParticipant().name() : "UNKNOWN")
//                 .moduleCount(participant.getUser().getModules() != null ? participant.getUser().getModules().size() : 0)
//                 .build())
//         .collect(Collectors.toList());

// // Check if the list is empty and throw exception if needed
// if (supervisorInfo.isEmpty()) {
//     throw new RuntimeException("Cannot get information for a LANCEMENT_PROJET renion");
// }

// // ALTERNATIVE APPROACH - More robust with null checks:
// List<SupervisorInfo> supervisorInfo = renion.getParticipants() != null 
//     ? renion.getParticipants().stream()
//         .filter(participant -> participant.getUser() != null) // Filter out null users
//         .map(participant -> SupervisorInfo.builder()
//                 .id(participant.getUser().getId())
//                 .nom(participant.getUser().getNom())
//                 .prenom(participant.getUser().getPrenom())
//                 .email(participant.getUser().getEmail())
//                 .role(participant.getRoleParticipant() != null ? participant.getRoleParticipant().name() : "UNKNOWN")
//                 .moduleCount(participant.getUser().getModules() != null ? participant.getUser().getModules().size() : 0)
//                 .build())
//         .collect(Collectors.toList())
//     : new ArrayList<>();

// if (supervisorInfo.isEmpty()) {
//     throw new RuntimeException("Cannot get supervisor information for LANCEMENT_PROJET reunion");
// }