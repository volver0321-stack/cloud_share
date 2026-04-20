package com.example.backend.mapper;

import com.example.backend.domain.PaymentDomain;
import com.example.backend.dto.PaymentHistoryDTO;
import com.example.backend.repository.dynamodb.payment.PaymentItem;
import com.example.backend.repository.mongo.document.PaymentDocument;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface PaymentMapper {

    PaymentDomain toDomain(PaymentDocument paymentDocument);

    PaymentDocument toDocument(PaymentDomain paymentDomain);

    PaymentHistoryDTO toHistoryDto(PaymentDomain paymentDomain);

    List<PaymentHistoryDTO> toHistoryDto(List<PaymentDomain> paymentDomains);

    PaymentDomain toDomain(PaymentItem item);

    @Mapping(target = "clerkIdStatus", ignore = true)
    PaymentItem toItem(PaymentDomain paymentDomain);
}
