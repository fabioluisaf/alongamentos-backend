package com.fabioluisaf.alongamentos.shared.dto;

public record ApiResponse<T>(T dados, String versao) {
}
