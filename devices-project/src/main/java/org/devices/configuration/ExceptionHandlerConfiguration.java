package org.devices.configuration;

import org.devices.exceptions.DeviceInUseException;
import org.devices.exceptions.DeviceNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.net.URI;

@RestControllerAdvice
public class ExceptionHandlerConfiguration {
    @ExceptionHandler(DeviceNotFoundException.class)
    public ProblemDetail handleDeviceNotFound(DeviceNotFoundException ex) {
        ProblemDetail detail = ProblemDetail.forStatus(HttpStatus.NOT_FOUND);
        detail.setTitle("Device Not Found");
        detail.setDetail(ex.getMessage());
        detail.setType(URI.create("https://api.com/errors/not-found"));
        return detail;
    }

    @ExceptionHandler(DeviceInUseException.class)
    public ProblemDetail handleDeviceInUse(DeviceInUseException ex) {
        ProblemDetail detail = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
        detail.setTitle("Device In Use");
        detail.setDetail(ex.getMessage());
        detail.setType(URI.create("https://api.com/errors/in-use"));
        return detail;
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ProblemDetail handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        ProblemDetail detail = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
        detail.setTitle("Invalid Argument");
        detail.setDetail("Invalid value for parameter: " + ex.getName());
        return detail;
    }
}