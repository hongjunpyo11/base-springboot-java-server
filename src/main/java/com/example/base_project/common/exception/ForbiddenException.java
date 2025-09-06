package com.example.base_project.common.exception;

import com.example.base_project.common.response.BaseResponseStatus;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ForbiddenException extends BaseException {
    public ForbiddenException(BaseResponseStatus status) {
        super(status);
    }
}
