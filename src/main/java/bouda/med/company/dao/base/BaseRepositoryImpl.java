package bouda.med.company.dao.base;

import jakarta.persistence.EntityManager;
import org.springframework.data.jpa.repository.support.JpaEntityInformation;
import org.springframework.data.jpa.repository.support.SimpleJpaRepository;
import org.springframework.transaction.annotation.Transactional;

public class BaseRepositoryImpl<T, ID> extends SimpleJpaRepository<T, ID> implements BaseRepository<T, ID> {

    private final EntityManager entityManager;

    public BaseRepositoryImpl(JpaEntityInformation<T, ?> entityInformation, EntityManager entityManager) {
        super(entityInformation, entityManager);
        this.entityManager = entityManager;
    }

    @Override
    @Transactional
    public <S extends T> S save(S entity) {
        // 1. On appelle la méthode save STANDARD du parent (qui fait persist ou merge)
        // ATTENTION : Ne pas utiliser saveAndFlush ici pour éviter la boucle infinie
        S result = super.save(entity);
        
        // 2. On force l'écriture en base de données immédiatement
        // C'est ce flush qui va déclencher votre @PostPersist / @PostUpdate
        entityManager.flush();
        
        return result;
    }
}