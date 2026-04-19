package com.example.backend.mapper;

import com.example.backend.document.PaymentDocument;
import com.example.backend.domain.PaymentDomain;
import com.example.backend.dto.PaymentHistoryDTO;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface PaymentMapper {

    PaymentDomain toDomain(PaymentDocument paymentDocument);

    PaymentDocument toDocument(PaymentDomain paymentDomain);

    PaymentHistoryDTO toHistoryDto(PaymentDomain paymentDomain);

    List<PaymentHistoryDTO> toHistoryDto(List<PaymentDomain> paymentDomains);
}
