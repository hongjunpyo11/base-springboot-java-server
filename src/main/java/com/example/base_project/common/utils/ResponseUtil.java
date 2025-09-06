package com.example.base_project.common.utils;

import com.example.base_project.common.response.BaseResponse;
import com.example.base_project.common.response.BaseResponseStatus;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.NotNull;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.io.PrintWriter;

@Slf4j
public class ResponseUtil {
    /**
     * Spring의 Response로 반환이 어려울 경우 PrintWriter로 Response Write
     *
     * @param statusCode     HTTP Status Code
     * @param responseStatus 응답할 Status 정보
     * @param response       HttpServletResponse
     * @param objectMapper   변환을 위한 ObjectMapper
     * @throws IOException PrintWriterIOException
     */
    public static void createExceptionResponse(int statusCode, @NotNull BaseResponseStatus responseStatus, @NotNull HttpServletResponse response, ObjectMapper objectMapper) throws IOException {
        response.setContentType("application/json; charset=UTF-8");
        response.setStatus(statusCode);

        PrintWriter printWriter = response.getWriter();
        try {
            BaseResponse<Void> errorResponse = new BaseResponse<>(responseStatus);
            printWriter.write(objectMapper.writeValueAsString(errorResponse));
        } catch (Exception e) {
            log.error("CreateExceptionResponse Error", e);
        } finally {
            if (printWriter != null) {
                printWriter.flush();
                printWriter.close();
            }
        }
    }
}