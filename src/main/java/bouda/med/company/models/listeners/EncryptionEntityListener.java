package bouda.med.company.models.listeners;

import bouda.med.company.annotation.encryption.EncryptedField;
import bouda.med.company.config.BeanUtil;
import bouda.med.company.services.encryption.EncryptionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import jakarta.persistence.*;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Component
@Slf4j
public class EncryptionEntityListener {

    // --- ÉVÉNEMENTS DU CYCLE DE VIE (LIFECYCLE) ---

    /**
     * Avant l'insertion en base : On CHIFFRE les données.
     */
    @PrePersist
    public void prePersist(Object entity) {
        encryptFields(entity);
    }

    /**
     * Avant la mise à jour en base : On CHIFFRE les données.
     */
    @PreUpdate
    public void preUpdate(Object entity) {
        encryptFields(entity);
    }

    /**
     * Après lecture depuis la base : On DÉCHIFFRE pour l'utilisation dans l'app.
     */
    @PostLoad
    public void postLoad(Object entity) {
        decryptFields(entity);
    }

    /**
     * SOLUTION À VOTRE PROBLÈME :
     * Après l'insertion réussie, on DÉCHIFFRE l'objet en mémoire
     * pour que le retour du repository.save() soit lisible.
     */
    @PostPersist
    public void postPersist(Object entity) {
        decryptFields(entity);
    }

    /**
     * SOLUTION À VOTRE PROBLÈME :
     * Après la mise à jour réussie, on DÉCHIFFRE l'objet en mémoire.
     */
    @PostUpdate
    public void postUpdate(Object entity) {
        decryptFields(entity);
    }

    // --- LOGIQUE PRINCIPALE ---

    private void encryptFields(Object entity) {
        processFields(entity, true);
    }

    private void decryptFields(Object entity) {
        processFields(entity, false);
    }

    private void processFields(Object entity, boolean isEncrypting) {
        // 1. Récupération sécurisée du service via BeanUtil
        EncryptionService service = BeanUtil.getBean(EncryptionService.class);
        
        if (service == null) {
            log.error("EncryptionService introuvable via BeanUtil. L'opération a été ignorée.");
            return;
        }

        try {
            // 2. Récupération de tous les champs (y compris parents)
            List<Field> fields = getAllFields(entity.getClass());

            for (Field field : fields) {
                if (field.isAnnotationPresent(EncryptedField.class)) {
                    field.setAccessible(true);
                    
                    if (isEncrypting) {
                        performEncryption(entity, field, service);
                    } else {
                        performDecryption(entity, field, service);
                    }
                }
            }
        } catch (Exception e) {
            log.error("Erreur de cryptographie sur l'entité {}", entity.getClass().getSimpleName(), e);
            throw new RuntimeException("Erreur de cryptographie", e);
        }
    }

    // --- LOGIQUE DE CHIFFREMENT PAR TYPE ---

    private void performEncryption(Object entity, Field field, EncryptionService service) throws IllegalAccessException {
        Object value = field.get(entity);
        if (value == null) return;

        String encryptedValue = null;
        Class<?> type = field.getType();

        // Conversion en String chiffré selon le type
        if (type == String.class) {
            encryptedValue = service.encrypt((String) value);
        } else if (type == LocalDateTime.class) {
            encryptedValue = service.encrypt((LocalDateTime) value);
        } else if (type == LocalDate.class) {
            encryptedValue = service.encrypt((LocalDate) value);
        } else if (type == Date.class) {
            encryptedValue = service.encrypt((Date) value);
        } else if (type == Boolean.class || type == boolean.class) {
            encryptedValue = service.encrypt((Boolean) value);
        } else if (type == Integer.class || type == int.class) {
            encryptedValue = service.encrypt((Integer) value);
        } else if (type == Long.class || type == long.class) {
            encryptedValue = service.encrypt((Long) value);
        } else if (type == Double.class || type == double.class) {
            encryptedValue = service.encrypt((Double) value);
        } else if (type == BigDecimal.class) {
            encryptedValue = service.encrypt((BigDecimal) value);
        }

        // Stockage du résultat
        if (encryptedValue != null) {
            if (type == String.class) {
                field.set(entity, encryptedValue);
            } else {
                setEncryptedStringValue(entity, field, encryptedValue);
            }
        }
    }

    // --- LOGIQUE DE DÉCHIFFREMENT PAR TYPE ---

    private void performDecryption(Object entity, Field field, EncryptionService service) throws IllegalAccessException {
        Class<?> type = field.getType();

        // Cas simple : String
        if (type == String.class) {
            Object val = field.get(entity);
            if (val != null) {
                field.set(entity, service.decrypt((String) val));
            }
            return;
        }

        // Cas complexes : on récupère la valeur chiffrée stockée ailleurs (ou convertie)
        String encryptedVal = getEncryptedStringValue(entity, field);
        if (encryptedVal == null) return;

        if (type == LocalDateTime.class) {
            field.set(entity, service.decryptToLocalDateTime(encryptedVal));
        } else if (type == LocalDate.class) {
            field.set(entity, service.decryptToLocalDate(encryptedVal));
        } else if (type == Date.class) {
            field.set(entity, service.decryptToDate(encryptedVal));
        } else if (type == Boolean.class || type == boolean.class) {
            field.set(entity, service.decryptToBoolean(encryptedVal));
        } else if (type == Integer.class || type == int.class) {
            field.set(entity, service.decryptToInteger(encryptedVal));
        } else if (type == Long.class || type == long.class) {
            field.set(entity, service.decryptToLong(encryptedVal));
        } else if (type == Double.class || type == double.class) {
            field.set(entity, service.decryptToDouble(encryptedVal));
        } else if (type == BigDecimal.class) {
            field.set(entity, service.decryptToBigDecimal(encryptedVal));
        }
    }

    // --- UTILITAIRES DE REFLECTION ---

    private void setEncryptedStringValue(Object entity, Field originalField, String encryptedValue) {
        try {
            // Cherche un champ compagnon (ex: is_active_encrypted)
            String companionName = originalField.getName() + "_encrypted";
            Field companion = findField(entity.getClass(), companionName);
            
            if (companion != null) {
                companion.setAccessible(true);
                companion.set(entity, encryptedValue);
            } else {
                // Fallback : si le champ d'origine est un String (mais utilisé pour stocker autre chose conceptuellement)
                if (originalField.getType() == String.class) {
                    originalField.set(entity, encryptedValue);
                }
            }
        } catch (Exception e) {
            log.warn("Impossible de stocker la valeur chiffrée pour {}", originalField.getName());
        }
    }

    private String getEncryptedStringValue(Object entity, Field originalField) {
        try {
            // Cherche un champ compagnon
            String companionName = originalField.getName() + "_encrypted";
            Field companion = findField(entity.getClass(), companionName);
            
            if (companion != null) {
                companion.setAccessible(true);
                return (String) companion.get(entity);
            }
            // Fallback
            if (originalField.getType() == String.class) {
                return (String) originalField.get(entity);
            }
        } catch (Exception e) {
            return null;
        }
        return null;
    }

    private Field findField(Class<?> clazz, String name) {
        Class<?> current = clazz;
        while (current != null && current != Object.class) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException e) {
                current = current.getSuperclass();
            }
        }
        return null;
    }

    private List<Field> getAllFields(Class<?> clazz) {
        List<Field> fields = new ArrayList<>();
        Class<?> current = clazz;
        while (current != null && current != Object.class) {
            for (Field f : current.getDeclaredFields()) {
                fields.add(f);
            }
            current = current.getSuperclass();
        }
        return fields;
    }
}