package com.heliodlf.personal_finance_api.mapper;

import com.heliodlf.personal_finance_api.dto.TransactionRequestDTO;
import com.heliodlf.personal_finance_api.dto.TransactionResponseDTO;
import com.heliodlf.personal_finance_api.model.Transaction;
import java.util.List;

public class TransactionMapper {

    public static Transaction toEntity(TransactionRequestDTO dto) {

        Transaction transaction = new Transaction();

        transaction.setDescription(dto.getDescription());
        transaction.setAmount(dto.getAmount());
        transaction.setType(dto.getType());
        transaction.setCategory(dto.getCategory());
        transaction.setDate(dto.getDate());

        return transaction;
    }

    public static TransactionResponseDTO toResponse(Transaction transaction) {

        TransactionResponseDTO dto = new TransactionResponseDTO();

        dto.setId(transaction.getId());
        dto.setDescription(transaction.getDescription());
        dto.setAmount(transaction.getAmount());
        dto.setType(transaction.getType());
        dto.setCategory(transaction.getCategory());
        dto.setDate(transaction.getDate());

        return dto;
    }

    public static List<TransactionResponseDTO> toResponseList(List<Transaction> transactions) {
        return transactions.stream()
                .map(TransactionMapper::toResponse)
                .toList();
    }

    public static void updateEntity(Transaction transaction, TransactionRequestDTO dto) {

        transaction.setDescription(dto.getDescription());
        transaction.setAmount(dto.getAmount());
        transaction.setType(dto.getType());
        transaction.setCategory(dto.getCategory());
        transaction.setDate(dto.getDate());

    }
}