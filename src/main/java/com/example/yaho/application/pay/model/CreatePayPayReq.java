package com.example.yaho.application.pay.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
public class CreatePayPayReq {

    private String merchantPaymentId;
    private Amount amount;
    private String codeType;
    private String orderDescription;
    private Boolean isAuthorization;
    private String redirectUrl;
    private String redirectType;

    public static class Amount {

        private Integer amount;
        private String currency;

        public Integer getAmount() {
            return amount;
        }

        public void setAmount(Integer amount) {
            this.amount = amount;
        }

        public String getCurrency() {
            return currency;
        }

        public void setCurrency(String currency) {
            this.currency = currency;
        }
    }


    public void setMerchantPaymentId(String merchantPaymentId) {
        this.merchantPaymentId = merchantPaymentId;
    }

    public void setAmount(Amount amount) {
        this.amount = amount;
    }

    public void setCodeType(String codeType) {
        this.codeType = codeType;
    }

    public void setOrderDescription(String orderDescription) {
        this.orderDescription = orderDescription;
    }


    public void setIsAuthorization(Boolean isAuthorization) {
        this.isAuthorization = isAuthorization;
    }


    public void setRedirectUrl(String redirectUrl) {
        this.redirectUrl = redirectUrl;
    }

    public void setRedirectType(String redirectType) {
        this.redirectType = redirectType;
    }
}