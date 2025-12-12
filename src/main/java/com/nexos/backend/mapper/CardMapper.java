package com.nexos.backend.mapper;

import com.nexos.backend.dto.CardDTO;
import com.nexos.backend.entity.CardEntity;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper
public interface CardMapper {

    CardMapper INSTANCE = Mappers.getMapper(CardMapper.class);

    CardDTO toDto(CardEntity card);

}
