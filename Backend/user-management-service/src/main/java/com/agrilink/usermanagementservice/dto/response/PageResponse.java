package com.agrilink.usermanagementservice.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.data.domain.Page;
import java.util.List;

@Schema(description = "Reponse paginee generique")
public record PageResponse<T>(
        @Schema(description = "Elements de la page courante")
        List<T> content,
        @Schema(description = "Index de la page courante (base 0)", example = "0")
        int page,
        @Schema(description = "Taille de la page (1 a 100)", example = "20")
        int size,
        @Schema(description = "Nombre total d'elements", example = "42")
        long totalElements,
        @Schema(description = "Nombre total de pages", example = "3")
        int totalPages,
        @Schema(description = "Indique s'il s'agit de la premiere page", example = "true")
        boolean first,
        @Schema(description = "Indique s'il s'agit de la derniere page", example = "false")
        boolean last
) {

    public static <T> PageResponse<T> from(Page<T> p) {
        return new PageResponse<>(
                p.getContent(),
                p.getNumber(),
                p.getSize(),
                p.getTotalElements(),
                p.getTotalPages(),
                p.isFirst(),
                p.isLast()
        );
    }
}