package com.example.base_project.common.exception;

import com.example.base_project.common.response.BaseResponseStatus;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UnauthorizedException extends BaseException {
    public UnauthorizedException(BaseResponseStatus status) {
        super(status);
    }
}
