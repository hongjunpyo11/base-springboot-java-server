package com.example.base_project.common.exception;

import com.example.base_project.common.response.BaseResponseStatus;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BadRequestException extends BaseException {
    public BadRequestException(BaseResponseStatus status) {
        super(status);
    }
}
