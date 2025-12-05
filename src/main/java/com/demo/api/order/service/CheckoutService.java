package com.demo.api.order.service;

import com.demo.api.order.dto.CheckoutSummaryDto;

public interface CheckoutService {
    CheckoutSummaryDto precheck(Long userId);
}
