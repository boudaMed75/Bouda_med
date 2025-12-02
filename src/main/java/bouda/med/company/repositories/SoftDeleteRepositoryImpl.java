// package bouda.med.company.repositories;





// import jakarta.persistence.EntityManager;
// import lombok.RequiredArgsConstructor;
// import org.springframework.data.jpa.repository.support.JpaEntityInformation;
// import org.springframework.data.jpa.repository.support.SimpleJpaRepository;

// import java.io.Serializable;
// import java.util.List;
// import java.util.Optional;

// public class SoftDeleteRepositoryImpl<T, ID extends Serializable> 
//     extends SimpleJpaRepository<T, ID> implements SoftDeleteRepository<T, ID> {

//     private final EntityManager entityManager;
//     private final JpaEntityInformation<T, ?> entityInformation;

//     public SoftDeleteRepositoryImpl(JpaEntityInformation<T, ?> entityInformation, 
//                                   EntityManager entityManager) {
//         super(entityInformation, entityManager);
//         this.entityManager = entityManager;
//         this.entityInformation = entityInformation;
//     }

//     @Override
//     public void softDelete(ID id, String deletedBy) {
//         String query = String.format("UPDATE %s e SET e.deletedAt = CURRENT_TIMESTAMP, e.deletedBy = :deletedBy WHERE e.id = :id", 
//                                    entityInformation.getEntityName());
        
//         entityManager.createQuery(query)
//                     .setParameter("deletedBy", deletedBy)
//                     .setParameter("id", id)
//                     .executeUpdate();
//     }

//     @Override
//     public void restore(ID id) {
//         String query = String.format("UPDATE %s e SET e.deletedAt = null, e.deletedBy = null WHERE e.id = :id", 
//                                    entityInformation.getEntityName());
        
//         entityManager.createQuery(query)
//                     .setParameter("id", id)
//                     .executeUpdate();
//     }

//     @Override
//     public List<T> findAllActive() {
//         // TODO Auto-generated method stub
//         throw new UnsupportedOperationException("Unimplemented method 'findAllActive'");
//     }

//     @Override
//     public List<T> findAllDeleted() {
//         // TODO Auto-generated method stub
//         throw new UnsupportedOperationException("Unimplemented method 'findAllDeleted'");
//     }

//     @Override
//     public Optional<T> findActiveById(ID id) {
//         // TODO Auto-generated method stub
//         throw new UnsupportedOperationException("Unimplemented method 'findActiveById'");
//     }

//     @Override
//     public long countActive() {
//         // TODO Auto-generated method stub
//         throw new UnsupportedOperationException("Unimplemented method 'countActive'");
//     }
// }