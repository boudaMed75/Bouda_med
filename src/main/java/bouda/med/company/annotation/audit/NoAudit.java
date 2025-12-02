package bouda.med.company.annotation.audit;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Annotation to exclude methods or classes from automatic audit logging.
 * Use this on methods that should not be audited (e.g., getters, utility methods).
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface NoAudit {
    
    /**
     * Reason why this method is excluded from auditing.
     * Useful for documentation purposes.
     */
    String reason() default "Excluded from audit";
}