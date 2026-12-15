package com.memoire.miabefinance.web.rest.errors;

import com.memoire.miabefinance.config.ApplicationProperties;
import com.memoire.miabefinance.web.rest.util.HeaderUtil;
import jakarta.servlet.http.HttpServletRequest;
import java.net.URI;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.dao.ConcurrencyFailureException;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageConversionException;
import org.springframework.lang.Nullable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * Transforme les exceptions en réponses JSON « problem+json » (RFC 7807).
 * Chaque réponse porte : status, title, detail, message (clé de traduction), path et, pour la validation, fieldErrors.
 */
@ControllerAdvice
public class ExceptionTranslator extends ResponseEntityExceptionHandler {

    private static final Logger LOG = LoggerFactory.getLogger(ExceptionTranslator.class);

    private final Environment env;

    private final String applicationName;

    public ExceptionTranslator(Environment env, ApplicationProperties applicationProperties) {
        this.env = env;
        this.applicationName = applicationProperties.getClientAppName();
    }

    @ExceptionHandler
    public ResponseEntity<Object> handleAnyException(Throwable ex, NativeWebRequest request) {
        ProblemDetail problem = toProblem(ex, request);
        if (problem.getStatus() >= 500) {
            LOG.error("Erreur serveur sur {}", extractUri(request), ex);
        }
        Exception exception = ex instanceof Exception e ? e : new RuntimeException(ex);
        return handleExceptionInternal(exception, problem, buildHeaders(ex), HttpStatusCode.valueOf(problem.getStatus()), request);
    }

    @Nullable
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(
        Exception ex,
        @Nullable Object body,
        HttpHeaders headers,
        HttpStatusCode statusCode,
        WebRequest request
    ) {
        if (body == null || (body instanceof ProblemDetail pd && pd.getProperties() == null)) {
            body = toProblem(ex, (NativeWebRequest) request);
        }
        return super.handleExceptionInternal(ex, body, headers, statusCode, request);
    }

    private ProblemDetail toProblem(Throwable ex, NativeWebRequest request) {
        ProblemDetail problem;
        if (ex instanceof com.memoire.miabefinance.service.UsernameAlreadyUsedException) {
            problem = new LoginAlreadyUsedException().getBody();
        } else if (ex instanceof com.memoire.miabefinance.service.EmailAlreadyUsedException) {
            problem = new EmailAlreadyUsedException().getBody();
        } else if (ex instanceof com.memoire.miabefinance.service.InvalidPasswordException) {
            problem = new InvalidPasswordException().getBody();
        } else if (ex instanceof ErrorResponse errorResponse) {
            problem = errorResponse.getBody();
        } else {
            problem = ProblemDetail.forStatus(toStatus(ex));
        }

        if (problem.getType() == null || URI.create("about:blank").equals(problem.getType())) {
            problem.setType(
                ex instanceof MethodArgumentNotValidException ? ErrorConstants.CONSTRAINT_VIOLATION_TYPE : ErrorConstants.DEFAULT_TYPE
            );
        }
        if (ex instanceof MethodArgumentNotValidException) {
            problem.setTitle("Method argument not valid");
        } else if (problem.getTitle() == null) {
            problem.setTitle(HttpStatus.valueOf(problem.getStatus()).getReasonPhrase());
        }
        if (problem.getDetail() == null) {
            problem.setDetail(details(ex));
        }
        if (problem.getProperties() == null || !problem.getProperties().containsKey("message")) {
            problem.setProperty("message", messageKey(ex, problem.getStatus()));
        }
        problem.setProperty("path", extractUri(request));
        if (ex instanceof MethodArgumentNotValidException validation) {
            problem.setProperty("fieldErrors", fieldErrors(validation));
        }
        return problem;
    }

    private static String messageKey(Throwable ex, int status) {
        if (ex instanceof MethodArgumentNotValidException) return ErrorConstants.ERR_VALIDATION;
        if (ex instanceof ConcurrencyFailureException || ex.getCause() instanceof ConcurrencyFailureException) {
            return ErrorConstants.ERR_CONCURRENCY_FAILURE;
        }
        return "error.http." + status;
    }

    private static List<FieldErrorVM> fieldErrors(MethodArgumentNotValidException ex) {
        return ex
            .getBindingResult()
            .getFieldErrors()
            .stream()
            .map(f ->
                new FieldErrorVM(
                    f.getObjectName().replaceFirst("DTO$", ""),
                    f.getField(),
                    f.getDefaultMessage() != null && !f.getDefaultMessage().isBlank() ? f.getDefaultMessage() : f.getCode()
                )
            )
            .toList();
    }

    private static HttpStatus toStatus(Throwable ex) {
        if (ex instanceof AccessDeniedException) return HttpStatus.FORBIDDEN;
        if (ex instanceof ConcurrencyFailureException) return HttpStatus.CONFLICT;
        if (ex instanceof BadCredentialsException) return HttpStatus.UNAUTHORIZED;
        ResponseStatus annotation = AnnotatedElementUtils.findMergedAnnotation(ex.getClass(), ResponseStatus.class);
        if (annotation != null) return annotation.value();
        return HttpStatus.INTERNAL_SERVER_ERROR;
    }

    /** En production, on ne renvoie pas les détails internes (requêtes SQL, noms de classes). */
    private String details(Throwable ex) {
        if (env.acceptsProfiles(Profiles.of("prod"))) {
            if (ex instanceof HttpMessageConversionException) return "Unable to convert http message";
            if (ex instanceof DataAccessException) return "Failure during data access";
            String message = ex.getMessage();
            if (message != null && (message.contains("org.") || message.contains("java.") || message.contains("com."))) {
                return "Unexpected runtime exception";
            }
        }
        return ex.getCause() != null ? ex.getCause().getMessage() : ex.getMessage();
    }

    private static String extractUri(NativeWebRequest request) {
        if (request == null) return "";
        HttpServletRequest nativeRequest = request.getNativeRequest(HttpServletRequest.class);
        return nativeRequest != null ? nativeRequest.getRequestURI() : "";
    }

    private HttpHeaders buildHeaders(Throwable ex) {
        return ex instanceof BadRequestAlertException alert
            ? HeaderUtil.createFailureAlert(applicationName, true, alert.getEntityName(), alert.getErrorKey(), alert.getMessage())
            : null;
    }
}
