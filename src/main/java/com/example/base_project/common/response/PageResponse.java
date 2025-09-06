package com.example.base_project.common.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.util.List;

/**
 * 페이징 기본 Response
 *
 * @param <T> 페이징 목록에 담을 객체
 */
@Getter
@AllArgsConstructor
@Builder
public class PageResponse<T> {
    @Schema(description = "조회 한 페이지 번호", example = "0")
    @JsonProperty("page")
    private final int page;

    @Schema(description = "설정한 페이지 당 조회 갯수", example = "10")
    @JsonProperty("size")
    private final int size;

    @Schema(description = "총 항목 수", example = "300")
    @JsonProperty("totalElements")
    private final long totalElements;

    @Schema(description = "총 페이지 수", example = "30")
    @JsonProperty("totalPages")
    private final long totalPages;

    @Schema(description = "다음 페이지 존재 여부", example = "true")
    @JsonProperty("hasNextPage")
    private final boolean hasNextPage;

    @Schema(description = "객체 목록")
    @JsonProperty("contents")
    private final List<T> contents;

    /**
     * PageResponse 생성
     *
     * @return
     */
    public BaseResponse<PageResponse<T>> create() {
        return new BaseResponse<>(this);
    }
}
