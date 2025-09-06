package com.example.base_project.common.exception;


import com.example.base_project.common.response.BaseResponseStatus;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InternalServerErrorException extends BaseException {
    public InternalServerErrorException(BaseResponseStatus status) {
        super(status);
    }
}
