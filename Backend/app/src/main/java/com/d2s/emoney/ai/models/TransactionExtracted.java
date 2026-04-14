package com.d2s.emoney.ai.models;

import com.google.gson.annotations.SerializedName;

public class TransactionExtracted {

    @SerializedName("amount")
    private int amount;

    @SerializedName("category")
    private String category;

    @SerializedName("note")
    private String note;

    // Constructors
    public TransactionExtracted() {}

    public TransactionExtracted(int amount, String category, String note) {
        this.amount = amount;
        this.category = category;
        this.note = note;
    }

    // Getters
    public int getAmount() { return amount; }
    public String getCategory() { return category; }
    public String getNote() { return note; }

    @Override
    public String toString() {
        return "Transaction [Số tiền=" + amount + ", Danh mục='" + category + "', Ghi chú='" + note + "']";
    }
}