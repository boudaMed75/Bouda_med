package bouda.med.company.models.listeners;

import bouda.med.company.models.audit.EntityAuditTrail;
import bouda.med.company.repositories.audit.EntityAuditTrailRepository;
import jakarta.persistence.*;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Collectors;

@Component
public class GenericAuditListener {
    
    @PersistenceContext
    private EntityManager entityManager;

    @Autowired
    private EntityAuditTrailRepository auditRepository;

    @PreUpdate
    @Transactional(Transactional.TxType.REQUIRES_NEW)
    public void preUpdate(Object entity) throws IllegalAccessException {
        Object oldEntity = entityManager.find(entity.getClass(), getIdValue(entity));
        if (oldEntity != null) {
            List<EntityAuditTrail> changes = detectChanges(oldEntity, entity, "UPDATE");
            if (!changes.isEmpty()) {
                auditRepository.saveAll(changes);
            }
        }
    }

    @PostPersist
    @Transactional(Transactional.TxType.REQUIRES_NEW)
    public void postPersist(Object entity) {
        List<EntityAuditTrail> trails = Arrays.stream(entity.getClass().getDeclaredFields())
            .filter(f -> !Collection.class.isAssignableFrom(f.getType()))
            .map(f -> {
                try {
                    f.setAccessible(true);
                    Object value = f.get(entity);
                    return EntityAuditTrail.builder()
                        .entityName(entity.getClass().getSimpleName())
                        .entityId(getIdValue(entity).toString())
                        .fieldName(f.getName())
                        .oldValue(null)
                        .newValue(value != null ? value.toString() : null)
                        .changedBy(getCurrentUser())
                        .operationType("CREATE")
                        .changeDate(new Date())
                        .build();
                } catch (IllegalAccessException e) {
                    return null;
                }
            })
            .filter(Objects::nonNull)
            .collect(Collectors.toList());
        
        if (!trails.isEmpty()) {
            auditRepository.saveAll(trails);
        }
    }

    @PreRemove
    @Transactional(Transactional.TxType.REQUIRES_NEW)
    public void preRemove(Object entity) throws IllegalAccessException {
        EntityAuditTrail audit = EntityAuditTrail.builder()
            .entityName(entity.getClass().getSimpleName())
            .entityId(getIdValue(entity).toString())
            .fieldName("ALL")
            .oldValue("EXISTING")
            .newValue("DELETED")
            .changedBy(getCurrentUser())
            .operationType("DELETE")
            .changeDate(new Date())
            .build();
        auditRepository.save(audit);
    }

    private List<EntityAuditTrail> detectChanges(Object oldEntity, Object newEntity, String operationType) {
        return Arrays.stream(newEntity.getClass().getDeclaredFields())
            .filter(f -> !Collection.class.isAssignableFrom(f.getType()))
            .map(f -> {
                try {
                    f.setAccessible(true);
                    Object oldValue = f.get(oldEntity);
                    Object newValue = f.get(newEntity);
                    
                    if ((oldValue == null && newValue != null) || 
                        (oldValue != null && !oldValue.equals(newValue))) {
                        
                        return EntityAuditTrail.builder()
                            .entityName(newEntity.getClass().getSimpleName())
                            .entityId(getIdValue(newEntity).toString())
                            .fieldName(f.getName())
                            .oldValue(oldValue != null ? oldValue.toString() : null)
                            .newValue(newValue != null ? newValue.toString() : null)
                            .changedBy(getCurrentUser())
                            .operationType(operationType)
                            .changeDate(new Date())
                            .build();
                    }
                    return null;
                } catch (IllegalAccessException e) {
                    return null;
                }
            })
            .filter(Objects::nonNull)
            .collect(Collectors.toList());
    }

    private Object getIdValue(Object entity) throws IllegalAccessException {
        return Arrays.stream(entity.getClass().getDeclaredFields())
            .filter(f -> f.isAnnotationPresent(Id.class))
            .findFirst()
            .map(f -> {
                f.setAccessible(true);
                try {
                    return f.get(entity);
                } catch (IllegalArgumentException | IllegalAccessException e) {
                    // TODO Auto-generated catch block
                    e.printStackTrace();
                }
                return f;
            })
            .orElseThrow(() -> new RuntimeException("No @Id field found"));
    }

    private String getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null ? authentication.getName() : "SYSTEM";
    }
}