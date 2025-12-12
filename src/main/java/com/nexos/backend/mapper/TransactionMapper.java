package com.nexos.backend.mapper;

import com.nexos.backend.dto.TransactionDTO;
import com.nexos.backend.dto.TransactionWithoutCardDTO;
import com.nexos.backend.entity.TransactionEntity;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface TransactionMapper {

    TransactionMapper INSTANCE = Mappers.getMapper(TransactionMapper.class);

    TransactionDTO toDto(TransactionEntity entity);

    TransactionWithoutCardDTO toDtoWithoutCard(TransactionEntity entity);

    List<TransactionWithoutCardDTO> toDtoWithoutCardList(List<TransactionEntity> entities);

}
