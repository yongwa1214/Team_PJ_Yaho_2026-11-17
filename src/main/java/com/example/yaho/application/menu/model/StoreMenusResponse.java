package com.example.yaho.application.menu.model;

import java.util.List;

public record StoreMenusResponse(Long storeId, List<CategorySummary> categories) {
}
