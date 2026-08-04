package com.heliodlf.personal_finance_api.dto;

import com.heliodlf.personal_finance_api.model.TipoTransacao;

import java.math.BigDecimal;
import java.time.LocalDate;

public class TransactionResponseDTO {

    private Long id;
    private String description;
    private BigDecimal amount;
    private TipoTransacao type;
    private String category;
    private LocalDate date;

    public TransactionResponseDTO() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public TipoTransacao getType() {
        return type;
    }

    public void setType(TipoTransacao type) {
        this.type = type;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }
}