 package com.example.yaho.application.order.model;

    public class OrderReq {

        private Long storeId;
        private Long userId;
        private String storeName;
        private Integer totalPrice;
        private Boolean fulfillmentType;
        private String phone;
        private String postcode;
        private String address;
        private String addressDetail;
        private String storeRequest;
        private Integer pointAmount;

        public Long getStoreId() {
            return storeId;
        }

        public void setStoreId(Long storeId) {
            this.storeId = storeId;
        }

        public Long getUserId() {
            return userId;
        }

        public void setUserId(Long userId) {
            this.userId = userId;
        }

        public String getStoreName() {
            return storeName;
        }

        public void setStoreName(String storeName) {
            this.storeName = storeName;
        }

        public Integer getTotalPrice() {
            return totalPrice;
        }

        public void setTotalPrice(Integer totalPrice) {
            this.totalPrice = totalPrice;
        }

        public Boolean getFulfillmentType() {
            return fulfillmentType;
        }

        public void setFulfillmentType(Boolean fulfillmentType) {
            this.fulfillmentType = fulfillmentType;
        }

        public String getPhone() {
            return phone;
        }

        public void setPhone(String phone) {
            this.phone = phone;
        }

        public String getPostcode() {
            return postcode;
        }

        public void setPostcode(String postcode) {
            this.postcode = postcode;
        }

        public String getAddress() {
            return address;
        }

        public void setAddress(String address) {
            this.address = address;
        }

        public String getAddressDetail() {
            return addressDetail;
        }

        public void setAddressDetail(String addressDetail) {
            this.addressDetail = addressDetail;
        }

        public String getStoreRequest() {
            return storeRequest;
        }

        public void setStoreRequest(String storeRequest) {
            this.storeRequest = storeRequest;
        }

        public Integer getPointAmount() {
            return pointAmount;
        }

        public void setPointAmount(Integer pointAmount) {
            this.pointAmount = pointAmount;
        }
    }

