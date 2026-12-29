package br.unitins.dto.colecao;

import br.unitins.dto.edicao.EdicaoResumoDTO;
import br.unitins.dto.editora.EditoraResumoDTO;

import java.time.LocalDate;
import java.util.List;

public record ColecaoResponseDTO(
        Long id,
        String nome,
        String descricao,
        LocalDate dataInicioPublicacao,
        LocalDate dataFimPublicacao,
        boolean completa,
        EditoraResumoDTO editora,
        List<EdicaoResumoDTO> edicoes) {
}
