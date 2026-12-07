package com.logitrack.exception;

import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/*
 * Manejo GLOBAL de errores: cualquier excepcion que salga de un controlador
 * llega aqui y se convierte en una respuesta JSON con su codigo HTTP.
 *
 * 400 -> datos invalidos, JSON mal formado, reglas de negocio
 * 401 -> credenciales invalidas en el login
 * 403 -> sin permisos
 * 404 -> recurso o ruta que no existe
 * 500 -> cualquier otro error inesperado
 *
 * (Los 401/403 de rutas protegidas sin token los responde security/JwtAuthenticationEntryPoint
 *  y security/JwtAccessDeniedHandler, porque pasan antes de llegar al controlador.)
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private ResponseEntity<ErrorResponse> respuesta(HttpStatus status, String message, String errorCode) {
        return ResponseEntity.status(status)
                .body(new ErrorResponse(LocalDateTime.now(), status.value(), message, errorCode));
    }

    // ===================== 400 =====================

    //Errores de @Valid en los DTO (@NotNull, @Size, @Min...). Devuelve cada campo con su mensaje.
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handlerValidationErrors(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new LinkedHashMap<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            errors.put(error.getField(), error.getDefaultMessage());
        }
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("timestamp", LocalDateTime.now());
        response.put("status", HttpStatus.BAD_REQUEST.value());
        response.put("message", "Hay campos invalidos en la solicitud");
        response.put("errorCode", "VALIDATION_FAILED");
        response.put("errors", errors);
        return ResponseEntity.badRequest().body(response);
    }

    //Reglas del negocio (stock insuficiente, bodega llena...)
    @ExceptionHandler(ReglaNegocioException.class)
    public ResponseEntity<ErrorResponse> handlerReglaNegocio(ReglaNegocioException ex) {
        return respuesta(HttpStatus.BAD_REQUEST, ex.getMessage(), "BUSINESS_RULE_VIOLATION");
    }

    //El JSON llega mal escrito o con un valor que no corresponde (ej. tipo "REGALO")
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handlerParsingErrors(HttpMessageNotReadableException ex) {
        return respuesta(HttpStatus.BAD_REQUEST,
                "El cuerpo de la solicitud no es valido (revisa el formato JSON y los valores)",
                "MALFORMED_JSON");
    }

    //Un parametro con el tipo equivocado: /bodegas/abc o ?inicio=ayer
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handlerTypeMismatch(MethodArgumentTypeMismatchException ex) {
        return respuesta(HttpStatus.BAD_REQUEST,
                "El parametro '" + ex.getName() + "' tiene un valor invalido: " + ex.getValue(),
                "INVALID_PARAMETER");
    }

    //Falta un parametro obligatorio: /movimientos/rango sin ?inicio=
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErrorResponse> handlerMissingParam(MissingServletRequestParameterException ex) {
        return respuesta(HttpStatus.BAD_REQUEST,
                "Falta el parametro obligatorio '" + ex.getParameterName() + "'",
                "MISSING_PARAMETER");
    }

    //Validaciones sobre parametros sueltos (ej. ?top=0 cuando el minimo es 1)
    @ExceptionHandler({HandlerMethodValidationException.class, ConstraintViolationException.class})
    public ResponseEntity<ErrorResponse> handlerParamValidation(Exception ex) {
        return respuesta(HttpStatus.BAD_REQUEST, "Uno o mas parametros tienen un valor fuera de rango",
                "VALIDATION_FAILED");
    }

    //Datos repetidos o relacionados que la base de datos no permite (ej. username repetido)
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handlerDataIntegrity(DataIntegrityViolationException ex) {
        return respuesta(HttpStatus.BAD_REQUEST,
                "La operacion viola una restriccion de la base de datos (dato repetido o relacionado)",
                "DATA_INTEGRITY_VIOLATION");
    }

    // ===================== 401 / 403 =====================

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ErrorResponse> handlerBadCredentials(BadCredentialsException ex) {
        return respuesta(HttpStatus.UNAUTHORIZED, ex.getMessage(), "INVALID_CREDENTIALS");
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handlerAccessDenied(AccessDeniedException ex) {
        return respuesta(HttpStatus.FORBIDDEN, ex.getMessage(), "FORBIDDEN");
    }

    // ===================== 404 =====================

    //Cuando se busca un id que no existe
    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<ErrorResponse> handlerNotFound(EntityNotFoundException ex) {
        return respuesta(HttpStatus.NOT_FOUND, ex.getMessage(), "RESOURCE_NOT_FOUND");
    }

    //Cuando la ruta no existe
    @ExceptionHandler({NoHandlerFoundException.class, NoResourceFoundException.class})
    public ResponseEntity<ErrorResponse> handlerRouteNotFound(Exception ex) {
        return respuesta(HttpStatus.NOT_FOUND, "Ruta no encontrada o incompleta", "ROUTE_NOT_FOUND");
    }

    //Metodo HTTP equivocado (ej. PATCH a una ruta que solo acepta GET)
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handlerMethodNotSupported(HttpRequestMethodNotSupportedException ex) {
        return respuesta(HttpStatus.METHOD_NOT_ALLOWED,
                "El metodo " + ex.getMethod() + " no esta permitido en esta ruta", "METHOD_NOT_ALLOWED");
    }

    // ===================== 500 =====================

    //Cualquier otro error que no se esperaba
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handlerGenericErrors(Exception ex) {
        return respuesta(HttpStatus.INTERNAL_SERVER_ERROR,
                "Error interno del servidor, contacta al administrador", "INTERNAL_SERVER_ERROR");
    }
}
