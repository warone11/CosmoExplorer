package com.daw.cosmoexplorer.dto;

import java.util.List;

/** Página de resultados con el formato que espera el cliente: content + totalPages. */
public record PageDTO<T>(List<T> content, int page, int totalPages, long totalElements) {
}
