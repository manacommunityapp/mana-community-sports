package com.manacommunity.sports.legacy.support;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FinancialPostingCommand {
    public enum PostingType { PAYMENT_CAPTURED, PAYMENT_REVERSED }
    public enum PaymentChannel { CASH, BANK, UPI, RAZORPAY, CASHFREE, WALLET }

    private Long communityId;
    private SourceModule sourceModule;
    private String sourceDocumentType;
    private Long sourceDocumentId;
    private String sourceId;
    private PostingType postingType;
    private PaymentChannel paymentChannel;
    private BigDecimal amount;
    private BigDecimal baseAmount;
    private LocalDate entryDate;
    private String narration;
    private String description;
    private Long actorUserId;
}
