package com.example.base_project.common.exception;

import com.example.base_project.common.response.BaseResponse;
import com.example.base_project.common.response.BaseResponseStatus;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSourceResolvable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.List;

@Slf4j
@RestControllerAdvice
public class ExceptionAdvice {
    @ExceptionHandler(BaseException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    @ApiResponse(responseCode = "500", description = "서버 내부 에러", content = @Content)
    public BaseResponse<BaseResponseStatus> baseExceptionHandle(BaseException exception) {
        log.error("BaseException has occured.", exception);
        return new BaseResponse<>(exception.getStatus());
    }

    @ExceptionHandler(InternalServerErrorException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    @ApiResponse(responseCode = "500", description = "서버 내부 에러", content = @Content)
    public BaseResponse<BaseResponseStatus> internalServerErrorExceptionHandle(InternalServerErrorException exception) {
        log.error("InternalServerErrorException has occured.", exception);
        return new BaseResponse<>(exception.getStatus());
    }

    @ExceptionHandler(NoHandlerFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    @ApiResponse(responseCode = "404", description = "존재하지 않는 리소스", content = @Content)
    BaseResponse<BaseResponseStatus> noHandlerFoundException(NoHandlerFoundException exception) {
        return new BaseResponse<>(BaseResponseStatus.NOT_FOUND);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    @ApiResponse(responseCode = "404", description = "존재하지 않는 리소스", content = @Content)
    BaseResponse<BaseResponseStatus> noHandlerFoundException(NoResourceFoundException exception) {
        return new BaseResponse<>(BaseResponseStatus.NOT_FOUND);
    }

    @ExceptionHandler(BadRequestException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ApiResponse(responseCode = "400", description = "잘못된 요청 값", content = @Content)
    BaseResponse<BaseResponseStatus> badRequestException(BadRequestException exception) {
        return new BaseResponse<>(exception.getStatus());
    }

    @ExceptionHandler(NotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    @ApiResponse(responseCode = "404", description = "존재하지 않는 리소스", content = @Content)
    BaseResponse<BaseResponseStatus> notFoundException(NotFoundException exception) {
        return new BaseResponse<>(exception.getStatus());
    }

    @ExceptionHandler(ForbiddenException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    @ApiResponse(responseCode = "403", description = "리소스 접근 권한 없음", content = @Content)
    BaseResponse<BaseResponseStatus> forbiddenException(ForbiddenException exception) {
        return new BaseResponse<>(exception.getStatus());
    }

    @ExceptionHandler(UnauthorizedException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    @ApiResponse(responseCode = "401", description = "인증되지 않음", content = @Content)
    BaseResponse<BaseResponseStatus> unauthorizedException(UnauthorizedException exception) {
        return new BaseResponse<>(exception.getStatus());
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    @ApiResponse(responseCode = "500", description = "서버 내부 에러", content = @Content)
    public BaseResponse<BaseResponseStatus> exceptionHandle(Exception exception) {
        log.error("Exception has occured.", exception);
        return new BaseResponse<>(BaseResponseStatus.UNEXPECTED_ERROR);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(value = HttpStatus.BAD_REQUEST)
    @ApiResponse(responseCode = "400", description = "잘못된 요청", content = @Content)
    public BaseResponse<BaseResponseStatus> methodArgumentNotValidException(MethodArgumentNotValidException exception) {
        log.warn("MethodArgumentNotValidException has occured", exception);
        StringBuilder errorMessageBuilder = new StringBuilder();
        for (FieldError fieldError : exception.getBindingResult().getFieldErrors()) {
            errorMessageBuilder.append(fieldError.getDefaultMessage()).append("\n");
        }
        errorMessageBuilder.deleteCharAt(errorMessageBuilder.length() - 1);
        return new BaseResponse<>(BaseResponseStatus.BAD_REQUEST, errorMessageBuilder.toString());
    }

    @ExceptionHandler(HttpClientErrorException.class)
    @ResponseStatus(value = HttpStatus.INTERNAL_SERVER_ERROR)
    @ApiResponse(responseCode = "500", description = "서버 내부 에러", content = @Content)
    public ResponseEntity<?> httpClientErrorException(HttpClientErrorException exception) {
        return ResponseEntity.status(exception.getStatusCode())
                .body(new BaseResponse<>(BaseResponseStatus.UNEXPECTED_ERROR, exception.getMessage()));
    }

    @ExceptionHandler(HandlerMethodValidationException.class)
    @ResponseStatus(value = HttpStatus.BAD_REQUEST)
    @ApiResponse(responseCode = "400", description = "잘못된 요청", content = @Content)
    public ResponseEntity<?> handlerMethodValidationException(HandlerMethodValidationException exception) {
        List<String> errorMessages = exception.getAllErrors()
                .stream()
                .map(MessageSourceResolvable::getDefaultMessage)
                .toList();

        StringBuilder errorMessageBuilder = new StringBuilder();
        for (String message : errorMessages) {
            errorMessageBuilder.append(message).append("\n");
        }
        errorMessageBuilder.deleteCharAt(errorMessageBuilder.length() - 1);

        return ResponseEntity.status(exception.getStatusCode())
                .body(new BaseResponse<>(BaseResponseStatus.BAD_REQUEST, errorMessageBuilder.toString()));
    }

}
