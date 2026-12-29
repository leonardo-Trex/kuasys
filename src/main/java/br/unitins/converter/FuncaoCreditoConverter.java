package br.unitins.converter;

import br.unitins.model.enums.FuncaoCredito;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class FuncaoCreditoConverter implements AttributeConverter<FuncaoCredito, Long> {

    @Override
    public Long convertToDatabaseColumn(FuncaoCredito funcao) {
        return funcao == null ? null : funcao.getId();
    }

    @Override
    public FuncaoCredito convertToEntityAttribute(Long id) {
        return id == null ? null : FuncaoCredito.valueOf(id);
    }
}
