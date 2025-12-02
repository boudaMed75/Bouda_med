package bouda.med.company.annotation.audit;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Annotation to configure method-level auditing behavior.
 * Used by AOP aspects to control audit logging for service methods.
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface AuditMethod {
    
    /**
     * Description of the audited method or operation
     */
    String description() default "";
    
    /**
     * Whether to include method parameters in the audit log
     */
    boolean includeParameters() default true;
    
    /**
     * Whether to include the return value in the audit log
     */
    boolean includeReturnValue() default true;
    
    /**
     * Whether to log execution time
     */
    boolean logExecutionTime() default true;
    
    /**
     * Custom operation name for the audit log (defaults to method name)
     */
    String operationName() default "";
    
    /**
     * Priority level for audit logging (higher values = more important)
     */
    int priority() default 0;
    
    /**
     * Whether to audit successful executions
     */
    boolean auditSuccess() default true;
    
    /**
     * Whether to audit exceptions/errors
     */
    boolean auditErrors() default true;
    
    /**
     * Additional context or tags for the audit entry
     */
    String[] tags() default {};
}